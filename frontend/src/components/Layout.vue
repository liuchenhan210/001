<template>
  <div class="app-layout">
    <div class="sidebar-wrapper" :class="{ 'sidebar-hidden': !sidebarVisible }">
      <Sidebar :isCollapsed="isCollapsed" />
    </div>
    <div class="main-wrapper" :class="{ 'sidebar-collapsed': isCollapsed, 'sidebar-hidden': !sidebarVisible }">
      <Navbar :isCollapsed="isCollapsed" @toggle-sidebar="toggleSidebar" />
      <div class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import Sidebar from './Sidebar.vue'
import Navbar from './Navbar.vue'

const isCollapsed = ref(false)
const sidebarVisible = ref(true)
const isMobile = ref(false)

function toggleSidebar() {
  if (isMobile.value) {
    sidebarVisible.value = !sidebarVisible.value
  } else {
    isCollapsed.value = !isCollapsed.value
  }
}

function handleResize() {
  isMobile.value = window.innerWidth < 768
  if (window.innerWidth < 768) {
    sidebarVisible.value = false
    isCollapsed.value = false
  } else {
    sidebarVisible.value = true
  }
}

onMounted(() => {
  handleResize()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.app-layout {
  height: 100vh;
  width: 100vw;
  display: flex;
  overflow: hidden;
}

.sidebar-wrapper {
  flex-shrink: 0;
  transition: margin-left 0.3s;
  overflow: hidden;
}

.sidebar-wrapper.sidebar-hidden {
  margin-left: -220px;
}

.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  transition: margin-left 0.3s;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: linear-gradient(135deg, #f4f6fa 0%, #eef1f8 100%);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
