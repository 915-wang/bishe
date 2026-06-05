<template>
  <div class="publish-page">
    <div class="publish-header">
      <div class="page-container">
        <h1 class="page-title">发布信息</h1>
        <p class="page-sub">分享你的知识、活动、物品，让更多同学看见</p>
      </div>
    </div>

    <div class="page-container publish-body">
      <div class="publish-form-wrap">
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="publish-form">

          <div class="form-section">
            <div class="section-label">基本信息</div>
            <el-form-item label="信息分类" prop="categoryId">
              <div class="category-select">
                <div
                  v-for="cat in categories"
                  :key="cat.id"
                  class="cat-option"
                  :class="{ active: form.categoryId === cat.id }"
                  :style="form.categoryId === cat.id ? { background: cat.color + '15', borderColor: cat.color } : {}"
                  @click="form.categoryId = cat.id"
                >
                  <span class="cat-dot" :style="{ background: cat.color }"></span>
                  {{ cat.name }}
                </div>
              </div>
            </el-form-item>

            <el-form-item label="标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入信息标题（5-200字）" size="large" maxlength="200" show-word-limit />
            </el-form-item>

            <el-form-item label="内容详情" prop="content">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="8"
                placeholder="请详细描述你要发布的信息内容，字数越详细越好..."
                resize="none"
                maxlength="5000"
                show-word-limit
              />
            </el-form-item>
          </div>

          <div class="form-section">
            <div class="section-label">图片上传</div>
            <el-form-item label="封面图片">
              <div class="upload-area">
                <el-upload
                  class="cover-uploader"
                  :action="null"
                  :http-request="uploadCover"
                  :show-file-list="false"
                  accept="image/*"
                >
                  <img v-if="form.coverImage" :src="form.coverImage" class="cover-preview" />
                  <div v-else class="upload-placeholder">
                    <el-icon class="upload-icon"><Plus /></el-icon>
                    <span>点击上传封面图</span>
                  </div>
                </el-upload>
                <div class="upload-tip">支持 JPG/PNG/GIF，建议 16:9 比例</div>
              </div>
            </el-form-item>

            <el-form-item label="更多图片">
              <el-upload
                v-model:file-list="extraFileList"
                :action="null"
                :http-request="uploadExtra"
                list-type="picture-card"
                :limit="8"
                accept="image/*"
                :on-remove="handleRemoveExtra"
              >
                <el-icon><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </div>

          <div class="form-section" v-if="isTrade">
            <div class="section-label">交易信息</div>
            <div class="form-row">
              <el-form-item label="价格（元）" style="flex:1">
                <el-input-number v-model="form.price" :min="0" :max="99999" :precision="2" controls-position="right" style="width:100%" />
              </el-form-item>
              <el-form-item label="联系方式" prop="contact" style="flex:2">
                <el-input v-model="form.contact" placeholder="微信号、QQ、手机号等" />
              </el-form-item>
            </div>
          </div>

          <div class="form-section" v-if="!isTrade">
            <div class="section-label">联系方式（选填）</div>
            <el-form-item>
              <el-input v-model="form.contact" placeholder="如有需要请填写联系方式" />
            </el-form-item>
          </div>

          <div class="form-actions">
            <el-button @click="$router.back()" size="large">取消</el-button>
            <el-button type="primary" :loading="submitting" size="large" @click="handleSubmit">
              发布信息
            </el-button>
          </div>
        </el-form>
      </div>

      <!-- 发布须知 -->
      <div class="publish-tips">
        <div class="tips-card">
          <h4>发布须知</h4>
          <ul>
            <li>请确保信息真实、准确、合规</li>
            <li>发布内容须经管理员审核后显示</li>
            <li>禁止发布广告、违法及不实信息</li>
            <li>二手交易请当面验货，谨防诈骗</li>
            <li>失物招领请保护个人隐私安全</li>
          </ul>
        </div>
        <div class="tips-card" v-if="isTrade">
          <h4>交易安全提示</h4>
          <ul>
            <li>建议在校园内公共场所交易</li>
            <li>大额交易请当面验货付款</li>
            <li>不要轻易转账给陌生人</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { categoryApi, postApi, fileApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref()
const categories = ref([])
const submitting = ref(false)
const extraFileList = ref([])
const extraImageUrls = ref([])

const form = reactive({
  categoryId: null,
  title: '',
  content: '',
  coverImage: '',
  price: null,
  contact: ''
})

const isTrade = computed(() => form.categoryId === 4)

const rules = {
  categoryId: [{ required: true, message: '请选择信息分类', trigger: 'change' }],
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 5, message: '标题至少5个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 10, message: '内容至少10个字符', trigger: 'blur' }
  ]
}

async function uploadCover({ file }) {
  try {
    const res = await fileApi.upload(file)
    if (res.data.code === 200) {
      form.coverImage = res.data.data
      ElMessage.success('封面上传成功')
    }
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

async function uploadExtra({ file }) {
  try {
    const res = await fileApi.upload(file)
    if (res.data.code === 200) {
      extraImageUrls.value.push(res.data.data)
    }
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

function handleRemoveExtra(file) {
  const url = file.url || file.response?.data
  extraImageUrls.value = extraImageUrls.value.filter(u => u !== url)
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      const data = {
        categoryId: form.categoryId,
        title: form.title,
        content: form.content,
        coverImage: form.coverImage || undefined,
        images: extraImageUrls.value.length ? JSON.stringify(extraImageUrls.value) : undefined,
        price: isTrade.value ? form.price : undefined,
        contact: form.contact || undefined
      }
      const pubRes = await postApi.create(data)
      const postStatus = pubRes.data.data?.status
      ElMessage.success(postStatus === 1 ? '发布成功！已直接显示在广场中' : '发布成功！待审核后将显示在广场中')
      router.push('/posts')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(async () => {
  const res = await categoryApi.list()
  categories.value = res.data.data || []
})
</script>

<style lang="scss" scoped>
.publish-page { background: var(--bg); min-height: 100vh; }
.publish-header {
  background: var(--gradient-main);
  padding: 48px 0 40px;
  position: relative;
  &::after {
    content: '';
    position: absolute;
    bottom: -1px;
    left: 0;
    right: 0;
    height: 32px;
    background: var(--bg);
    border-radius: 32px 32px 0 0;
  }
  .page-title { font-size: 36px; font-weight: 900; color: #fff; }
  .page-sub { color: rgba(255,255,255,0.8); font-size: 15px; margin-top: 6px; }
}

.publish-body {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 28px;
  padding: 28px 0 60px;
  align-items: start;
}

.publish-form-wrap {
  background: #fff;
  border-radius: 20px;
  padding: 32px;
  box-shadow: var(--shadow);
}

.form-section {
  margin-bottom: 32px;
  padding-bottom: 32px;
  border-bottom: 1px solid var(--border);
  &:last-child { border-bottom: none; margin-bottom: 0; padding-bottom: 0; }
}

.section-label {
  font-size: 17px;
  font-weight: 800;
  color: var(--text-main);
  margin-bottom: 20px;
  padding-left: 12px;
  border-left: 4px solid var(--primary);
}

.category-select {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.cat-option {
  padding: 8px 20px;
  border-radius: 50px;
  border: 1.5px solid var(--border);
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-sub);
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 6px;
  &:hover { border-color: var(--primary); color: var(--primary); }
  &.active { color: var(--text-main); font-weight: 700; }
  .cat-dot { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
}

.upload-area { display: flex; align-items: flex-start; gap: 16px; }

:deep(.cover-uploader .el-upload) {
  width: 200px;
  height: 130px;
  border: 2px dashed var(--border);
  border-radius: 12px;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.2s;
  &:hover { border-color: var(--primary); }
}

.cover-preview { width: 100%; height: 100%; object-fit: cover; }

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--text-muted);
  font-size: 13px;
  .upload-icon { font-size: 28px; }
}

.upload-tip { font-size: 12px; color: var(--text-muted); margin-top: 8px; }

.form-row { display: flex; gap: 20px; }

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
}

.publish-tips {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.tips-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: var(--shadow);
  h4 { font-size: 15px; font-weight: 700; color: var(--text-main); margin-bottom: 14px; padding-bottom: 10px; border-bottom: 1px solid var(--border); }
  ul { list-style: none; display: flex; flex-direction: column; gap: 8px; }
  li { font-size: 13px; color: var(--text-sub); padding-left: 14px; position: relative; line-height: 1.5;
    &::before { content: ''; position: absolute; left: 0; top: 8px; width: 5px; height: 5px; background: var(--primary); border-radius: 50%; }
  }
}
</style>
