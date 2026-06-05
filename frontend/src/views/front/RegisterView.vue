<template>
  <div class="auth-page">
    <div class="auth-bg">
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
    </div>
    <div class="auth-container">
      <div class="auth-left">
        <router-link to="/" class="brand">
          <svg width="40" height="40" viewBox="0 0 28 28" fill="none">
            <circle cx="14" cy="14" r="14" fill="url(#lg_reg)"/>
            <path d="M7 18L14 9L21 18H7Z" fill="white" opacity="0.9"/>
            <circle cx="14" cy="14" r="3" fill="white"/>
            <defs><linearGradient id="lg_reg" x1="0" y1="0" x2="28" y2="28"><stop offset="0%" stop-color="#4F7CFF"/><stop offset="100%" stop-color="#7B4FFF"/></linearGradient></defs>
          </svg>
          <span>青园</span>
        </router-link>
        <h2>加入青园</h2>
        <p>注册账号，探索校园精彩生活。与同学互动，共享知识与资源。</p>
        <img src="https://images.unsplash.com/photo-1523050854058-8df90110c9f1?w=600&auto=format&fit=crop&q=80" alt="register" class="auth-img" />
      </div>
      <div class="auth-right">
        <div class="auth-form-wrap">
          <h1 class="form-title">创建账号</h1>
          <p class="form-sub">已有账号？<router-link to="/login">立即登录</router-link></p>
          <el-form :model="form" :rules="rules" ref="formRef" class="auth-form">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名（字母/数字，4-20位）" size="large" :prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="nickname">
              <el-input v-model="form.nickname" placeholder="昵称（选填）" size="large" :prefix-icon="Avatar" />
            </el-form-item>
            <el-form-item prop="email">
              <el-input v-model="form.email" placeholder="邮箱（选填）" size="large" :prefix-icon="Message" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码（至少6位）" size="large" :prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" size="large" :prefix-icon="Lock" show-password @keyup.enter="handleRegister" />
            </el-form-item>
            <el-button type="primary" size="large" :loading="loading" @click="handleRegister" style="width:100%;border-radius:12px;height:48px;font-size:16px;font-weight:700">
              立即注册
            </el-button>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, Avatar } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', nickname: '', email: '', password: '', confirmPassword: '' })
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名4-20位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, val, cb) => {
        if (val !== form.password) cb(new Error('两次密码不一致'))
        else cb()
      }, trigger: 'blur'
    }
  ]
}

async function handleRegister() {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await userStore.register({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        email: form.email
      })
      if (res.code === 200) {
        ElMessage.success('注册成功！请登录')
        router.push('/login')
      } else {
        ElMessage.error(res.message || '注册失败')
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
.auth-bg { position: absolute; inset: 0; pointer-events: none; }
.bg-circle {
  position: absolute; border-radius: 50%; opacity: 0.12;
  &.c1 { width: 500px; height: 500px; background: #7B4FFF; top: -150px; left: -100px; }
  &.c2 { width: 350px; height: 350px; background: var(--primary); bottom: -100px; right: -80px; }
}
.auth-container {
  display: grid; grid-template-columns: 1fr 1fr; max-width: 960px; width: 100%;
  background: #fff; border-radius: 28px; overflow: hidden;
  box-shadow: 0 24px 80px rgba(79, 124, 255, 0.18); position: relative; z-index: 1;
}
.auth-left {
  background: linear-gradient(135deg, #7B4FFF 0%, #4F7CFF 100%);
  padding: 50px 44px; display: flex; flex-direction: column; color: #fff;
}
.brand {
  display: flex; align-items: center; gap: 10px; margin-bottom: 40px;
  span { font-size: 24px; font-weight: 900; color: #fff; }
}
.auth-left h2 { font-size: 32px; font-weight: 900; margin-bottom: 14px; }
.auth-left p { font-size: 15px; opacity: 0.8; line-height: 1.7; margin-bottom: 32px; }
.auth-img { width: 100%; height: 200px; object-fit: cover; border-radius: 16px; margin-top: auto; opacity: 0.85; }
.auth-right { padding: 50px; display: flex; align-items: center; justify-content: center; }
.auth-form-wrap { width: 100%; }
.form-title { font-size: 28px; font-weight: 900; color: var(--text-main); margin-bottom: 8px; }
.form-sub { font-size: 14px; color: var(--text-sub); margin-bottom: 28px; a { color: var(--primary); font-weight: 600; } }
.auth-form {
  :deep(.el-form-item) { margin-bottom: 16px; }
  :deep(.el-input__wrapper) {
    border-radius: 12px; box-shadow: 0 0 0 1px var(--border);
    &:hover, &.is-focus { box-shadow: 0 0 0 2px var(--primary); }
  }
}
</style>
