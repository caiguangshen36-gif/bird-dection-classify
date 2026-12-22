<template>
  <section class="page">
    <PageHeader title="记录" description="这里只显示当前账号上传过的识别记录，可以按状态、鸟种和时间筛选。" />
    <div class="panel">
      <form class="filters" @submit.prevent="applyFilter">
        <select v-model="filters.status" aria-label="按状态筛选">
          <option value="">全部状态</option>
          <option value="SUCCESS">成功</option>
          <option value="FAILED">失败</option>
          <option value="PROCESSING">处理中</option>
          <option value="PENDING">待处理</option>
        </select>
        <input v-model="filters.speciesName" type="search" placeholder="鸟种" />
        <input v-model="filters.startTime" type="datetime-local" aria-label="开始时间" />
        <input v-model="filters.endTime" type="datetime-local" aria-label="结束时间" />
        <button class="btn" type="submit">筛选</button>
        <button class="btn secondary" type="button" @click="resetFilter">重置</button>
      </form>

      <p v-if="error" class="message error">{{ error }}</p>
      <p v-else-if="loading" class="empty">正在读取记录。</p>
      <p v-else-if="records.length === 0" class="empty">
        没有符合条件的记录。可以先去 <router-link to="/recognize">上传一张图片</router-link>。
      </p>
      <template v-else>
        <p v-if="totalPages <= 1" class="hint">共 {{ total }} 条</p>
        <div class="table-wrap">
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
                <td><router-link class="row-link" :to="`/records/${item.id}`">详情</router-link></td>
              </tr>
            </tbody>
          </table>
        </div>
      </template>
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
import { onMounted, reactive, ref } from 'vue'
import PageHeader from '../components/PageHeader.vue'
import { listRecords } from '../api/recognition'
import { formatDuration, formatTime, statusClass, statusLabel } from '../utils/format'

const records = ref([])
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const error = ref('')

const filters = reactive({ status: '', speciesName: '', startTime: '', endTime: '' })

function toIso(value) {
  if (!value) return undefined
  return value + ':00'
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listRecords({
      page: page.value,
      size: 10,
      status: filters.status || undefined,
      speciesName: filters.speciesName.trim() || undefined,
      startTime: toIso(filters.startTime),
      endTime: toIso(filters.endTime),
    })
    const data = body.data || {}
    records.value = (data.content || []).map((item) => withoutStoredPath(item))
    totalPages.value = data.totalPages || 0
    total.value = data.totalElements || 0
    if (page.value > 0 && page.value >= totalPages.value) {
      page.value = Math.max(totalPages.value - 1, 0)
      return load()
    }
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

function applyFilter() {
  page.value = 0
  load()
}

function resetFilter() {
  filters.status = ''
  filters.speciesName = ''
  filters.startTime = ''
  filters.endTime = ''
  page.value = 0
  load()
}

function changePage(next) {
  page.value = next
  load()
}

onMounted(load)
</script>

<style scoped>
.row-link {
  display: inline-flex;
  align-items: center;
  min-width: 44px;
  min-height: 36px;
  padding: 6px 8px;
  font-weight: 600;
}
</style>
