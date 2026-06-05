<template>
  <div class="dashboard-page">
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="s in statCards" :key="s.label" :style="{ '--accent': s.color }">
        <div class="stat-icon" :style="{ background: s.color + '20', color: s.color }">
          <el-icon><component :is="s.icon" /></el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-value">{{ s.value }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </div>
        <div class="stat-trend">
          <el-icon style="color:#52C41A"><TrendCharts /></el-icon>
        </div>
      </div>
    </div>

    <!-- 待审核快捷入口 -->
    <div class="quick-actions">
      <div class="section-title-sm">快速操作</div>
      <div class="actions-row">
        <router-link to="/admin/posts" class="action-card">
          <div class="action-icon" style="background:#FF6B6B20;color:#FF6B6B">
            <el-icon><Document /></el-icon>
          </div>
          <div>
            <div class="action-title">信息审核</div>
            <div class="action-sub">{{ stats.pendingPosts || 0 }} 条待审核</div>
          </div>
        </router-link>
        <router-link to="/admin/users" class="action-card">
          <div class="action-icon" style="background:#4F7CFF20;color:#4F7CFF">
            <el-icon><User /></el-icon>
          </div>
          <div>
            <div class="action-title">用户管理</div>
            <div class="action-sub">{{ stats.totalUsers || 0 }} 名用户</div>
          </div>
        </router-link>
        <router-link to="/admin/notifications" class="action-card">
          <div class="action-icon" style="background:#52C41A20;color:#52C41A">
            <el-icon><Bell /></el-icon>
          </div>
          <div>
            <div class="action-title">发布公告</div>
            <div class="action-sub">通知公告管理</div>
          </div>
        </router-link>
        <router-link to="/admin/sensitive-words" class="action-card">
          <div class="action-icon" style="background:#FFB34720;color:#FFB347">
            <el-icon><Warning /></el-icon>
          </div>
          <div>
            <div class="action-title">敏感词库</div>
            <div class="action-sub">内容安全过滤</div>
          </div>
        </router-link>
      </div>
    </div>

    <!-- 最新待审核帖子 -->
    <div class="recent-section">
      <div class="section-header">
        <div class="section-title-sm">待审核帖子</div>
        <router-link to="/admin/posts" class="view-all-link">查看全部</router-link>
      </div>
      <el-table :data="pendingPosts" stripe style="width:100%" v-loading="tableLoading">
        <el-table-column label="标题" min-width="250">
          <template #default="{ row }">
            <div class="post-title-cell">
              <img :src="row.coverImage || defaultCover" class="post-thumb" />
              <span>{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="userNickname" label="发布者" width="110" />
        <el-table-column prop="categoryName" label="分类" width="110">
          <template #default="{ row }">
            <el-tag :color="row.categoryColor" style="color:#fff;border:none">{{ row.categoryName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="audit(row.id, 1)">通过</el-button>
            <el-button type="danger" size="small" @click="rejectPost(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { statsApi, adminApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const stats = ref({})
const pendingPosts = ref([])
const tableLoading = ref(false)
const defaultCover = 'https://images.unsplash.com/photo-1509228468518-180dd4864904?w=80'

const statCards = computed(() => [
  { label: '注册用户总数', value: stats.value.totalUsers || 0, icon: 'User', color: '#4F7CFF' },
  { label: '已发布信息', value: stats.value.totalPosts || 0, icon: 'Document', color: '#52C41A' },
  { label: '待审核信息', value: stats.value.pendingPosts || 0, icon: 'Clock', color: '#FF6B6B' },
  { label: '总评论数', value: stats.value.totalComments || 0, icon: 'ChatDotRound', color: '#FFB347' },
  { label: '总浏览量', value: stats.value.totalViews || 0, icon: 'View', color: '#722ED1' },
])

function formatDate(d) { return d ? dayjs(d).format('MM-DD HH:mm') : '' }

async function loadData() {
  const [statsRes, postsRes] = await Promise.all([
    statsApi.get(),
    adminApi.posts.list({ page: 1, size: 8, status: 0 })
  ])
  stats.value = statsRes.data.data || {}
  pendingPosts.value = postsRes.data.data?.records || []
}

async function audit(id, status) {
  await adminApi.posts.audit(id, { status })
  ElMessage.success(status === 1 ? '已通过审核' : '已拒绝')
  await loadData()
}

async function rejectPost(row) {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝理由', {
      confirmButtonText: '确认拒绝',
      cancelButtonText: '取消',
      inputPlaceholder: '请说明拒绝原因...'
    })
    await adminApi.posts.audit(row.id, { status: 2, rejectReason: value })
    ElMessage.success('已拒绝')
    await loadData()
  } catch (e) {}
}

onMounted(loadData)
</script>

<style lang="scss" scoped>
.dashboard-page { display: flex; flex-direction: column; gap: 28px; }

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: var(--shadow);
  border: 1px solid var(--border);
  position: relative;
  overflow: hidden;
  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: var(--accent);
  }
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.stat-body { flex: 1; }
.stat-value { font-size: 28px; font-weight: 900; color: var(--text-main); }
.stat-label { font-size: 13px; color: var(--text-sub); margin-top: 2px; }
.stat-trend { font-size: 20px; }

.quick-actions { background: #fff; border-radius: 20px; padding: 24px; box-shadow: var(--shadow); }
.section-title-sm { font-size: 17px; font-weight: 800; color: var(--text-main); margin-bottom: 16px; }
.actions-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.action-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  border-radius: 14px;
  border: 1.5px solid var(--border);
  transition: all 0.2s;
  &:hover { border-color: var(--primary); background: rgba(79,124,255,0.04); transform: translateY(-2px); }
}
.action-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}
.action-title { font-size: 15px; font-weight: 700; color: var(--text-main); }
.action-sub { font-size: 12px; color: var(--text-sub); margin-top: 2px; }

.recent-section { background: #fff; border-radius: 20px; padding: 24px; box-shadow: var(--shadow); }
.section-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.view-all-link { font-size: 14px; color: var(--primary); font-weight: 600; }

.post-title-cell { display: flex; align-items: center; gap: 10px; }
.post-thumb { width: 40px; height: 30px; border-radius: 6px; object-fit: cover; flex-shrink: 0; }
</style>
