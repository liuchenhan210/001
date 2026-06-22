<template>
  <div class="course-list">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>课程列表</span>
          <el-button type="primary" @click="$router.push('/courses/add')">
            <el-icon><Plus /></el-icon>添加课程
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm" size="small">
          <el-form-item label="院系">
            <el-select v-model="searchForm.departmentId" placeholder="选择院系" clearable style="width:150px;">
              <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input v-model="searchForm.keyword" placeholder="课程名称/编号" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="courses" stripe v-loading="loading" empty-text="暂无课程数据">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="code" label="课程编号" width="120" />
        <el-table-column prop="name" label="课程名称" min-width="150" />
        <el-table-column label="所属院系" min-width="130">
          <template #default="{ row }">{{ row.department?.name }}</template>
        </el-table-column>
        <el-table-column prop="credits" label="学分" width="70" />
        <el-table-column prop="hours" label="学时" width="70" />
        <el-table-column prop="type" label="课程类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">
              {{ row.type === 'COMPULSORY' ? '必修' : row.type === 'ELECTIVE' ? '选修' : row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="$router.push(`/courses/edit/${row.id}`)">编辑</el-button>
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
          @size-change="fetchCourses"
          @current-change="fetchCourses"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCourses, deleteCourse } from '@/api/course'
import { getDepartments } from '@/api/department'

const loading = ref(false)
const courses = ref([])
const departments = ref([])

const searchForm = reactive({
  keyword: '',
  departmentId: null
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

async function fetchCourses() {
  loading.value = true
  try {
    const params = { page: pagination.current, pageSize: pagination.pageSize, ...searchForm }
    if (!params.keyword) delete params.keyword
    if (!params.departmentId) delete params.departmentId
    const res = await getCourses(params)
    const data = res.data || res
    if (Array.isArray(data)) {
      courses.value = data
      pagination.total = data.length
    } else if (data.records) {
      courses.value = data.records
      pagination.total = data.total || data.records.length
    } else {
      courses.value = Array.isArray(data) ? data : []
      pagination.total = courses.value.length
    }
  } catch (err) {
    courses.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  fetchCourses()
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.departmentId = null
  pagination.current = 1
  fetchCourses()
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除课程"${row.name}"吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCourse(row.id)
    ElMessage.success('删除成功')
    fetchCourses()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchDepartments()
  fetchCourses()
})
</script>

<style scoped>
.course-list {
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
