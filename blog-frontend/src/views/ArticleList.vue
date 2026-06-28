<template>
  <div class="article-list-page">
    <div class="page-header">
      <h2>📄 我的文章</h2>
      <div class="header-actions">
        <select v-model="statusFilter" class="status-filter">
          <option value="">全部文章</option>
          <option value="DRAFT">草稿</option>
          <option value="PENDING_REVIEW">待审核</option>
          <option value="PUBLISHED">已发布</option>
          <option value="ARCHIVED">已归档</option>
        </select>
        <router-link to="/articles/new" class="btn-create">+ 新建文章</router-link>
      </div>
    </div>

    <!-- 业务状态流转说明 -->
    <div class="workflow-hint">
      <p>📌 <strong>文章生命周期：</strong>
        <span class="wf-step draft">草稿</span> →
        <span class="wf-step pending">待审核</span> →
        <span class="wf-step published">已发布</span> →
        <span class="wf-step archived">已归档</span>
      </p>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="filteredArticles.length === 0" class="empty">
      <p>暂无文章</p>
      <router-link to="/articles/new" class="btn-primary">创建第一篇</router-link>
    </div>
    <div v-else class="article-list">
      <div v-for="a in filteredArticles" :key="a.id" class="article-item">
        <div class="item-info" @click="goDetail(a.id)">
          <h3>{{ a.title }}</h3>
          <div class="item-meta">
            <StatusBadge :status="a.status" />
            <span>📂 {{ a.category || '未分类' }}</span>
            <span>🕐 {{ formatDate(a.updatedAt) }}</span>
          </div>
        </div>
        <div class="item-actions">
          <!-- 草稿状态：编辑、提交审核、删除 -->
          <template v-if="a.status === 'DRAFT'">
            <button @click="goEdit(a.id)" class="btn-sm">编辑</button>
            <button @click="doSubmit(a.id)" class="btn-sm btn-warn">提交审核</button>
            <button @click="doDelete(a.id)" class="btn-sm btn-danger">删除</button>
          </template>
          <!-- 待审核状态：编辑 -->
          <template v-else-if="a.status === 'PENDING_REVIEW'">
            <button @click="goEdit(a.id)" class="btn-sm">编辑</button>
            <span class="hint-text">等待管理员审核</span>
          </template>
          <!-- 已发布状态：归档 -->
          <template v-else-if="a.status === 'PUBLISHED'">
            <button @click="doArchive(a.id)" class="btn-sm">归档</button>
          </template>
          <!-- 已归档状态 -->
          <template v-else-if="a.status === 'ARCHIVED'">
            <span class="hint-text">已归档</span>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyArticles, submitForReview, deleteArticle, archiveArticle } from '../api'
import StatusBadge from '../components/StatusBadge.vue'

const router = useRouter()
const articles = ref([])
const loading = ref(true)
const error = ref('')
const statusFilter = ref('')

const filteredArticles = computed(() => {
  if (!statusFilter.value) return articles.value
  return articles.value.filter(a => a.status === statusFilter.value)
})

onMounted(async () => {
  await loadArticles()
})

async function loadArticles() {
  loading.value = true
  try {
    const res = await getMyArticles()
    articles.value = res.data || []
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function goDetail(id) { router.push(`/articles/${id}`) }
function goEdit(id) { router.push(`/articles/${id}/edit`) }

async function doSubmit(id) {
  if (!confirm('确认提交审核？提交后将无法删除。')) return
  try {
    await submitForReview(id)
    alert('已提交审核')
    await loadArticles()
  } catch (e) { alert(e.message) }
}

async function doArchive(id) {
  if (!confirm('确认归档这篇文章？')) return
  try {
    await archiveArticle(id)
    alert('已归档')
    await loadArticles()
  } catch (e) { alert(e.message) }
}

async function doDelete(id) {
  if (!confirm('确认删除？此操作不可撤销。')) return
  try {
    await deleteArticle(id)
    alert('已删除')
    await loadArticles()
  } catch (e) { alert(e.message) }
}

function formatDate(d) {
  return d ? new Date(d).toLocaleDateString('zh-CN') : ''
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { font-size: 22px; color: #333; }
.header-actions { display: flex; gap: 12px; align-items: center; }
.status-filter {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background: #fff;
}
.btn-create {
  padding: 8px 20px;
  background: #409eff;
  color: #fff;
  border-radius: 4px;
  font-size: 14px;
}
.workflow-hint {
  background: #f0f7ff;
  padding: 10px 16px;
  border-radius: 6px;
  margin-bottom: 20px;
  font-size: 13px;
  color: #555;
}
.wf-step { padding: 2px 8px; border-radius: 10px; font-size: 12px; }
.wf-step.draft { background: #f0f0f0; color: #999; }
.wf-step.pending { background: #fff7e6; color: #fa8c16; }
.wf-step.published { background: #f6ffed; color: #52c41a; }
.wf-step.archived { background: #f5f5f5; color: #bbb; }
.article-item {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid #eee;
}
.item-info { flex: 1; cursor: pointer; }
.item-info h3 { font-size: 16px; margin-bottom: 8px; color: #333; }
.item-meta { display: flex; gap: 16px; align-items: center; font-size: 13px; color: #999; }
.item-actions { display: flex; gap: 8px; align-items: center; }
.btn-sm {
  padding: 4px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 13px;
  background: #fff;
}
.btn-warn { color: #fa8c16; border-color: #fa8c16; }
.btn-danger { color: #f56c6c; border-color: #f56c6c; }
.hint-text { font-size: 13px; color: #bbb; }
.loading, .error, .empty { text-align: center; padding: 60px; color: #999; }
.btn-primary { display: inline-block; margin-top: 16px; padding: 8px 20px; background: #409eff; color: #fff; border-radius: 4px; }
</style>
