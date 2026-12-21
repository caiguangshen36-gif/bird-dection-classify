<template>
  <section class="page">
    <PageHeader title="图鉴管理" description="维护鸟种中文名、英文名、学名、简介、分布和示例图片。类别编号不能重复。" />
    <div class="stack">
      <p v-if="error" class="message error">{{ error }}</p>
      <p v-if="notice" class="message ok">{{ notice }}</p>

      <div class="panel">
        <div class="actions">
          <button class="btn" type="button" :disabled="busy" @click="importAll">导入模型类别</button>
          <button class="btn secondary" type="button" :disabled="busy" @click="checkConsistency">一致性检查</button>
          <button class="btn secondary" type="button" @click="startCreate">新增鸟种</button>
          <button class="btn danger" type="button" :disabled="busy" @click="clearAll">清空图鉴</button>
        </div>
        <div v-if="consistency" class="consistency">
          <p>
            模型 {{ consistency.modelVersion }}：
            <span :class="consistency.consistent ? 'status-success' : 'status-failed'">
              {{ consistency.consistent ? '与图鉴一致' : '存在差异' }}
            </span>
            （匹配 {{ consistency.matched.length }}，缺失 {{ consistency.missingInDatabase.length }}，
            名称不一致 {{ consistency.nameMismatches.length }}，图鉴多余 {{ consistency.extraInDatabase.length }}）
          </p>
          <ul v-if="consistency.missingInDatabase.length" class="diff-list">
            <li v-for="m in consistency.missingInDatabase" :key="m.classId">
              缺失：#{{ m.classId }} {{ m.speciesName }}
            </li>
          </ul>
          <ul v-if="consistency.nameMismatches.length" class="diff-list">
            <li v-for="m in consistency.nameMismatches" :key="m.id">
              名称不一致：#{{ m.classId }} 模型「{{ m.modelName }}」/ 图鉴「{{ m.chineseName }}」
            </li>
          </ul>
        </div>
      </div>

      <div class="panel">
        <form class="filters" @submit.prevent="applyFilter">
          <input v-model="keywordInput" type="search" placeholder="中文名 / 英文名 / 学名" />
          <select v-model="enabledInput" aria-label="按状态筛选">
            <option value="">全部状态</option>
            <option value="true">启用</option>
            <option value="false">禁用</option>
          </select>
          <button class="btn" type="submit">筛选</button>
        </form>

        <p v-if="loading" class="empty">正在读取图鉴。</p>
        <p v-else-if="species.length === 0" class="empty">没有符合条件的鸟种。</p>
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
                  <th>状态</th>
                  <th>示例图</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in species" :key="item.id">
                  <td>{{ item.classId }}</td>
                  <td>{{ item.chineseName }}</td>
                  <td>{{ item.englishName || '—' }}</td>
                  <td>{{ item.scientificName || '—' }}</td>
                  <td :class="item.enabled ? 'status-success' : 'status-failed'">{{ item.enabled ? '启用' : '禁用' }}</td>
                  <td>{{ item.imageUrl ? '有' : '无' }}</td>
                  <td>
                    <div class="actions">
                      <button class="btn secondary" type="button" @click="startEdit(item)">编辑</button>
                      <button class="btn secondary" type="button" @click="toggleStatus(item)">{{ item.enabled ? '禁用' : '启用' }}</button>
                      <button class="btn danger" type="button" @click="remove(item)">删除</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </template>
        <div v-if="!loading && totalPages > 1" class="pager">
          <span>第 {{ page + 1 }} / {{ totalPages }} 页，共 {{ total }} 种</span>
          <div class="actions">
            <button class="btn secondary" type="button" :disabled="page === 0 || loading" @click="changePage(page - 1)">上一页</button>
            <button class="btn secondary" type="button" :disabled="page + 1 >= totalPages || loading" @click="changePage(page + 1)">下一页</button>
          </div>
        </div>
      </div>

      <div v-if="editing" class="panel">
        <h2>{{ formId ? `编辑鸟种 #${formId}` : '新增鸟种' }}</h2>
        <form class="form" @submit.prevent="save">
          <label class="field">
            <span>类别编号</span>
            <input v-model="form.classId" type="number" min="0" required />
          </label>
          <label class="field">
            <span>中文名</span>
            <input v-model="form.chineseName" type="text" required maxlength="100" />
          </label>
          <label class="field">
            <span>英文名</span>
            <input v-model="form.englishName" type="text" maxlength="100" />
          </label>
          <label class="field">
            <span>学名</span>
            <input v-model="form.scientificName" type="text" maxlength="150" />
          </label>
          <label class="field">
            <span>简介</span>
            <textarea v-model="form.description" maxlength="5000"></textarea>
          </label>
          <label class="field">
            <span>分布</span>
            <textarea v-model="form.distribution" maxlength="5000"></textarea>
          </label>
          <div v-if="formId" class="field">
            <span>示例图片（可选）</span>
            <div class="file-row">
              <input type="file" accept="image/*" @change="onImagePick" />
              <span class="hint">{{ imageState }}</span>
            </div>
          </div>
          <div class="actions">
            <button class="btn" type="submit" :disabled="saving">保存</button>
            <button class="btn secondary" type="button" @click="cancelEdit">取消</button>
          </div>
        </form>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageHeader from '../../components/PageHeader.vue'
import {
  checkSpeciesConsistency,
  clearSpecies,
  createSpecies,
  deleteSpecies,
  importSpecies,
  listAdminSpecies,
  updateSpecies,
  updateSpeciesStatus,
  uploadSpeciesImage,
} from '../../api/admin'

const species = ref([])
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const error = ref('')
const notice = ref('')

const keyword = ref('')
const keywordInput = ref('')
const enabled = ref(null)
const enabledInput = ref('')

const editing = ref(false)
const formId = ref(null)
const saving = ref(false)
const imageState = ref('')
const form = reactive({ classId: null, chineseName: '', englishName: '', scientificName: '', description: '', distribution: '' })

const busy = ref(false)
const consistency = ref(null)

function buildParams() {
  const params = { page: page.value, size: 20 }
  if (keyword.value) params.keyword = keyword.value
  if (enabled.value !== null) params.enabled = enabled.value
  return params
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listAdminSpecies(buildParams())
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

function applyFilter() {
  keyword.value = keywordInput.value.trim()
  enabled.value = enabledInput.value === '' ? null : enabledInput.value === 'true'
  page.value = 0
  load()
}

function changePage(next) {
  page.value = next
  load()
}

function startCreate() {
  formId.value = null
  form.classId = null
  form.chineseName = ''
  form.englishName = ''
  form.scientificName = ''
  form.description = ''
  form.distribution = ''
  imageState.value = ''
  editing.value = true
  notice.value = ''
}

function startEdit(item) {
  formId.value = item.id
  form.classId = item.classId
  form.chineseName = item.chineseName || ''
  form.englishName = item.englishName || ''
  form.scientificName = item.scientificName || ''
  form.description = item.description || ''
  form.distribution = item.distribution || ''
  imageState.value = item.imageUrl ? '当前有示例图' : '当前无示例图'
  editing.value = true
  notice.value = ''
}

function cancelEdit() {
  editing.value = false
  formId.value = null
}

function payload() {
  return {
    classId: Number(form.classId),
    chineseName: form.chineseName.trim(),
    englishName: form.englishName.trim(),
    scientificName: form.scientificName.trim(),
    description: form.description.trim(),
    distribution: form.distribution.trim(),
  }
}

async function save() {
  saving.value = true
  error.value = ''
  notice.value = ''
  try {
    if (formId.value) {
      await updateSpecies(formId.value, payload())
      notice.value = '鸟种已更新'
    } else {
      await createSpecies(payload())
      notice.value = '鸟种已创建'
    }
    editing.value = false
    formId.value = null
    await load()
  } catch (exception) {
    error.value = exception.message
  } finally {
    saving.value = false
  }
}

async function toggleStatus(item) {
  error.value = ''
  notice.value = ''
  try {
    await updateSpeciesStatus(item.id, !item.enabled)
    notice.value = item.enabled ? `已禁用 ${item.chineseName}` : `已启用 ${item.chineseName}`
    await load()
  } catch (exception) {
    error.value = exception.message
  }
}

async function remove(item) {
  if (!window.confirm(`确定删除鸟种「${item.chineseName}」？删除后不可恢复。`)) return
  error.value = ''
  notice.value = ''
  try {
    await deleteSpecies(item.id)
    notice.value = `已删除 ${item.chineseName}`
    if (editing.value && formId.value === item.id) cancelEdit()
    await load()
  } catch (exception) {
    error.value = exception.message
  }
}

async function onImagePick(event) {
  const file = event.target.files && event.target.files[0]
  if (!file || !formId.value) return
  saving.value = true
  error.value = ''
  notice.value = ''
  try {
    await uploadSpeciesImage(formId.value, file)
    imageState.value = '示例图已更新'
    notice.value = '示例图片已更新'
    await load()
  } catch (exception) {
    error.value = exception.message
  } finally {
    saving.value = false
    event.target.value = ''
  }
}

async function importAll() {
  busy.value = true
  error.value = ''
  notice.value = ''
  try {
    const body = await importSpecies()
    const result = body.data || {}
    notice.value = `模型类别已导入：新增 ${result.created}，跳过 ${result.skipped}`
    await load()
  } catch (exception) {
    error.value = exception.message
  } finally {
    busy.value = false
  }
}

async function clearAll() {
  if (!window.confirm('确定清空整个图鉴？此操作会删除全部鸟种，不可恢复。')) return
  busy.value = true
  error.value = ''
  notice.value = ''
  try {
    await clearSpecies()
    notice.value = '图鉴已清空'
    await load()
  } catch (exception) {
    error.value = exception.message
  } finally {
    busy.value = false
  }
}

async function checkConsistency() {
  busy.value = true
  error.value = ''
  notice.value = ''
  try {
    const body = await checkSpeciesConsistency()
    consistency.value = body.data || null
  } catch (exception) {
    error.value = exception.message
  } finally {
    busy.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.consistency {
  margin-top: 12px;
}

.diff-list {
  margin: 8px 0 0;
  padding-left: 20px;
  font-size: 13px;
  color: var(--muted);
}
</style>
