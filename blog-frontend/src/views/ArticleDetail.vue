<template>
  <div class="article-detail-page">
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="article" class="article-detail">
      <div class="article-header">
        <h1>{{ article.title }}</h1>
        <div class="header-meta">
          <StatusBadge :status="article.status" />
          <span>✍️ {{ article.author?.username }}</span>
          <span>📂 {{ article.category || '未分类' }}</span>
          <span>🕐 {{ formatDate(article.createdAt) }}</span>
          <span v-if="article.publishedAt">📅 发布: {{ formatDate(article.publishedAt) }}</span>
        </div>
      </div>

      <div v-if="article.summary" class="article-summary">
        {{ article.summary }}
      </div>

      <div class="article-content" v-html="renderedContent"></div>

      <!-- 审核意见 -->
      <div v-if="article.reviewComment" class="review-comment-box">
        <strong>审核意见：</strong>{{ article.reviewComment }}
      </div>

      <!-- 操作按钮 - 根据角色和状态显示不同操作 -->
      <div class="article-actions">
        <!-- 作者操作 -->
        <template v-if="isAuthor">
          <template v-if="article.status === 'DRAFT'">
            <router-link :to="`/articles/${article.id}/edit`" class="btn-action">编辑</router-link>
            <button @click="doSubmit" class="btn-action btn-warn">提交审核</button>
            <button @click="doDelete" class="btn-action btn-danger">删除</button>
          </template>
          <template v-else-if="article.status === 'PENDING_REVIEW'">
            <router-link :to="`/articles/${article.id}/edit`" class="btn-action">编辑</router-link>
          </template>
          <template v-else-if="article.status === 'PUBLISHED'">
            <button @click="doArchive" class="btn-action">归档</button>
          </template>
        </template>

        <!-- 管理员操作 -->
        <template v-if="userStore.isAdmin">
          <template v-if="article.status === 'PENDING_REVIEW'">
            <button @click="doApprove" class="btn-action btn-success">审核通过</button>
            <button @click="showReject = true" class="btn-action btn-warn">驳回</button>
          </template>
          <template v-if="article.status === 'ARCHIVED'">
            <button @click="doRepublish" class="btn-action">重新发布</button>
          </template>
        </template>

        <button @click="router.back()" class="btn-action btn-secondary">返回</button>
      </div>

      <!-- 驳回输入框 -->
      <div v-if="showReject" class="reject-form">
        <textarea v-model="rejectComment" placeholder="请输入驳回原因..." rows="3"></textarea>
        <div class="reject-actions">
          <button @click="doReject" class="btn-action btn-warn">确认驳回</button>
          <button @click="showReject = false" class="btn-action btn-secondary">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getArticle, submitForReview, deleteArticle, approveArticle, rejectArticle, archiveArticle, republishArticle } from '../api'
import { useUserStore } from '../store'
import StatusBadge from '../components/StatusBadge.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const article = ref(null)
const loading = ref(true)
const error = ref('')
const showReject = ref(false)
const rejectComment = ref('')

const isAuthor = computed(() =>
  userStore.user && article.value && userStore.user.id === article.value.author?.id
)

const renderedContent = computed(() => {
  if (!article.value?.content) return ''
  // 简单的 Markdown 渲染：支持标题、代码块、段落
  return article.value.content
    .replace(/### (.+)/g, '<h4>$1</h4>')
    .replace(/## (.+)/g, '<h3>$1</h3>')
    .replace(/```([\s\S]*?)```/g, '<pre><code>$1</code></pre>')
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n/g, '<br>')
    .replace(/^/, '<p>')
    .replace(/$/, '</p>')
})

onMounted(async () => {
  try {
    const res = await getArticle(route.params.id)
    article.value = res.data
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

async function doSubmit() {
  if (!confirm('确认提交审核？')) return
  try { await submitForReview(article.value.id); alert('已提交审核'); await refresh() }
  catch (e) { alert(e.message) }
}

async function doDelete() {
  if (!confirm('确认删除？')) return
  try { await deleteArticle(article.value.id); router.push('/articles') }
  catch (e) { alert(e.message) }
}

async function doApprove() {
  try { await approveArticle(article.value.id); alert('审核通过，文章已发布'); await refresh() }
  catch (e) { alert(e.message) }
}

async function doReject() {
  try {
    await rejectArticle(article.value.id, rejectComment.value)
    alert('已驳回')
    showReject.value = false
    await refresh()
  } catch (e) { alert(e.message) }
}

async function doArchive() {
  if (!confirm('确认归档？')) return
  try { await archiveArticle(article.value.id); alert('已归档'); await refresh() }
  catch (e) { alert(e.message) }
}

async function doRepublish() {
  try { await republishArticle(article.value.id); alert('已重新发布'); await refresh() }
  catch (e) { alert(e.message) }
}

async function refresh() {
  const res = await getArticle(route.params.id)
  article.value = res.data
}

function formatDate(d) {
  return d ? new Date(d).toLocaleDateString('zh-CN') : ''
}
</script>

<style scoped>
.article-detail { max-width: 800px; margin: 0 auto; }
.article-header { margin-bottom: 24px; }
.article-header h1 { font-size: 28px; color: #333; margin-bottom: 12px; }
.header-meta { display: flex; gap: 16px; align-items: center; font-size: 14px; color: #999; }
.article-summary {
  padding: 16px 20px;
  background: #f7f9fc;
  border-left: 4px solid #409eff;
  margin-bottom: 24px;
  color: #555;
  font-size: 14px;
  border-radius: 4px;
}
.article-content {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  line-height: 1.8;
  font-size: 16px;
  color: #333;
}
.article-content :deep(h3) { margin: 24px 0 12px; font-size: 20px; }
.article-content :deep(h4) { margin: 16px 0 8px; font-size: 18px; }
.article-content :deep(pre) { background: #f5f5f5; padding: 16px; border-radius: 4px; overflow-x: auto; margin: 12px 0; }
.article-content :deep(code) { font-family: Consolas, monospace; font-size: 14px; }
.review-comment-box {
  margin-top: 20px;
  padding: 12px 16px;
  background: #fff7e6;
  border-radius: 4px;
  font-size: 14px;
  color: #fa8c16;
  border: 1px solid #ffe4bf;
}
.article-actions {
  margin-top: 30px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.btn-action {
  padding: 8px 20px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background: #fff;
  color: #555;
  cursor: pointer;
  text-decoration: none;
  display: inline-block;
}
.btn-warn { color: #fa8c16; border-color: #fa8c16; }
.btn-success { color: #52c41a; border-color: #52c41a; }
.btn-danger { color: #f56c6c; border-color: #f56c6c; }
.btn-secondary { color: #999; }
.reject-form { margin-top: 16px; }
.reject-form textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-family: inherit;
}
.reject-actions { margin-top: 10px; display: flex; gap: 10px; }
.loading, .error { text-align: center; padding: 60px; color: #999; }
</style>
