<template>
  <div class="article-card" @click="goDetail">
    <div class="card-header">
      <h3 class="card-title">{{ article.title }}</h3>
      <StatusBadge :status="article.status" />
    </div>
    <p class="card-summary">{{ article.summary || '暂无摘要' }}</p>
    <div class="card-meta">
      <span>✍️ {{ article.author?.username || '未知' }}</span>
      <span v-if="article.category">📂 {{ article.category }}</span>
      <span>🕐 {{ formatDate(article.createdAt) }}</span>
    </div>
    <div v-if="article.reviewComment" class="review-comment">
      审核意见：{{ article.reviewComment }}
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import StatusBadge from './StatusBadge.vue'

const props = defineProps({
  article: { type: Object, required: true }
})

const router = useRouter()

function goDetail() {
  router.push(`/articles/${props.article.id}`)
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.article-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: box-shadow 0.2s, transform 0.2s;
  border: 1px solid #eee;
}
.article-card:hover {
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  transform: translateY(-2px);
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}
.card-title {
  font-size: 18px;
  color: #333;
}
.card-summary {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 12px;
}
.card-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #999;
}
.review-comment {
  margin-top: 10px;
  padding: 8px 12px;
  background: #fff7e6;
  border-radius: 4px;
  font-size: 13px;
  color: #fa8c16;
}
</style>
