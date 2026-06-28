<template>
  <span class="status-badge" :class="statusClass">{{ statusLabel }}</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: { type: String, required: true }
})

const statusMap = {
  DRAFT: { label: '草稿', class: 'draft' },
  PENDING_REVIEW: { label: '待审核', class: 'pending' },
  PUBLISHED: { label: '已发布', class: 'published' },
  ARCHIVED: { label: '已归档', class: 'archived' }
}

const statusLabel = computed(() => statusMap[props.status]?.label || props.status)
const statusClass = computed(() => statusMap[props.status]?.class || '')
</script>

<style scoped>
.status-badge {
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 10px;
  font-weight: 500;
}
.draft { background: #f0f0f0; color: #999; }
.pending { background: #fff7e6; color: #fa8c16; }
.published { background: #f6ffed; color: #52c41a; }
.archived { background: #f5f5f5; color: #bbb; }
</style>
