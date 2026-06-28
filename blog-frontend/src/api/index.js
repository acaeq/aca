import axios from 'axios'

// 创建 axios 实例
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器：自动添加 Token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
}, error => Promise.reject(error))

// 响应拦截器：统一处理错误
api.interceptors.response.use(
  response => response.data,
  error => {
    const message = error.response?.data?.message || '请求失败'
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(new Error(message))
  }
)

// ==================== 认证 API ====================

/** 用户注册 */
export function register(data) {
  return api.post('/auth/register', data)
}

/** 用户登录 */
export function login(data) {
  return api.post('/auth/login', data)
}

// ==================== 文章 API ====================

/** 获取公开文章列表 */
export function getArticles(params) {
  return api.get('/articles', { params })
}

/** 获取文章详情 */
export function getArticle(id) {
  return api.get(`/articles/${id}`)
}

/** 创建文章 */
export function createArticle(data) {
  return api.post('/articles', data)
}

/** 编辑文章 */
export function updateArticle(id, data) {
  return api.put(`/articles/${id}`, data)
}

/** 删除文章 */
export function deleteArticle(id) {
  return api.delete(`/articles/${id}`)
}

/** 获取我的文章 */
export function getMyArticles() {
  return api.get('/articles/my')
}

/** 获取我的草稿 */
export function getMyDrafts() {
  return api.get('/articles/my/drafts')
}

/** 提交审核 */
export function submitForReview(id) {
  return api.post(`/articles/${id}/submit`)
}

/** 审核通过 */
export function approveArticle(id) {
  return api.post(`/articles/${id}/approve`)
}

/** 审核驳回 */
export function rejectArticle(id, comment) {
  return api.post(`/articles/${id}/reject`, { comment })
}

/** 归档文章 */
export function archiveArticle(id) {
  return api.post(`/articles/${id}/archive`)
}

/** 重新发布 */
export function republishArticle(id) {
  return api.post(`/articles/${id}/republish`)
}

/** 管理员获取所有文章 */
export function getAllArticles() {
  return api.get('/articles/admin/all')
}

/** 管理员获取待审核文章 */
export function getPendingArticles() {
  return api.get('/articles/admin/pending')
}

export default api
