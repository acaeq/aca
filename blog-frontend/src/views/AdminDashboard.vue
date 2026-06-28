<template>
  <div class="admin-dashboard">
    <h2>🛡️ 管理后台</h2>
    <p class="dashboard-desc">管理员可以看到所有用户的所有文章（含所有状态）</p>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-num">{{ articles.length }}</span>
        <span class="stat-label">总文章数</span>
      </div>
      <div class="stat-item draft">
        <span class="stat-num">{{ countByStatus('DRAFT') }}</span>
        <span class="stat-label">草稿</span>
      </div>
      <div class="stat-item pending">
        <span class="stat-num">{{ countByStatus('PENDING_REVIEW') }}</span>
        <span class="stat-label">待审核</span>
      </div>
      <div class="stat-item published">
        <span class="stat-num">{{ countByStatus('PUBLISHED') }}</span>
        <span class="stat-label">已发布</span>
      </div>
      <div class="stat-item archived">
        <span class="stat-num">{{ countByStatus('ARCHIVED') }}</span>
        <span class="stat-label">已归档</span>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else>
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>标题</th>
            <th>作者</th>
            <th>状态</th>
            <th>分类</th>
            <th>更新时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="a in articles" :key="a.id">
            <td>{{ a.id }}</td>
            <td class="title-cell" @click="goDetail(a.id)">{{ a.title }}</td>
            <td>{{ a.author?.username }}</td>
            <td><StatusBadge :status="a.status" /></td>
            <td>{{ a.category || '-' }}</td>
            <td>{{ formatDate(a.updatedAt) }}</td>
            <td class="action-cell">
              <button @click="goDetail(a.id)" class="btn-sm">查看</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAllArticles } from '../api'
import StatusBadge from '../components/StatusBadge.vue'

const router = useRouter()
const articles = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const res = await getAllArticles()
    articles.value = res.data || []
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

function countByStatus(status) {
  return articles.value.filter(a => a.status === status).length
}

function goDetail(id) { router.push(`/articles/${id}`) }
function formatDate(d) { return d ? new Date(d).toLocaleDateString('zh-CN') : '' }
</script>

<style scoped>
.admin-dashboard h2 { font-size: 22px; margin-bottom: 8px; }
.dashboard-desc { color: #888; font-size: 14px; margin-bottom: 20px; }
.stats-bar { display: flex; gap: 16px; margin-bottom: 24px; }
.stat-item {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  box-shadow: 0 2px 6px rgba(0,0,0,0.06);
}
.stat-num { font-size: 28px; font-weight: bold; display: block; color: #409eff; }
.stat-label { font-size: 13px; color: #888; margin-top: 4px; }
.stat-item.draft .stat-num { color: #999; }
.stat-item.pending .stat-num { color: #fa8c16; }
.stat-item.published .stat-num { color: #52c41a; }
.stat-item.archived .stat-num { color: #bbb; }
.data-table {
  width: 100%;
  border-collapse: collapse;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 6px rgba(0,0,0,0.06);
}
.data-table th, .data-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
}
.data-table th { background: #fafafa; color: #666; font-weight: 500; }
.title-cell { color: #409eff; cursor: pointer; }
.title-cell:hover { text-decoration: underline; }
.action-cell .btn-sm { padding: 4px 12px; border: 1px solid #ddd; border-radius: 4px; background: #fff; font-size: 13px; }
.loading, .error { text-align: center; padding: 40px; color: #999; }
</style>
