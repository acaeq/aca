import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi } from '../api'

/**
 * 用户状态管理
 */
export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const token = ref(localStorage.getItem('token') || '')

  /** 是否已登录 */
  const isLoggedIn = computed(() => !!token.value)

  /** 是否是管理员 */
  const isAdmin = computed(() => user.value?.role === 'ROLE_ADMIN')

  /** 用户名 */
  const username = computed(() => user.value?.username || '')

  /** 登录 */
  async function doLogin(credentials) {
    const res = await loginApi(credentials)
    const { token: t, user: u } = res.data
    token.value = t
    user.value = u
    localStorage.setItem('token', t)
    localStorage.setItem('user', JSON.stringify(u))
    return res
  }

  /** 注册 */
  async function doRegister(data) {
    const res = await registerApi(data)
    return res
  }

  /** 登出 */
  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return {
    user, token, isLoggedIn, isAdmin, username,
    doLogin, doRegister, logout
  }
})
