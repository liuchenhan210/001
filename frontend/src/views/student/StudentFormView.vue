<template>
  <div class="student-form">
    <el-card shadow="hover">
      <template #header>
        <span>{{ isEdit ? '编辑学生' : '添加学生' }}</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-divider content-position="left">账户信息</el-divider>
        <el-row :gutter="24">
          <el-col :xs="24" :md="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="密码" prop="password">
              <el-input v-model="form.password" type="password" show-password :placeholder="isEdit ? '留空则不修改' : '请输入密码'" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="24">
          <el-col :xs="24" :md="8">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="form.gender" placeholder="请选择性别" style="width:100%;">
                <el-option label="男" value="MALE" />
                <el-option label="女" value="FEMALE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="form.studentNo" placeholder="请输入学号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :xs="24" :md="8">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">所属信息</el-divider>
        <el-row :gutter="24">
          <el-col :xs="24" :md="8">
            <el-form-item label="院系" prop="departmentId">
              <el-select v-model="form.departmentId" placeholder="请选择院系" style="width:100%;" @change="handleDepartmentChange">
                <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="专业" prop="majorId">
              <el-select v-model="form.majorId" placeholder="请选择专业" style="width:100%;" @change="handleMajorChange" :disabled="!form.departmentId">
                <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="班级" prop="clazzId">
              <el-select v-model="form.clazzId" placeholder="请选择班级" style="width:100%;" :disabled="!form.majorId">
                <el-option v-for="c in clazzes" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :xs="24" :md="8">
            <el-form-item label="入学年份" prop="enrollmentYear">
              <el-date-picker v-model="form.enrollmentYear" type="year" placeholder="选择年份" style="width:100%;" value-format="YYYY" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width:100%;">
                <el-option label="在读" value="ENROLLED" />
                <el-option label="已毕业" value="GRADUATED" />
                <el-option label="休学" value="SUSPENDED" />
              </el-select>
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
import { getStudent, createStudent, updateStudent } from '@/api/student'
import { getDepartments } from '@/api/department'
import { getMajorsByDepartment } from '@/api/major'
import { getClazzesByMajor } from '@/api/clazz'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  username: '',
  password: '',
  name: '',
  gender: '',
  studentNo: '',
  email: '',
  phone: '',
  departmentId: null,
  majorId: null,
  clazzId: null,
  enrollmentYear: '',
  status: 'ENROLLED'
})

const departments = ref([])
const majors = ref([])
const clazzes = ref([])

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择院系', trigger: 'change' }],
  majorId: [{ required: true, message: '请选择专业', trigger: 'change' }],
  clazzId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  enrollmentYear: [{ required: true, message: '请选择入学年份', trigger: 'change' }]
}

async function fetchDepartments() {
  try {
    const res = await getDepartments()
    departments.value = res.data || res || []
  } catch (err) {
    departments.value = []
  }
}

async function handleDepartmentChange() {
  form.majorId = null
  form.clazzId = null
  majors.value = []
  clazzes.value = []
  if (form.departmentId) {
    try {
      const res = await getMajorsByDepartment(form.departmentId)
      majors.value = res.data || res || []
    } catch (err) {
      majors.value = []
    }
  }
}

async function handleMajorChange() {
  form.clazzId = null
  clazzes.value = []
  if (form.majorId) {
    try {
      const res = await getClazzesByMajor(form.majorId)
      clazzes.value = res.data || res || []
    } catch (err) {
      clazzes.value = []
    }
  }
}

async function fetchStudent(id) {
  try {
    const res = await getStudent(id)
    const data = res.data || res
    form.username = data.user?.username || data.username || ''
    form.password = ''
    form.name = data.user?.name || data.name || ''
    form.gender = data.gender || ''
    form.studentNo = data.studentNo || ''
    form.email = data.user?.email || data.email || ''
    form.phone = data.user?.phone || data.phone || ''

    const clazzObj = data.clazz
    form.clazzId = clazzObj?.id || null
    form.majorId = clazzObj?.major?.id || null
    form.departmentId = clazzObj?.major?.department?.id || null

    form.enrollmentYear = data.enrollmentYear ? String(data.enrollmentYear) : ''
    form.status = data.status === 'STUDYING' ? 'ENROLLED' : (data.status || 'ENROLLED')

    if (form.departmentId) {
      await handleDepartmentChange()
      if (form.majorId) {
        await handleMajorChange()
      }
    }
  } catch (err) {
    ElMessage.error('获取学生信息失败')
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      studentNo: form.studentNo,
      gender: form.gender,
      enrollmentYear: form.enrollmentYear ? parseInt(form.enrollmentYear) : null,
      status: form.status === 'ENROLLED' ? 'STUDYING' : form.status,
      clazz: form.clazzId ? { id: form.clazzId } : null,
      user: {
        username: form.username,
        password: form.password,
        name: form.name,
        email: form.email,
        phone: form.phone
      }
    }
    if (isEdit.value && !payload.user.password) delete payload.user.password
    if (isEdit.value) {
      await updateStudent(route.params.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createStudent(payload)
      ElMessage.success('创建成功')
    }
    router.push('/students')
  } catch (err) {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchDepartments()
  if (isEdit.value) {
    fetchStudent(route.params.id)
  }
})
</script>

<style scoped>
.student-form {
  max-width: 900px;
  margin: 0 auto;
}
</style>
