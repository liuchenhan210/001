<template>
  <div class="major-page">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>专业管理</span>
          <el-button type="primary" @click="openDialog()">
            <el-icon><Plus /></el-icon>添加专业
          </el-button>
        </div>
      </template>

      <el-table :data="majors" stripe v-loading="loading" empty-text="暂无专业数据">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="code" label="专业编号" width="130" />
        <el-table-column prop="name" label="专业名称" min-width="180" />
        <el-table-column label="所属院系" min-width="150">
          <template #default="{ row }">{{ row.department?.name }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEditing ? '编辑专业' : '添加专业'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="编号" prop="code">
          <el-input v-model="form.code" placeholder="请输入专业编号" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="所属院系" prop="departmentId">
          <el-select v-model="form.departmentId" placeholder="请选择院系" style="width:100%;">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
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
import { getMajors, createMajor, updateMajor, deleteMajor } from '@/api/major'
import { getDepartments } from '@/api/department'

const loading = ref(false)
const submitting = ref(false)
const majors = ref([])
const departments = ref([])
const dialogVisible = ref(false)
const isEditing = ref(false)
const editId = ref(null)
const formRef = ref(null)

const form = reactive({
  code: '',
  name: '',
  departmentId: null
})

const rules = {
  code: [{ required: true, message: '请输入专业编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择所属院系', trigger: 'change' }]
}

async function fetchData() {
  loading.value = true
  try {
    const [majorsRes, deptsRes] = await Promise.all([
      getMajors(),
      getDepartments()
    ])
    const majorsData = majorsRes.data || majorsRes
    majors.value = Array.isArray(majorsData) ? majorsData : []
    const deptsData = deptsRes.data || deptsRes
    departments.value = Array.isArray(deptsData) ? deptsData : []
  } catch (err) {
    majors.value = []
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
    form.departmentId = row.departmentId || row.department?.id || null
  } else {
    isEditing.value = false
    editId.value = null
    form.code = ''
    form.name = ''
    form.departmentId = null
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
      await updateMajor(editId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await createMajor({ ...form })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (err) {
    ElMessage.error(isEditing.value ? '更新失败' : '创建失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除专业"${row.name}"吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMajor(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.major-page {
  max-width: 1200px;
  margin: 0 auto;
}
</style>
