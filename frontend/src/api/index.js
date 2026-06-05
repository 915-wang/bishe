import { api } from './request'

export const postApi = {
  list: (params) => api.get('/api/posts', { params }),
  detail: (id) => api.get(`/api/posts/${id}`),
  create: (data) => api.post('/api/posts', data),
  update: (id, data) => api.put(`/api/posts/${id}`, data),
  delete: (id) => api.delete(`/api/posts/${id}`),
  myPosts: (params) => api.get('/api/posts/my', { params })
}

export const commentApi = {
  list: (postId) => api.get(`/api/comments/post/${postId}`),
  myComments: (params) => api.get('/api/comments/my', { params }),
  create: (data) => api.post('/api/comments', data),
  delete: (id) => api.delete(`/api/comments/${id}`)
}

export const categoryApi = {
  list: () => api.get('/api/categories'),
  detail: (id) => api.get(`/api/categories/${id}`)
}

export const notificationApi = {
  list: (params) => api.get('/api/notifications', { params }),
  detail: (id) => api.get(`/api/notifications/${id}`)
}

export const carouselApi = {
  list: () => api.get('/api/carousels')
}

export const userApi = {
  me: () => api.get('/api/user/me'),
  updateProfile: (data) => api.put('/api/user/profile', data),
  changePassword: (data) => api.put('/api/user/password', data),
  getUser: (id) => api.get(`/api/user/${id}`)
}

export const fileApi = {
  upload: (file) => {
    const fd = new FormData()
    fd.append('file', file)
    return api.post('/api/files/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
  }
}

export const statsApi = {
  get: () => api.get('/api/stats')
}

export const adminApi = {
  users: {
    list: (params) => api.get('/api/admin/users', { params }),
    toggleStatus: (id) => api.put(`/api/admin/users/${id}/toggle-status`),
    delete: (id) => api.delete(`/api/admin/users/${id}`)
  },
  posts: {
    list: (params) => api.get('/api/admin/posts', { params }),
    audit: (id, data) => api.put(`/api/admin/posts/${id}/audit`, data),
    toggleTop: (id) => api.put(`/api/admin/posts/${id}/top`),
    delete: (id) => api.delete(`/api/admin/posts/${id}`)
  },
  categories: {
    list: () => api.get('/api/admin/categories'),
    create: (data) => api.post('/api/admin/categories', data),
    update: (id, data) => api.put(`/api/admin/categories/${id}`, data),
    delete: (id) => api.delete(`/api/admin/categories/${id}`),
    toggle: (id) => api.put(`/api/admin/categories/${id}/toggle`)
  },
  notifications: {
    list: (params) => api.get('/api/admin/notifications', { params }),
    create: (data) => api.post('/api/admin/notifications', data),
    update: (id, data) => api.put(`/api/admin/notifications/${id}`, data),
    delete: (id) => api.delete(`/api/admin/notifications/${id}`)
  },
  comments: {
    list: (params) => api.get('/api/admin/comments', { params }),
    hide: (id) => api.put(`/api/admin/comments/${id}/hide`),
    delete: (id) => api.delete(`/api/admin/comments/${id}`)
  },
  sensitiveWords: {
    list: (params) => api.get('/api/admin/sensitive-words', { params }),
    create: (data) => api.post('/api/admin/sensitive-words', data),
    update: (id, data) => api.put(`/api/admin/sensitive-words/${id}`, data),
    delete: (id) => api.delete(`/api/admin/sensitive-words/${id}`),
    toggle: (id) => api.put(`/api/admin/sensitive-words/${id}/toggle`)
  },
  carousels: {
    list: (params) => api.get('/api/admin/carousels', { params }),
    create: (data) => api.post('/api/admin/carousels', data),
    update: (id, data) => api.put(`/api/admin/carousels/${id}`, data),
    delete: (id) => api.delete(`/api/admin/carousels/${id}`),
    toggle: (id) => api.put(`/api/admin/carousels/${id}/toggle`)
  },
  system: {
    getConfig: () => api.get('/api/admin/system/config'),
    saveConfig: (data) => api.post('/api/admin/system/config', data)
  }
}
