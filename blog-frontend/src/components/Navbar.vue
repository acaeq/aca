<template>
  <nav class="navbar">
    <div class="navbar-inner">
      <router-link to="/" class="logo">📝 个人博客</router-link>
      <div class="nav-links">
        <router-link to="/">首页</router-link>
        <template v-if="userStore.isLoggedIn">
          <router-link to="/articles">我的文章</router-link>
          <router-link to="/articles/new">写文章</router-link>
          <template v-if="userStore.isAdmin">
            <router-link to="/admin/review">审核管理</router-link>
            <router-link to="/admin">管理后台</router-link>
          </template>
        </template>
      </div>
      <div class="nav-user">
        <template v-if="userStore.isLoggedIn">
          <span class="user-name">{{ userStore.username }}</span>
          <span class="role-badge" :class="{ admin: userStore.isAdmin }">
            {{ userStore.isAdmin ? '管理员' : '用户' }}
          </span>
          <button @click="handleLogout" class="btn-logout">退出</button>
        </template>
        <template v-else>
          <router-link to="/login" class="btn-login">登录</router-link>
          <router-link to="/register" class="btn-register">注册</router-link>
        </template>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { useUserStore } from '../store'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()

function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>

<style scoped>
.navbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}
.navbar-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.logo {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}
.nav-links {
  display: flex;
  gap: 20px;
}
.nav-links a {
  color: #555;
  font-size: 14px;
  padding: 4px 0;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}
.nav-links a:hover, .nav-links a.router-link-active {
  color: #409eff;
  border-bottom-color: #409eff;
}
.nav-user {
  display: flex;
  align-items: center;
  gap: 10px;
}
.user-name {
  font-size: 14px;
  color: #333;
}
.role-badge {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  background: #e6f7ff;
  color: #1890ff;
}
.role-badge.admin {
  background: #fff7e6;
  color: #fa8c16;
}
.btn-logout {
  border: 1px solid #ddd;
  background: #fff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 13px;
  color: #666;
}
.btn-login, .btn-register {
  font-size: 14px;
  padding: 6px 16px;
  border-radius: 4px;
}
.btn-login {
  color: #409eff;
  border: 1px solid #409eff;
}
.btn-register {
  color: #fff;
  background: #409eff;
}
</style>
