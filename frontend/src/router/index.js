import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/FrontLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('@/views/front/HomeView.vue') },
      { path: 'posts', name: 'Posts', component: () => import('@/views/front/PostListView.vue') },
      { path: 'posts/:id', name: 'PostDetail', component: () => import('@/views/front/PostDetailView.vue') },
      { path: 'notifications', name: 'Notifications', component: () => import('@/views/front/NotificationListView.vue') },
      { path: 'notifications/:id', name: 'NotificationDetail', component: () => import('@/views/front/NotificationDetailView.vue') },
      { path: 'publish', name: 'Publish', component: () => import('@/views/front/PublishView.vue'), meta: { requiresAuth: true } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/front/ProfileView.vue'), meta: { requiresAuth: true } },
      { path: 'search', name: 'Search', component: () => import('@/views/front/PostListView.vue') }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/front/LoginView.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/front/RegisterView.vue')
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/admin/DashboardView.vue') },
      { path: 'users', name: 'AdminUsers', component: () => import('@/views/admin/UsersView.vue') },
      { path: 'posts', name: 'AdminPosts', component: () => import('@/views/admin/PostsView.vue') },
      { path: 'categories', name: 'AdminCategories', component: () => import('@/views/admin/CategoriesView.vue') },
      { path: 'notifications', name: 'AdminNotifications', component: () => import('@/views/admin/NotificationsView.vue') },
      { path: 'comments', name: 'AdminComments', component: () => import('@/views/admin/CommentsView.vue') },
      { path: 'sensitive-words', name: 'AdminSensitiveWords', component: () => import('@/views/admin/SensitiveWordsView.vue') },
      { path: 'carousels', name: 'AdminCarousels', component: () => import('@/views/admin/CarouselsView.vue') },
      { path: 'system', name: 'AdminSystem', component: () => import('@/views/admin/SystemView.vue') }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  NProgress.start()
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.requiresAdmin && userStore.user?.role !== 1) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
