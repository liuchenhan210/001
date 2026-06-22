<template>
  <div class="clazz-page">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>班级管理</span>
          <el-button type="primary" @click="openDialog()">
            <el-icon><Plus /></el-icon>添加班级
          </el-button>
        </div>
      </template>

      <el-table :data="clazzes" stripe v-loading="loading" empty-text="暂无班级数据">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="code" label="班级编号" width="130" />
        <el-table-column prop="name" label="班级名称" min-width="180" />
        <el-table-column label="所属专业" min-width="150">
          <template #default="{ row }">{{ row.major?.name }}</template>
        </el-table-column>
        <el-table-column prop="gradeYear" label="年级" width="80" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEditing ? '编辑班级' : '添加班级'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="编号" prop="code">
          <el-input v-model="form.code" placeholder="请输入班级编号" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入班级名称" />
        </el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="请先选择院系" style="width:100%;">
            <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="年级" prop="gradeYear">
          <el-date-picker v-model="form.gradeYear" type="year" placeholder="选择年级" style="width:100%;" value-format="YYYY" />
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
import { getClazzes, createClazz, updateClazz, deleteClazz } from '@/api/clazz'
import { getMajors } from '@/api/major'

const loading = ref(false)
const submitting = ref(false)
const clazzes = ref([])
const majors = ref([])
const dialogVisible = ref(false)
const isEditing = ref(false)
const editId = ref(null)
const formRef = ref(null)

const form = reactive({
  code: '',
  name: '',
  majorId: null,
  gradeYear: ''
})

const rules = {
  code: [{ required: true, message: '请输入班级编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  majorId: [{ required: true, message: '请选择所属专业', trigger: 'change' }],
  gradeYear: [{ required: true, message: '请选择年级', trigger: 'change' }]
}

async function fetchData() {
  loading.value = true
  try {
    const [clazzesRes, majorsRes] = await Promise.all([
      getClazzes(),
      getMajors()
    ])
    const clazzesData = clazzesRes.data || clazzesRes
    clazzes.value = Array.isArray(clazzesData) ? clazzesData : []
    const majorsData = majorsRes.data || majorsRes
    majors.value = Array.isArray(majorsData) ? majorsData : []
  } catch (err) {
    clazzes.value = []
    majors.value = []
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
    form.majorId = row.majorId || row.major?.id || null
    form.gradeYear = row.gradeYear ? String(row.gradeYear) : ''
  } else {
    isEditing.value = false
    editId.value = null
    form.code = ''
    form.name = ''
    form.majorId = null
    form.gradeYear = ''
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
      await updateClazz(editId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await createClazz({ ...form })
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
    await ElMessageBox.confirm(`确定删除班级"${row.name}"吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteClazz(row.id)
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
.clazz-page {
  max-width: 1200px;
  margin: 0 auto;
}
</style>
