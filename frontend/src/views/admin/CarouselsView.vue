<template>
  <div class="admin-view">
    <div class="view-header">
      <el-button type="primary" :icon="Plus" @click="openDialog()">添加轮播图</el-button>
    </div>

    <div class="carousel-grid" v-loading="loading">
      <div v-for="item in list" :key="item.id" class="carousel-card">
        <div class="carousel-img-wrap">
          <img :src="item.imageUrl" :alt="item.title" class="carousel-img" />
          <div class="carousel-status-badge" :class="{ active: item.status === 1 }">
            {{ item.status === 1 ? '启用' : '禁用' }}
          </div>
        </div>
        <div class="carousel-info">
          <div class="carousel-title">{{ item.title }}</div>
          <div class="carousel-link" v-if="item.linkUrl">{{ item.linkUrl }}</div>
          <div class="carousel-order">排序：{{ item.sortOrder }}</div>
        </div>
        <div class="carousel-actions">
          <el-button size="small" type="primary" :icon="Edit" @click="openDialog(item)">编辑</el-button>
          <el-button size="small" :type="item.status === 1 ? 'warning' : 'success'" @click="toggle(item.id)">
            {{ item.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button size="small" type="danger" :icon="Delete" @click="del(item.id)">删除</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editRow ? '编辑轮播图' : '添加轮播图'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="轮播图标题" /></el-form-item>
        <el-form-item label="图片">
          <div class="upload-area">
            <el-upload :action="null" :http-request="uploadImg" :show-file-list="false" accept="image/*">
              <img v-if="form.imageUrl" :src="form.imageUrl" class="preview-img" />
              <el-button v-else size="small" :icon="Plus">上传图片</el-button>
            </el-upload>
            <div class="upload-tip">建议尺寸 1200×500px</div>
          </div>
        </el-form-item>
        <el-form-item label="图片URL">
          <el-input v-model="form.imageUrl" placeholder="或直接填写图片链接" />
        </el-form-item>
        <el-form-item label="跳转链接"><el-input v-model="form.linkUrl" placeholder="/posts?category=1" /></el-form-item>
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
import { adminApi, fileApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editRow = ref(null)
const saving = ref(false)
const form = reactive({ title: '', imageUrl: '', linkUrl: '', sortOrder: 0 })

async function loadList() {
  loading.value = true
  try {
    const res = await adminApi.carousels.list({ page: 1, size: 20 })
    list.value = res.data.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row = null) {
  editRow.value = row
  if (row) Object.assign(form, { title: row.title, imageUrl: row.imageUrl, linkUrl: row.linkUrl || '', sortOrder: row.sortOrder })
  else Object.assign(form, { title: '', imageUrl: '', linkUrl: '', sortOrder: 0 })
  dialogVisible.value = true
}

async function uploadImg({ file }) {
  const res = await fileApi.upload(file)
  if (res.data.code === 200) form.imageUrl = res.data.data
}

async function save() {
  if (!form.imageUrl) return ElMessage.warning('请上传轮播图片')
  saving.value = true
  try {
    if (editRow.value) await adminApi.carousels.update(editRow.value.id, { ...form })
    else await adminApi.carousels.create({ ...form })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

async function toggle(id) {
  await adminApi.carousels.toggle(id)
  ElMessage.success('操作成功')
  loadList()
}

async function del(id) {
  await ElMessageBox.confirm('确定删除该轮播图吗？', '提示', { type: 'warning' })
  await adminApi.carousels.delete(id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style lang="scss" scoped>
.admin-view { display: flex; flex-direction: column; gap: 20px; }
.view-header { display: flex; gap: 12px; }
.carousel-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}
.carousel-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: var(--shadow);
  border: 1px solid var(--border);
}
.carousel-img-wrap { position: relative; height: 160px; }
.carousel-img { width: 100%; height: 100%; object-fit: cover; }
.carousel-status-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 3px 10px;
  border-radius: 50px;
  font-size: 12px;
  font-weight: 700;
  background: rgba(0,0,0,0.4);
  color: #fff;
  &.active { background: rgba(82, 196, 26, 0.85); }
}
.carousel-info { padding: 14px 16px; }
.carousel-title { font-size: 15px; font-weight: 700; color: var(--text-main); margin-bottom: 4px; }
.carousel-link { font-size: 12px; color: var(--primary); margin-bottom: 4px; }
.carousel-order { font-size: 12px; color: var(--text-muted); }
.carousel-actions { padding: 0 16px 14px; display: flex; gap: 8px; }
.upload-area { display: flex; flex-direction: column; gap: 8px; }
.preview-img { width: 200px; height: 80px; object-fit: cover; border-radius: 8px; cursor: pointer; }
.upload-tip { font-size: 12px; color: var(--text-muted); }
</style>
