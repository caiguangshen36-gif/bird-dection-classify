<template>
  <section class="page">
    <PageHeader title="全部记录" description="管理员查看所有用户的识别记录，并按用户、鸟种、状态和时间筛选。" />
    <div class="panel">
      <form class="filters" @submit.prevent="applyFilter">
        <input v-model="filters.username" type="search" placeholder="用户名" />
        <input v-model="filters.speciesName" type="search" placeholder="鸟种" />
        <select v-model="filters.status" aria-label="按状态筛选">
          <option value="">全部状态</option>
          <option value="SUCCESS">成功</option>
          <option value="FAILED">失败</option>
          <option value="PROCESSING">处理中</option>
          <option value="PENDING">待处理</option>
        </select>
        <input v-model="filters.startTime" type="datetime-local" />
        <input v-model="filters.endTime" type="datetime-local" />
        <button class="btn" type="submit">筛选</button>
        <button class="btn secondary" type="button" @click="resetFilter">重置</button>
      </form>

      <p v-if="error" class="message error">{{ error }}</p>
      <p v-else-if="loading" class="empty">正在读取记录。</p>
      <p v-else-if="records.length === 0" class="empty">没有符合条件的记录。</p>
      <template v-else>
        <p v-if="totalPages <= 1" class="hint">共 {{ total }} 条</p>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>用户</th>
                <th>文件</th>
                <th>状态</th>
                <th>鸟种</th>
                <th>目标数</th>
                <th>时间</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in records" :key="item.id">
                <td>{{ item.username }}</td>
                <td>{{ item.originalName }}</td>
                <td :class="statusClass(item.status)">{{ statusLabel(item.status) }}</td>
                <td>{{ (item.speciesNames || []).join('、') || '—' }}</td>
                <td>{{ item.detectionCount }}</td>
                <td>{{ formatTime(item.createdAt) }}</td>
                <td>
                  <div class="actions">
                    <router-link :to="`/admin/records/${item.id}`">详情</router-link>
                    <button class="btn danger" type="button" :disabled="deletingId === item.id" @click="remove(item)">删除</button>
                  </div>
                </td>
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
import PageHeader from '../../components/PageHeader.vue'
import { deleteAdminRecord, listAdminRecords } from '../../api/admin'
import { formatTime, statusClass, statusLabel } from '../../utils/format'

const records = ref([])
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const error = ref('')
const deletingId = ref(null)

const filters = reactive({ username: '', speciesName: '', status: '', startTime: '', endTime: '' })

function toIso(value) {
  if (!value) return undefined
  return value + ':00'
}

function buildParams() {
  const params = { page: page.value, size: 10 }
  if (filters.username.trim()) params.username = filters.username.trim()
  if (filters.speciesName.trim()) params.speciesName = filters.speciesName.trim()
  if (filters.status) params.status = filters.status
  if (filters.startTime) params.startTime = toIso(filters.startTime)
  if (filters.endTime) params.endTime = toIso(filters.endTime)
  return params
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listAdminRecords(buildParams())
    const data = body.data || {}
    records.value = data.content || []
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

function applyFilter() {
  page.value = 0
  load()
}

function resetFilter() {
  filters.username = ''
  filters.speciesName = ''
  filters.status = ''
  filters.startTime = ''
  filters.endTime = ''
  page.value = 0
  load()
}

async function remove(item) {
  if (!window.confirm(`确定删除 ${item.username} 的记录「${item.originalName}」？`)) return
  deletingId.value = item.id
  error.value = ''
  try {
    await deleteAdminRecord(item.id)
    await load()
  } catch (exception) {
    error.value = exception.message
  } finally {
    deletingId.value = null
  }
}

function changePage(next) {
  page.value = next
  load()
}

onMounted(load)
</script>
