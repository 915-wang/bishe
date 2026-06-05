<template>
  <router-link :to="`/posts/${post.id}`" class="post-card">
    <div class="card-image" v-if="post.coverImage">
      <img :src="post.coverImage" :alt="post.title" loading="lazy" />
      <div class="card-category-tag" :style="{ background: post.categoryColor, color: '#fff' }">
        {{ post.categoryName }}
      </div>
    </div>
    <div class="card-image placeholder" v-else>
      <div class="placeholder-inner" :style="{ background: post.categoryColor + '15' }">
        <component :is="iconMap[post.categoryIcon] || 'Document'" :style="{ color: post.categoryColor, fontSize: '40px' }" />
      </div>
      <div class="card-category-tag" :style="{ background: post.categoryColor, color: '#fff' }">
        {{ post.categoryName }}
      </div>
    </div>

    <div class="card-body">
      <h3 class="card-title">{{ post.title }}</h3>
      <p class="card-excerpt">{{ excerpt(post.content) }}</p>

      <div class="card-price" v-if="post.price">
        <span class="price-label">价格</span>
        <span class="price-val">¥{{ post.price }}</span>
      </div>

      <div class="card-footer">
        <div class="card-author">
          <img :src="post.userAvatar || defaultAvatar" class="author-avatar" />
          <span class="author-name">{{ post.userNickname }}</span>
        </div>
        <div class="card-meta">
          <span class="meta-item">
            <el-icon><View /></el-icon>
            {{ post.viewCount }}
          </span>
          <span class="meta-item">
            <el-icon><ChatDotRound /></el-icon>
            {{ post.commentCount }}
          </span>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            {{ timeAgo(post.createdAt) }}
          </span>
        </div>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const props = defineProps({ post: Object })
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const iconMap = {
  book: 'Reading', calendar: 'Calendar', search: 'Search',
  'shopping-cart': 'ShoppingCart', briefcase: 'Briefcase', home: 'HomeFilled'
}

function excerpt(text) {
  return text ? text.replace(/\n/g, ' ').slice(0, 80) + (text.length > 80 ? '...' : '') : ''
}
function timeAgo(d) {
  return d ? dayjs(d).fromNow() : ''
}
</script>

<style lang="scss" scoped>
.post-card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  border: 1px solid var(--border);
  box-shadow: var(--shadow);
  transition: all 0.3s ease;
  cursor: pointer;

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 16px 48px rgba(79, 124, 255, 0.16);
    border-color: rgba(79, 124, 255, 0.3);
    .card-image img { transform: scale(1.05); }
  }
}

.card-image {
  position: relative;
  height: 180px;
  overflow: hidden;
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.5s ease;
  }
  &.placeholder {
    background: var(--bg);
    .placeholder-inner {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}

.card-category-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 12px;
  border-radius: 50px;
  font-size: 12px;
  font-weight: 700;
}

.card-body {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-main);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-excerpt {
  font-size: 13px;
  color: var(--text-sub);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-price {
  display: flex;
  align-items: center;
  gap: 6px;
  .price-label { font-size: 12px; color: var(--text-muted); }
  .price-val { font-size: 18px; font-weight: 800; color: #FF6B6B; }
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid var(--border);
}

.card-author {
  display: flex;
  align-items: center;
  gap: 8px;
  .author-avatar {
    width: 26px;
    height: 26px;
    border-radius: 50%;
    border: 1px solid var(--border);
  }
  .author-name {
    font-size: 13px;
    color: var(--text-sub);
    font-weight: 500;
    max-width: 70px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  .meta-item {
    display: flex;
    align-items: center;
    gap: 3px;
    font-size: 12px;
    color: var(--text-muted);
  }
}
</style>
