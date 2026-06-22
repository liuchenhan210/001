import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(localStorage.getItem('userId') || '')
  const userName = ref(localStorage.getItem('userName') || '')
  const userRole = ref(localStorage.getItem('userRole') || '')

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userRole.value === 'ADMIN')
  const isTeacher = computed(() => userRole.value === 'TEACHER')
  const isStudent = computed(() => userRole.value === 'STUDENT')

  async function login(username, password) {
    const res = await loginApi(username, password)
    token.value = res.token
    userId.value = res.userId
    userName.value = res.name
    userRole.value = res.role
    localStorage.setItem('token', res.token)
    localStorage.setItem('userId', res.userId)
    localStorage.setItem('userName', res.name)
    localStorage.setItem('userRole', res.role)
    return res
  }

  function logout() {
    token.value = ''
    userId.value = ''
    userName.value = ''
    userRole.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('userName')
    localStorage.removeItem('userRole')
  }

  return { token, userId, userName, userRole, isLoggedIn, isAdmin, isTeacher, isStudent, login, logout }
})
