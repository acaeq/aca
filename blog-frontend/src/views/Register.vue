<template>
  <div class="auth-page">
    <div class="auth-card">
      <h2>📝 用户注册</h2>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="form.username" type="text" placeholder="至少3个字符" required />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="form.password" type="password" placeholder="至少6个字符" required />
        </div>
        <div class="form-group">
          <label>邮箱（选填）</label>
          <input v-model="form.email" type="email" placeholder="请输入邮箱" />
        </div>
        <div v-if="error" class="error-msg">{{ error }}</div>
        <div v-if="success" class="success-msg">{{ success }}</div>
        <button type="submit" class="btn-submit" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </form>
      <p class="auth-link">
        已有账号？<router-link to="/login">立即登录</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({ username: '', password: '', email: '' })
const loading = ref(false)
const error = ref('')
const success = ref('')

async function handleRegister() {
  error.value = ""
  success.value = ""
  if (!form.username.trim() || !form.password.trim()) {
    error.value = "用户名和密码不能为空"
    return
  }
  if (form.password.length < 6) {
    error.value = "密码至少需要6个字符"
    return
  }
  loading.value = true
  try {
    await userStore.doRegister({
      username: form.username.trim(),
      password: form.password,
      email: form.email.trim()
    })
    success.value = "注册成功！正在跳转到登录页..."
    setTimeout(() => router.push("/login"), 1500)
  } catch (e) {
    error.value = e.message || "注册失败，请重试"
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page { display: flex; justify-content: center; padding-top: 60px; }
.auth-card {
  background: #fff;
  border-radius: 8px;
  padding: 40px;
  width: 400px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
.auth-card h2 { text-align: center; margin-bottom: 30px; color: #333; }
.form-group { margin-bottom: 20px; }
.form-group label { display: block; margin-bottom: 6px; font-size: 14px; color: #666; }
.form-group input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}
.form-group input:focus { border-color: #409eff; outline: none; }
.error-msg { color: #f56c6c; font-size: 13px; margin-bottom: 12px; }
.success-msg { color: #67c23a; font-size: 13px; margin-bottom: 12px; }
.btn-submit {
  width: 100%;
  padding: 12px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 4px;
  font-size: 16px;
}
.btn-submit:hover { background: #337ecc; }
.btn-submit:disabled { background: #a0cfff; }
.auth-link { text-align: center; margin-top: 20px; font-size: 14px; color: #666; }
.auth-link a { color: #409eff; }
</style>
