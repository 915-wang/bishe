<template>
  <div class="auth-page">
    <div class="auth-bg">
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
      <div class="bg-circle c3"></div>
    </div>
    <div class="auth-container">
      <div class="auth-left">
        <router-link to="/" class="brand">
          <svg width="40" height="40" viewBox="0 0 28 28" fill="none">
            <circle cx="14" cy="14" r="14" fill="url(#lg_login)"/>
            <path d="M7 18L14 9L21 18H7Z" fill="white" opacity="0.9"/>
            <circle cx="14" cy="14" r="3" fill="white"/>
            <defs><linearGradient id="lg_login" x1="0" y1="0" x2="28" y2="28"><stop offset="0%" stop-color="#4F7CFF"/><stop offset="100%" stop-color="#7B4FFF"/></linearGradient></defs>
          </svg>
          <span>青园</span>
        </router-link>
        <h2>欢迎回来</h2>
        <p>登录后探索更多校园精彩内容，和同学们一起分享生活点滴。</p>
        <div class="auth-features">
          <div class="feat-item"><span class="feat-dot" style="background:#4F7CFF"></span>学习资料共享</div>
          <div class="feat-item"><span class="feat-dot" style="background:#FF6B6B"></span>校园活动通知</div>
          <div class="feat-item"><span class="feat-dot" style="background:#52C41A"></span>二手物品交易</div>
          <div class="feat-item"><span class="feat-dot" style="background:#FFB347"></span>失物招领帮助</div>
        </div>
        <img src="https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=600&auto=format&fit=crop&q=80" alt="campus" class="auth-img" />
      </div>
      <div class="auth-right">
        <div class="auth-form-wrap">
          <h1 class="form-title">登录账号</h1>
          <p class="form-sub">还没有账号？<router-link to="/register">立即注册</router-link></p>

          <el-form :model="form" :rules="rules" ref="formRef" class="auth-form" @submit.prevent="handleLogin">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" size="large" :prefix-icon="User">
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large"
                :prefix-icon="Lock" show-password @keyup.enter="handleLogin">
              </el-input>
            </el-form-item>

            <el-button type="primary" size="large" :loading="loading" @click="handleLogin" style="width:100%;border-radius:12px;height:48px;font-size:16px;font-weight:700">
              登录
            </el-button>
          </el-form>

          <div class="divider"><span>或</span></div>
          <router-link to="/register">
            <el-button size="large" style="width:100%;border-radius:12px;height:48px">
              创建新账号
            </el-button>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const result = await userStore.login(form.username, form.password)
      if (result.success) {
        ElMessage.success('登录成功！')
        const redirect = route.query.redirect
        if (userStore.isAdmin) {
          router.push(redirect || '/admin/dashboard')
        } else {
          router.push(redirect || '/')
        }
      } else {
        ElMessage.error(result.message || '登录失败')
      }
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg);
  position: relative;
  overflow: hidden;
  padding: 40px 20px;
}

.auth-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.bg-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.12;
  &.c1 { width: 500px; height: 500px; background: var(--primary); top: -150px; right: -100px; }
  &.c2 { width: 350px; height: 350px; background: #7B4FFF; bottom: -100px; left: -80px; }
  &.c3 { width: 200px; height: 200px; background: #FF6B6B; top: 40%; left: 30%; }
}

.auth-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  max-width: 960px;
  width: 100%;
  background: #fff;
  border-radius: 28px;
  overflow: hidden;
  box-shadow: 0 24px 80px rgba(79, 124, 255, 0.18);
  position: relative;
  z-index: 1;
}

.auth-left {
  background: var(--gradient-hero);
  padding: 50px 44px;
  display: flex;
  flex-direction: column;
  color: #fff;
  position: relative;
  overflow: hidden;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 40px;
  span {
    font-size: 24px;
    font-weight: 900;
    color: #fff;
  }
}

.auth-left h2 {
  font-size: 32px;
  font-weight: 900;
  margin-bottom: 14px;
}

.auth-left p {
  font-size: 15px;
  opacity: 0.8;
  line-height: 1.7;
  margin-bottom: 32px;
}

.auth-features {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 32px;
}

.feat-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 500;
}

.feat-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.auth-img {
  width: 100%;
  height: 180px;
  object-fit: cover;
  border-radius: 16px;
  margin-top: auto;
  opacity: 0.85;
}

.auth-right {
  padding: 60px 50px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.auth-form-wrap {
  width: 100%;
}

.form-title {
  font-size: 28px;
  font-weight: 900;
  color: var(--text-main);
  margin-bottom: 8px;
}

.form-sub {
  font-size: 14px;
  color: var(--text-sub);
  margin-bottom: 36px;
  a { color: var(--primary); font-weight: 600; }
}

.auth-form {
  margin-bottom: 20px;
  :deep(.el-form-item) { margin-bottom: 20px; }
  :deep(.el-input__wrapper) {
    border-radius: 12px;
    box-shadow: 0 0 0 1px var(--border);
    &:hover, &.is-focus { box-shadow: 0 0 0 2px var(--primary); }
  }
}

.divider {
  text-align: center;
  position: relative;
  margin: 20px 0;
  &::before { content: ''; position: absolute; top: 50%; left: 0; right: 0; height: 1px; background: var(--border); }
  span { background: #fff; padding: 0 12px; position: relative; color: var(--text-muted); font-size: 13px; }
}
</style>
