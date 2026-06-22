<template>
  <router-view />
</template>

<style>
.el-card {
  border-radius: var(--card-radius) !important;
  border: none !important;
  box-shadow: var(--card-shadow) !important;
}

.el-table {
  border-radius: 8px;
}

.el-button--primary {
  background: linear-gradient(135deg, var(--primary), var(--primary-dark)) !important;
  border: none !important;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, var(--primary-light), var(--primary)) !important;
}

.el-pagination.is-background .el-pager li:not(.disabled).active {
  background: var(--primary) !important;
}

.el-menu-item.is-active {
  background: linear-gradient(135deg, rgba(79,110,247,0.2), rgba(79,110,247,0.1)) !important;
  border-right: 3px solid var(--primary);
}

.el-dialog {
  border-radius: 16px !important;
}

.el-alert {
  border-radius: 8px !important;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  font-weight: 600;
  font-size: 16px;
  color: #1a1a2e;
}
</style>
