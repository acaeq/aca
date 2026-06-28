<template>
  <div class="home">
    <div class="hero">
      <h1>📝 个人博客系统</h1>
      <p>基于 Spring Boot + Vue.js 的个人博客平台</p>
      <p class="hero-sub">完整的文章生命周期管理：草稿 → 待审核 → 已发布 → 已归档</p>
    </div>

    <div class="section-header">
      <h2>📚 最新文章</h2>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="articles.length === 0" class="empty">
      <p>还没有文章哦～</p>
      <router-link v-if="userStore.isLoggedIn" to="/articles/new" class="btn-primary">写第一篇</router-link>
    </div>
    <div v-else class="article-grid">
      <ArticleCard v-for="a in articles" :key="a.id" :article="a" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getArticles } from '../api'
import { useUserStore } from '../store'
import ArticleCard from '../components/ArticleCard.vue'

const userStore = useUserStore()
const articles = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const res = await getArticles()
    articles.value = res.data || []
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.hero {
  text-align: center;
  padding: 60px 20px 40px;
}
.hero h1 {
  font-size: 36px;
  color: #333;
  margin-bottom: 12px;
}
.hero p {
  color: #666;
  font-size: 16px;
}
.hero-sub {
  margin-top: 8px;
  font-size: 14px;
  color: #999;
}
.section-header {
  margin: 20px 0;
}
.section-header h2 {
  font-size: 22px;
  color: #333;
}
.loading, .error, .empty {
  text-align: center;
  padding: 60px;
  color: #999;
}
.btn-primary {
  display: inline-block;
  margin-top: 16px;
  padding: 10px 24px;
  background: #409eff;
  color: #fff;
  border-radius: 4px;
  font-size: 14px;
}
</style>
