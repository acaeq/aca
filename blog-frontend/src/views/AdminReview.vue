<template>
  <div class="admin-review">
    <h2>📋 审核管理</h2>
    <p class="review-desc">管理员审核待发布文章（待审核 → 已发布 或 驳回至草稿）</p>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="articles.length === 0" class="empty">暂无待审核文章 🎉</div>
    <div v-else>
      <div v-for="a in articles" :key="a.id" class="review-item">
        <div class="review-info">
          <h3>{{ a.title }}</h3>
          <div class="review-meta">
            <span>✍️ {{ a.author?.username }}</span>
            <span>📂 {{ a.category || '未分类' }}</span>
            <span>🕐 {{ formatDate(a.updatedAt) }}</span>
          </div>
          <p class="review-summary">{{ a.summary || '暂无摘要' }}</p>
        </div>
        <div class="review-actions">
          <button @click="handleApprove(a.id)" class="btn-approve">✅ 通过</button>
          <button @click="openReject(a.id)" class="btn-reject">❌ 驳回</button>
          <button @click="goDetail(a.id)" class="btn-view">查看详情</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPendingArticles, approveArticle, rejectArticle } from '../api'

const router = useRouter()
const articles = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  await loadArticles()
})

async function loadArticles() {
  loading.value = true
  try {
    const res = await getPendingArticles()
    articles.value = res.data || []
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function handleApprove(id) {
  if (!confirm('确认审核通过并发布这篇文章？')) return
  try {
    await approveArticle(id)
    alert('审核通过，文章已发布')
    await loadArticles()
  } catch (e) { alert(e.message) }
}

function openReject(id) {
  const comment = prompt('请输入驳回原因：')
  if (comment === null) return
  handleReject(id, comment)
}

async function handleReject(id, comment) {
  try {
    await rejectArticle(id, comment)
    alert('已驳回')
    await loadArticles()
  } catch (e) { alert(e.message) }
}

function goDetail(id) { router.push(`/articles/${id}`) }
function formatDate(d) { return d ? new Date(d).toLocaleDateString('zh-CN') : '' }
</script>

<style scoped>
.admin-review h2 { font-size: 22px; margin-bottom: 8px; }
.review-desc { color: #888; font-size: 14px; margin-bottom: 24px; }
.review-item {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 12px;
  border: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.review-info { flex: 1; }
.review-info h3 { font-size: 18px; color: #333; margin-bottom: 8px; }
.review-meta { display: flex; gap: 16px; font-size: 13px; color: #999; margin-bottom: 8px; }
.review-summary { color: #666; font-size: 14px; line-height: 1.6; }
.review-actions { display: flex; gap: 8px; margin-left: 20px; }
.btn-approve, .btn-reject, .btn-view {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
}
.btn-approve { background: #f6ffed; color: #52c41a; border: 1px solid #b7eb8f; }
.btn-reject { background: #fff2f0; color: #f56c6c; border: 1px solid #ffccc7; }
.btn-view { background: #f5f5f5; color: #666; border: 1px solid #ddd; }
.loading, .error, .empty { text-align: center; padding: 60px; color: #999; font-size: 16px; }
</style>
