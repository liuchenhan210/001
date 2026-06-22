<template>
  <div class="student-list">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>学生列表</span>
          <el-button type="primary" @click="$router.push('/students/add')">
            <el-icon><Plus /></el-icon>添加学生
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm" size="small">
          <el-form-item label="关键词">
            <el-input v-model="searchForm.keyword" placeholder="姓名/学号" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="院系">
            <el-select v-model="searchForm.departmentId" placeholder="选择院系" clearable style="width:150px;" @change="handleDepartmentChange">
              <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="专业">
            <el-select v-model="searchForm.majorId" placeholder="选择专业" clearable style="width:150px;" @change="handleMajorChange">
              <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="班级">
            <el-select v-model="searchForm.clazzId" placeholder="选择班级" clearable style="width:150px;">
              <el-option v-for="c in clazzes" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="students" stripe v-loading="loading" empty-text="暂无学生数据">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column label="姓名" width="100">
          <template #default="{ row }">{{ row.user?.name || row.name }}</template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="70" />
        <el-table-column label="班级" min-width="120">
          <template #default="{ row }">{{ row.clazz?.name }}</template>
        </el-table-column>
        <el-table-column label="专业" min-width="120">
          <template #default="{ row }">{{ row.clazz?.major?.name }}</template>
        </el-table-column>
        <el-table-column prop="enrollmentYear" label="入学年份" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'STUDYING' ? 'success' : row.status === 'GRADUATED' ? 'info' : 'warning'" size="small">
              {{ row.status === 'STUDYING' ? '在读' : row.status === 'GRADUATED' ? '已毕业' : row.status === 'SUSPENDED' ? '休学' : row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="$router.push(`/students/edit/${row.id}`)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchStudents"
          @current-change="fetchStudents"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStudents, deleteStudent } from '@/api/student'
import { getDepartments } from '@/api/department'
import { getMajorsByDepartment } from '@/api/major'
import { getClazzesByMajor } from '@/api/clazz'

const loading = ref(false)
const students = ref([])
const departments = ref([])
const majors = ref([])
const clazzes = ref([])

const searchForm = reactive({
  keyword: '',
  departmentId: null,
  majorId: null,
  clazzId: null
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

async function fetchDepartments() {
  try {
    const res = await getDepartments()
    departments.value = res.data || res || []
  } catch (err) {
    departments.value = []
  }
}

async function handleDepartmentChange() {
  searchForm.majorId = null
  searchForm.clazzId = null
  majors.value = []
  clazzes.value = []
  if (searchForm.departmentId) {
    try {
      const res = await getMajorsByDepartment(searchForm.departmentId)
      majors.value = res.data || res || []
    } catch (err) {
      majors.value = []
    }
  }
}

async function handleMajorChange() {
  searchForm.clazzId = null
  clazzes.value = []
  if (searchForm.majorId) {
    try {
      const res = await getClazzesByMajor(searchForm.majorId)
      clazzes.value = res.data || res || []
    } catch (err) {
      clazzes.value = []
    }
  }
}

async function fetchStudents() {
  loading.value = true
  try {
    const params = {
      page: pagination.current,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    if (!params.keyword) delete params.keyword
    if (!params.departmentId) { delete params.departmentId; delete params.majorId; delete params.clazzId }
    if (!params.majorId) delete params.majorId
    if (!params.clazzId) delete params.clazzId

    const res = await getStudents(params)
    const data = res.data || res
    if (Array.isArray(data)) {
      students.value = data
      pagination.total = data.length
    } else if (data.records) {
      students.value = data.records
      pagination.total = data.total || data.records.length
    } else {
      students.value = Array.isArray(data) ? data : []
      pagination.total = students.value.length
    }
  } catch (err) {
    students.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  fetchStudents()
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.departmentId = null
  searchForm.majorId = null
  searchForm.clazzId = null
  majors.value = []
  clazzes.value = []
  pagination.current = 1
  fetchStudents()
}

async function handleDelete(row) {
  try {
    const name = row.user?.name || row.name || row.studentNo
    await ElMessageBox.confirm(`确定删除学生"${name}"吗？此操作不可恢复。`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteStudent(row.id)
    ElMessage.success('删除成功')
    fetchStudents()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchDepartments()
  fetchStudents()
})
</script>

<style scoped>
.student-list {
  max-width: 1400px;
  margin: 0 auto;
}

.search-bar {
  margin-bottom: 20px;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f8f9ff, #f0f2ff);
  border-radius: 12px;
  border: 1px solid rgba(79,110,247,0.08);
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
