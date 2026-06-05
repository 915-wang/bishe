<template>
  <div class="admin-view">
    <div class="view-header">
      <el-button type="primary" :icon="Plus" @click="openDialog()">添加分类</el-button>
    </div>

    <div class="table-card">
      <el-table :data="list" stripe v-loading="loading" style="width:100%">
        <el-table-column label="分类名称" min-width="150">
          <template #default="{ row }">
            <div class="cat-cell">
              <span class="cat-dot" :style="{ background: row.color }"></span>
              <span class="cat-name">{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="icon" label="图标" width="90" />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="postCount" label="帖子数" width="90" align="center" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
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
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editRow ? '编辑分类' : '添加分类'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称"><el-input v-model="form.name" placeholder="请输入分类名称" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" placeholder="分类描述" /></el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" />
          <span style="margin-left:10px;font-size:13px;color:var(--text-sub)">{{ form.color }}</span>
        </el-form-item>
        <el-form-item label="图标名"><el-input v-model="form.icon" placeholder="如: book, calendar" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" style="width:100%" /></el-form-item>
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
import { Plus, Edit, Delete } from '@element-plus/icons-vue'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editRow = ref(null)
const saving = ref(false)
const form = reactive({ name: '', description: '', color: '#4F7CFF', icon: 'document', sortOrder: 0 })

async function loadList() {
  loading.value = true
  try {
    const res = await adminApi.categories.list()
    list.value = res.data.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row = null) {
  editRow.value = row
  if (row) {
    Object.assign(form, { name: row.name, description: row.description, color: row.color, icon: row.icon, sortOrder: row.sortOrder })
  } else {
    Object.assign(form, { name: '', description: '', color: '#4F7CFF', icon: 'document', sortOrder: 0 })
  }
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  try {
    if (editRow.value) {
      await adminApi.categories.update(editRow.value.id, { ...form })
    } else {
      await adminApi.categories.create({ ...form, status: 1 })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

async function toggle(id) {
  await adminApi.categories.toggle(id)
  ElMessage.success('操作成功')
  loadList()
}

async function del(id) {
  await ElMessageBox.confirm('确定删除该分类吗？', '提示', { type: 'warning' })
  await adminApi.categories.delete(id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style lang="scss" scoped>
.admin-view { display: flex; flex-direction: column; gap: 20px; }
.view-header { display: flex; gap: 12px; }
.table-card { background: #fff; border-radius: 16px; padding: 20px; box-shadow: var(--shadow); }
.cat-cell { display: flex; align-items: center; gap: 10px; }
.cat-dot { width: 12px; height: 12px; border-radius: 50%; flex-shrink: 0; }
.cat-name { font-size: 15px; font-weight: 600; }
.action-btns { display: flex; flex-wrap: nowrap; gap: 4px; }
</style>
