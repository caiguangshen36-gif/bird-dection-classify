<template>
  <section class="page">
    <PageHeader
      title="模型管理"
      description="切换当前使用的分类模型（检测模型不变）。切换后新的识别走被选中的模型，历史识别记录不受影响。"
    />
    <div class="stack">
      <p v-if="error" class="message error">{{ error }}</p>
      <p v-if="notice" class="message ok">{{ notice }}</p>

      <div v-if="overview" class="panel current">
        <p class="hint">当前分类模型</p>
        <div class="current-row">
          <strong>{{ currentModel ? currentModel.name : overview.currentKey }}</strong>
          <span class="tag">{{ overview.currentKey }}</span>
          <span v-if="currentModel" class="muted">{{ currentModel.description }}</span>
        </div>
      </div>

      <div class="panel">
        <p v-if="loading" class="empty">正在读取模型信息。</p>
        <p v-else-if="models.length === 0" class="empty">没有可用的分类模型。</p>
        <div v-else class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>版本</th>
                <th>模型</th>
                <th>说明</th>
                <th>输入尺寸</th>
                <th>裁剪外扩</th>
                <th>加载状态</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="model in models" :key="model.key">
                <td>
                  <span v-if="model.active" class="status-success">当前使用</span>
                  <span v-else class="muted">{{ model.key }}</span>
                </td>
                <td>{{ model.name }}</td>
                <td>{{ model.description || '—' }}</td>
                <td>{{ model.imgsz }}</td>
                <td>{{ formatExpand(model.expandRatio) }}</td>
                <td>{{ loadedText(model.loaded) }}</td>
                <td>
                  <button
                    class="btn secondary"
                    type="button"
                    :disabled="model.active || actingKey !== null"
                    @click="switchTo(model)"
                  >
                    {{ actingKey === model.key ? '切换中' : '切换' }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import PageHeader from '../../components/PageHeader.vue'
import { activateClsModel, listClsModels } from '../../api/admin'

const overview = ref(null)
const models = ref([])
const loading = ref(false)
const actingKey = ref(null)
const error = ref('')
const notice = ref('')

const currentModel = computed(() => models.value.find((m) => m.key === overview.value?.currentKey) || null)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listClsModels()
    const data = body.data || {}
    overview.value = data
    models.value = data.models || []
  } catch (exception) {
    error.value = exception.message
  } finally {
    loading.value = false
  }
}

async function switchTo(model) {
  if (model.active || actingKey.value !== null) return
  if (!window.confirm(`确定把分类模型切换到「${model.name}」（${model.key}）？切换后新识别将使用该模型。`)) return
  actingKey.value = model.key
  error.value = ''
  notice.value = ''
  try {
    const body = await activateClsModel(model.key)
    const data = body.data || {}
    overview.value = data
    models.value = data.models || []
    notice.value = `已切换到 ${model.name}（${model.key}）`
  } catch (exception) {
    error.value = exception.message
  } finally {
    actingKey.value = null
  }
}

function formatExpand(value) {
  const ratio = Number(value)
  if (!Number.isFinite(ratio)) return '—'
  if (ratio === 0) return '无（贴合鸟身）'
  return `${Math.round(ratio * 100)}%`
}

function loadedText(loaded) {
  if (loaded === true) return '已加载'
  if (loaded === false) return '未加载'
  return '未知'
}

onMounted(load)
</script>

<style scoped>
.current {
  margin-bottom: 12px;
}

.current-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.tag {
  padding: 2px 8px;
  border-radius: 4px;
  background: var(--border, #e5e7eb);
  font-size: 12px;
  color: var(--muted, #6b7280);
}

.muted {
  color: var(--muted, #6b7280);
}
</style>
