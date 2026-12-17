<template>
  <section class="page">
    <PageHeader title="记录" description="这里只显示当前账号上传过的识别记录。" />
    <div class="panel">
      <p v-if="error" class="message error">{{ error }}</p>
      <p v-else-if="loading" class="empty">正在读取记录。</p>
      <p v-else-if="records.length === 0" class="empty">
        还没有识别记录。可以先去 <router-link to="/recognize">上传一张图片</router-link>。
      </p>
      <p v-if="!error && !loading && records.length > 0 && totalPages <= 1" class="hint">共 {{ total }} 条</p>
      <div v-if="!error && !loading && records.length > 0" class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>文件</th>
              <th>状态</th>
              <th>目标数</th>
              <th>耗时</th>
              <th>时间</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in records" :key="item.id">
              <td>{{ item.originalName }}</td>
              <td :class="statusClass(item.status)">{{ statusLabel(item.status) }}</td>
              <td>{{ item.detectionCount }}</td>
              <td>{{ formatDuration(item.inferenceTimeMs) }}</td>
              <td>{{ formatTime(item.createdAt) }}</td>
              <td><router-link :to="`/records/${item.id}`">详情</router-link></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-if="!error && totalPages > 1" class="pager">
        <span>第 {{ page + 1 }} / {{ totalPages }} 页，共 {{ total }} 条</span>
        <div class="actions">
          <button class="btn secondary" type="button" :disabled="page === 0 || loading" @click="changePage(page - 1)">上一页</button>
          <button class="btn secondary" type="button" :disabled="page + 1 >= totalPages || loading" @click="changePage(page + 1)">下一页</button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import PageHeader from '../components/PageHeader.vue'
import { listRecords } from '../api/recognition'
import { formatDuration, formatTime, statusClass, statusLabel } from '../utils/format'

const records = ref([])
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listRecords(page.value, 10)
    const data = body.data
    records.value = (data.content || []).map((item) => withoutStoredPath(item))
    totalPages.value = data.totalPages || 0
    total.value = data.totalElements || 0
  } catch (exception) {
    error.value = exception.message
  } finally {
    loading.value = false
  }
}

function withoutStoredPath(item) {
  const copy = { ...item }
  delete copy.imagePath
  delete copy.storedPath
  return copy
}

function changePage(next) {
  page.value = next
  load()
}

onMounted(load)
</script>

<style scoped>
.hint {
  margin-bottom: 8px;
}
</style>
