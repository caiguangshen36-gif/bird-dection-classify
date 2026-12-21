<template>
  <section class="page">
    <PageHeader title="操作日志" description="管理员在后台的关键操作（鸟种维护、用户启停、记录删除等）会记录在这里。" />
    <div class="panel">
      <p v-if="error" class="message error">{{ error }}</p>
      <p v-else-if="loading" class="empty">正在读取日志。</p>
      <p v-else-if="logs.length === 0" class="empty">还没有操作日志。</p>
      <template v-else>
        <p v-if="totalPages <= 1" class="hint">共 {{ total }} 条</p>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>时间</th>
                <th>操作人</th>
                <th>操作</th>
                <th>对象</th>
                <th>详情</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in logs" :key="item.id">
                <td>{{ formatTime(item.createdAt) }}</td>
                <td>{{ item.operator }}</td>
                <td>{{ item.operation }}</td>
                <td>{{ item.targetType }}{{ item.targetId != null ? ' #' + item.targetId : '' }}</td>
                <td>{{ item.detail || '—' }}</td>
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
import { onMounted, ref } from 'vue'
import PageHeader from '../../components/PageHeader.vue'
import { listOperationLogs } from '../../api/admin'
import { formatTime } from '../../utils/format'

const logs = ref([])
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listOperationLogs(page.value, 20)
    const data = body.data || {}
    logs.value = data.content || []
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

function changePage(next) {
  page.value = next
  load()
}

onMounted(load)
</script>
