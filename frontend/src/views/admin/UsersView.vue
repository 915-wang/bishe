<template>
  <div class="admin-view">
    <div class="view-header">
      <el-input v-model="keyword" placeholder="搜索用户名/昵称..." clearable style="width:260px" @keyup.enter="loadList">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width:130px" @change="loadList">
        <el-option label="正常" :value="1" />
        <el-option label="已冻结" :value="0" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="loadList">搜索</el-button>
    </div>

    <div class="table-card">
      <el-table :data="list" stripe v-loading="loading" style="width:100%">
        <el-table-column label="用户" min-width="200">
          <template #default="{ row }">
            <div class="user-cell">
              <img :src="row.avatar || defaultAvatar" class="user-thumb" />
              <div>
                <div class="user-name">{{ row.nickname || row.username }}</div>
                <div class="user-sub">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="college" label="学院" width="150" />
        <el-table-column prop="studentId" label="学号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="160" />
        <el-table-column label="角色" width="90">
          <template #default="{ row }">
            <el-tag :type="row.role === 1 ? 'danger' : 'primary'" size="small">
              {{ row.role === 1 ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="postCount" label="发帖数" width="80" align="center" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '已冻结' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              @click="toggleStatus(row)"
              :disabled="row.role === 1"
            >
              {{ row.status === 1 ? '冻结' : '解封' }}
            </el-button>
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
import dayjs from 'dayjs'
import { Search } from '@element-plus/icons-vue'

const list = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const statusFilter = ref(null)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }

async function loadList() {
  loading.value = true
  try {
    const res = await adminApi.users.list({
      page: currentPage.value, size: pageSize.value,
      keyword: keyword.value || undefined,
      status: statusFilter.value
    })
    list.value = res.data.data || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function toggleStatus(row) {
  const action = row.status === 1 ? '冻结' : '解封'
  await ElMessageBox.confirm(`确定要${action}用户 "${row.nickname || row.username}" 吗？`, '提示', { type: 'warning' })
  await adminApi.users.toggleStatus(row.id)
  ElMessage.success(`${action}成功`)
  loadList()
}

onMounted(loadList)
</script>

<style lang="scss" scoped>
.admin-view { display: flex; flex-direction: column; gap: 20px; }
.view-header { display: flex; gap: 12px; align-items: center; }
.table-card { background: #fff; border-radius: 16px; padding: 20px; box-shadow: var(--shadow); }
.user-cell { display: flex; align-items: center; gap: 10px; }
.user-thumb { width: 36px; height: 36px; border-radius: 50%; border: 1px solid var(--border); }
.user-name { font-size: 14px; font-weight: 600; color: var(--text-main); }
.user-sub { font-size: 12px; color: var(--text-muted); }
.pagination-wrap { display: flex; justify-content: flex-end; padding-top: 16px; }
</style>
