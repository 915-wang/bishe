<template>
  <div class="admin-view">
    <div class="view-header">
      <el-input
          v-model="keyword"
          placeholder="搜索标题..."
          clearable
          style="width:220px"
          @keyup.enter="loadList"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-select
          v-model="statusFilter"
          placeholder="审核状态"
          clearable
          style="width:130px"
          @change="loadList"
      >
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
      </el-select>

      <el-select
          v-model="categoryFilter"
          placeholder="信息分类"
          clearable
          style="width:130px"
          @change="loadList"
      >
        <el-option
            v-for="c in categories"
            :key="c.id"
            :label="c.name"
            :value="c.id"
        />
      </el-select>

      <el-button type="primary" :icon="Search" @click="loadList">搜索</el-button>
    </div>

    <div class="table-card">
      <el-table :data="list" stripe v-loading="loading" style="width:100%">
        <el-table-column label="标题" min-width="260">
          <template #default="{ row }">
            <div class="post-cell">
              <img :src="row.coverImage || defaultCover" class="post-thumb" />
              <div class="post-info">
                <div class="post-title-text">{{ row.title }}</div>
                <div class="post-sub">
                  {{ row.userNickname }} · {{ formatDate(row.createdAt) }}
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="分类" width="100">
          <template #default="{ row }">
            <el-tag
                size="small"
                :color="row.categoryColor"
                style="color:#fff;border:none"
            >
              {{ row.categoryName }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="AI风险" width="130">
          <template #default="{ row }">
            <el-tooltip placement="top" effect="dark" :content="aiTooltip(row)">
              <el-tag :type="aiRiskType(row.aiRiskLevel)" size="small">
                {{ aiRiskLabel(row.aiRiskLevel) }}
              </el-tag>
            </el-tooltip>
          </template>
        </el-table-column>

        <el-table-column label="浏览/评论" width="110" align="center">
          <template #default="{ row }">
            <span>{{ row.viewCount }}/{{ row.commentCount }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="360" fixed="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button type="info" size="small" @click="openDetail(row)">
                详情
              </el-button>

              <el-button
                  v-if="row.status === 0"
                  type="success"
                  size="small"
                  @click="audit(row.id, 1)"
              >
                通过
              </el-button>

              <el-button
                  v-if="row.status === 0"
                  type="warning"
                  size="small"
                  @click="rejectDialog(row)"
              >
                拒绝
              </el-button>

              <el-button
                  :type="row.isTop ? 'info' : 'primary'"
                  size="small"
                  @click="toggleTop(row.id)"
              >
                {{ row.isTop ? '取消置顶' : '置顶' }}
              </el-button>

              <el-button type="danger" size="small" @click="deletePost(row.id)">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            background
            @current-change="loadList"
        />
      </div>
    </div>

    <el-dialog
        v-model="detailVisible"
        title="帖子审核详情"
        width="760px"
        destroy-on-close
    >
      <div v-if="currentPost" class="post-detail-dialog">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="标题">
            {{ currentPost.title }}
          </el-descriptions-item>

          <el-descriptions-item label="发布用户">
            {{ currentPost.userNickname || '未知用户' }}
          </el-descriptions-item>

          <el-descriptions-item label="所属学院">
            {{ currentPost.userCollege || '暂无' }}
          </el-descriptions-item>

          <el-descriptions-item label="分类">
            {{ currentPost.categoryName || '未分类' }}
          </el-descriptions-item>

          <el-descriptions-item label="发布时间">
            {{ formatDateTime(currentPost.createdAt) }}
          </el-descriptions-item>

          <el-descriptions-item label="联系方式">
            {{ currentPost.contact || '未填写' }}
          </el-descriptions-item>

          <el-descriptions-item label="价格">
            {{ currentPost.price != null ? currentPost.price : '无' }}
          </el-descriptions-item>

          <el-descriptions-item label="正文内容">
            <div class="detail-content">
              {{ currentPost.content || '暂无内容' }}
            </div>
          </el-descriptions-item>

          <el-descriptions-item label="AI风险等级">
            <el-tag :type="aiRiskType(currentPost.aiRiskLevel)">
              {{ aiRiskLabel(currentPost.aiRiskLevel) }}
            </el-tag>
          </el-descriptions-item>

          <el-descriptions-item label="AI风险类型">
            {{ currentPost.aiRiskType || '无' }}
          </el-descriptions-item>

          <el-descriptions-item label="AI审核说明">
            <div class="detail-content">
              {{ currentPost.aiReviewResult || '暂无审核说明' }}
            </div>
          </el-descriptions-item>

          <el-descriptions-item label="AI处理建议">
            {{ currentPost.aiSuggestion || '人工复核' }}
          </el-descriptions-item>

          <el-descriptions-item label="AI审核时间">
            {{ formatDateTime(currentPost.aiReviewTime) }}
          </el-descriptions-item>

          <el-descriptions-item label="审核状态">
            <el-tag :type="statusType(currentPost.status)">
              {{ statusLabel(currentPost.status) }}
            </el-tag>
          </el-descriptions-item>

          <el-descriptions-item v-if="currentPost.rejectReason" label="驳回原因">
            {{ currentPost.rejectReason }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="currentPost.coverImage" class="detail-image-wrap">
          <div class="detail-section-title">封面图</div>
          <el-image
              :src="currentPost.coverImage"
              class="detail-image"
              fit="cover"
              :preview-src-list="[currentPost.coverImage]"
          />
        </div>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>

        <el-button
            v-if="currentPost && currentPost.status === 0"
            type="success"
            @click="auditFromDetail(1)"
        >
          通过
        </el-button>

        <el-button
            v-if="currentPost && currentPost.status === 0"
            type="warning"
            @click="rejectFromDetail"
        >
          拒绝
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi, categoryApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { Search } from '@element-plus/icons-vue'

const list = ref([])
const categories = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const statusFilter = ref(null)
const categoryFilter = ref(null)
const detailVisible = ref(false)
const currentPost = ref(null)

const defaultCover = 'https://images.unsplash.com/photo-1509228468518-180dd4864904?w=80'

function formatDate(d) {
  return d ? dayjs(d).format('MM-DD HH:mm') : ''
}

function formatDateTime(d) {
  return d ? dayjs(d).format('YYYY-MM-DD HH:mm:ss') : '暂无'
}

function statusLabel(s) {
  return ['待审核', '已通过', '已拒绝'][s] || '未知'
}

function statusType(s) {
  return ['warning', 'success', 'danger'][s] || 'info'
}

function aiRiskLabel(level) {
  if (level === 0) return '低风险'
  if (level === 1) return '中风险'
  if (level === 2) return '高风险'
  return '未审核'
}

function aiRiskType(level) {
  if (level === 0) return 'success'
  if (level === 1) return 'warning'
  if (level === 2) return 'danger'
  return 'info'
}

function aiTooltip(row) {
  const riskType = row.aiRiskType || '无'
  const result = row.aiReviewResult || '暂无审核说明'
  const suggestion = row.aiSuggestion || '人工复核'
  const time = row.aiReviewTime ? formatDateTime(row.aiReviewTime) : '暂无时间'
  return `风险类型：${riskType}；审核说明：${result}；处理建议：${suggestion}；审核时间：${time}`
}

function openDetail(row) {
  currentPost.value = row
  detailVisible.value = true
}

async function loadList() {
  loading.value = true
  try {
    const res = await adminApi.posts.list({
      page: currentPage.value,
      size: pageSize.value,
      keyword: keyword.value || undefined,
      status: statusFilter.value,
      categoryId: categoryFilter.value
    })
    list.value = res.data.data?.records || []
    total.value = res.data.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function audit(id, status) {
  await adminApi.posts.audit(id, { status })
  ElMessage.success('操作成功')
  await loadList()
}

async function rejectDialog(row) {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝理由', '拒绝原因', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入拒绝理由...'
    })
    await adminApi.posts.audit(row.id, { status: 2, rejectReason: value })
    ElMessage.success('已拒绝')
    await loadList()
    return true
  } catch (e) {
    return false
  }
}

async function auditFromDetail(status) {
  if (!currentPost.value) return
  await audit(currentPost.value.id, status)
  detailVisible.value = false
}

async function rejectFromDetail() {
  if (!currentPost.value) return
  const ok = await rejectDialog(currentPost.value)
  if (ok) {
    detailVisible.value = false
  }
}

async function toggleTop(id) {
  await adminApi.posts.toggleTop(id)
  ElMessage.success('操作成功')
  await loadList()
}

async function deletePost(id) {
  await ElMessageBox.confirm('确定删除该帖子吗？', '提示', { type: 'warning' })
  await adminApi.posts.delete(id)
  ElMessage.success('删除成功')
  await loadList()
}

onMounted(async () => {
  const catRes = await categoryApi.list()
  categories.value = catRes.data.data || []
  await loadList()
})
</script>

<style lang="scss" scoped>
.admin-view {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.view-header {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.table-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: var(--shadow);
}

.post-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.post-thumb {
  width: 48px;
  height: 34px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}

.post-info {
  min-width: 0;
}

.post-title-text {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-main);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 220px;
}

.post-sub {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.action-btns {
  display: flex;
  flex-wrap: nowrap;
  gap: 4px;
}

.post-detail-dialog {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-content {
  white-space: pre-wrap;
  line-height: 1.8;
  color: var(--text-main);
}

.detail-image-wrap {
  margin-top: 16px;
}

.detail-section-title {
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--text-main);
}

.detail-image {
  width: 160px;
  height: 110px;
  border-radius: 8px;
  object-fit: cover;
}
</style>