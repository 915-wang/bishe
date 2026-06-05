<template>
  <div class="post-detail-page" v-if="post">
    <div class="page-container detail-layout">
      <!-- 返回按钮 -->
      <div class="back-bar">
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
      </div>
      <!-- 主内容 -->
      <div class="detail-main">
        <!-- 帖子头部 -->
        <div class="post-header-card">
          <div class="post-tags">
            <span class="cat-badge" :style="{ background: post.categoryColor, color: '#fff' }">
              {{ post.categoryName }}
            </span>
            <span v-if="post.isTop" class="top-badge">置顶</span>
          </div>
          <h1 class="post-title">{{ post.title }}</h1>
          <div class="post-meta-row">
            <router-link :to="`/profile`" class="post-author">
              <img :src="post.userAvatar || defaultAvatar" class="author-avatar" />
              <div class="author-info">
                <span class="author-name">{{ post.userNickname }}</span>
                <span class="author-college">{{ post.userCollege }}</span>
              </div>
            </router-link>
            <div class="meta-right">
              <span class="meta-item"><el-icon><Clock /></el-icon>{{ formatDate(post.createdAt) }}</span>
              <span class="meta-item"><el-icon><View /></el-icon>{{ post.viewCount }} 次浏览</span>
              <span class="meta-item"><el-icon><ChatDotRound /></el-icon>{{ post.commentCount }} 条评论</span>
            </div>
          </div>
        </div>

        <!-- 图片展示 -->
        <div class="images-section" v-if="postImages.length">
          <div class="image-grid" :class="`grid-${Math.min(postImages.length, 3)}`">
            <div v-for="(img, idx) in postImages" :key="idx" class="img-item" @click="openImg(idx)">
              <img :src="img" :alt="`图片${idx+1}`" loading="lazy" />
            </div>
          </div>
        </div>

        <!-- 帖子内容 -->
        <div class="post-content-card">
          <div class="post-content">{{ post.content }}</div>
        </div>

        <!-- 价格/联系方式 -->
        <div class="post-extra-card" v-if="post.price || post.contact">
          <div class="extra-item" v-if="post.price">
            <div class="extra-label">商品价格</div>
            <div class="extra-price">¥{{ post.price }}</div>
          </div>
          <div class="extra-divider" v-if="post.price && post.contact"></div>
          <div class="extra-item" v-if="post.contact">
            <div class="extra-label">联系方式</div>
            <div class="extra-contact">{{ post.contact }}</div>
          </div>
        </div>

        <!-- 评论区 -->
        <div class="comments-section">
          <h3 class="comments-title">{{ isTrade ? '留言咨询' : '评论' }} ({{ comments.length }})</h3>

          <!-- 发表评论 -->
          <div class="comment-form" v-if="userStore.isLoggedIn">
            <img :src="userStore.user?.avatar || defaultAvatar" class="comment-avatar" />
            <div class="comment-input-wrap">
              <el-input
                v-model="commentContent"
                type="textarea"
                :rows="3"
                :placeholder="isTrade ? '咨询商品信息、议价、约看...' : '发表你的看法...'"
                resize="none"
              />
              <div class="form-actions">
                <el-button type="primary" :loading="submitting" @click="submitComment">{{ isTrade ? '发送咨询' : '发表评论' }}</el-button>
              </div>
            </div>
          </div>
          <div class="login-to-comment" v-else>
            <router-link to="/login"><el-button type="primary">登录后发表评论</el-button></router-link>
          </div>

          <!-- 评论列表 -->
          <div class="comment-list">
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <img :src="c.userAvatar || defaultAvatar" class="comment-avatar" />
              <div class="comment-body">
                <div class="comment-meta">
                  <span class="comment-user">{{ c.userNickname }}</span>
                  <span class="comment-time">{{ timeAgo(c.createdAt) }}</span>
                </div>
                <div class="comment-content">{{ c.content }}</div>
                <div class="comment-actions">
                  <button class="action-btn" @click="replyTo(c)">回复</button>
                  <button class="action-btn danger" v-if="userStore.user?.id === c.userId" @click="deleteComment(c.id)">删除</button>
                </div>

                <!-- 回复输入框 -->
                <div class="reply-form" v-if="replyingTo?.id === c.id">
                  <el-input v-model="replyContent" :placeholder="`回复 ${c.userNickname}...`" size="small" />
                  <el-button size="small" type="primary" @click="submitReply(c)">回复</el-button>
                  <el-button size="small" @click="replyingTo = null">取消</el-button>
                </div>

                <!-- 子评论 -->
                <div class="sub-comments" v-if="c.children?.length">
                  <div v-for="child in c.children" :key="child.id" class="sub-comment">
                    <img :src="child.userAvatar || defaultAvatar" class="sub-avatar" />
                    <div class="sub-body">
                      <span class="comment-user">{{ child.userNickname }}</span>
                      <span v-if="child.replyUserNickname"> 回复 <span class="reply-name">{{ child.replyUserNickname }}</span></span>
                      <span class="comment-time">{{ timeAgo(child.createdAt) }}</span>
                      <div class="comment-content">{{ child.content }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <el-empty description="暂无评论，来发表第一条吧" v-if="!comments.length && !commentsLoading" />
          </div>
        </div>
      </div>

      <!-- 侧边栏 -->
      <div class="detail-sidebar">
        <!-- 作者信息 -->
        <div class="sidebar-card author-card">
          <div class="author-header">
            <img :src="post.userAvatar || defaultAvatar" class="author-avatar-lg" />
            <div>
              <div class="author-name-lg">{{ post.userNickname }}</div>
              <div class="author-school">{{ post.userCollege }}</div>
            </div>
          </div>
        </div>

        <!-- 相关帖子 -->
        <div class="sidebar-card related-card">
          <h4 class="sidebar-title">同类帖子</h4>
          <div class="related-list">
            <router-link v-for="r in relatedPosts" :key="r.id" :to="`/posts/${r.id}`" class="related-item">
              <img :src="r.coverImage || placeholderImg" class="related-thumb" />
              <div>
                <div class="related-title">{{ r.title }}</div>
                <div class="related-meta"><el-icon><View /></el-icon>{{ r.viewCount }}</div>
              </div>
            </router-link>
          </div>
        </div>
      </div>
    </div>

    <!-- 图片预览 -->
    <el-image-viewer v-if="showImgViewer" :url-list="postImages" :initial-index="viewerIndex" @close="showImgViewer = false" />
  </div>
  <div v-else class="loading-page" v-loading="true" element-loading-text="加载中..."></div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { postApi, commentApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const post = ref(null)
const comments = ref([])
const relatedPosts = ref([])
const commentContent = ref('')
const replyContent = ref('')
const replyingTo = ref(null)
const submitting = ref(false)
const commentsLoading = ref(false)
const showImgViewer = ref(false)
const viewerIndex = ref(0)

const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
const placeholderImg = 'https://images.unsplash.com/photo-1509228468518-180dd4864904?w=200'

const isTrade = computed(() => post.value?.categoryId === 4)

const postImages = computed(() => {
  if (!post.value) return []
  const imgs = []
  if (post.value.coverImage) imgs.push(post.value.coverImage)
  if (post.value.images) {
    try {
      const extra = JSON.parse(post.value.images)
      extra.forEach(i => { if (!imgs.includes(i)) imgs.push(i) })
    } catch (e) {}
  }
  return imgs
})

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }
function timeAgo(d) { return d ? dayjs(d).fromNow() : '' }
function openImg(idx) { viewerIndex.value = idx; showImgViewer.value = true }

async function loadComments() {
  commentsLoading.value = true
  try {
    const res = await commentApi.list(route.params.id)
    comments.value = res.data.data || []
  } finally {
    commentsLoading.value = false
  }
}

async function submitComment() {
  if (!commentContent.value.trim()) return ElMessage.warning('请输入评论内容')
  submitting.value = true
  try {
    await commentApi.create({ postId: post.value.id, content: commentContent.value })
    commentContent.value = ''
    ElMessage.success('评论成功')
    post.value.commentCount++
    await loadComments()
  } finally {
    submitting.value = false
  }
}

function replyTo(c) {
  replyingTo.value = c
  replyContent.value = ''
}

async function submitReply(parent) {
  if (!replyContent.value.trim()) return
  await commentApi.create({
    postId: post.value.id,
    content: replyContent.value,
    parentId: parent.id,
    replyUserId: parent.userId
  })
  replyingTo.value = null
  replyContent.value = ''
  ElMessage.success('回复成功')
  await loadComments()
}

async function deleteComment(id) {
  await ElMessageBox.confirm('确定删除这条评论吗？', '提示', { type: 'warning' })
  await commentApi.delete(id)
  ElMessage.success('删除成功')
  if (post.value) post.value.commentCount = Math.max((post.value.commentCount || 1) - 1, 0)
  await loadComments()
}

async function loadPost(id) {
  post.value = null
  const res = await postApi.detail(id)
  post.value = res.data.data
  if (post.value) {
    await loadComments()
    const relRes = await postApi.list({ page: 1, size: 4, categoryId: post.value.categoryId })
    relatedPosts.value = (relRes.data.data?.records || []).filter(p => p.id != id).slice(0, 3)
  }
}

watch(() => route.params.id, (newId) => {
  if (newId) loadPost(newId)
})

onMounted(() => {
  loadPost(route.params.id)
})
</script>

<style lang="scss" scoped>
.post-detail-page { padding: 32px 0 60px; background: var(--bg); min-height: 100vh; }
.back-bar { grid-column: 1 / -1; margin-bottom: -12px; }
.detail-layout { display: grid; grid-template-columns: 1fr 320px; gap: 28px; align-items: start; }
.detail-main { display: flex; flex-direction: column; gap: 20px; }

.post-header-card {
  background: #fff;
  border-radius: 20px;
  padding: 32px;
  box-shadow: var(--shadow);
}
.post-tags { display: flex; gap: 8px; margin-bottom: 18px; }
.cat-badge { padding: 5px 14px; border-radius: 50px; font-size: 13px; font-weight: 700; }
.top-badge { padding: 5px 14px; border-radius: 50px; font-size: 13px; font-weight: 700; background: #FFF3CD; color: #856404; }
.post-title { font-size: 28px; font-weight: 900; color: var(--text-main); line-height: 1.4; margin-bottom: 20px; }
.post-meta-row { display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
.post-author { display: flex; align-items: center; gap: 12px; }
.author-avatar { width: 42px; height: 42px; border-radius: 50%; border: 2px solid var(--border); }
.author-info { .author-name { font-size: 15px; font-weight: 700; color: var(--text-main); display: block; } .author-college { font-size: 12px; color: var(--text-sub); } }
.meta-right { display: flex; gap: 16px; }
.meta-item { display: flex; align-items: center; gap: 4px; font-size: 13px; color: var(--text-sub); }

.images-section { background: #fff; border-radius: 20px; padding: 20px; box-shadow: var(--shadow); }
.image-grid {
  display: grid; gap: 8px; border-radius: 12px; overflow: hidden;
  &.grid-1 { grid-template-columns: 1fr; .img-item { height: 360px; } }
  &.grid-2 { grid-template-columns: 1fr 1fr; .img-item { height: 280px; } }
  &.grid-3, &.grid-4 { grid-template-columns: repeat(3, 1fr); .img-item { height: 220px; } }
}
.img-item {
  overflow: hidden; cursor: pointer; border-radius: 8px;
  img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
  &:hover img { transform: scale(1.05); }
}

.post-content-card {
  background: #fff; border-radius: 20px; padding: 32px; box-shadow: var(--shadow);
  .post-content { font-size: 16px; line-height: 2; color: var(--text-main); white-space: pre-wrap; }
}

.post-extra-card {
  background: linear-gradient(135deg, rgba(79,124,255,0.06), rgba(123,79,255,0.06));
  border: 1.5px solid rgba(79,124,255,0.15);
  border-radius: 20px;
  padding: 24px 32px;
  display: flex;
  gap: 40px;
  .extra-item { display: flex; flex-direction: column; gap: 6px; }
  .extra-label { font-size: 13px; color: var(--text-sub); font-weight: 500; }
  .extra-price { font-size: 32px; font-weight: 900; color: #FF6B6B; }
  .extra-contact { font-size: 17px; font-weight: 700; color: var(--text-main); }
  .extra-divider { width: 1px; background: var(--border); }
}

.comments-section {
  background: #fff; border-radius: 20px; padding: 28px; box-shadow: var(--shadow);
  .comments-title { font-size: 20px; font-weight: 800; color: var(--text-main); margin-bottom: 24px; }
}

.comment-form { display: flex; gap: 14px; margin-bottom: 28px; }
.comment-avatar { width: 40px; height: 40px; border-radius: 50%; border: 2px solid var(--border); flex-shrink: 0; }
.comment-input-wrap { flex: 1; display: flex; flex-direction: column; gap: 10px; }
.form-actions { display: flex; justify-content: flex-end; }
.login-to-comment { padding: 20px; text-align: center; background: var(--bg); border-radius: 12px; margin-bottom: 24px; }

.comment-list { display: flex; flex-direction: column; gap: 20px; }
.comment-item { display: flex; gap: 14px; }
.comment-body { flex: 1; }
.comment-meta { display: flex; align-items: center; gap: 10px; margin-bottom: 6px; }
.comment-user { font-size: 14px; font-weight: 700; color: var(--text-main); }
.reply-name { color: var(--primary); font-weight: 600; }
.comment-time { font-size: 12px; color: var(--text-muted); }
.comment-content { font-size: 14px; color: var(--text-main); line-height: 1.7; margin-bottom: 8px; }
.comment-actions { display: flex; gap: 12px; }
.action-btn {
  background: none; border: none; font-size: 13px; color: var(--text-sub); cursor: pointer; padding: 0;
  &:hover { color: var(--primary); }
  &.danger:hover { color: #FF6B6B; }
}
.reply-form { display: flex; gap: 8px; margin-top: 10px; align-items: center; }

.sub-comments { margin-top: 12px; padding: 12px 16px; background: var(--bg); border-radius: 12px; display: flex; flex-direction: column; gap: 12px; }
.sub-comment { display: flex; gap: 10px; }
.sub-avatar { width: 28px; height: 28px; border-radius: 50%; flex-shrink: 0; }
.sub-body { font-size: 13px; line-height: 1.6; }

.sidebar-card {
  background: #fff; border-radius: 20px; padding: 24px; box-shadow: var(--shadow); margin-bottom: 20px;
}
.author-header { display: flex; align-items: center; gap: 14px; }
.author-avatar-lg { width: 56px; height: 56px; border-radius: 50%; border: 3px solid var(--border); }
.author-name-lg { font-size: 16px; font-weight: 700; }
.author-school { font-size: 13px; color: var(--text-sub); }
.sidebar-title { font-size: 16px; font-weight: 700; color: var(--text-main); margin-bottom: 16px; }
.related-list { display: flex; flex-direction: column; gap: 14px; }
.related-item { display: flex; gap: 12px; transition: opacity 0.2s; &:hover { opacity: 0.8; } }
.related-thumb { width: 60px; height: 50px; border-radius: 8px; object-fit: cover; flex-shrink: 0; }
.related-title { font-size: 13px; font-weight: 500; color: var(--text-main); line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.related-meta { display: flex; align-items: center; gap: 4px; font-size: 12px; color: var(--text-muted); margin-top: 4px; }

.loading-page { min-height: 60vh; display: flex; align-items: center; justify-content: center; }
</style>
