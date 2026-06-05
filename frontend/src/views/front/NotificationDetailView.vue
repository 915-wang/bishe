<template>
  <div class="notif-detail-page" v-if="notif">
    <div class="page-container detail-wrap">
      <div class="breadcrumb">
        <router-link to="/notifications">通知公告</router-link>
        <el-icon><ArrowRight /></el-icon>
        <span>公告详情</span>
      </div>

      <div class="detail-card">
        <div class="notif-tags">
          <span class="type-tag" :class="`t${notif.type}`">{{ ['普通公告', '重要通知', '活动通知'][notif.type] }}</span>
          <span class="top-tag" v-if="notif.isTop">置顶</span>
        </div>
        <h1 class="notif-title">{{ notif.title }}</h1>
        <div class="notif-meta">
          <span><el-icon><Clock /></el-icon>{{ formatDate(notif.createdAt) }}</span>
          <span><el-icon><View /></el-icon>{{ notif.viewCount }} 次浏览</span>
        </div>

        <div class="cover-img" v-if="notif.coverImage">
          <img :src="notif.coverImage" :alt="notif.title" />
        </div>

        <div class="notif-content">{{ notif.content }}</div>
      </div>

      <div class="nav-actions">
        <router-link to="/notifications">
          <el-button :icon="ArrowLeft">返回列表</el-button>
        </router-link>
      </div>
    </div>
  </div>
  <div v-else class="loading-wrap" v-loading="true"></div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { notificationApi } from '@/api'
import dayjs from 'dayjs'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const notif = ref(null)

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }

onMounted(async () => {
  const res = await notificationApi.detail(route.params.id)
  notif.value = res.data.data
})
</script>

<style lang="scss" scoped>
.notif-detail-page { background: var(--bg); min-height: 100vh; padding: 36px 0 60px; }
.detail-wrap { max-width: 800px; }
.breadcrumb {
  display: flex; align-items: center; gap: 8px; margin-bottom: 24px;
  font-size: 14px; color: var(--text-sub);
  a { color: var(--primary); &:hover { text-decoration: underline; } }
}
.detail-card {
  background: #fff; border-radius: 24px; padding: 40px; box-shadow: var(--shadow);
}
.notif-tags { display: flex; gap: 8px; margin-bottom: 16px; }
.type-tag {
  padding: 4px 12px; border-radius: 50px; font-size: 12px; font-weight: 700;
  &.t0 { background: #EEF3FF; color: #4F7CFF; }
  &.t1 { background: #FFF0F0; color: #FF6B6B; }
  &.t2 { background: #FFF6E8; color: #FFB347; }
}
.top-tag { padding: 4px 12px; border-radius: 50px; font-size: 12px; font-weight: 700; background: #FFF3CD; color: #856404; }
.notif-title { font-size: 28px; font-weight: 900; color: var(--text-main); line-height: 1.4; margin-bottom: 16px; }
.notif-meta { display: flex; gap: 20px; margin-bottom: 28px; font-size: 13px; color: var(--text-sub); span { display: flex; align-items: center; gap: 4px; } }
.cover-img { border-radius: 16px; overflow: hidden; margin-bottom: 28px; img { width: 100%; height: 300px; object-fit: cover; } }
.notif-content { font-size: 16px; line-height: 2; color: var(--text-main); white-space: pre-wrap; }
.nav-actions { margin-top: 24px; }
.loading-wrap { min-height: 60vh; display: flex; align-items: center; justify-content: center; }
</style>
