<template>
  <div class="admin-view">
    <div class="view-header">
      <el-input v-model="keyword" placeholder="搜索公告标题..." clearable style="width:240px" @keyup.enter="loadList">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :icon="Plus" @click="openDialog()">发布公告</el-button>
    </div>

    <div class="table-card">
      <el-table :data="list" stripe v-loading="loading" style="width:100%">
        <el-table-column label="标题" min-width="250">
          <template #default="{ row }">
            <div class="notif-cell">
              <span class="top-badge" v-if="row.isTop">顶</span>
              <span class="notif-title-text">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="['', 'danger', 'warning'][row.type]" size="small">{{ ['普通', '重要', '活动'][row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="90" align="center" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已发布' : '草稿' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button type="primary" size="small" @click="openDialog(row)">编辑</el-button>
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

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editRow ? '编辑公告' : '发布公告'" width="660px" :close-on-click-modal="false">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="请输入公告标题" /></el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio :label="0">普通公告</el-radio>
            <el-radio :label="1">重要通知</el-radio>
            <el-radio :label="2">活动通知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="封面图">
          <div style="display:flex;align-items:center;gap:8px">
            <el-upload :action="null" :http-request="uploadCover" :show-file-list="false" accept="image/*">
              <img v-if="form.coverImage" :src="form.coverImage" style="height:80px;border-radius:8px;cursor:pointer" />
              <el-button v-else size="small" :icon="Plus">上传封面</el-button>
            </el-upload>
            <el-button v-if="form.coverImage" size="small" type="danger" plain @click="form.coverImage = ''">移除</el-button>
          </div>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入公告内容..." resize="none" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">立即发布</el-radio>
            <el-radio :label="0">保存草稿</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminApi, fileApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const list = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const dialogVisible = ref(false)
const editRow = ref(null)
const saving = ref(false)
const form = reactive({ title: '', type: 0, content: '', coverImage: '', status: 1, isTop: 0 })

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }

async function loadList() {
  loading.value = true
  try {
    const res = await adminApi.notifications.list({ page: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined })
    list.value = res.data.data || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function openDialog(row = null) {
  editRow.value = row
  if (row) {
    Object.assign(form, { title: row.title, type: row.type, content: row.content, coverImage: row.coverImage || '', status: row.status, isTop: row.isTop })
  } else {
    Object.assign(form, { title: '', type: 0, content: '', coverImage: '', status: 1, isTop: 0 })
  }
  dialogVisible.value = true
}

async function uploadCover({ file }) {
  const res = await fileApi.upload(file)
  if (res.data.code === 200) form.coverImage = res.data.data
}

async function save() {
  saving.value = true
  try {
    if (editRow.value) {
      await adminApi.notifications.update(editRow.value.id, { ...form })
    } else {
      await adminApi.notifications.create({ ...form })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

async function del(id) {
  await ElMessageBox.confirm('确定删除该公告吗？', '提示', { type: 'warning' })
  await adminApi.notifications.delete(id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style lang="scss" scoped>
.admin-view { display: flex; flex-direction: column; gap: 20px; }
.view-header { display: flex; gap: 12px; align-items: center; }
.table-card { background: #fff; border-radius: 16px; padding: 20px; box-shadow: var(--shadow); }
.notif-cell { display: flex; align-items: center; gap: 8px; }
.top-badge { background: #FFB347; color: #fff; font-size: 11px; font-weight: 700; padding: 1px 6px; border-radius: 4px; flex-shrink: 0; }
.notif-title-text { font-size: 14px; font-weight: 500; color: var(--text-main); }
.pagination-wrap { display: flex; justify-content: flex-end; padding-top: 16px; }
.action-btns { display: flex; flex-wrap: nowrap; gap: 4px; }
</style>
