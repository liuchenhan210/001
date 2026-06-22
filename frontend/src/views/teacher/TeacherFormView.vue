<template>
  <div class="teacher-form">
    <el-card shadow="hover">
      <template #header>
        <span>{{ isEdit ? '编辑教师' : '添加教师' }}</span>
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
            <el-form-item label="教师编号" prop="teacherNo">
              <el-input v-model="form.teacherNo" placeholder="请输入教师编号" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="职称" prop="title">
              <el-select v-model="form.title" placeholder="请选择职称" style="width:100%;">
                <el-option label="教授" value="PROFESSOR" />
                <el-option label="副教授" value="ASSOCIATE_PROFESSOR" />
                <el-option label="讲师" value="LECTURER" />
                <el-option label="助教" value="ASSISTANT" />
              </el-select>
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
          <el-col :xs="24" :md="8">
            <el-form-item label="所属院系" prop="departmentId">
              <el-select v-model="form.departmentId" placeholder="请选择院系" style="width:100%;">
                <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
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
import { getTeacher, createTeacher, updateTeacher } from '@/api/teacher'
import { getDepartments } from '@/api/department'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  username: '',
  password: '',
  name: '',
  teacherNo: '',
  title: '',
  email: '',
  phone: '',
  departmentId: null
})

const departments = ref([])

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  teacherNo: [{ required: true, message: '请输入教师编号', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择院系', trigger: 'change' }]
}

async function fetchDepartments() {
  try {
    const res = await getDepartments()
    departments.value = res.data || res || []
  } catch (err) {
    departments.value = []
  }
}

async function fetchTeacher(id) {
  try {
    const res = await getTeacher(id)
    const data = res.data || res
    form.username = data.user?.username || data.username || ''
    form.password = ''
    form.name = data.user?.name || data.name || ''
    form.teacherNo = data.teacherNo || ''
    form.title = data.title || ''
    form.email = data.user?.email || data.email || ''
    form.phone = data.user?.phone || data.phone || ''
    form.departmentId = data.department?.id || null
  } catch (err) {
    ElMessage.error('获取教师信息失败')
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      teacherNo: form.teacherNo,
      title: form.title,
      department: form.departmentId ? { id: form.departmentId } : null,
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
      await updateTeacher(route.params.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createTeacher(payload)
      ElMessage.success('创建成功')
    }
    router.push('/teachers')
  } catch (err) {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchDepartments()
  if (isEdit.value) {
    fetchTeacher(route.params.id)
  }
})
</script>

<style scoped>
.teacher-form {
  max-width: 900px;
  margin: 0 auto;
}
</style>
