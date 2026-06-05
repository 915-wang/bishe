<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="admin-sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="sidebar-header">
        <router-link to="/" class="sidebar-logo">
          <div class="logo-icon-sm">
            <svg width="24" height="24" viewBox="0 0 28 28" fill="none">
              <circle cx="14" cy="14" r="14" fill="url(#lg_admin)"/>
              <path d="M7 18L14 9L21 18H7Z" fill="white" opacity="0.9"/>
              <circle cx="14" cy="14" r="3" fill="white"/>
              <defs>
                <linearGradient id="lg_admin" x1="0" y1="0" x2="28" y2="28">
                  <stop offset="0%" stop-color="#4F7CFF"/>
                  <stop offset="100%" stop-color="#7B4FFF"/>
                </linearGradient>
              </defs>
            </svg>
          </div>
          <span v-if="!sidebarCollapsed" class="sidebar-brand">青园管理</span>
        </router-link>
        <button class="collapse-btn" @click="sidebarCollapsed = !sidebarCollapsed">
          <el-icon><Fold v-if="!sidebarCollapsed"/><Expand v-else/></el-icon>
        </button>
      </div>

      <nav class="sidebar-nav">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          active-class="active"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span v-if="!sidebarCollapsed" class="nav-label">{{ item.label }}</span>
          <el-tooltip v-if="sidebarCollapsed" :content="item.label" placement="right">
            <span></span>
          </el-tooltip>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <router-link to="/" class="back-front" v-if="!sidebarCollapsed">
          <el-icon><ArrowLeft /></el-icon>
          返回前台
        </router-link>
        <div class="admin-user">
          <img :src="userStore.user?.avatar || defaultAvatar" class="admin-avatar" />
          <div v-if="!sidebarCollapsed" class="admin-info">
            <div class="admin-name">{{ userStore.user?.nickname }}</div>
            <div class="admin-role">超级管理员</div>
          </div>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="admin-main">
      <header class="admin-topbar">
        <div class="topbar-left">
          <h2 class="page-title">{{ currentPageTitle }}</h2>
        </div>
        <div class="topbar-right">
          <el-dropdown trigger="click" @command="handleCmd">
            <div class="topbar-user">
              <img :src="userStore.user?.avatar || defaultAvatar" class="tb-avatar" />
              <span>{{ userStore.user?.nickname }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="front">前台首页</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <div class="admin-content">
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
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const router = useRouter()
const route = useRoute()
const sidebarCollapsed = ref(false)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=admin'

const menuItems = [
  { path: '/admin/dashboard', label: '数据概览', icon: 'DataLine' },
  { path: '/admin/users', label: '用户管理', icon: 'User' },
  { path: '/admin/posts', label: '信息审核', icon: 'Document' },
  { path: '/admin/categories', label: '分类管理', icon: 'Grid' },
  { path: '/admin/notifications', label: '通知公告', icon: 'Bell' },
  { path: '/admin/comments', label: '评论管理', icon: 'ChatDotRound' },
  { path: '/admin/sensitive-words', label: '敏感词库', icon: 'Warning' },
  { path: '/admin/carousels', label: '轮播图管理', icon: 'Picture' },
  { path: '/admin/system', label: '系统设置', icon: 'Setting' },
]

const currentPageTitle = computed(() => {
  const item = menuItems.find(m => route.path.startsWith(m.path))
  return item?.label || '管理后台'
})

function handleCmd(cmd) {
  if (cmd === 'logout') { userStore.logout(); router.push('/login') }
  else if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'front') router.push('/')
}
</script>

<style lang="scss" scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #F0F4FF;
}

.admin-sidebar {
  width: 240px;
  min-height: 100vh;
  background: var(--text-main);
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  overflow: hidden;

  &.collapsed { width: 64px; }
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 16px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.sidebar-brand {
  font-size: 18px;
  font-weight: 900;
  background: var(--gradient-main);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  white-space: nowrap;
}

.collapse-btn {
  background: none;
  border: none;
  color: rgba(255,255,255,0.5);
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  font-size: 18px;
  transition: color 0.2s;
  flex-shrink: 0;
  &:hover { color: #fff; }
}

.sidebar-nav {
  flex: 1;
  padding: 16px 10px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  color: rgba(255,255,255,0.6);
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
  white-space: nowrap;
  overflow: hidden;

  .el-icon { font-size: 18px; flex-shrink: 0; }
  .nav-label { overflow: hidden; text-overflow: ellipsis; }

  &:hover { color: #fff; background: rgba(79, 124, 255, 0.2); }
  &.active {
    color: #fff;
    background: var(--gradient-main);
    box-shadow: 0 4px 12px rgba(79, 124, 255, 0.4);
  }
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid rgba(255,255,255,0.08);
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.back-front {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255,255,255,0.5);
  font-size: 13px;
  transition: color 0.2s;
  &:hover { color: var(--primary-light); }
}

.admin-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.admin-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid rgba(79,124,255,0.5);
  flex-shrink: 0;
}

.admin-info {
  overflow: hidden;
  .admin-name { font-size: 14px; font-weight: 600; color: #fff; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  .admin-role { font-size: 12px; color: rgba(255,255,255,0.4); }
}

.admin-main {
  flex: 1;
  margin-left: 240px;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  transition: margin-left 0.3s ease;
}

.admin-sidebar.collapsed ~ .admin-main {
  margin-left: 64px;
}

.admin-topbar {
  height: 64px;
  background: #fff;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  position: sticky;
  top: 0;
  z-index: 99;
  box-shadow: 0 2px 12px rgba(79,124,255,0.06);
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-main);
}

.topbar-user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 14px;
  border-radius: 50px;
  transition: background 0.2s;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-main);
  &:hover { background: var(--bg); }
}

.tb-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 2px solid var(--primary-light);
}

.admin-content {
  flex: 1;
  padding: 28px;
}
</style>
