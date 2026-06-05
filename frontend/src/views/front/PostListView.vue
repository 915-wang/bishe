<template>
  <div class="post-list-page">
    <!-- 页头 -->
    <div class="list-header">
      <div class="header-bg"></div>
      <div class="page-container header-content">
        <h1 class="page-title">信息广场</h1>
        <p class="page-sub">发现校园中的精彩信息，与同学共享美好生活</p>
      </div>
    </div>

    <div class="page-container list-body">
      <!-- 过滤栏 -->
      <div class="filter-bar">
        <div class="filter-left">
          <div class="category-tabs">
            <button class="cat-tab" :class="{ active: !activeCategory }" @click="setCategory(null)">
              全部
            </button>
            <button
              v-for="cat in categories"
              :key="cat.id"
              class="cat-tab"
              :class="{ active: activeCategory === cat.id }"
              :style="activeCategory === cat.id ? { background: cat.color, color: '#fff', borderColor: cat.color } : {}"
              @click="setCategory(cat.id)"
            >
              {{ cat.name }}
            </button>
          </div>
        </div>
        <div class="filter-right">
          <el-input
            v-model="keyword"
            placeholder="搜索关键词..."
            size="default"
            clearable
            @keyup.enter="doSearch"
            style="width:220px"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <div class="order-tabs">
            <button class="order-tab" :class="{ active: orderBy === 'time' }" @click="setOrder('time')">最新</button>
            <button class="order-tab" :class="{ active: orderBy === 'views' }" @click="setOrder('views')">最热</button>
          </div>
          <router-link to="/publish">
            <el-button type="primary" :icon="Plus">发布信息</el-button>
          </router-link>
        </div>
      </div>

      <!-- 信息列表 -->
      <div class="content-area">
        <div class="posts-grid" v-loading="loading">
          <PostCard v-for="post in posts" :key="post.id" :post="post" />
          <div v-if="!loading && posts.length === 0" class="empty-state">
            <el-empty description="暂无相关信息" />
            <router-link to="/publish">
              <el-button type="primary">发布第一条信息</el-button>
            </router-link>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination-wrap" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            background
            @current-change="loadPosts"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { postApi, categoryApi } from '@/api'
import PostCard from '@/components/PostCard.vue'
import { Plus } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const posts = ref([])
const categories = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const activeCategory = ref(null)
const keyword = ref('')
const orderBy = ref('time')

async function loadPosts() {
  loading.value = true
  try {
    const res = await postApi.list({
      page: currentPage.value,
      size: pageSize.value,
      categoryId: activeCategory.value,
      keyword: keyword.value || undefined,
      orderBy: orderBy.value
    })
    posts.value = res.data.data?.records || []
    total.value = res.data.data?.total || 0
  } finally {
    loading.value = false
  }
}

function setCategory(id) {
  activeCategory.value = id
  currentPage.value = 1
  router.replace({ query: { ...route.query, category: id || undefined } })
  loadPosts()
}

function setOrder(o) {
  orderBy.value = o
  currentPage.value = 1
  loadPosts()
}

function doSearch() {
  currentPage.value = 1
  loadPosts()
}

onMounted(async () => {
  const catRes = await categoryApi.list()
  categories.value = catRes.data.data || []

  if (route.query.category) activeCategory.value = Number(route.query.category)
  if (route.query.keyword) keyword.value = route.query.keyword
  await loadPosts()
})

watch(() => route.query.category, val => {
  activeCategory.value = val ? Number(val) : null
  loadPosts()
})
watch(() => route.query.keyword, val => {
  keyword.value = val || ''
  loadPosts()
})
</script>

<style lang="scss" scoped>
.list-header {
  position: relative;
  padding: 60px 0 40px;
  background: var(--gradient-hero);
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
.header-content { position: relative; z-index: 1; color: #fff; }
.page-title { font-size: 40px; font-weight: 900; margin-bottom: 10px; }
.page-sub { font-size: 16px; opacity: 0.8; }

.list-body { padding: 32px 0 60px; }

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background: #fff;
  border-radius: 16px;
  padding: 16px 20px;
  margin-bottom: 28px;
  box-shadow: var(--shadow);
  flex-wrap: wrap;
}

.filter-left { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.filter-right { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }

.category-tabs, .order-tabs { display: flex; gap: 8px; flex-wrap: wrap; }

.cat-tab {
  padding: 7px 16px;
  border-radius: 50px;
  border: 1.5px solid var(--border);
  background: transparent;
  color: var(--text-sub);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  &:hover { border-color: var(--primary); color: var(--primary); }
  &.active { background: var(--primary); color: #fff; border-color: var(--primary); }
}

.order-tab {
  padding: 7px 16px;
  border-radius: 8px;
  border: 1.5px solid var(--border);
  background: transparent;
  color: var(--text-sub);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  &:hover { border-color: var(--primary); color: var(--primary); }
  &.active { background: rgba(79, 124, 255, 0.1); color: var(--primary); border-color: var(--primary); font-weight: 700; }
}

.posts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  min-height: 300px;
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding-top: 40px;
}
</style>
