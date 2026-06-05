<template>
  <div class="notif-list-page">
    <div class="list-header">
      <div class="page-container header-content">
        <h1 class="page-title">通知公告</h1>
        <p class="page-sub">查看最新校园通知，不遗漏任何重要信息</p>
      </div>
    </div>

    <div class="page-container list-body">
      <div class="filter-row">
        <el-input v-model="keyword" placeholder="搜索公告..." clearable @keyup.enter="loadList" style="width:260px">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>

      <div class="notif-list" v-loading="loading">
        <router-link
          v-for="item in list"
          :key="item.id"
          :to="`/notifications/${item.id}`"
          class="notif-card"
          :class="{ top: item.isTop }"
        >
          <div class="notif-img" v-if="item.coverImage">
            <img :src="item.coverImage" :alt="item.title" />
          </div>
          <div class="notif-img placeholder" v-else>
            <el-icon style="font-size:40px;color:var(--primary)"><Bell /></el-icon>
          </div>
          <div class="notif-content">
            <div class="notif-tags">
              <span class="type-tag" :class="`t${item.type}`">{{ ['普通公告', '重要通知', '活动通知'][item.type] }}</span>
              <span class="top-tag" v-if="item.isTop">置顶</span>
            </div>
            <h3 class="notif-title">{{ item.title }}</h3>
            <p class="notif-excerpt">{{ item.content?.slice(0, 100) }}...</p>
            <div class="notif-meta">
              <span><el-icon><Clock /></el-icon>{{ formatDate(item.createdAt) }}</span>
              <span><el-icon><View /></el-icon>{{ item.viewCount }} 次浏览</span>
            </div>
          </div>
          <div class="notif-arrow"><el-icon><ArrowRight /></el-icon></div>
        </router-link>

        <el-empty description="暂无公告" v-if="!loading && !list.length" />
      </div>

      <div class="pagination-wrap" v-if="total > pageSize">
        <el-pagination v-model:current-page="currentPage" :page-size="pageSize" :total="total"
          layout="prev, pager, next" background @current-change="loadList" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { notificationApi } from '@/api'
import dayjs from 'dayjs'

const list = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const keyword = ref('')

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD') : '' }

async function loadList() {
  loading.value = true
  try {
    const res = await notificationApi.list({ page: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined })
    list.value = res.data.data || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(loadList)
</script>

<style lang="scss" scoped>
.list-header {
  background: linear-gradient(135deg, #4F7CFF, #7B4FFF);
  padding: 56px 0 40px;
  position: relative;
  &::after { content: ''; position: absolute; bottom: -1px; left: 0; right: 0; height: 32px; background: var(--bg); border-radius: 32px 32px 0 0; }
  .page-title { font-size: 36px; font-weight: 900; color: #fff; }
  .page-sub { color: rgba(255,255,255,0.8); font-size: 15px; margin-top: 8px; }
}
.header-content { position: relative; z-index: 1; }
.list-body { padding: 28px 0 60px; }
.filter-row { margin-bottom: 24px; }

.notif-list { display: flex; flex-direction: column; gap: 16px; }

.notif-card {
  display: flex;
  align-items: center;
  gap: 20px;
  background: #fff;
  border-radius: 20px;
  padding: 20px;
  border: 1.5px solid var(--border);
  box-shadow: var(--shadow);
  transition: all 0.3s;
  &:hover { transform: translateY(-3px); box-shadow: var(--shadow-lg); border-color: rgba(79,124,255,0.3); }
  &.top { border-color: rgba(255, 179, 71, 0.4); background: linear-gradient(135deg, #fff, #FFFBF0); }
}

.notif-img {
  width: 120px;
  height: 80px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  img { width: 100%; height: 100%; object-fit: cover; }
  &.placeholder { background: var(--bg); display: flex; align-items: center; justify-content: center; }
}

.notif-content { flex: 1; min-width: 0; }
.notif-tags { display: flex; gap: 8px; margin-bottom: 8px; }
.type-tag {
  padding: 3px 10px; border-radius: 50px; font-size: 12px; font-weight: 700;
  &.t0 { background: #EEF3FF; color: #4F7CFF; }
  &.t1 { background: #FFF0F0; color: #FF6B6B; }
  &.t2 { background: #FFF6E8; color: #FFB347; }
}
.top-tag { padding: 3px 10px; border-radius: 50px; font-size: 12px; font-weight: 700; background: #FFF3CD; color: #856404; }
.notif-title { font-size: 17px; font-weight: 700; color: var(--text-main); margin-bottom: 6px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.notif-excerpt { font-size: 13px; color: var(--text-sub); line-height: 1.6; display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden; margin-bottom: 10px; }
.notif-meta { display: flex; gap: 16px; font-size: 12px; color: var(--text-muted); align-items: center; span { display: flex; align-items: center; gap: 4px; } }
.notif-arrow { color: var(--text-muted); font-size: 18px; flex-shrink: 0; }
.pagination-wrap { display: flex; justify-content: center; padding-top: 36px; }
</style>
