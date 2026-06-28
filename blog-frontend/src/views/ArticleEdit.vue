<template>
  <div class="article-edit-page">
    <div class="page-header">
      <h2>{{ isEdit ? '✏️ 编辑文章' : '✍️ 新建文章' }}</h2>
      <button @click="router.back()" class="btn-back">← 返回</button>
    </div>

    <form @submit.prevent="handleSubmit" class="article-form">
      <div class="form-group">
        <label>文章标题 *</label>
        <input v-model="form.title" type="text" placeholder="请输入文章标题" required maxlength="200" />
      </div>
      <div class="form-group">
        <label>分类</label>
        <input v-model="form.category" type="text" placeholder="例如：技术、生活、游记..." maxlength="50" />
      </div>
      <div class="form-group">
        <label>摘要</label>
        <textarea v-model="form.summary" rows="2" placeholder="简要描述文章内容..." maxlength="500" />
      </div>
      <div class="form-group">
        <label>正文内容 *</label>
        <textarea v-model="form.content" rows="15" placeholder="请输入文章正文..." required />
      </div>
      <div class="form-actions">
        <button type="button" @click="handleSaveDraft" class="btn-secondary" :disabled="saving">保存草稿</button>
        <button type="submit" class="btn-primary" :disabled="saving">{{ saving ? '保存中...' : (isEdit ? '更新文章' : '创建文章') }}</button>
        <button v-if="isEdit" type="button" @click="handleSubmitAndSubmit" class="btn-warn" :disabled="saving">保存并提交审核</button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createArticle, updateArticle, getArticle, submitForReview } from '../api'

const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)
const saving = ref(false)

const form = reactive({
  title: '',
  category: '',
  summary: '',
  content: ''
})

// 将表单数据转为普通对象
function getFormData() {
  return {
    title: form.title,
    category: form.category,
    summary: form.summary,
    content: form.content
  }
}

// 重置表单
function resetForm() {
  form.title = ''
  form.category = ''
  form.summary = ''
  form.content = ''
}

// 加载文章数据
async function loadArticle(id) {
  try {
    const res = await getArticle(id)
    const a = res.data
    if (!a) throw new Error('文章数据为空')
    form.title = a.title || ''
    form.category = a.category || ''
    form.summary = a.summary || ''
    form.content = a.content || ''
  } catch (e) {
    alert('加载文章失败：' + e.message)
    router.push('/articles')
  }
}

onMounted(() => {
  if (isEdit.value) {
    loadArticle(route.params.id)
  }
})

// 监听路由参数变化
watch(() => route.params.id, (newId) => {
  if (newId) {
    loadArticle(newId)
  } else {
    resetForm()
  }
})

async function handleSubmit() {
  saving.value = true
  try {
    const data = getFormData()
    if (isEdit.value) {
      await updateArticle(route.params.id, data)
    } else {
      await createArticle(data)
    }
    router.push('/articles')
  } catch (e) {
    alert('保存失败：' + e.message)
  } finally {
    saving.value = false
  }
}

async function handleSaveDraft() {
  saving.value = true
  try {
    const data = getFormData()
    if (isEdit.value) {
      await updateArticle(route.params.id, data)
    } else {
      await createArticle(data)
    }
    alert('草稿已保存')
    router.push('/articles')
  } catch (e) {
    alert('保存失败：' + e.message)
  } finally {
    saving.value = false
  }
}

async function handleSubmitAndSubmit() {
  saving.value = true
  try {
    const data = getFormData()
    await updateArticle(route.params.id, data)
    await submitForReview(route.params.id)
    alert('文章已更新并提交审核')
    router.push('/articles')
  } catch (e) {
    alert('操作失败：' + e.message)
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { font-size: 22px; color: #333; }
.btn-back { padding: 6px 16px; border: 1px solid #ddd; background: #fff; border-radius: 4px; font-size: 14px; }
.article-form { background: #fff; border-radius: 8px; padding: 30px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.form-group { margin-bottom: 20px; }
.form-group label { display: block; margin-bottom: 6px; font-size: 14px; color: #555; font-weight: 500; }
.form-group input, .form-group textarea { width: 100%; padding: 10px 12px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; font-family: inherit; }
.form-group input:focus, .form-group textarea:focus { border-color: #409eff; outline: none; }
.form-actions { display: flex; gap: 12px; padding-top: 10px; }
.btn-primary, .btn-secondary, .btn-warn { padding: 10px 24px; border: none; border-radius: 4px; font-size: 14px; }
.btn-primary { background: #409eff; color: #fff; }
.btn-secondary { background: #f5f5f5; color: #666; border: 1px solid #ddd; }
.btn-warn { background: #fa8c16; color: #fff; }
.btn-primary:disabled, .btn-secondary:disabled, .btn-warn:disabled { opacity: 0.6; }
</style>
