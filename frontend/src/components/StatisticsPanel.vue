<template>
  <div class="stack">
    <p v-if="error" class="message error">{{ error }}</p>
    <p v-if="loading" class="empty">正在读取统计。</p>
    <template v-else-if="stats">
      <div class="stat-row">
        <article class="panel">
          <span>识别次数</span>
          <strong>{{ stats.totalCount }}</strong>
        </article>
        <article class="panel">
          <span>成功 / 失败</span>
          <strong>{{ stats.successCount }} / {{ stats.failedCount }}</strong>
        </article>
        <article class="panel">
          <span>平均耗时</span>
          <strong>{{ formatDuration(stats.averageInferenceTimeMs) }}</strong>
        </article>
      </div>

      <div class="panel">
        <h2>鸟种次数</h2>
        <p class="hint">{{ stats.speciesCountRule }}</p>
        <p v-if="speciesCounts.length === 0" class="empty">还没有识别成功的鸟种。</p>
        <div v-else class="bars">
          <div v-for="item in speciesCounts" :key="item.name" class="bar-row">
            <span class="bar-label" :title="item.name">{{ item.name }}</span>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: pct(item.count, maxSpecies) }"></div>
            </div>
            <span class="bar-value">{{ item.count }}</span>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-actions">
          <h2>识别趋势</h2>
          <div class="actions">
            <button class="btn secondary" type="button" :disabled="granularity === 'day'" @click="setGranularity('day')">按日</button>
            <button class="btn secondary" type="button" :disabled="granularity === 'month'" @click="setGranularity('month')">按月</button>
          </div>
        </div>
        <p v-if="trend.length === 0" class="empty">还没有趋势数据。</p>
        <div v-else class="bars">
          <div v-for="item in trend" :key="item.period" class="bar-row">
            <span class="bar-label" :title="item.period">{{ formatPeriod(item.period) }}</span>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: pct(item.count, maxTrend) }"></div>
            </div>
            <span class="bar-value">{{ item.count }}</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { formatDuration } from '../utils/format'

const props = defineProps({
  load: { type: Function, required: true },
})

const stats = ref(null)
const loading = ref(false)
const error = ref('')
const granularity = ref('day')

const speciesCounts = computed(() => stats.value?.speciesCounts || [])
const trend = computed(() => {
  const list = stats.value?.trend || []
  return [...list].sort((a, b) => (a.period < b.period ? -1 : 1))
})
const maxSpecies = computed(() => Math.max(1, ...speciesCounts.value.map((item) => item.count)))
const maxTrend = computed(() => Math.max(1, ...trend.value.map((item) => item.count)))

function pct(value, max) {
  return `${Math.max(2, Math.round((value / max) * 100))}%`
}

function formatPeriod(period) {
  if (!period) return '—'
  // 日粒度是 YYYY-MM-DD，展示时压缩成 MM-DD；月粒度保持 YYYY-MM。
  return period.length === 10 ? period.slice(5) : period
}

async function reload() {
  loading.value = true
  error.value = ''
  try {
    const body = await props.load(granularity.value)
    stats.value = body.data || null
  } catch (exception) {
    error.value = exception.message
  } finally {
    loading.value = false
  }
}

function setGranularity(next) {
  if (granularity.value === next) return
  granularity.value = next
  reload()
}

onMounted(reload)
</script>

<style scoped>
.panel-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.panel-actions h2 {
  margin-bottom: 0;
}

.hint {
  margin: 0 0 12px;
  color: var(--muted);
  font-size: 12px;
}

.bars {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.bar-row {
  display: grid;
  grid-template-columns: 140px 1fr 48px;
  align-items: center;
  gap: 10px;
}

.bar-label {
  font-size: 13px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.bar-track {
  height: 12px;
  background: var(--accent-soft);
  border-radius: 999px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: var(--accent);
  border-radius: 999px;
}

.bar-value {
  font-size: 13px;
  color: var(--muted);
  text-align: right;
}
</style>
