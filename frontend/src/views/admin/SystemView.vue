<template>
  <div class="admin-view">
    <div class="system-grid">
      <!-- 基础配置 -->
      <div class="config-card">
        <h3 class="card-title">网站基础配置</h3>
        <el-form :model="configs" label-width="130px" v-loading="loading">
          <el-form-item label="网站名称">
            <el-input v-model="configs.site_name" placeholder="网站名称" />
          </el-form-item>
          <el-form-item label="网站描述">
            <el-input v-model="configs.site_description" type="textarea" :rows="2" placeholder="网站描述" />
          </el-form-item>
          <el-form-item label="联系邮箱">
            <el-input v-model="configs.contact_email" placeholder="管理员联系邮箱" />
          </el-form-item>
          <el-form-item label="ICP备案号">
            <el-input v-model="configs.icp_number" placeholder="ICP备案号" />
          </el-form-item>
          <el-form-item label="开启帖子审核">
            <el-switch
              v-model="auditEnabled"
              active-text="开启审核"
              inactive-text="免审直发"
            />
          </el-form-item>
          <el-form-item label="单帖最多图片数">
            <el-input-number v-model="maxImages" :min="1" :max="20" style="width:160px" />
          </el-form-item>
          <el-form-item label="最大上传MB">
            <el-input-number v-model="maxUploadSize" :min="1" :max="100" style="width:160px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="saveConfigs">保存配置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 系统信息 -->
      <div class="config-card">
        <h3 class="card-title">系统信息</h3>
        <div class="info-list">
          <div class="info-item" v-for="info in sysInfos" :key="info.label">
            <span class="info-label">{{ info.label }}</span>
            <span class="info-value">{{ info.value }}</span>
          </div>
        </div>

        <h3 class="card-title" style="margin-top:28px">快速操作</h3>
        <div class="quick-ops">
          <el-button type="primary" @click="$router.push('/admin/carousels')">管理轮播图</el-button>
          <el-button type="warning" @click="$router.push('/admin/sensitive-words')">敏感词库</el-button>
          <el-button @click="$router.push('/')">访问前台</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { adminApi } from '@/api'
import { ElMessage } from 'element-plus'

const configs = reactive({
  site_name: '',
  site_description: '',
  contact_email: '',
  icp_number: '',
  post_audit_enabled: 'true',
  max_images_per_post: '9',
  upload_max_size: '10'
})

const loading = ref(false)
const saving = ref(false)
const auditEnabled = computed({
  get: () => configs.post_audit_enabled === 'true',
  set: v => configs.post_audit_enabled = String(v)
})
const maxImages = computed({
  get: () => parseInt(configs.max_images_per_post) || 9,
  set: v => configs.max_images_per_post = String(v)
})
const maxUploadSize = computed({
  get: () => parseInt(configs.upload_max_size) || 10,
  set: v => configs.upload_max_size = String(v)
})

const sysInfos = [
  { label: '系统版本', value: 'v1.0.0' },
  { label: '框架', value: 'Spring Boot 3.2 + Vue 3.4' },
  { label: '数据库', value: 'MySQL 8.0 + MyBatis-Plus 3.5' },
  { label: '运行时', value: 'Java 17 + Node.js' },
  { label: '文件存储', value: '本地文件系统' }
]

async function loadConfigs() {
  loading.value = true
  try {
    const res = await adminApi.system.getConfig()
    Object.assign(configs, res.data.data || {})
  } finally {
    loading.value = false
  }
}

async function saveConfigs() {
  saving.value = true
  try {
    await adminApi.system.saveConfig({ ...configs })
    ElMessage.success('配置保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(loadConfigs)
</script>

<style lang="scss" scoped>
.admin-view { display: flex; flex-direction: column; gap: 20px; }
.system-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 24px; align-items: start; }
.config-card { background: #fff; border-radius: 16px; padding: 24px; box-shadow: var(--shadow); }
.card-title { font-size: 17px; font-weight: 800; color: var(--text-main); margin-bottom: 20px; padding-bottom: 12px; border-bottom: 1px solid var(--border); }
.info-list { display: flex; flex-direction: column; gap: 14px; }
.info-item { display: flex; align-items: center; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid var(--border); }
.info-label { font-size: 14px; color: var(--text-sub); }
.info-value { font-size: 14px; font-weight: 600; color: var(--text-main); }
.quick-ops { display: flex; flex-wrap: wrap; gap: 10px; }
</style>
