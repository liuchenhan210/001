<template>
  <div class="navbar">
    <div class="navbar-left">
      <el-button text :icon="isCollapsed ? 'Expand' : 'Fold'" @click="$emit('toggle-sidebar')" style="color:#1a1a2e;font-size:20px;border:none;" />
      <span class="page-title">{{ pageTitle }}</span>
    </div>
    <div class="navbar-right">
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-dropdown">
          <el-avatar :size="32" icon="UserFilled" :style="{ backgroundColor: avatarColor, verticalAlign: 'middle' }" />
          <span class="username">{{ authStore.userName }}</span>
          <el-icon class="el-icon--right"><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>个人信息
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store'

const props = defineProps({
  isCollapsed: { type: Boolean, default: false }
})

const emit = defineEmits(['toggle-sidebar'])

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const avatarColor = computed(() => {
  if (authStore.isAdmin) return '#409eff'
  if (authStore.isTeacher) return '#67c23a'
  return '#e6a23c'
})

const pageTitle = computed(() => {
  const titles = {
    '/dashboard': '控制台',
    '/students': '学生管理',
    '/students/add': '添加学生',
    '/teachers': '教师管理',
    '/teachers/add': '添加教师',
    '/courses': '课程管理',
    '/courses/add': '添加课程',
    '/departments': '院系管理',
    '/majors': '专业管理',
    '/clazzes': '班级管理',
    '/grades': '成绩查看',
    '/teacher/grades': '成绩录入',
    '/my-grades': '我的成绩'
  }
  const path = route.path
  if (titles[path]) return titles[path]
  if (path.startsWith('/students/edit/')) return '编辑学生'
  if (path.startsWith('/teachers/edit/')) return '编辑教师'
  if (path.startsWith('/courses/edit/')) return '编辑课程'
  return '大学成绩管理系统'
})

function handleCommand(command) {
  if (command === 'logout') {
    authStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    // placeholder
  }
}
</script>

<style scoped>
.navbar {
  height: 60px;
  background: rgba(255,255,255,0.8);
  backdrop-filter: blur(12px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid rgba(0,0,0,0.04);
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  color: #1a1a2e;
  font-size: 16px;
  font-weight: 600;
}

.navbar-right {
  display: flex;
  align-items: center;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-dropdown:hover {
  background: rgba(0,0,0,0.04);
}

.username {
  font-size: 14px;
  color: #1a1a2e;
  font-weight: 500;
}
</style>
