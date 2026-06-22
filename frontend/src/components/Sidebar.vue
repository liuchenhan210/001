<template>
  <div class="sidebar-container" :class="{ collapsed: isCollapsed }">
    <div class="sidebar-header">
      <div class="logo-area">
        <div class="logo-icon">
          <el-icon :size="22" color="#fff"><School /></el-icon>
        </div>
        <span v-show="!isCollapsed" class="logo-text">GradeHub</span>
        <span v-show="!isCollapsed" class="logo-badge">v1.0</span>
      </div>
    </div>
    <div class="user-info" v-show="!isCollapsed">
      <el-avatar :size="40" :style="{ backgroundColor: avatarColor }">
        {{ authStore.userName?.charAt(0) }}
      </el-avatar>
      <div class="user-detail">
        <span class="user-name">{{ authStore.userName }}</span>
        <span class="user-role" :style="{ color: avatarColor }">{{ roleText }}</span>
      </div>
    </div>
    <div class="menu-section" v-show="!isCollapsed">
      <span class="menu-section-title">导航菜单</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :router="true"
      :collapse="isCollapsed"
      :collapse-transition="true"
      background-color="transparent"
      text-color="#a0aec0"
      active-text-color="#fff"
    >
      <el-menu-item index="/dashboard">
        <el-icon><DataAnalysis /></el-icon>
        <template #title>控制台</template>
      </el-menu-item>

      <template v-if="authStore.isAdmin">
        <el-menu-item index="/grades">
          <el-icon><Document /></el-icon>
          <template #title>成绩查看</template>
        </el-menu-item>
        <el-menu-item index="/students">
          <el-icon><User /></el-icon>
          <template #title>学生管理</template>
        </el-menu-item>
        <el-menu-item index="/teachers">
          <el-icon><Avatar /></el-icon>
          <template #title>教师管理</template>
        </el-menu-item>
        <el-menu-item index="/courses">
          <el-icon><Reading /></el-icon>
          <template #title>课程管理</template>
        </el-menu-item>
        <el-menu-item index="/departments">
          <el-icon><OfficeBuilding /></el-icon>
          <template #title>院系管理</template>
        </el-menu-item>
        <el-menu-item index="/majors">
          <el-icon><Collection /></el-icon>
          <template #title>专业管理</template>
        </el-menu-item>
        <el-menu-item index="/clazzes">
          <el-icon><Grid /></el-icon>
          <template #title>班级管理</template>
        </el-menu-item>
      </template>

      <template v-if="authStore.isTeacher">
        <el-menu-item index="/teacher/grades">
          <el-icon><EditPen /></el-icon>
          <template #title>成绩录入</template>
        </el-menu-item>
      </template>

      <template v-if="authStore.isStudent">
        <el-menu-item index="/my-grades">
          <el-icon><Tickets /></el-icon>
          <template #title>我的成绩</template>
        </el-menu-item>
      </template>
    </el-menu>
    <div class="sidebar-footer" v-show="!isCollapsed">
      <span>© 2026 GradeHub</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/store'

const props = defineProps({
  isCollapsed: { type: Boolean, default: false }
})

const route = useRoute()
const authStore = useAuthStore()

const avatarColor = computed(() => {
  if (authStore.isAdmin) return '#4f6ef7'
  if (authStore.isTeacher) return '#48bb78'
  return '#ecc94b'
})

const roleText = computed(() => {
  if (authStore.isAdmin) return '管理员'
  if (authStore.isTeacher) return '教师'
  if (authStore.isStudent) return '学生'
  return ''
})

const activeMenu = computed(() => {
  return route.path
})
</script>

<style scoped>
.sidebar-container {
  height: 100vh;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  transition: width 0.3s ease;
  overflow: hidden;
  width: 220px;
  display: flex;
  flex-direction: column;
  position: relative;
}

.sidebar-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(79,110,247,0.5), transparent);
}

.sidebar-container.collapsed {
  width: 64px;
}

.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid rgba(255,255,255,0.06);
  flex-shrink: 0;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #4f6ef7, #7b61ff);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.logo-badge {
  font-size: 10px;
  color: rgba(255,255,255,0.4);
  background: rgba(255,255,255,0.08);
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: 500;
  margin-top: 2px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  flex-shrink: 0;
}

.user-detail {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}

.user-name {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-role {
  font-size: 12px;
  font-weight: 500;
  opacity: 0.8;
}

.menu-section {
  padding: 8px 20px 4px;
  flex-shrink: 0;
}

.menu-section-title {
  font-size: 11px;
  color: rgba(255,255,255,0.25);
  text-transform: uppercase;
  letter-spacing: 1.5px;
  font-weight: 600;
}

.el-menu {
  border-right: none;
  flex: 1;
  padding: 4px 8px;
  overflow-y: auto;
}

.el-menu-item {
  font-size: 14px;
  height: 44px;
  line-height: 44px;
  border-radius: 8px;
  margin: 2px 0;
  padding: 0 12px !important;
}

.el-menu-item:hover {
  background: rgba(255,255,255,0.05) !important;
}

.el-menu-item.is-active {
  background: linear-gradient(135deg, rgba(79,110,247,0.25), rgba(79,110,247,0.1)) !important;
  border: none !important;
}

.el-menu-item.is-active .el-icon {
  color: #4f6ef7 !important;
}

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid rgba(255,255,255,0.06);
  text-align: center;
  flex-shrink: 0;
}

.sidebar-footer span {
  font-size: 11px;
  color: rgba(255,255,255,0.2);
}
</style>
