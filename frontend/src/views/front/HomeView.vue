<template>
  <div class="home-page">
    <!-- Hero区域带粒子背景 -->
    <section class="hero-section">
      <canvas ref="particleCanvas" class="particle-canvas"></canvas>
      <div class="hero-bg-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
      <div class="hero-content page-container">
        <div class="hero-text">
          <div class="hero-badge">大学校园信息共享平台</div>
          <h1 class="hero-title">
            连接校园<br/>
            <span class="text-gradient">共享精彩生活</span>
          </h1>
          <p class="hero-desc">发现身边的精彩，分享你的故事。学习交流、校园活动、失物招领、二手好物，尽在青园。</p>
          <div class="hero-actions">
            <router-link to="/posts">
              <button class="campus-btn primary" style="font-size:16px;padding:14px 36px">探索信息广场</button>
            </router-link>
            <router-link to="/publish" v-if="userStore.isLoggedIn">
              <button class="campus-btn outline" style="font-size:16px;padding:14px 36px">发布信息</button>
            </router-link>
            <router-link to="/register" v-else>
              <button class="campus-btn white" style="font-size:16px;padding:14px 36px">免费注册</button>
            </router-link>
          </div>
          <div class="hero-stats">
            <div class="stat-item" v-for="s in heroStats" :key="s.label">
              <span class="stat-num">{{ s.value }}</span>
              <span class="stat-label">{{ s.label }}</span>
            </div>
          </div>
        </div>
        <div class="hero-illustration">
          <div class="floating-cards">
            <div class="float-card card-1">
              <div class="fc-icon" style="background:#4F7CFF20">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="#4F7CFF"><path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/></svg>
              </div>
              <div>
                <div class="fc-title">学习资料</div>
                <div class="fc-desc">期末复习攻略</div>
              </div>
            </div>
            <div class="float-card card-2">
              <div class="fc-icon" style="background:#FF6B6B20">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#FF6B6B" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
              </div>
              <div>
                <div class="fc-title">校园活动</div>
                <div class="fc-desc">文化节开幕</div>
              </div>
            </div>
            <div class="float-card card-3">
              <div class="fc-icon" style="background:#52C41A20">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#52C41A" stroke-width="2"><circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/></svg>
              </div>
              <div>
                <div class="fc-title">二手好物</div>
                <div class="fc-desc">AirPods Pro</div>
              </div>
            </div>
            <div class="float-card card-4">
              <div class="fc-icon" style="background:#FFB34720">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#FFB347" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
              </div>
              <div>
                <div class="fc-title">失物招领</div>
                <div class="fc-desc">黑色双肩包</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 轮播图 -->
    <section class="carousel-section page-container">
      <div class="swiper-wrap">
        <div class="swiper-container" v-if="carousels.length">
          <div class="swiper-slides" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
            <div v-for="item in carousels" :key="item.id" class="swiper-slide">
              <router-link :to="item.linkUrl || '/posts'">
                <img :src="item.imageUrl" :alt="item.title" class="slide-img" />
                <div class="slide-overlay">
                  <span class="slide-title">{{ item.title }}</span>
                </div>
              </router-link>
            </div>
          </div>
          <div class="slide-dots">
            <button v-for="(_, i) in carousels" :key="i"
              class="dot" :class="{ active: currentSlide === i }"
              @click="currentSlide = i"></button>
          </div>
          <button class="slide-arrow prev" @click="prevSlide">
            <el-icon><ArrowLeft /></el-icon>
          </button>
          <button class="slide-arrow next" @click="nextSlide">
            <el-icon><ArrowRight /></el-icon>
          </button>
        </div>
      </div>
    </section>

    <!-- 分类导航 -->
    <section class="categories-section page-container">
      <div class="section-header">
        <h2 class="section-title">信息分类</h2>
        <p class="section-sub">发现你感兴趣的内容</p>
      </div>
      <div class="categories-grid">
        <router-link
          v-for="cat in categories"
          :key="cat.id"
          :to="`/posts?category=${cat.id}`"
          class="category-card"
          :style="{ '--cat-color': cat.color }"
        >
          <div class="cat-icon-wrap">
            <div class="cat-icon" :style="{ background: cat.color + '20', color: cat.color }">
              <component :is="catIconMap[cat.icon] || 'Document'" style="font-size:28px" />
            </div>
          </div>
          <div class="cat-info">
            <div class="cat-name">{{ cat.name }}</div>
            <div class="cat-count">{{ cat.postCount }} 条信息</div>
          </div>
          <div class="cat-desc">{{ cat.description }}</div>
          <div class="cat-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </router-link>
      </div>
    </section>

    <!-- 最新信息 -->
    <section class="latest-posts page-container">
      <div class="section-header">
        <h2 class="section-title">最新动态</h2>
        <router-link to="/posts" class="view-all">查看全部 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div class="posts-grid" v-loading="postsLoading">
        <PostCard v-for="post in latestPosts" :key="post.id" :post="post" />
      </div>
    </section>

    <!-- 热门帖子 -->
    <section class="hot-posts page-container">
      <div class="section-header">
        <h2 class="section-title">热门推荐</h2>
        <router-link to="/posts?orderBy=views" class="view-all">更多热门 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div class="posts-grid">
        <PostCard v-for="post in hotPosts" :key="post.id" :post="post" />
      </div>
    </section>

    <!-- 通知公告 -->
    <section class="notifications-section page-container">
      <div class="section-header">
        <h2 class="section-title">通知公告</h2>
        <router-link to="/notifications" class="view-all">全部公告 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div class="notifications-list">
        <router-link
          v-for="n in notifications"
          :key="n.id"
          :to="`/notifications/${n.id}`"
          class="notification-item"
        >
          <div class="notif-type-tag" :class="`type-${n.type}`">
            {{ ['普通', '重要', '活动'][n.type] }}
          </div>
          <div class="notif-title">{{ n.title }}</div>
          <div class="notif-meta">
            <el-icon><Clock /></el-icon>
            {{ formatDate(n.createdAt) }}
          </div>
        </router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { carouselApi, categoryApi, postApi, notificationApi, statsApi } from '@/api'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'
import PostCard from '@/components/PostCard.vue'

const userStore = useUserStore()
const carousels = ref([])
const categories = ref([])
const latestPosts = ref([])
const hotPosts = ref([])
const notifications = ref([])
const postsLoading = ref(true)
const currentSlide = ref(0)
const particleCanvas = ref(null)

const heroStats = ref([
  { value: '2000+', label: '注册用户' },
  { value: '500+', label: '信息发布' },
  { value: '6', label: '信息分类' },
  { value: '10000+', label: '总浏览量' }
])

const catIconMap = {
  book: 'Reading',
  calendar: 'Calendar',
  search: 'Search',
  'shopping-cart': 'ShoppingCart',
  briefcase: 'Briefcase',
  home: 'HomeFilled'
}

let slideTimer = null
let animFrame = null

function nextSlide() {
  currentSlide.value = (currentSlide.value + 1) % carousels.value.length
}
function prevSlide() {
  currentSlide.value = (currentSlide.value - 1 + carousels.value.length) % carousels.value.length
}

function formatDate(d) {
  return dayjs(d).format('YYYY-MM-DD')
}

function initParticles() {
  const canvas = particleCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  canvas.width = canvas.offsetWidth
  canvas.height = canvas.offsetHeight

  const particles = Array.from({ length: 60 }, () => ({
    x: Math.random() * canvas.width,
    y: Math.random() * canvas.height,
    r: Math.random() * 3 + 1,
    dx: (Math.random() - 0.5) * 0.5,
    dy: (Math.random() - 0.5) * 0.5,
    alpha: Math.random() * 0.5 + 0.1
  }))

  function draw() {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    particles.forEach(p => {
      ctx.beginPath()
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
      ctx.fillStyle = `rgba(255,255,255,${p.alpha})`
      ctx.fill()
      p.x += p.dx
      p.y += p.dy
      if (p.x < 0 || p.x > canvas.width) p.dx *= -1
      if (p.y < 0 || p.y > canvas.height) p.dy *= -1
    })
    animFrame = requestAnimationFrame(draw)
  }
  draw()
}

onMounted(async () => {
  try {
    const [carRes, catRes, postsRes, hotRes, notifRes] = await Promise.all([
      carouselApi.list(),
      categoryApi.list(),
      postApi.list({ page: 1, size: 6, orderBy: 'time' }),
      postApi.list({ page: 1, size: 4, orderBy: 'views' }),
      notificationApi.list({ page: 1, size: 5 })
    ])
    carousels.value = carRes.data.data || []
    categories.value = catRes.data.data || []
    latestPosts.value = postsRes.data.data?.records || []
    hotPosts.value = hotRes.data.data?.records || []
    notifications.value = notifRes.data.data || []
  } finally {
    postsLoading.value = false
  }

  slideTimer = setInterval(nextSlide, 4000)
  initParticles()
})

onUnmounted(() => {
  if (slideTimer) clearInterval(slideTimer)
  if (animFrame) cancelAnimationFrame(animFrame)
})
</script>

<style lang="scss" scoped>
.home-page { overflow: hidden; }

.hero-section {
  min-height: 680px;
  background: var(--gradient-hero);
  background-size: 200% 200%;
  animation: gradientBG 8s ease infinite;
  position: relative;
  display: flex;
  align-items: center;
  overflow: hidden;
}

.particle-canvas {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.hero-bg-shapes {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
  &.shape-1 { width: 400px; height: 400px; background: #4F7CFF; top: -100px; right: 10%; animation: float 6s ease-in-out infinite; }
  &.shape-2 { width: 300px; height: 300px; background: #7B4FFF; bottom: -50px; right: 20%; animation: float 8s ease-in-out infinite reverse; }
  &.shape-3 { width: 200px; height: 200px; background: #FF6B6B; top: 30%; left: 5%; animation: float 5s ease-in-out infinite; }
}

.hero-content {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 60px;
  align-items: center;
  padding-top: 80px;
  padding-bottom: 80px;
}

.hero-text { color: #fff; }

.hero-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 18px;
  background: rgba(255,255,255,0.15);
  border: 1px solid rgba(255,255,255,0.3);
  border-radius: 50px;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 24px;
  backdrop-filter: blur(8px);
}

.hero-title {
  font-size: 56px;
  font-weight: 900;
  line-height: 1.15;
  margin-bottom: 20px;
  letter-spacing: -1px;
  .text-gradient {
    background: linear-gradient(90deg, #FFD166, #FF6B6B);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.hero-desc {
  font-size: 17px;
  line-height: 1.7;
  opacity: 0.85;
  margin-bottom: 36px;
  max-width: 480px;
}

.hero-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.hero-stats {
  display: flex;
  gap: 36px;
  .stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    .stat-num { font-size: 26px; font-weight: 900; color: #FFD166; }
    .stat-label { font-size: 13px; opacity: 0.7; }
  }
}

.hero-illustration {
  position: relative;
  height: 380px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.floating-cards {
  position: relative;
  width: 100%;
  height: 100%;
}

.float-card {
  position: absolute;
  background: rgba(255,255,255,0.12);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255,255,255,0.2);
  border-radius: 16px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  color: #fff;
  min-width: 200px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.2);
  .fc-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
  .fc-title { font-size: 14px; font-weight: 700; }
  .fc-desc { font-size: 12px; opacity: 0.7; }
  &.card-1 { top: 10%; left: 0%; animation: float 5s ease-in-out infinite; }
  &.card-2 { top: 35%; right: 0%; animation: float 6s ease-in-out 1s infinite; }
  &.card-3 { bottom: 15%; left: 5%; animation: float 7s ease-in-out 0.5s infinite; }
  &.card-4 { bottom: 35%; right: 5%; animation: float 4.5s ease-in-out 1.5s infinite; }
}

.carousel-section {
  padding: 40px 0;
}

.swiper-wrap {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: var(--shadow-lg);
}

.swiper-container {
  position: relative;
  overflow: hidden;
  border-radius: 20px;
  height: 340px;
}

.swiper-slides {
  display: flex;
  height: 100%;
  transition: transform 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.swiper-slide {
  min-width: 100%;
  position: relative;
  a { display: block; height: 100%; }
}

.slide-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.slide-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 40px 30px 24px;
  background: linear-gradient(transparent, rgba(0,0,0,0.7));
  .slide-title { color: #fff; font-size: 22px; font-weight: 700; }
}

.slide-dots {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  border: none;
  background: rgba(255,255,255,0.5);
  cursor: pointer;
  transition: all 0.3s;
  &.active { background: #fff; width: 24px; border-radius: 4px; }
}

.slide-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255,255,255,0.3);
  color: #fff;
  font-size: 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  &:hover { background: rgba(255,255,255,0.35); }
  &.prev { left: 16px; }
  &.next { right: 16px; }
}

.categories-section, .latest-posts, .hot-posts, .notifications-section {
  padding: 60px 0;
}

.section-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 36px;
  .view-all {
    display: flex;
    align-items: center;
    gap: 4px;
    color: var(--primary);
    font-size: 14px;
    font-weight: 600;
    transition: gap 0.2s;
    &:hover { gap: 8px; }
  }
  .section-sub { color: var(--text-sub); font-size: 15px; margin-top: 4px; }
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.category-card {
  background: #fff;
  border-radius: 20px;
  padding: 28px;
  display: flex;
  align-items: center;
  gap: 18px;
  border: 2px solid transparent;
  box-shadow: var(--shadow);
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background: var(--cat-color);
    opacity: 0;
    transition: opacity 0.3s;
  }

  &:hover {
    border-color: var(--cat-color);
    transform: translateY(-4px);
    box-shadow: 0 12px 36px rgba(0,0,0,0.12);
    &::before { opacity: 0.04; }
    .cat-arrow { opacity: 1; transform: translateX(0); }
  }

  .cat-icon-wrap { flex-shrink: 0; }
  .cat-icon {
    width: 56px;
    height: 56px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .cat-info { flex: 1; }
  .cat-name { font-size: 17px; font-weight: 700; color: var(--text-main); }
  .cat-count { font-size: 13px; color: var(--text-sub); margin-top: 2px; }
  .cat-desc { font-size: 13px; color: var(--text-muted); display: none; }
  .cat-arrow {
    opacity: 0;
    transform: translateX(-6px);
    color: var(--cat-color);
    transition: all 0.3s;
    font-size: 18px;
  }
}

.posts-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  background: #fff;
  border-radius: 20px;
  padding: 8px;
  box-shadow: var(--shadow);
}

.notification-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border-radius: 14px;
  transition: all 0.2s;
  &:hover { background: var(--bg); }

  .notif-type-tag {
    flex-shrink: 0;
    padding: 4px 12px;
    border-radius: 50px;
    font-size: 12px;
    font-weight: 700;
    &.type-0 { background: #E8F4FD; color: #4F7CFF; }
    &.type-1 { background: #FFF0F0; color: #FF6B6B; }
    &.type-2 { background: #FFF6E8; color: #FFB347; }
  }

  .notif-title {
    flex: 1;
    font-size: 15px;
    font-weight: 500;
    color: var(--text-main);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .notif-meta {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: var(--text-muted);
    flex-shrink: 0;
  }
}
</style>
