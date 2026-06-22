<template>
  <div class="department-page">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>院系管理</span>
          <el-button type="primary" @click="openDialog()">
            <el-icon><Plus /></el-icon>添加院系
          </el-button>
        </div>
      </template>

      <el-table :data="departments" stripe v-loading="loading" empty-text="暂无院系数据">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="code" label="院系编号" width="150" />
        <el-table-column prop="name" label="院系名称" min-width="200" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEditing ? '编辑院系' : '添加院系'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="编号" prop="code">
          <el-input v-model="form.code" placeholder="请输入院系编号" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入院系名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDepartments, createDepartment, updateDepartment, deleteDepartment } from '@/api/department'

const loading = ref(false)
const submitting = ref(false)
const departments = ref([])
const dialogVisible = ref(false)
const isEditing = ref(false)
const editId = ref(null)
const formRef = ref(null)

const form = reactive({
  code: '',
  name: ''
})

const rules = {
  code: [{ required: true, message: '请输入院系编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入院系名称', trigger: 'blur' }]
}

async function fetchDepartments() {
  loading.value = true
  try {
    const res = await getDepartments()
    const data = res.data || res
    departments.value = Array.isArray(data) ? data : []
  } catch (err) {
    departments.value = []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    isEditing.value = true
    editId.value = row.id
    form.code = row.code
    form.name = row.name
  } else {
    isEditing.value = false
    editId.value = null
    form.code = ''
    form.name = ''
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEditing.value) {
      await updateDepartment(editId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await createDepartment({ ...form })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchDepartments()
  } catch (err) {
    ElMessage.error(isEditing.value ? '更新失败' : '创建失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除院系"${row.name}"吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteDepartment(row.id)
    ElMessage.success('删除成功')
    fetchDepartments()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchDepartments()
})
</script>

<style scoped>
.department-page {
  max-width: 1200px;
  margin: 0 auto;
}
</style>
