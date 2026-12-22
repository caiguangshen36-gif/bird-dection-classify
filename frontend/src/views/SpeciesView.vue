<template>
  <section class="page">
    <PageHeader title="图鉴" description="按中文名、英文名或学名查找鸟种，点击查看简介、分布和示例图片。" />
    <div class="panel">
      <form class="filters" @submit.prevent="applySearch">
        <input v-model="keywordInput" type="search" placeholder="中文名 / 英文名 / 学名" />
        <button class="btn" type="submit">搜索</button>
      </form>
      <p v-if="error" class="message error">{{ error }}</p>
      <p v-else-if="loading" class="empty">正在读取图鉴。</p>
      <p v-else-if="species.length === 0" class="empty">没有找到匹配的鸟种。</p>
      <template v-else>
        <p v-if="totalPages <= 1" class="hint">共 {{ total }} 种</p>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>类别编号</th>
                <th>中文名</th>
                <th>英文名</th>
                <th>学名</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in species" :key="item.id">
                <td>{{ item.classId }}</td>
                <td>{{ item.chineseName }}</td>
                <td>{{ item.englishName || '—' }}</td>
                <td>{{ item.scientificName || '—' }}</td>
                <td><router-link class="row-link" :to="`/species/${item.id}`">详情</router-link></td>
              </tr>
            </tbody>
          </table>
        </div>
      </template>
      <div v-if="!error && totalPages > 1" class="pager">
        <span>第 {{ page + 1 }} / {{ totalPages }} 页，共 {{ total }} 种</span>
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
import { listSpecies } from '../api/species'

const species = ref([])
const keyword = ref('')
const keywordInput = ref('')
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listSpecies(keyword.value, page.value, 20)
    const data = body.data || {}
    species.value = data.content || []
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

function applySearch() {
  keyword.value = keywordInput.value.trim()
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
