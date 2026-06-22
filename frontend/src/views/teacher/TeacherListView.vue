<template>
  <div class="teacher-list">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>教师列表</span>
          <el-button type="primary" @click="$router.push('/teachers/add')">
            <el-icon><Plus /></el-icon>添加教师
          </el-button>
        </div>
      </template>

      <el-table :data="teachers" stripe v-loading="loading" empty-text="暂无教师数据">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="teacherNo" label="教师编号" width="120" />
        <el-table-column label="姓名" width="100">
          <template #default="{ row }">{{ row.user?.name || row.name }}</template>
        </el-table-column>
        <el-table-column label="所属院系" min-width="140">
          <template #default="{ row }">{{ row.department?.name }}</template>
        </el-table-column>
        <el-table-column prop="title" label="职称" width="100" />
        <el-table-column label="邮箱" min-width="180">
          <template #default="{ row }">{{ row.user?.email }}</template>
        </el-table-column>
        <el-table-column label="电话" width="130">
          <template #default="{ row }">{{ row.user?.phone }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="$router.push(`/teachers/edit/${row.id}`)">编辑</el-button>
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
          @size-change="fetchTeachers"
          @current-change="fetchTeachers"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTeachers, deleteTeacher } from '@/api/teacher'

const loading = ref(false)
const teachers = ref([])

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

async function fetchTeachers() {
  loading.value = true
  try {
    const params = { page: pagination.current, pageSize: pagination.pageSize }
    const res = await getTeachers(params)
    const data = res.data || res
    if (Array.isArray(data)) {
      teachers.value = data
      pagination.total = data.length
    } else if (data.records) {
      teachers.value = data.records
      pagination.total = data.total || data.records.length
    } else {
      teachers.value = Array.isArray(data) ? data : []
      pagination.total = teachers.value.length
    }
  } catch (err) {
    teachers.value = []
  } finally {
    loading.value = false
  }
}

async function handleDelete(row) {
  try {
    const name = row.user?.name || row.name || row.teacherNo
    await ElMessageBox.confirm(`确定删除教师"${name}"吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteTeacher(row.id)
    ElMessage.success('删除成功')
    fetchTeachers()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchTeachers()
})
</script>

<style scoped>
.teacher-list {
  max-width: 1400px;
  margin: 0 auto;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
