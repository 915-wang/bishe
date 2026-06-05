<template>
  <div class="profile-page">
    <div class="profile-header">
      <div class="header-bg-pattern"></div>
      <div class="page-container header-content">
        <div class="avatar-section">
          <div class="avatar-wrap">
            <img :src="user.avatar || defaultAvatar" class="profile-avatar" />
            <div class="avatar-upload-btn" @click="triggerAvatarUpload">
              <el-icon><Camera /></el-icon>
            </div>
            <input
                ref="avatarInput"
                type="file"
                accept="image/*"
                style="display:none"
                @change="handleAvatarChange"
            />
          </div>

          <div class="profile-basic">
            <h1 class="profile-name">{{ user.nickname || user.username }}</h1>
            <p class="profile-college">{{ user.college || '未填写学院' }}</p>
            <div class="profile-stats">
              <div class="stat">
                <span class="stat-n">{{ user.postCount || 0 }}</span>
                <span class="stat-l">发帖</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="page-container profile-body">
      <div class="profile-main">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <!-- 我的帖子 -->
          <el-tab-pane label="我的帖子" name="posts">
            <div class="my-posts" v-loading="postsLoading">
              <div v-if="myPosts.length" class="my-post-list">
                <div
                    v-for="p in myPosts"
                    :key="p.id"
                    class="my-post-item"
                >
                  <div class="post-cover-wrap">
                    <img :src="p.coverImage || defaultCover" class="post-cover" />
                  </div>

                  <div class="post-content-wrap">
                    <div class="post-title-row">
                      <div class="post-title">{{ p.title }}</div>
                      <el-tag :type="statusType(p.status)" size="small">
                        {{ statusLabel(p.status) }}
                      </el-tag>
                    </div>

                    <div class="post-meta">
                      <span>{{ p.categoryName || '未分类' }}</span>
                      <span>{{ formatDateTime(p.createdAt) }}</span>
                      <span>浏览 {{ p.viewCount || 0 }}</span>
                      <span>评论 {{ p.commentCount || 0 }}</span>
                    </div>

                    <div class="post-summary">
                      {{ p.content || '暂无内容' }}
                    </div>

                    <div v-if="p.status === 2" class="reject-box">
                      <div class="reject-title">审核未通过</div>
                      <div class="reject-reason">
                        驳回原因：{{ p.rejectReason || '管理员未填写具体原因' }}
                      </div>
                    </div>

                    <div class="ai-box">
                      <div class="ai-line">
                        <span class="ai-label">AI风险：</span>
                        <el-tag :type="aiRiskType(p.aiRiskLevel)" size="small">
                          {{ aiRiskLabel(p.aiRiskLevel) }}
                        </el-tag>
                        <span class="ai-type">{{ p.aiRiskType || '无' }}</span>
                      </div>
                      <div class="ai-desc">
                        {{ p.aiReviewResult || '暂无AI审核说明' }}
                      </div>
                    </div>

                    <div class="post-actions">
                      <el-button
                          v-if="p.status === 1"
                          type="primary"
                          size="small"
                          @click="$router.push('/posts/' + p.id)"
                      >
                        查看详情
                      </el-button>

                      <el-button
                          v-if="p.status === 0"
                          size="small"
                          disabled
                      >
                        等待管理员审核
                      </el-button>

                      <el-button
                          v-if="p.status === 2"
                          type="warning"
                          size="small"
                          disabled
                      >
                        请根据驳回原因修改后重新发布
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>

              <el-empty description="暂无发布记录" v-if="!postsLoading && !myPosts.length" />

              <div class="pagination-wrap" v-if="postsTotal > 10">
                <el-pagination
                    v-model:current-page="postsPage"
                    :page-size="10"
                    :total="postsTotal"
                    layout="prev, pager, next"
                    background
                    @current-change="loadMyPosts"
                />
              </div>
            </div>
          </el-tab-pane>

          <!-- 我的评论 -->
          <el-tab-pane label="我的评论" name="comments">
            <div class="my-comments" v-loading="commentsLoading">
              <div v-if="myComments.length">
                <div
                    v-for="c in myComments"
                    :key="c.id"
                    class="comment-record-item"
                    @click="$router.push('/posts/' + c.postId)"
                >
                  <div class="comment-post-title">
                    <el-icon><Document /></el-icon>
                    {{ c.postTitle || '帖子已删除' }}
                  </div>
                  <div class="comment-content">{{ c.content }}</div>
                  <div class="comment-meta">{{ dayjs(c.createdAt).fromNow() }}</div>
                </div>
              </div>

              <el-empty description="暂无评论记录" v-if="!commentsLoading && !myComments.length" />

              <div class="pagination-wrap" v-if="commentsTotal > 10">
                <el-pagination
                    v-model:current-page="commentsPage"
                    :page-size="10"
                    :total="commentsTotal"
                    layout="prev, pager, next"
                    background
                    @current-change="loadMyComments"
                />
              </div>
            </div>
          </el-tab-pane>

          <!-- 个人资料 -->
          <el-tab-pane label="个人资料" name="profile">
            <div class="profile-form-wrap">
              <el-form :model="profileForm" :rules="profileRules" label-width="90px" class="profile-form">
                <el-form-item label="昵称">
                  <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
                </el-form-item>

                <el-form-item label="学号">
                  <el-input v-model="profileForm.studentId" placeholder="请输入学号" />
                </el-form-item>

                <el-form-item label="学院">
                  <el-input v-model="profileForm.college" placeholder="请输入所在学院" />
                </el-form-item>

                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                </el-form-item>

                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="profileForm.phone" placeholder="请输入手机号" maxlength="11" />
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" :loading="savingProfile" @click="saveProfile">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>

          <!-- 修改密码 -->
          <el-tab-pane label="修改密码" name="password">
            <div class="profile-form-wrap">
              <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="90px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
                </el-form-item>

                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
                </el-form-item>

                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" :loading="changingPwd" @click="changePassword">
                    修改密码
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { userApi, postApi, fileApi, commentApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Camera, Document } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const userStore = useUserStore()
const user = ref(userStore.user || {})
const activeTab = ref('posts')
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
const defaultCover = 'https://images.unsplash.com/photo-1509228468518-180dd4864904?w=400'
const avatarInput = ref()

const myPosts = ref([])
const postsLoading = ref(false)
const postsTotal = ref(0)
const postsPage = ref(1)

const myComments = ref([])
const commentsLoading = ref(false)
const commentsTotal = ref(0)
const commentsPage = ref(1)

const profileForm = reactive({
  nickname: '',
  studentId: '',
  college: '',
  email: '',
  phone: ''
})

const savingProfile = ref(false)

const profileRules = {
  email: [{
    validator: (r, v, cb) => {
      if (v && !/^[a-zA-Z0-9._%+\-@]+$/.test(v)) {
        return cb(new Error('邮箱格式不正确，不能包含中文'))
      }
      if (v && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v)) {
        return cb(new Error('请输入有效的邮箱地址'))
      }
      cb()
    },
    trigger: 'blur'
  }],
  phone: [{
    validator: (r, v, cb) => {
      if (v && !/^\d{11}$/.test(v)) {
        return cb(new Error('手机号必须为11位数字'))
      }
      cb()
    },
    trigger: 'blur'
  }]
}

const pwdFormRef = ref()
const changingPwd = ref(false)

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '新密码至少6位', trigger: 'blur' }],
  confirmPassword: [{
    validator: (r, v, cb) => {
      return v !== pwdForm.newPassword ? cb(new Error('两次密码不一致')) : cb()
    },
    trigger: 'blur'
  }]
}

function formatDateTime(d) {
  return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '暂无'
}

function statusLabel(status) {
  if (status === 0) return '待审核'
  if (status === 1) return '已通过'
  if (status === 2) return '已拒绝'
  if (status === 3) return '已下架'
  return '未知'
}

function statusType(status) {
  if (status === 0) return 'warning'
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  if (status === 3) return 'info'
  return 'info'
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

async function loadMyPosts() {
  postsLoading.value = true
  try {
    const res = await postApi.myPosts({
      page: postsPage.value,
      size: 10
    })
    myPosts.value = res.data.data?.records || []
    postsTotal.value = res.data.data?.total || 0
  } finally {
    postsLoading.value = false
  }
}

async function loadMyComments() {
  commentsLoading.value = true
  try {
    const res = await commentApi.myComments({
      page: commentsPage.value,
      size: 10
    })
    myComments.value = res.data.data?.records || []
    commentsTotal.value = res.data.data?.total || 0
  } finally {
    commentsLoading.value = false
  }
}

async function saveProfile() {
  savingProfile.value = true
  try {
    const res = await userApi.updateProfile(profileForm)
    if (res.data.code === 200) {
      userStore.setUser(res.data.data)
      user.value = res.data.data
      ElMessage.success('保存成功')
    }
  } finally {
    savingProfile.value = false
  }
}

async function changePassword() {
  await pwdFormRef.value.validate(async valid => {
    if (!valid) return

    changingPwd.value = true
    try {
      const res = await userApi.changePassword({
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      })

      if (res.data.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        userStore.logout()
      } else {
        ElMessage.error(res.data.message)
      }
    } finally {
      changingPwd.value = false
    }
  })
}

function triggerAvatarUpload() {
  avatarInput.value?.click()
}

async function handleAvatarChange(e) {
  const file = e.target.files[0]
  if (!file) return

  const res = await fileApi.upload(file)
  if (res.data.code === 200) {
    const url = res.data.data
    profileForm.avatar = url
    await userApi.updateProfile({ avatar: url })
    userStore.setUser({ ...userStore.user, avatar: url })
    user.value = { ...user.value, avatar: url }
    ElMessage.success('头像更新成功')
  }
}

onMounted(async () => {
  const res = await userApi.me()
  user.value = res.data.data

  Object.assign(profileForm, {
    nickname: user.value.nickname,
    studentId: user.value.studentId,
    college: user.value.college,
    email: user.value.email,
    phone: user.value.phone
  })

  await loadMyPosts()
  await loadMyComments()
})
</script>

<style lang="scss" scoped>
.profile-page {
  background: var(--bg);
  min-height: 100vh;
}

.profile-header {
  background: var(--gradient-hero);
  padding: 48px 0 60px;
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    bottom: -1px;
    left: 0;
    right: 0;
    height: 40px;
    background: var(--bg);
    border-radius: 40px 40px 0 0;
  }
}

.header-content {
  position: relative;
  z-index: 1;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 28px;
}

.avatar-wrap {
  position: relative;
  flex-shrink: 0;
}

.profile-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 4px solid rgba(255,255,255,0.5);
  object-fit: cover;
}

.avatar-upload-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 32px;
  height: 32px;
  background: var(--primary);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 14px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.2);
  transition: transform 0.2s;

  &:hover {
    transform: scale(1.1);
  }
}

.profile-name {
  font-size: 28px;
  font-weight: 900;
  color: #fff;
  margin-bottom: 6px;
}

.profile-college {
  font-size: 15px;
  color: rgba(255,255,255,0.75);
  margin-bottom: 14px;
}

.profile-stats {
  display: flex;
  gap: 24px;
}

.stat {
  display: flex;
  flex-direction: column;
  align-items: center;

  .stat-n {
    font-size: 22px;
    font-weight: 900;
    color: #fff;
  }

  .stat-l {
    font-size: 12px;
    color: rgba(255,255,255,0.6);
  }
}

.profile-body {
  padding: 28px 0 60px;
}

.profile-main {
  background: #fff;
  border-radius: 20px;
  box-shadow: var(--shadow);
  overflow: hidden;
}

:deep(.profile-tabs) {
  .el-tabs__header {
    padding: 0 24px;
    margin-bottom: 0;
    border-bottom: 1px solid var(--border);
  }

  .el-tabs__content {
    padding: 28px 24px;
  }

  .el-tabs__item {
    font-size: 15px;
    font-weight: 500;
    padding: 16px 20px;
  }

  .el-tabs__item.is-active {
    color: var(--primary);
    font-weight: 700;
  }

  .el-tabs__active-bar {
    background: var(--primary);
  }
}

.my-post-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
}

.my-post-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  border: 1px solid var(--border);
  border-radius: 14px;
  background: #fff;
  transition: all 0.2s;

  &:hover {
    border-color: var(--primary);
    box-shadow: 0 8px 24px rgba(15, 23, 42, 0.08);
  }
}

.post-cover-wrap {
  flex-shrink: 0;
}

.post-cover {
  width: 150px;
  height: 110px;
  border-radius: 10px;
  object-fit: cover;
  background: #f5f7fb;
}

.post-content-wrap {
  flex: 1;
  min-width: 0;
}

.post-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.post-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-main);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 8px;
}

.post-summary {
  font-size: 14px;
  color: var(--text-main);
  line-height: 1.7;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.reject-box {
  background: #fff1f0;
  border: 1px solid #ffccc7;
  border-radius: 10px;
  padding: 10px 12px;
  margin-bottom: 10px;
}

.reject-title {
  font-size: 13px;
  font-weight: 700;
  color: #cf1322;
  margin-bottom: 4px;
}

.reject-reason {
  font-size: 13px;
  color: #a8071a;
  line-height: 1.6;
}

.ai-box {
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 10px 12px;
  margin-bottom: 10px;
}

.ai-line {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.ai-label {
  font-size: 13px;
  font-weight: 700;
  color: var(--text-main);
}

.ai-type {
  font-size: 13px;
  color: var(--text-muted);
}

.ai-desc {
  font-size: 13px;
  color: var(--text-sub);
  line-height: 1.6;
}

.post-actions {
  display: flex;
  gap: 8px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
}

.my-comments {
  min-height: 100px;
}

.comment-record-item {
  padding: 16px;
  border: 1px solid var(--border);
  border-radius: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: var(--primary);
    background: #f0f4ff;
  }
}

.comment-post-title {
  font-size: 13px;
  color: var(--primary);
  font-weight: 600;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.comment-content {
  font-size: 14px;
  color: var(--text-main);
  margin-bottom: 6px;
  line-height: 1.6;
}

.comment-meta {
  font-size: 12px;
  color: var(--text-sub);
}

.profile-form-wrap {
  max-width: 480px;
  padding-top: 8px;
}

.profile-form {
  :deep(.el-form-item__label) {
    font-weight: 600;
    color: var(--text-main);
  }
}
</style>