<template>
  <section class="page">
    <PageHeader title="鸟种详情" description="简介、分布和示例图片由图鉴管理维护。" />
    <p v-if="loading" class="empty">正在读取鸟种。</p>
    <p v-else-if="error" class="message error">{{ error }}</p>
    <div v-else-if="species" class="grid-2">
      <div class="panel">
        <h2>{{ species.chineseName }}</h2>
        <dl class="meta">
          <dt>类别编号</dt>
          <dd>{{ species.classId }}</dd>
          <dt>英文名</dt>
          <dd>{{ species.englishName || '—' }}</dd>
          <dt>学名</dt>
          <dd>{{ species.scientificName || '—' }}</dd>
          <dt>更新时间</dt>
          <dd>{{ formatTime(species.updatedAt) }}</dd>
        </dl>
        <h3 v-if="species.description" class="sub">简介</h3>
        <p v-if="species.description" class="body">{{ species.description }}</p>
        <h3 v-if="species.distribution" class="sub">分布</h3>
        <p v-if="species.distribution" class="body">{{ species.distribution }}</p>
      </div>
      <div class="panel">
        <h2>示例图片</h2>
        <img
          v-if="species.imageUrl && !imageBroken"
          :src="species.imageUrl"
          alt="示例图片"
          class="species-img"
          @error="imageBroken = true"
        />
        <p v-if="!species.imageUrl || imageBroken" class="empty">暂无示例图片。</p>
      </div>
    </div>
    <p v-if="species" class="actions back-row">
      <router-link class="btn secondary" to="/species">返回图鉴</router-link>
    </p>
  </section>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import PageHeader from '../components/PageHeader.vue'
import { getSpecies } from '../api/species'
import { formatTime } from '../utils/format'

const route = useRoute()
const species = ref(null)
const loading = ref(false)
const error = ref('')
const imageBroken = ref(false)

async function load(id) {
  imageBroken.value = false
  species.value = null
  error.value = ''
  if (!/^[1-9]\d*$/.test(String(id || ''))) {
    error.value = '鸟种不存在'
    return
  }
  loading.value = true
  try {
    const body = await getSpecies(id)
    species.value = body.data || null
  } catch (exception) {
    error.value = exception.message || '鸟种不存在'
  } finally {
    loading.value = false
  }
}

watch(() => route.params.id, (id) => load(id), { immediate: true })
</script>

<style scoped>
.sub {
  margin-top: 16px;
  font-size: 14px;
  font-weight: 650;
}

.body {
  margin-top: 6px;
  color: var(--muted);
  white-space: pre-wrap;
}

.species-img {
  display: block;
  max-width: 100%;
  height: auto;
  border-radius: var(--radius-sm);
  image-rendering: auto;
}
</style>
