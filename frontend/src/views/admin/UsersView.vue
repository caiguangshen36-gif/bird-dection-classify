<template>
  <section class="page">
    <PageHeader title="用户" description="查看账号，并启用或禁用普通用户。不能禁用当前登录的管理员。" />
    <div class="panel">
      <form class="filters" @submit.prevent="applySearch">
        <input v-model="keywordInput" type="search" placeholder="用户名" aria-label="按用户名搜索" />
        <button class="btn" type="submit">搜索</button>
        <button class="btn secondary" type="button" @click="resetSearch">重置</button>
      </form>
      <p v-if="error" class="message error">{{ error }}</p>
      <p v-if="loading" class="empty">正在读取用户。</p>
      <p v-else-if="users.length === 0 && !error" class="empty">还没有用户。</p>
      <template v-else-if="users.length > 0">
        <p v-if="totalPages <= 1" class="hint">共 {{ total }} 人</p>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>用户名</th>
                <th>昵称</th>
                <th>角色</th>
                <th>状态</th>
                <th>最近登录</th>
                <th>注册时间</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in users" :key="user.id">
                <td>{{ user.username }}</td>
                <td>{{ user.nickname || '—' }}</td>
                <td>{{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}</td>
                <td :class="user.enabled ? 'status-success' : 'status-failed'">
                  {{ user.enabled ? '启用' : '禁用' }}
                </td>
                <td>{{ formatTime(user.lastLoginAt) }}</td>
                <td>{{ formatTime(user.createdAt) }}</td>
                <td>
                  <button
                    class="btn secondary"
                    type="button"
                    :disabled="actingId !== null"
                    @click="toggle(user)"
                  >
                    {{ actingId === user.id ? '提交中' : (user.enabled ? '禁用' : '启用') }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </template>
      <div v-if="!loading && totalPages > 1" class="pager">
        <span>第 {{ page + 1 }} / {{ totalPages }} 页，共 {{ total }} 人</span>
        <div class="actions">
          <button class="btn secondary" type="button" :disabled="page === 0 || actingId !== null" @click="changePage(page - 1)">上一页</button>
          <button class="btn secondary" type="button" :disabled="page + 1 >= totalPages || actingId !== null" @click="changePage(page + 1)">下一页</button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import PageHeader from '../../components/PageHeader.vue'
import { listUsers, updateUserStatus } from '../../api/admin'
import { useAuthStore } from '../../stores/auth'
import { formatTime } from '../../utils/format'

const auth = useAuthStore()
const users = ref([])
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const actingId = ref(null)
const error = ref('')
const keyword = ref('')
const keywordInput = ref('')

function isCurrentAccount(user) {
  return user.username && user.username === auth.user?.username
}

async function load({ quiet = false } = {}) {
  if (!quiet) loading.value = true
  error.value = ''
  try {
    const body = await listUsers({ page: page.value, size: 20, username: keyword.value || undefined })
    const data = body.data || {}
    const pages = data.totalPages || 0
    if (page.value > 0 && page.value >= pages) {
      page.value = Math.max(pages - 1, 0)
      return load({ quiet })
    }
    users.value = data.content || []
    totalPages.value = pages
    total.value = data.totalElements || 0
  } catch (exception) {
    error.value = exception.message
  } finally {
    if (!quiet) loading.value = false
  }
}

async function toggle(user) {
  const next = !user.enabled
  if (!next && isCurrentAccount(user)) {
    error.value = '不能禁用当前登录账号'
    return
  }
  const verb = next ? '启用' : '禁用'
  if (!window.confirm(`确定${verb} ${user.username}？`)) return
  actingId.value = user.id
  error.value = ''
  try {
    await updateUserStatus(user.id, next)
    await load({ quiet: true })
  } catch (exception) {
    error.value = exception.message
  } finally {
    actingId.value = null
  }
}

function changePage(next) {
  if (actingId.value !== null || next === page.value) return
  page.value = next
  load()
}

function applySearch() {
  keyword.value = keywordInput.value.trim()
  page.value = 0
  load()
}

function resetSearch() {
  keywordInput.value = ''
  keyword.value = ''
  page.value = 0
  load()
}

onMounted(() => load())
</script>

<style scoped>
.hint {
  margin-bottom: 8px;
}

.message.error {
  margin-bottom: 12px;
}
</style>
