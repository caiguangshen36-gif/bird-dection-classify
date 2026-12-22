<template>
  <section class="page recognize-page">
    <PageHeader
      title="识别"
      description="选择一张 JPG 或 PNG 图片。识别完成后，检测框会按原图像素画在本地预览上。"
    />

    <div class="recognize-layout">
      <div class="panel recognize-image-panel">
        <h2>图片</h2>
        <div class="upload-zone" :class="{ 'has-file': Boolean(file) }">
          <div class="file-row">
            <input
              ref="fileInput"
              type="file"
              accept="image/jpeg,image/png,.jpg,.jpeg,.png"
              :disabled="submitting || checking"
              @change="onFile"
            />
            <button
              class="btn primary-lg"
              type="button"
              :disabled="!file || submitting || checking"
              @click="submit"
            >
              {{ submitting ? '识别中' : '开始识别' }}
            </button>
          </div>
          <p class="hint">单张不超过 10 MB。识别可能需要一些时间，请等结果返回。</p>
          <p v-if="file" class="hint">已选择：{{ file.name }}</p>
        </div>
        <p v-if="error" class="message error follow">{{ error }}</p>
        <div class="preview-stage">
          <div v-if="previewUrl" class="frame">
            <img ref="imageEl" :src="previewUrl" alt="待识别图片" @load="onPreviewLoad" />
            <canvas ref="canvasEl"></canvas>
          </div>
          <p v-else class="empty">还没有选择图片。</p>
        </div>
        <p v-if="imageSize" class="hint follow">
          原图 {{ imageSize.width }} × {{ imageSize.height }} 像素，框的坐标使用这组尺寸。
        </p>
      </div>

      <div class="panel recognize-result-panel">
        <h2>结果</h2>
        <div class="recognize-result-body">
          <p v-if="submitting" class="empty">正在识别，请稍候。</p>
          <p v-else-if="!result" class="empty">识别完成后，鸟种、置信度和坐标会列在这里。</p>
          <template v-else>
            <dl class="meta">
              <dt>文件</dt>
              <dd>{{ result.originalName }}</dd>
              <dt>状态</dt>
              <dd :class="statusClass(result.status)">{{ statusLabel(result.status) }}</dd>
              <dt>耗时</dt>
              <dd>{{ formatDuration(result.inferenceTimeMs) }}</dd>
              <dt>模型</dt>
              <dd>{{ result.modelVersion || '—' }}</dd>
            </dl>
            <p v-if="result.detections.length === 0" class="note follow">这张图片里没有检测到鸟。</p>
            <ol v-else class="detect-list follow-lg">
              <li v-for="(item, index) in result.detections" :key="item.id || `${item.classId}-${item.x1}-${index}`">
                <div class="detect-title">
                  <strong>{{ index + 1 }} {{ item.speciesName || '未知' }}</strong>
                </div>
                <p>检测 {{ formatConfidence(item.detConf) }} · 分类 {{ formatConfidence(item.clsConf) }}</p>
                <p class="detect-box">{{ boxText(item) }}</p>
              </li>
            </ol>
            <p v-if="result.detections.length > 0" class="hint follow">
              检测框上显示检测置信度（框里是否有鸟），列表中显示分类置信度（鸟种可信度）。
            </p>
            <p v-if="result.id" class="hint follow-sm">
              已保存为记录 <router-link :to="`/records/${result.id}`">#{{ result.id }}</router-link>
            </p>
          </template>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import PageHeader from '../components/PageHeader.vue'
import { recognize } from '../api/recognition'
import { drawDetections } from '../utils/drawBoxes'
import { formatConfidence, formatDuration, statusClass, statusLabel } from '../utils/format'
import { imageFileError, readImageSize } from '../utils/imageFile'

const fileInput = ref(null)
const imageEl = ref(null)
const canvasEl = ref(null)
const file = ref(null)
const previewUrl = ref('')
const imageSize = ref(null)
const result = ref(null)
const error = ref('')
const submitting = ref(false)
const checking = ref(false)
let requestSerial = 0

function onFile(event) {
  const selected = event.target.files?.[0]
  requestSerial += 1
  error.value = ''
  result.value = null
  file.value = null
  imageSize.value = null
  revokePreview()
  if (!selected) return

  const validationError = imageFileError(selected)
  if (validationError) {
    error.value = validationError
    event.target.value = ''
    return
  }
  checkImage(selected, event.target)
}

async function checkImage(selected, input) {
  const serial = requestSerial
  checking.value = true
  try {
    const size = await readImageSize(selected)
    if (serial !== requestSerial) return
    file.value = selected
    imageSize.value = size
    previewUrl.value = URL.createObjectURL(selected)
  } catch (exception) {
    if (serial !== requestSerial) return
    error.value = exception.message
    input.value = ''
  } finally {
    if (serial === requestSerial) checking.value = false
  }
}

async function submit() {
  if (!file.value || submitting.value || checking.value) return
  const currentFile = file.value
  const serial = ++requestSerial
  error.value = ''
  result.value = null
  paint()
  submitting.value = true
  try {
    const body = await recognize(currentFile)
    if (serial !== requestSerial || file.value !== currentFile) return
    const data = body.data || {}
    result.value = { ...data, detections: data.detections || [] }
    paint()
  } catch (exception) {
    if (serial !== requestSerial) return
    result.value = null
    error.value = exception.message
    paint()
  } finally {
    if (serial === requestSerial) submitting.value = false
  }
}

function onPreviewLoad() {
  paint()
}

function onResize() {
  paint()
}

function paint() {
  drawDetections(canvasEl.value, imageEl.value, result.value?.detections || [])
}

function boxText(item) {
  const x1 = Math.round(Number(item.x1))
  const y1 = Math.round(Number(item.y1))
  const x2 = Math.round(Number(item.x2))
  const y2 = Math.round(Number(item.y2))
  if (![x1, y1, x2, y2].every(Number.isFinite)) return '—'
  return `(${x1},${y1}) → (${x2},${y2})`
}

function revokePreview() {
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  previewUrl.value = ''
}

onMounted(() => {
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  requestSerial += 1
  window.removeEventListener('resize', onResize)
  revokePreview()
})
</script>

<style scoped>
.follow {
  margin-top: 12px;
}

.follow-lg {
  margin-top: 14px;
}

.follow-sm {
  margin-top: 8px;
}

.detect-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.detect-list li {
  padding: 10px 0;
  border-bottom: 1px solid var(--line);
}

.detect-list li:last-child {
  border-bottom: 0;
}

.detect-title {
  font-size: 15px;
}

.detect-list p {
  margin-top: 4px;
  color: var(--muted);
  font-size: 13px;
}

.detect-box {
  font-variant-numeric: tabular-nums;
}
</style>
