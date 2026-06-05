<template>
  <div class="admin-view">
    <div class="view-header">
      <el-input v-model="keyword" placeholder="搜索评论内容..." clearable style="width:260px" @keyup.enter="loadList">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :icon="Search" @click="loadList">搜索</el-button>
    </div>

    <div class="table-card">
      <el-table :data="list" stripe v-loading="loading" style="width:100%">
        <el-table-column label="评论内容" min-width="280">
          <template #default="{ row }">
            <div class="comment-cell">
              <img :src="row.userAvatar || defaultAvatar" class="comment-avatar" />
              <div>
                <div class="comment-text">{{ row.content }}</div>
                <div class="comment-sub">{{ row.userNickname }} · 发布于《{{ row.postTitle }}》</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">{{ row.status === 1 ? '正常' : '已隐藏' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button :type="row.status === 1 ? 'warning' : 'success'" size="small" @click="toggleHide(row.id)">
                {{ row.status === 1 ? '隐藏' : '显示' }}
              </el-button>
              <el-button type="danger" size="small" @click="del(row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="currentPage" :page-size="pageSize" :total="total"
          layout="total, prev, pager, next" background @current-change="loadList" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const list = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }

async function loadList() {
  loading.value = true
  try {
    const res = await adminApi.comments.list({ page: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined })
    list.value = res.data.data?.records || []
    total.value = res.data.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function toggleHide(id) {
  await adminApi.comments.hide(id)
  ElMessage.success('操作成功')
  loadList()
}

async function del(id) {
  await ElMessageBox.confirm('确定删除该评论吗？', '提示', { type: 'warning' })
  await adminApi.comments.delete(id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style lang="scss" scoped>
.admin-view { display: flex; flex-direction: column; gap: 20px; }
.view-header { display: flex; gap: 12px; align-items: center; }
.table-card { background: #fff; border-radius: 16px; padding: 20px; box-shadow: var(--shadow); }
.comment-cell { display: flex; align-items: flex-start; gap: 10px; }
.comment-avatar { width: 32px; height: 32px; border-radius: 50%; border: 1px solid var(--border); flex-shrink: 0; }
.comment-text { font-size: 14px; color: var(--text-main); line-height: 1.5; }
.comment-sub { font-size: 12px; color: var(--text-muted); margin-top: 4px; }
.pagination-wrap { display: flex; justify-content: flex-end; padding-top: 16px; }
.action-btns { display: flex; flex-wrap: nowrap; gap: 4px; }
</style>
