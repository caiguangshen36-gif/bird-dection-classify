<template>
  <section class="page">
    <PageHeader title="记录详情" description="管理员视角：显示记录归属用户与识别详情。" />
    <p v-if="loading" class="empty">正在读取记录。</p>
    <p v-else-if="error" class="message error">{{ error }}</p>
    <div v-else-if="record" class="stack">
      <div class="panel">
        <div class="actions">
          <router-link class="btn secondary" to="/admin/records">返回全部记录</router-link>
        </div>
      </div>
      <div class="panel">
        <h2>原图</h2>
        <p v-if="imageLoading" class="empty">正在读取原图。</p>
        <p v-if="imageError" class="note">{{ imageError }}</p>
        <div v-if="previewUrl" class="frame">
          <img ref="imageEl" :src="previewUrl" alt="识别原图" @load="paint" />
          <canvas ref="canvasEl"></canvas>
        </div>
      </div>
      <div class="panel">
        <h2>{{ record.originalName }}</h2>
        <dl class="meta">
          <dt>用户</dt>
          <dd>{{ record.username }}</dd>
          <dt>状态</dt>
          <dd :class="statusClass(record.status)">{{ statusLabel(record.status) }}</dd>
          <dt>耗时</dt>
          <dd>{{ formatDuration(record.inferenceTimeMs) }}</dd>
          <dt>模型</dt>
          <dd>{{ record.modelVersion || '—' }}</dd>
          <dt>时间</dt>
          <dd>{{ formatTime(record.createdAt) }}</dd>
        </dl>
        <p v-if="record.status === 'FAILED'" class="note">这次识别没有成功。{{ record.errorMessage ? '原因：' + record.errorMessage : '' }}</p>
      </div>
      <div class="panel">
        <h2>检测结果</h2>
        <p v-if="!record.detections.length" class="empty">没有检测到鸟。</p>
        <div v-else class="table-wrap">
          <table class="detail-table">
            <thead>
              <tr>
                <th>序号</th>
                <th>类别编号</th>
                <th>鸟种</th>
                <th>检测置信度</th>
                <th>分类置信度</th>
                <th>x1</th>
                <th>y1</th>
                <th>x2</th>
                <th>y2</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in record.detections" :key="item.id || index">
                <td>{{ index + 1 }}</td>
                <td>{{ item.classId }}</td>
                <td>{{ item.speciesName || '未知' }}</td>
                <td>{{ formatConfidence(item.detConf) }}</td>
                <td>{{ formatConfidence(item.clsConf) }}</td>
                <td>{{ round(item.x1) }}</td>
                <td>{{ round(item.y1) }}</td>
                <td>{{ round(item.x2) }}</td>
                <td>{{ round(item.y2) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import PageHeader from '../../components/PageHeader.vue'
import { fetchAdminRecordImage, getAdminRecord } from '../../api/admin'
import { drawDetections } from '../../utils/drawBoxes'
import { formatConfidence, formatDuration, formatTime, statusClass, statusLabel } from '../../utils/format'

const route = useRoute()
const record = ref(null)
const loading = ref(false)
const error = ref('')
const imageLoading = ref(false)
const imageError = ref('')
const previewUrl = ref('')
const imageEl = ref(null)
const canvasEl = ref(null)
let requestSerial = 0

const boxes = computed(() => {
  if (!record.value || record.value.status === 'FAILED') return []
  return record.value.detections
})

function round(value) {
  const number = Number(value)
  return Number.isFinite(number) ? Math.round(number) : '—'
}

function revokePreview() {
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  previewUrl.value = ''
}

function paint() {
  drawDetections(canvasEl.value, imageEl.value, boxes.value)
}

async function loadImage(id, serial) {
  imageLoading.value = true
  imageError.value = ''
  try {
    const blob = await fetchAdminRecordImage(id)
    if (serial !== requestSerial) return
    revokePreview()
    previewUrl.value = URL.createObjectURL(blob)
  } catch (exception) {
    if (serial !== requestSerial) return
    imageError.value = exception.message || '原图暂时无法读取'
  } finally {
    if (serial === requestSerial) imageLoading.value = false
  }
}

async function load(id) {
  const serial = ++requestSerial
  revokePreview()
  record.value = null
  error.value = ''
  imageError.value = ''
  imageLoading.value = false
  if (!/^[1-9]\d*$/.test(String(id || ''))) {
    error.value = '识别记录不存在'
    return
  }
  loading.value = true
  try {
    const body = await getAdminRecord(id)
    if (serial !== requestSerial) return
    record.value = { ...(body.data || {}), detections: body.data?.detections || [] }
    loadImage(id, serial)
  } catch (exception) {
    if (serial !== requestSerial) return
    error.value = exception.message || '识别记录不存在'
  } finally {
    if (serial === requestSerial) loading.value = false
  }
}

watch(() => route.params.id, (id) => load(id), { immediate: true })

onBeforeUnmount(() => {
  requestSerial += 1
  revokePreview()
})
</script>

<style scoped>
.frame,
.note {
  margin-top: 12px;
}

.actions a {
  text-decoration: none;
}

.detail-table th,
.detail-table td {
  white-space: nowrap;
}
</style>
