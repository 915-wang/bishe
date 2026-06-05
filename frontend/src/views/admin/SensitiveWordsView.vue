<template>
  <div class="admin-view">
    <div class="view-header">
      <el-input v-model="keyword" placeholder="搜索敏感词..." clearable style="width:240px" @keyup.enter="loadList">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :icon="Plus" @click="openDialog()">添加敏感词</el-button>
    </div>

    <div class="table-card">
      <el-table :data="list" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="word" label="敏感词" width="160" />
        <el-table-column prop="replaceWith" label="替换为" width="120" />
        <el-table-column prop="category" label="分类" width="130" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="添加时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button type="primary" size="small" @click="openDialog(row)">编辑</el-button>
              <el-button :type="row.status === 1 ? 'warning' : 'success'" size="small" @click="toggle(row.id)">
                {{ row.status === 1 ? '禁用' : '启用' }}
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

    <el-dialog v-model="dialogVisible" :title="editRow ? '编辑敏感词' : '添加敏感词'" width="440px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="敏感词"><el-input v-model="form.word" placeholder="请输入敏感词" /></el-form-item>
        <el-form-item label="替换内容"><el-input v-model="form.replaceWith" placeholder="如：***" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="form.category" placeholder="如：违法违规" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '@/api'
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
const form = reactive({ word: '', replaceWith: '***', category: '违规词汇' })

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }

async function loadList() {
  loading.value = true
  try {
    const res = await adminApi.sensitiveWords.list({ page: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined })
    list.value = res.data.data || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function openDialog(row = null) {
  editRow.value = row
  if (row) Object.assign(form, { word: row.word, replaceWith: row.replaceWith, category: row.category })
  else Object.assign(form, { word: '', replaceWith: '***', category: '违规词汇' })
  dialogVisible.value = true
}

async function save() {
  if (!form.word.trim()) return ElMessage.warning('请输入敏感词')
  saving.value = true
  try {
    if (editRow.value) await adminApi.sensitiveWords.update(editRow.value.id, { ...form })
    else await adminApi.sensitiveWords.create({ ...form })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

async function toggle(id) {
  await adminApi.sensitiveWords.toggle(id)
  ElMessage.success('操作成功')
  loadList()
}

async function del(id) {
  await ElMessageBox.confirm('确定删除该敏感词吗？', '提示', { type: 'warning' })
  await adminApi.sensitiveWords.delete(id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style lang="scss" scoped>
.admin-view { display: flex; flex-direction: column; gap: 20px; }
.view-header { display: flex; gap: 12px; align-items: center; }
.table-card { background: #fff; border-radius: 16px; padding: 20px; box-shadow: var(--shadow); }
.pagination-wrap { display: flex; justify-content: flex-end; padding-top: 16px; }
.action-btns { display: flex; flex-wrap: nowrap; gap: 4px; }
</style>
