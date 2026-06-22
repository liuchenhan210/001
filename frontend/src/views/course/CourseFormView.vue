<template>
  <div class="course-form">
    <el-card shadow="hover">
      <template #header>
        <span>{{ isEdit ? '编辑课程' : '添加课程' }}</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-row :gutter="24">
          <el-col :xs="24" :md="8">
            <el-form-item label="课程编号" prop="code">
              <el-input v-model="form.code" placeholder="请输入课程编号" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="课程名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入课程名称" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="所属院系" prop="departmentId">
              <el-select v-model="form.departmentId" placeholder="请选择院系" style="width:100%;">
                <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :xs="24" :md="6">
            <el-form-item label="学分" prop="credits">
              <el-input-number v-model="form.credits" :min="0.5" :max="20" :step="0.5" style="width:100%;" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="6">
            <el-form-item label="学时" prop="hours">
              <el-input-number v-model="form.hours" :min="1" :max="200" style="width:100%;" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="6">
            <el-form-item label="课程类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择类型" style="width:100%;">
                <el-option label="必修" value="COMPULSORY" />
                <el-option label="选修" value="ELECTIVE" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :xs="24">
            <el-form-item label="课程描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入课程描述（可选）" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCourse, createCourse, updateCourse } from '@/api/course'
import { getDepartments } from '@/api/department'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  code: '',
  name: '',
  departmentId: null,
  credits: 3,
  hours: 48,
  type: 'COMPULSORY',
  description: ''
})

const departments = ref([])

const rules = {
  code: [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择所属院系', trigger: 'change' }],
  credits: [{ required: true, message: '请输入学分', trigger: 'blur' }],
  hours: [{ required: true, message: '请输入学时', trigger: 'blur' }],
  type: [{ required: true, message: '请选择课程类型', trigger: 'change' }]
}

async function fetchDepartments() {
  try {
    const res = await getDepartments()
    departments.value = res.data || res || []
  } catch (err) {
    departments.value = []
  }
}

async function fetchCourse(id) {
  try {
    const res = await getCourse(id)
    const data = res.data || res
    form.code = data.code || ''
    form.name = data.name || ''
    form.departmentId = data.department?.id || null
    form.credits = data.credits || 0
    form.hours = data.hours || 0
    form.type = data.type || 'COMPULSORY'
    form.description = data.description || ''
  } catch (err) {
    ElMessage.error('获取课程信息失败')
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      code: form.code,
      name: form.name,
      credits: form.credits,
      hours: form.hours,
      type: form.type,
      description: form.description,
      department: form.departmentId ? { id: form.departmentId } : null
    }
    if (isEdit.value) {
      await updateCourse(route.params.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createCourse(payload)
      ElMessage.success('创建成功')
    }
    router.push('/courses')
  } catch (err) {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchDepartments()
  if (isEdit.value) {
    fetchCourse(route.params.id)
  }
})
</script>

<style scoped>
.course-form {
  max-width: 800px;
  margin: 0 auto;
}
</style>
