<template>
  <div class="front-layout">
    <!-- 顶部导航 -->
    <header class="site-header" :class="{ scrolled: isScrolled }">
      <div class="header-inner page-container">
        <router-link to="/" class="logo">
          <div class="logo-icon">
            <svg width="28" height="28" viewBox="0 0 28 28" fill="none">
              <circle cx="14" cy="14" r="14" fill="url(#lg1)"/>
              <path d="M7 18L14 9L21 18H7Z" fill="white" opacity="0.9"/>
              <circle cx="14" cy="14" r="3" fill="white"/>
              <defs>
                <linearGradient id="lg1" x1="0" y1="0" x2="28" y2="28">
                  <stop offset="0%" stop-color="#4F7CFF"/>
                  <stop offset="100%" stop-color="#7B4FFF"/>
                </linearGradient>
              </defs>
            </svg>
          </div>
          <span class="logo-text">青园</span>
        </router-link>

        <nav class="nav-links">
          <router-link to="/" class="nav-item" active-class="active" exact>首页</router-link>
          <router-link to="/posts" class="nav-item" active-class="active">信息广场</router-link>
          <router-link to="/notifications" class="nav-item" active-class="active">通知公告</router-link>
          <router-link to="/posts?category=3" class="nav-item">失物招领</router-link>
          <router-link to="/posts?category=4" class="nav-item">二手交易</router-link>
        </nav>

        <div class="header-actions">
          <div class="search-trigger" @click="showSearch = true">
            <el-icon><Search /></el-icon>
          </div>
          <template v-if="userStore.isLoggedIn">
            <router-link to="/publish">
              <button class="publish-btn">
                <el-icon><Plus /></el-icon>
                发布
              </button>
            </router-link>
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-avatar-wrap">
                <img :src="userStore.user?.avatar || defaultAvatar" class="user-avatar" />
                <span class="username">{{ userStore.user?.nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" command="admin">管理后台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login">
              <button class="campus-btn outline" style="padding:8px 18px;font-size:14px">登录</button>
            </router-link>
            <router-link to="/register">
              <button class="campus-btn primary" style="padding:8px 18px;font-size:14px">注册</button>
            </router-link>
          </template>
        </div>
      </div>
    </header>

    <!-- 搜索弹窗 -->
    <el-dialog v-model="showSearch" width="560px" :show-header="false" class="search-dialog">
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索校园信息..."
          size="large"
          @keyup.enter="doSearch"
          autofocus
        >
          <template #prefix><el-icon><Search /></el-icon></template>
          <template #suffix>
            <el-button type="primary" @click="doSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
    </el-dialog>

    <main class="site-main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <footer class="site-footer">
      <div class="footer-inner page-container">
        <div class="footer-logo">
          <span class="logo-text">青园</span>
          <p>连接校园，分享生活，共建美好大学时光</p>
        </div>
        <div class="footer-links">
          <div class="link-group">
            <h5>信息分类</h5>
            <router-link to="/posts?category=1">学习交流</router-link>
            <router-link to="/posts?category=2">校园活动</router-link>
            <router-link to="/posts?category=3">失物招领</router-link>
            <router-link to="/posts?category=4">二手交易</router-link>
          </div>
          <div class="link-group">
            <h5>平台服务</h5>
            <router-link to="/publish">发布信息</router-link>
            <router-link to="/notifications">通知公告</router-link>
            <router-link to="/profile">个人中心</router-link>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>Copyright &copy; 2024 青园校园信息共享平台 | 备案号：粤ICP备XXXXXXXX号</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const router = useRouter()
const isScrolled = ref(false)
const showSearch = ref(false)
const searchKeyword = ref('')
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const handleScroll = () => { isScrolled.value = window.scrollY > 50 }
onMounted(() => window.addEventListener('scroll', handleScroll))
onUnmounted(() => window.removeEventListener('scroll', handleScroll))

function doSearch() {
  showSearch.value = false
  router.push({ path: '/posts', query: { keyword: searchKeyword.value } })
  searchKeyword.value = ''
}

function handleCommand(cmd) {
  if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'admin') router.push('/admin')
  else if (cmd === 'logout') {
    userStore.logout()
    router.push('/')
  }
}
</script>

<style lang="scss" scoped>
.front-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.site-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: rgba(240, 244, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-bottom: 1px solid transparent;
  transition: all 0.3s ease;

  &.scrolled {
    background: rgba(255, 255, 255, 0.95);
    border-bottom-color: var(--border);
    box-shadow: 0 2px 20px rgba(79, 124, 255, 0.1);
  }
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 32px;
  height: 72px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  .logo-text {
    font-size: 22px;
    font-weight: 900;
    background: var(--gradient-main);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;

  .nav-item {
    padding: 8px 16px;
    border-radius: 50px;
    font-size: 15px;
    font-weight: 500;
    color: var(--text-sub);
    transition: all 0.2s ease;
    &:hover { color: var(--primary); background: rgba(79, 124, 255, 0.08); }
    &.active { color: var(--primary); background: rgba(79, 124, 255, 0.12); font-weight: 700; }
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.search-trigger {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--text-sub);
  transition: all 0.2s;
  &:hover { background: rgba(79, 124, 255, 0.1); color: var(--primary); }
}

.publish-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 9px 20px;
  background: var(--gradient-main);
  color: #fff;
  border: none;
  border-radius: 50px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s;
  &:hover { transform: translateY(-2px); box-shadow: 0 4px 15px rgba(79, 124, 255, 0.4); }
}

.user-avatar-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 5px 12px;
  border-radius: 50px;
  transition: all 0.2s;
  &:hover { background: rgba(79, 124, 255, 0.08); }
}

.user-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  border: 2px solid var(--primary-light);
  object-fit: cover;
}

.username {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-main);
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.search-box {
  padding: 20px 0 10px;
}

.site-main {
  flex: 1;
  padding-top: 72px;
}

.site-footer {
  background: var(--text-main);
  color: rgba(255,255,255,0.7);
  padding: 48px 0 0;
}

.footer-inner {
  display: flex;
  gap: 80px;
  padding-bottom: 40px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}

.footer-logo {
  flex: 1;
  .logo-text {
    font-size: 24px;
    font-weight: 900;
    background: var(--gradient-main);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    display: block;
    margin-bottom: 12px;
  }
  p { font-size: 14px; line-height: 1.6; }
}

.footer-links {
  display: flex;
  gap: 60px;
}

.link-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
  h5 { color: #fff; font-size: 15px; font-weight: 700; margin-bottom: 4px; }
  a { font-size: 14px; transition: color 0.2s; &:hover { color: var(--primary-light); } }
}

.footer-bottom {
  padding: 20px 0;
  text-align: center;
  font-size: 13px;
  opacity: 0.5;
}
</style>
