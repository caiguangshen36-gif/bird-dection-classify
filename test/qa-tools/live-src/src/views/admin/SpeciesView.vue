import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/admin/SpeciesView.vue");import { onMounted, reactive, ref } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"
import PageHeader from "/src/components/PageHeader.vue"
import {
  checkSpeciesConsistency,
  createSpecies,
  importSpecies,
  listAdminSpecies,
  updateSpecies,
  updateSpeciesStatus,
  uploadSpeciesImage,
} from "/src/api/admin.js"


const _sfc_main = {
  __name: 'SpeciesView',
  setup(__props, { expose: __expose }) {
  __expose();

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
  imageState.value = item.imageUrl ? 'å½åæç¤ºä¾å¾' : 'å½åæ ç¤ºä¾å¾'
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
      notice.value = 'é¸ç§å·²æ´æ°'
    } else {
      await createSpecies(payload())
      notice.value = 'é¸ç§å·²åå»º'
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
    notice.value = item.enabled ? `å·²ç¦ç¨ ${item.chineseName}` : `å·²å¯ç¨ ${item.chineseName}`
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
    imageState.value = 'ç¤ºä¾å¾å·²æ´æ°'
    notice.value = 'ç¤ºä¾å¾çå·²æ´æ°'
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
    notice.value = `æ¨¡åç±»å«å·²å¯¼å¥ï¼æ°å¢ ${result.created}ï¼è·³è¿ ${result.skipped}`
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

const __returned__ = { species, page, totalPages, total, loading, error, notice, keyword, keywordInput, enabled, enabledInput, editing, formId, saving, imageState, form, busy, consistency, buildParams, load, applyFilter, changePage, startCreate, startEdit, cancelEdit, payload, save, toggleStatus, onImagePick, importAll, checkConsistency, onMounted, reactive, ref, PageHeader, get checkSpeciesConsistency() { return checkSpeciesConsistency }, get createSpecies() { return createSpecies }, get importSpecies() { return importSpecies }, get listAdminSpecies() { return listAdminSpecies }, get updateSpecies() { return updateSpecies }, get updateSpeciesStatus() { return updateSpeciesStatus }, get uploadSpeciesImage() { return uploadSpeciesImage } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createVNode as _createVNode, toDisplayString as _toDisplayString, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, createElementVNode as _createElementVNode, normalizeClass as _normalizeClass, createTextVNode as _createTextVNode, renderList as _renderList, Fragment as _Fragment, vModelText as _vModelText, withDirectives as _withDirectives, vModelSelect as _vModelSelect, withModifiers as _withModifiers } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "page" }
const _hoisted_2 = { class: "stack" }
const _hoisted_3 = {
  key: 0,
  class: "message error"
}
const _hoisted_4 = {
  key: 1,
  class: "message ok"
}
const _hoisted_5 = { class: "panel" }
const _hoisted_6 = { class: "actions" }
const _hoisted_7 = ["disabled"]
const _hoisted_8 = ["disabled"]
const _hoisted_9 = {
  key: 0,
  class: "consistency"
}
const _hoisted_10 = {
  key: 0,
  class: "diff-list"
}
const _hoisted_11 = {
  key: 1,
  class: "diff-list"
}
const _hoisted_12 = { class: "panel" }
const _hoisted_13 = {
  key: 0,
  class: "empty"
}
const _hoisted_14 = {
  key: 1,
  class: "empty"
}
const _hoisted_15 = {
  key: 0,
  class: "hint"
}
const _hoisted_16 = { class: "table-wrap" }
const _hoisted_17 = { class: "actions" }
const _hoisted_18 = ["onClick"]
const _hoisted_19 = ["onClick"]
const _hoisted_20 = {
  key: 3,
  class: "pager"
}
const _hoisted_21 = { class: "actions" }
const _hoisted_22 = ["disabled"]
const _hoisted_23 = ["disabled"]
const _hoisted_24 = {
  key: 2,
  class: "panel"
}
const _hoisted_25 = { class: "field" }
const _hoisted_26 = { class: "field" }
const _hoisted_27 = { class: "field" }
const _hoisted_28 = { class: "field" }
const _hoisted_29 = { class: "field" }
const _hoisted_30 = { class: "field" }
const _hoisted_31 = {
  key: 0,
  class: "field"
}
const _hoisted_32 = { class: "file-row" }
const _hoisted_33 = { class: "hint" }
const _hoisted_34 = { class: "actions" }
const _hoisted_35 = ["disabled"]

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return (_openBlock(), _createElementBlock("section", _hoisted_1, [
    _createVNode($setup["PageHeader"], {
      title: "å¾é´ç®¡ç",
      description: "ç»´æ¤é¸ç§ä¸­æåãè±æåãå­¦åãç®ä»ãåå¸åç¤ºä¾å¾çãç±»å«ç¼å·ä¸è½éå¤ã"
    }),
    _createElementVNode("div", _hoisted_2, [
      ($setup.error)
        ? (_openBlock(), _createElementBlock("p", _hoisted_3, _toDisplayString($setup.error), 1 /* TEXT */))
        : _createCommentVNode("v-if", true),
      ($setup.notice)
        ? (_openBlock(), _createElementBlock("p", _hoisted_4, _toDisplayString($setup.notice), 1 /* TEXT */))
        : _createCommentVNode("v-if", true),
      _createElementVNode("div", _hoisted_5, [
        _createElementVNode("div", _hoisted_6, [
          _createElementVNode("button", {
            class: "btn",
            type: "button",
            disabled: $setup.busy,
            onClick: $setup.importAll
          }, "å¯¼å¥æ¨¡åç±»å«", 8 /* PROPS */, _hoisted_7),
          _createElementVNode("button", {
            class: "btn secondary",
            type: "button",
            disabled: $setup.busy,
            onClick: $setup.checkConsistency
          }, "ä¸è´æ§æ£æ¥", 8 /* PROPS */, _hoisted_8),
          _createElementVNode("button", {
            class: "btn secondary",
            type: "button",
            onClick: $setup.startCreate
          }, "æ°å¢é¸ç§")
        ]),
        ($setup.consistency)
          ? (_openBlock(), _createElementBlock("div", _hoisted_9, [
              _createElementVNode("p", null, [
                _createTextVNode(" æ¨¡å " + _toDisplayString($setup.consistency.modelVersion) + "ï¼ ", 1 /* TEXT */),
                _createElementVNode("span", {
                  class: _normalizeClass($setup.consistency.consistent ? 'status-success' : 'status-failed')
                }, _toDisplayString($setup.consistency.consistent ? 'ä¸å¾é´ä¸è´' : 'å­å¨å·®å¼'), 3 /* TEXT, CLASS */),
                _createTextVNode(" ï¼å¹é " + _toDisplayString($setup.consistency.matched.length) + "ï¼ç¼ºå¤± " + _toDisplayString($setup.consistency.missingInDatabase.length) + "ï¼ åç§°ä¸ä¸è´ " + _toDisplayString($setup.consistency.nameMismatches.length) + "ï¼å¾é´å¤ä½ " + _toDisplayString($setup.consistency.extraInDatabase.length) + "ï¼ ", 1 /* TEXT */)
              ]),
              ($setup.consistency.missingInDatabase.length)
                ? (_openBlock(), _createElementBlock("ul", _hoisted_10, [
                    (_openBlock(true), _createElementBlock(_Fragment, null, _renderList($setup.consistency.missingInDatabase, (m) => {
                      return (_openBlock(), _createElementBlock("li", {
                        key: m.classId
                      }, " ç¼ºå¤±ï¼#" + _toDisplayString(m.classId) + " " + _toDisplayString(m.speciesName), 1 /* TEXT */))
                    }), 128 /* KEYED_FRAGMENT */))
                  ]))
                : _createCommentVNode("v-if", true),
              ($setup.consistency.nameMismatches.length)
                ? (_openBlock(), _createElementBlock("ul", _hoisted_11, [
                    (_openBlock(true), _createElementBlock(_Fragment, null, _renderList($setup.consistency.nameMismatches, (m) => {
                      return (_openBlock(), _createElementBlock("li", {
                        key: m.id
                      }, " åç§°ä¸ä¸è´ï¼#" + _toDisplayString(m.classId) + " æ¨¡åã" + _toDisplayString(m.modelName) + "ã/ å¾é´ã" + _toDisplayString(m.chineseName) + "ã ", 1 /* TEXT */))
                    }), 128 /* KEYED_FRAGMENT */))
                  ]))
                : _createCommentVNode("v-if", true)
            ]))
          : _createCommentVNode("v-if", true)
      ]),
      _createElementVNode("div", _hoisted_12, [
        _createElementVNode("form", {
          class: "filters",
          onSubmit: _withModifiers($setup.applyFilter, ["prevent"])
        }, [
          _withDirectives(_createElementVNode("input", {
            "onUpdate:modelValue": _cache[0] || (_cache[0] = $event => (($setup.keywordInput) = $event)),
            type: "search",
            placeholder: "ä¸­æå / è±æå / å­¦å"
          }, null, 512 /* NEED_PATCH */), [
            [_vModelText, $setup.keywordInput]
          ]),
          _withDirectives(_createElementVNode("select", {
            "onUpdate:modelValue": _cache[1] || (_cache[1] = $event => (($setup.enabledInput) = $event))
          }, [...(_cache[10] || (_cache[10] = [
            _createElementVNode("option", { value: "" }, "å¨é¨ç¶æ", -1 /* CACHED */),
            _createElementVNode("option", { value: "true" }, "å¯ç¨", -1 /* CACHED */),
            _createElementVNode("option", { value: "false" }, "ç¦ç¨", -1 /* CACHED */)
          ]))], 512 /* NEED_PATCH */), [
            [_vModelSelect, $setup.enabledInput]
          ]),
          _cache[11] || (_cache[11] = _createElementVNode("button", {
            class: "btn",
            type: "submit"
          }, "ç­é", -1 /* CACHED */))
        ], 32 /* NEED_HYDRATION */),
        ($setup.loading)
          ? (_openBlock(), _createElementBlock("p", _hoisted_13, "æ­£å¨è¯»åå¾é´ã"))
          : ($setup.species.length === 0)
            ? (_openBlock(), _createElementBlock("p", _hoisted_14, "æ²¡æç¬¦åæ¡ä»¶çé¸ç§ã"))
            : (_openBlock(), _createElementBlock(_Fragment, { key: 2 }, [
                ($setup.totalPages <= 1)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_15, "å± " + _toDisplayString($setup.total) + " ç§", 1 /* TEXT */))
                  : _createCommentVNode("v-if", true),
                _createElementVNode("div", _hoisted_16, [
                  _createElementVNode("table", null, [
                    _cache[12] || (_cache[12] = _createElementVNode("thead", null, [
                      _createElementVNode("tr", null, [
                        _createElementVNode("th", null, "ç±»å«ç¼å·"),
                        _createElementVNode("th", null, "ä¸­æå"),
                        _createElementVNode("th", null, "è±æå"),
                        _createElementVNode("th", null, "å­¦å"),
                        _createElementVNode("th", null, "ç¶æ"),
                        _createElementVNode("th", null, "ç¤ºä¾å¾"),
                        _createElementVNode("th")
                      ])
                    ], -1 /* CACHED */)),
                    _createElementVNode("tbody", null, [
                      (_openBlock(true), _createElementBlock(_Fragment, null, _renderList($setup.species, (item) => {
                        return (_openBlock(), _createElementBlock("tr", {
                          key: item.id
                        }, [
                          _createElementVNode("td", null, _toDisplayString(item.classId), 1 /* TEXT */),
                          _createElementVNode("td", null, _toDisplayString(item.chineseName), 1 /* TEXT */),
                          _createElementVNode("td", null, _toDisplayString(item.englishName || 'â'), 1 /* TEXT */),
                          _createElementVNode("td", null, _toDisplayString(item.scientificName || 'â'), 1 /* TEXT */),
                          _createElementVNode("td", {
                            class: _normalizeClass(item.enabled ? 'status-success' : 'status-failed')
                          }, _toDisplayString(item.enabled ? 'å¯ç¨' : 'ç¦ç¨'), 3 /* TEXT, CLASS */),
                          _createElementVNode("td", null, _toDisplayString(item.imageUrl ? 'æ' : 'æ '), 1 /* TEXT */),
                          _createElementVNode("td", null, [
                            _createElementVNode("div", _hoisted_17, [
                              _createElementVNode("button", {
                                class: "btn secondary",
                                type: "button",
                                onClick: $event => ($setup.startEdit(item))
                              }, "ç¼è¾", 8 /* PROPS */, _hoisted_18),
                              _createElementVNode("button", {
                                class: "btn secondary",
                                type: "button",
                                onClick: $event => ($setup.toggleStatus(item))
                              }, _toDisplayString(item.enabled ? 'ç¦ç¨' : 'å¯ç¨'), 9 /* TEXT, PROPS */, _hoisted_19)
                            ])
                          ])
                        ]))
                      }), 128 /* KEYED_FRAGMENT */))
                    ])
                  ])
                ])
              ], 64 /* STABLE_FRAGMENT */)),
        (!$setup.loading && $setup.totalPages > 1)
          ? (_openBlock(), _createElementBlock("div", _hoisted_20, [
              _createElementVNode("span", null, "ç¬¬ " + _toDisplayString($setup.page + 1) + " / " + _toDisplayString($setup.totalPages) + " é¡µï¼å± " + _toDisplayString($setup.total) + " ç§", 1 /* TEXT */),
              _createElementVNode("div", _hoisted_21, [
                _createElementVNode("button", {
                  class: "btn secondary",
                  type: "button",
                  disabled: $setup.page === 0 || $setup.loading,
                  onClick: _cache[2] || (_cache[2] = $event => ($setup.changePage($setup.page - 1)))
                }, "ä¸ä¸é¡µ", 8 /* PROPS */, _hoisted_22),
                _createElementVNode("button", {
                  class: "btn secondary",
                  type: "button",
                  disabled: $setup.page + 1 >= $setup.totalPages || $setup.loading,
                  onClick: _cache[3] || (_cache[3] = $event => ($setup.changePage($setup.page + 1)))
                }, "ä¸ä¸é¡µ", 8 /* PROPS */, _hoisted_23)
              ])
            ]))
          : _createCommentVNode("v-if", true)
      ]),
      ($setup.editing)
        ? (_openBlock(), _createElementBlock("div", _hoisted_24, [
            _createElementVNode("h2", null, _toDisplayString($setup.formId ? `ç¼è¾é¸ç§ #${$setup.formId}` : 'æ°å¢é¸ç§'), 1 /* TEXT */),
            _createElementVNode("form", {
              class: "form",
              onSubmit: _withModifiers($setup.save, ["prevent"])
            }, [
              _createElementVNode("label", _hoisted_25, [
                _cache[13] || (_cache[13] = _createElementVNode("span", null, "ç±»å«ç¼å·", -1 /* CACHED */)),
                _withDirectives(_createElementVNode("input", {
                  "onUpdate:modelValue": _cache[4] || (_cache[4] = $event => (($setup.form.classId) = $event)),
                  type: "number",
                  min: "0",
                  required: ""
                }, null, 512 /* NEED_PATCH */), [
                  [_vModelText, $setup.form.classId]
                ])
              ]),
              _createElementVNode("label", _hoisted_26, [
                _cache[14] || (_cache[14] = _createElementVNode("span", null, "ä¸­æå", -1 /* CACHED */)),
                _withDirectives(_createElementVNode("input", {
                  "onUpdate:modelValue": _cache[5] || (_cache[5] = $event => (($setup.form.chineseName) = $event)),
                  type: "text",
                  required: "",
                  maxlength: "100"
                }, null, 512 /* NEED_PATCH */), [
                  [_vModelText, $setup.form.chineseName]
                ])
              ]),
              _createElementVNode("label", _hoisted_27, [
                _cache[15] || (_cache[15] = _createElementVNode("span", null, "è±æå", -1 /* CACHED */)),
                _withDirectives(_createElementVNode("input", {
                  "onUpdate:modelValue": _cache[6] || (_cache[6] = $event => (($setup.form.englishName) = $event)),
                  type: "text",
                  maxlength: "100"
                }, null, 512 /* NEED_PATCH */), [
                  [_vModelText, $setup.form.englishName]
                ])
              ]),
              _createElementVNode("label", _hoisted_28, [
                _cache[16] || (_cache[16] = _createElementVNode("span", null, "å­¦å", -1 /* CACHED */)),
                _withDirectives(_createElementVNode("input", {
                  "onUpdate:modelValue": _cache[7] || (_cache[7] = $event => (($setup.form.scientificName) = $event)),
                  type: "text",
                  maxlength: "150"
                }, null, 512 /* NEED_PATCH */), [
                  [_vModelText, $setup.form.scientificName]
                ])
              ]),
              _createElementVNode("label", _hoisted_29, [
                _cache[17] || (_cache[17] = _createElementVNode("span", null, "ç®ä»", -1 /* CACHED */)),
                _withDirectives(_createElementVNode("textarea", {
                  "onUpdate:modelValue": _cache[8] || (_cache[8] = $event => (($setup.form.description) = $event)),
                  maxlength: "5000"
                }, null, 512 /* NEED_PATCH */), [
                  [_vModelText, $setup.form.description]
                ])
              ]),
              _createElementVNode("label", _hoisted_30, [
                _cache[18] || (_cache[18] = _createElementVNode("span", null, "åå¸", -1 /* CACHED */)),
                _withDirectives(_createElementVNode("textarea", {
                  "onUpdate:modelValue": _cache[9] || (_cache[9] = $event => (($setup.form.distribution) = $event)),
                  maxlength: "5000"
                }, null, 512 /* NEED_PATCH */), [
                  [_vModelText, $setup.form.distribution]
                ])
              ]),
              ($setup.formId)
                ? (_openBlock(), _createElementBlock("div", _hoisted_31, [
                    _cache[19] || (_cache[19] = _createElementVNode("span", null, "ç¤ºä¾å¾çï¼å¯éï¼", -1 /* CACHED */)),
                    _createElementVNode("div", _hoisted_32, [
                      _createElementVNode("input", {
                        type: "file",
                        accept: "image/*",
                        onChange: $setup.onImagePick
                      }, null, 32 /* NEED_HYDRATION */),
                      _createElementVNode("span", _hoisted_33, _toDisplayString($setup.imageState), 1 /* TEXT */)
                    ])
                  ]))
                : _createCommentVNode("v-if", true),
              _createElementVNode("div", _hoisted_34, [
                _createElementVNode("button", {
                  class: "btn",
                  type: "submit",
                  disabled: $setup.saving
                }, "ä¿å­", 8 /* PROPS */, _hoisted_35),
                _createElementVNode("button", {
                  class: "btn secondary",
                  type: "button",
                  onClick: $setup.cancelEdit
                }, "åæ¶")
              ])
            ], 32 /* NEED_HYDRATION */)
          ]))
        : _createCommentVNode("v-if", true)
    ])
  ]))
}

import "/src/views/admin/SpeciesView.vue?vue&type=style&index=0&scoped=0cb8322e&lang.css"

_sfc_main.__hmrId = "0cb8322e"
typeof __VUE_HMR_RUNTIME__ !== 'undefined' && __VUE_HMR_RUNTIME__.createRecord(_sfc_main.__hmrId, _sfc_main)
import.meta.hot.on('file-changed', ({ file }) => {
  __VUE_HMR_RUNTIME__.CHANGED_FILE = file
})
import.meta.hot.accept(mod => {
  if (!mod) return
  const { default: updated, _rerender_only } = mod
  if (_rerender_only) {
    __VUE_HMR_RUNTIME__.rerender(updated.__hmrId, updated.render)
  } else {
    __VUE_HMR_RUNTIME__.reload(updated.__hmrId, updated)
  }
})
import _export_sfc from "/@id/__x00__plugin-vue:export-helper"
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__scopeId',"data-v-0cb8322e"],['__file',"D:/test_data/code/web-platform/frontend/src/views/admin/SpeciesView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiU3BlY2llc1ZpZXcudnVlIl0sInNvdXJjZXNDb250ZW50IjpbIjx0ZW1wbGF0ZT5cbiAgPHNlY3Rpb24gY2xhc3M9XCJwYWdlXCI+XG4gICAgPFBhZ2VIZWFkZXIgdGl0bGU9XCLlm77pibTnrqHnkIZcIiBkZXNjcmlwdGlvbj1cIue7tOaKpOm4n+enjeS4reaWh+WQjeOAgeiLseaWh+WQjeOAgeWtpuWQjeOAgeeugOS7i+OAgeWIhuW4g+WSjOekuuS+i+WbvueJh+OAguexu+WIq+e8luWPt+S4jeiDvemHjeWkjeOAglwiIC8+XG4gICAgPGRpdiBjbGFzcz1cInN0YWNrXCI+XG4gICAgICA8cCB2LWlmPVwiZXJyb3JcIiBjbGFzcz1cIm1lc3NhZ2UgZXJyb3JcIj57eyBlcnJvciB9fTwvcD5cbiAgICAgIDxwIHYtaWY9XCJub3RpY2VcIiBjbGFzcz1cIm1lc3NhZ2Ugb2tcIj57eyBub3RpY2UgfX08L3A+XG5cbiAgICAgIDxkaXYgY2xhc3M9XCJwYW5lbFwiPlxuICAgICAgICA8ZGl2IGNsYXNzPVwiYWN0aW9uc1wiPlxuICAgICAgICAgIDxidXR0b24gY2xhc3M9XCJidG5cIiB0eXBlPVwiYnV0dG9uXCIgOmRpc2FibGVkPVwiYnVzeVwiIEBjbGljaz1cImltcG9ydEFsbFwiPuWvvOWFpeaooeWei+exu+WIqzwvYnV0dG9uPlxuICAgICAgICAgIDxidXR0b24gY2xhc3M9XCJidG4gc2Vjb25kYXJ5XCIgdHlwZT1cImJ1dHRvblwiIDpkaXNhYmxlZD1cImJ1c3lcIiBAY2xpY2s9XCJjaGVja0NvbnNpc3RlbmN5XCI+5LiA6Ie05oCn5qOA5p+lPC9idXR0b24+XG4gICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0biBzZWNvbmRhcnlcIiB0eXBlPVwiYnV0dG9uXCIgQGNsaWNrPVwic3RhcnRDcmVhdGVcIj7mlrDlop7puJ/np408L2J1dHRvbj5cbiAgICAgICAgPC9kaXY+XG4gICAgICAgIDxkaXYgdi1pZj1cImNvbnNpc3RlbmN5XCIgY2xhc3M9XCJjb25zaXN0ZW5jeVwiPlxuICAgICAgICAgIDxwPlxuICAgICAgICAgICAg5qih5Z6LIHt7IGNvbnNpc3RlbmN5Lm1vZGVsVmVyc2lvbiB9fe+8mlxuICAgICAgICAgICAgPHNwYW4gOmNsYXNzPVwiY29uc2lzdGVuY3kuY29uc2lzdGVudCA/ICdzdGF0dXMtc3VjY2VzcycgOiAnc3RhdHVzLWZhaWxlZCdcIj5cbiAgICAgICAgICAgICAge3sgY29uc2lzdGVuY3kuY29uc2lzdGVudCA/ICfkuI7lm77pibTkuIDoh7QnIDogJ+WtmOWcqOW3ruW8gicgfX1cbiAgICAgICAgICAgIDwvc3Bhbj5cbiAgICAgICAgICAgIO+8iOWMuemFjSB7eyBjb25zaXN0ZW5jeS5tYXRjaGVkLmxlbmd0aCB9fe+8jOe8uuWksSB7eyBjb25zaXN0ZW5jeS5taXNzaW5nSW5EYXRhYmFzZS5sZW5ndGggfX3vvIxcbiAgICAgICAgICAgIOWQjeensOS4jeS4gOiHtCB7eyBjb25zaXN0ZW5jeS5uYW1lTWlzbWF0Y2hlcy5sZW5ndGggfX3vvIzlm77pibTlpJrkvZkge3sgY29uc2lzdGVuY3kuZXh0cmFJbkRhdGFiYXNlLmxlbmd0aCB9fe+8iVxuICAgICAgICAgIDwvcD5cbiAgICAgICAgICA8dWwgdi1pZj1cImNvbnNpc3RlbmN5Lm1pc3NpbmdJbkRhdGFiYXNlLmxlbmd0aFwiIGNsYXNzPVwiZGlmZi1saXN0XCI+XG4gICAgICAgICAgICA8bGkgdi1mb3I9XCJtIGluIGNvbnNpc3RlbmN5Lm1pc3NpbmdJbkRhdGFiYXNlXCIgOmtleT1cIm0uY2xhc3NJZFwiPlxuICAgICAgICAgICAgICDnvLrlpLHvvJoje3sgbS5jbGFzc0lkIH19IHt7IG0uc3BlY2llc05hbWUgfX1cbiAgICAgICAgICAgIDwvbGk+XG4gICAgICAgICAgPC91bD5cbiAgICAgICAgICA8dWwgdi1pZj1cImNvbnNpc3RlbmN5Lm5hbWVNaXNtYXRjaGVzLmxlbmd0aFwiIGNsYXNzPVwiZGlmZi1saXN0XCI+XG4gICAgICAgICAgICA8bGkgdi1mb3I9XCJtIGluIGNvbnNpc3RlbmN5Lm5hbWVNaXNtYXRjaGVzXCIgOmtleT1cIm0uaWRcIj5cbiAgICAgICAgICAgICAg5ZCN56ew5LiN5LiA6Ie077yaI3t7IG0uY2xhc3NJZCB9fSDmqKHlnovjgIx7eyBtLm1vZGVsTmFtZSB9feOAjS8g5Zu+6Ym044CMe3sgbS5jaGluZXNlTmFtZSB9feOAjVxuICAgICAgICAgICAgPC9saT5cbiAgICAgICAgICA8L3VsPlxuICAgICAgICA8L2Rpdj5cbiAgICAgIDwvZGl2PlxuXG4gICAgICA8ZGl2IGNsYXNzPVwicGFuZWxcIj5cbiAgICAgICAgPGZvcm0gY2xhc3M9XCJmaWx0ZXJzXCIgQHN1Ym1pdC5wcmV2ZW50PVwiYXBwbHlGaWx0ZXJcIj5cbiAgICAgICAgICA8aW5wdXQgdi1tb2RlbD1cImtleXdvcmRJbnB1dFwiIHR5cGU9XCJzZWFyY2hcIiBwbGFjZWhvbGRlcj1cIuS4reaWh+WQjSAvIOiLseaWh+WQjSAvIOWtpuWQjVwiIC8+XG4gICAgICAgICAgPHNlbGVjdCB2LW1vZGVsPVwiZW5hYmxlZElucHV0XCI+XG4gICAgICAgICAgICA8b3B0aW9uIHZhbHVlPVwiXCI+5YWo6YOo54q25oCBPC9vcHRpb24+XG4gICAgICAgICAgICA8b3B0aW9uIHZhbHVlPVwidHJ1ZVwiPuWQr+eUqDwvb3B0aW9uPlxuICAgICAgICAgICAgPG9wdGlvbiB2YWx1ZT1cImZhbHNlXCI+56aB55SoPC9vcHRpb24+XG4gICAgICAgICAgPC9zZWxlY3Q+XG4gICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0blwiIHR5cGU9XCJzdWJtaXRcIj7nrZvpgIk8L2J1dHRvbj5cbiAgICAgICAgPC9mb3JtPlxuXG4gICAgICAgIDxwIHYtaWY9XCJsb2FkaW5nXCIgY2xhc3M9XCJlbXB0eVwiPuato+WcqOivu+WPluWbvumJtOOAgjwvcD5cbiAgICAgICAgPHAgdi1lbHNlLWlmPVwic3BlY2llcy5sZW5ndGggPT09IDBcIiBjbGFzcz1cImVtcHR5XCI+5rKh5pyJ56ym5ZCI5p2h5Lu255qE6bif56eN44CCPC9wPlxuICAgICAgICA8dGVtcGxhdGUgdi1lbHNlPlxuICAgICAgICAgIDxwIHYtaWY9XCJ0b3RhbFBhZ2VzIDw9IDFcIiBjbGFzcz1cImhpbnRcIj7lhbEge3sgdG90YWwgfX0g56eNPC9wPlxuICAgICAgICAgIDxkaXYgY2xhc3M9XCJ0YWJsZS13cmFwXCI+XG4gICAgICAgICAgICA8dGFibGU+XG4gICAgICAgICAgICAgIDx0aGVhZD5cbiAgICAgICAgICAgICAgICA8dHI+XG4gICAgICAgICAgICAgICAgICA8dGg+57G75Yir57yW5Y+3PC90aD5cbiAgICAgICAgICAgICAgICAgIDx0aD7kuK3mloflkI08L3RoPlxuICAgICAgICAgICAgICAgICAgPHRoPuiLseaWh+WQjTwvdGg+XG4gICAgICAgICAgICAgICAgICA8dGg+5a2m5ZCNPC90aD5cbiAgICAgICAgICAgICAgICAgIDx0aD7nirbmgIE8L3RoPlxuICAgICAgICAgICAgICAgICAgPHRoPuekuuS+i+WbvjwvdGg+XG4gICAgICAgICAgICAgICAgICA8dGg+PC90aD5cbiAgICAgICAgICAgICAgICA8L3RyPlxuICAgICAgICAgICAgICA8L3RoZWFkPlxuICAgICAgICAgICAgICA8dGJvZHk+XG4gICAgICAgICAgICAgICAgPHRyIHYtZm9yPVwiaXRlbSBpbiBzcGVjaWVzXCIgOmtleT1cIml0ZW0uaWRcIj5cbiAgICAgICAgICAgICAgICAgIDx0ZD57eyBpdGVtLmNsYXNzSWQgfX08L3RkPlxuICAgICAgICAgICAgICAgICAgPHRkPnt7IGl0ZW0uY2hpbmVzZU5hbWUgfX08L3RkPlxuICAgICAgICAgICAgICAgICAgPHRkPnt7IGl0ZW0uZW5nbGlzaE5hbWUgfHwgJ+KAlCcgfX08L3RkPlxuICAgICAgICAgICAgICAgICAgPHRkPnt7IGl0ZW0uc2NpZW50aWZpY05hbWUgfHwgJ+KAlCcgfX08L3RkPlxuICAgICAgICAgICAgICAgICAgPHRkIDpjbGFzcz1cIml0ZW0uZW5hYmxlZCA/ICdzdGF0dXMtc3VjY2VzcycgOiAnc3RhdHVzLWZhaWxlZCdcIj57eyBpdGVtLmVuYWJsZWQgPyAn5ZCv55SoJyA6ICfnpoHnlKgnIH19PC90ZD5cbiAgICAgICAgICAgICAgICAgIDx0ZD57eyBpdGVtLmltYWdlVXJsID8gJ+aciScgOiAn5pegJyB9fTwvdGQ+XG4gICAgICAgICAgICAgICAgICA8dGQ+XG4gICAgICAgICAgICAgICAgICAgIDxkaXYgY2xhc3M9XCJhY3Rpb25zXCI+XG4gICAgICAgICAgICAgICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0biBzZWNvbmRhcnlcIiB0eXBlPVwiYnV0dG9uXCIgQGNsaWNrPVwic3RhcnRFZGl0KGl0ZW0pXCI+57yW6L6RPC9idXR0b24+XG4gICAgICAgICAgICAgICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0biBzZWNvbmRhcnlcIiB0eXBlPVwiYnV0dG9uXCIgQGNsaWNrPVwidG9nZ2xlU3RhdHVzKGl0ZW0pXCI+e3sgaXRlbS5lbmFibGVkID8gJ+emgeeUqCcgOiAn5ZCv55SoJyB9fTwvYnV0dG9uPlxuICAgICAgICAgICAgICAgICAgICA8L2Rpdj5cbiAgICAgICAgICAgICAgICAgIDwvdGQ+XG4gICAgICAgICAgICAgICAgPC90cj5cbiAgICAgICAgICAgICAgPC90Ym9keT5cbiAgICAgICAgICAgIDwvdGFibGU+XG4gICAgICAgICAgPC9kaXY+XG4gICAgICAgIDwvdGVtcGxhdGU+XG4gICAgICAgIDxkaXYgdi1pZj1cIiFsb2FkaW5nICYmIHRvdGFsUGFnZXMgPiAxXCIgY2xhc3M9XCJwYWdlclwiPlxuICAgICAgICAgIDxzcGFuPuesrCB7eyBwYWdlICsgMSB9fSAvIHt7IHRvdGFsUGFnZXMgfX0g6aG177yM5YWxIHt7IHRvdGFsIH19IOenjTwvc3Bhbj5cbiAgICAgICAgICA8ZGl2IGNsYXNzPVwiYWN0aW9uc1wiPlxuICAgICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0biBzZWNvbmRhcnlcIiB0eXBlPVwiYnV0dG9uXCIgOmRpc2FibGVkPVwicGFnZSA9PT0gMCB8fCBsb2FkaW5nXCIgQGNsaWNrPVwiY2hhbmdlUGFnZShwYWdlIC0gMSlcIj7kuIrkuIDpobU8L2J1dHRvbj5cbiAgICAgICAgICAgIDxidXR0b24gY2xhc3M9XCJidG4gc2Vjb25kYXJ5XCIgdHlwZT1cImJ1dHRvblwiIDpkaXNhYmxlZD1cInBhZ2UgKyAxID49IHRvdGFsUGFnZXMgfHwgbG9hZGluZ1wiIEBjbGljaz1cImNoYW5nZVBhZ2UocGFnZSArIDEpXCI+5LiL5LiA6aG1PC9idXR0b24+XG4gICAgICAgICAgPC9kaXY+XG4gICAgICAgIDwvZGl2PlxuICAgICAgPC9kaXY+XG5cbiAgICAgIDxkaXYgdi1pZj1cImVkaXRpbmdcIiBjbGFzcz1cInBhbmVsXCI+XG4gICAgICAgIDxoMj57eyBmb3JtSWQgPyBg57yW6L6R6bif56eNICMke2Zvcm1JZH1gIDogJ+aWsOWinum4n+enjScgfX08L2gyPlxuICAgICAgICA8Zm9ybSBjbGFzcz1cImZvcm1cIiBAc3VibWl0LnByZXZlbnQ9XCJzYXZlXCI+XG4gICAgICAgICAgPGxhYmVsIGNsYXNzPVwiZmllbGRcIj5cbiAgICAgICAgICAgIDxzcGFuPuexu+WIq+e8luWPtzwvc3Bhbj5cbiAgICAgICAgICAgIDxpbnB1dCB2LW1vZGVsPVwiZm9ybS5jbGFzc0lkXCIgdHlwZT1cIm51bWJlclwiIG1pbj1cIjBcIiByZXF1aXJlZCAvPlxuICAgICAgICAgIDwvbGFiZWw+XG4gICAgICAgICAgPGxhYmVsIGNsYXNzPVwiZmllbGRcIj5cbiAgICAgICAgICAgIDxzcGFuPuS4reaWh+WQjTwvc3Bhbj5cbiAgICAgICAgICAgIDxpbnB1dCB2LW1vZGVsPVwiZm9ybS5jaGluZXNlTmFtZVwiIHR5cGU9XCJ0ZXh0XCIgcmVxdWlyZWQgbWF4bGVuZ3RoPVwiMTAwXCIgLz5cbiAgICAgICAgICA8L2xhYmVsPlxuICAgICAgICAgIDxsYWJlbCBjbGFzcz1cImZpZWxkXCI+XG4gICAgICAgICAgICA8c3Bhbj7oi7HmloflkI08L3NwYW4+XG4gICAgICAgICAgICA8aW5wdXQgdi1tb2RlbD1cImZvcm0uZW5nbGlzaE5hbWVcIiB0eXBlPVwidGV4dFwiIG1heGxlbmd0aD1cIjEwMFwiIC8+XG4gICAgICAgICAgPC9sYWJlbD5cbiAgICAgICAgICA8bGFiZWwgY2xhc3M9XCJmaWVsZFwiPlxuICAgICAgICAgICAgPHNwYW4+5a2m5ZCNPC9zcGFuPlxuICAgICAgICAgICAgPGlucHV0IHYtbW9kZWw9XCJmb3JtLnNjaWVudGlmaWNOYW1lXCIgdHlwZT1cInRleHRcIiBtYXhsZW5ndGg9XCIxNTBcIiAvPlxuICAgICAgICAgIDwvbGFiZWw+XG4gICAgICAgICAgPGxhYmVsIGNsYXNzPVwiZmllbGRcIj5cbiAgICAgICAgICAgIDxzcGFuPueugOS7izwvc3Bhbj5cbiAgICAgICAgICAgIDx0ZXh0YXJlYSB2LW1vZGVsPVwiZm9ybS5kZXNjcmlwdGlvblwiIG1heGxlbmd0aD1cIjUwMDBcIj48L3RleHRhcmVhPlxuICAgICAgICAgIDwvbGFiZWw+XG4gICAgICAgICAgPGxhYmVsIGNsYXNzPVwiZmllbGRcIj5cbiAgICAgICAgICAgIDxzcGFuPuWIhuW4gzwvc3Bhbj5cbiAgICAgICAgICAgIDx0ZXh0YXJlYSB2LW1vZGVsPVwiZm9ybS5kaXN0cmlidXRpb25cIiBtYXhsZW5ndGg9XCI1MDAwXCI+PC90ZXh0YXJlYT5cbiAgICAgICAgICA8L2xhYmVsPlxuICAgICAgICAgIDxkaXYgdi1pZj1cImZvcm1JZFwiIGNsYXNzPVwiZmllbGRcIj5cbiAgICAgICAgICAgIDxzcGFuPuekuuS+i+WbvueJh++8iOWPr+mAie+8iTwvc3Bhbj5cbiAgICAgICAgICAgIDxkaXYgY2xhc3M9XCJmaWxlLXJvd1wiPlxuICAgICAgICAgICAgICA8aW5wdXQgdHlwZT1cImZpbGVcIiBhY2NlcHQ9XCJpbWFnZS8qXCIgQGNoYW5nZT1cIm9uSW1hZ2VQaWNrXCIgLz5cbiAgICAgICAgICAgICAgPHNwYW4gY2xhc3M9XCJoaW50XCI+e3sgaW1hZ2VTdGF0ZSB9fTwvc3Bhbj5cbiAgICAgICAgICAgIDwvZGl2PlxuICAgICAgICAgIDwvZGl2PlxuICAgICAgICAgIDxkaXYgY2xhc3M9XCJhY3Rpb25zXCI+XG4gICAgICAgICAgICA8YnV0dG9uIGNsYXNzPVwiYnRuXCIgdHlwZT1cInN1Ym1pdFwiIDpkaXNhYmxlZD1cInNhdmluZ1wiPuS/neWtmDwvYnV0dG9uPlxuICAgICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0biBzZWNvbmRhcnlcIiB0eXBlPVwiYnV0dG9uXCIgQGNsaWNrPVwiY2FuY2VsRWRpdFwiPuWPlua2iDwvYnV0dG9uPlxuICAgICAgICAgIDwvZGl2PlxuICAgICAgICA8L2Zvcm0+XG4gICAgICA8L2Rpdj5cbiAgICA8L2Rpdj5cbiAgPC9zZWN0aW9uPlxuPC90ZW1wbGF0ZT5cblxuPHNjcmlwdCBzZXR1cD5cbmltcG9ydCB7IG9uTW91bnRlZCwgcmVhY3RpdmUsIHJlZiB9IGZyb20gJ3Z1ZSdcbmltcG9ydCBQYWdlSGVhZGVyIGZyb20gJy4uLy4uL2NvbXBvbmVudHMvUGFnZUhlYWRlci52dWUnXG5pbXBvcnQge1xuICBjaGVja1NwZWNpZXNDb25zaXN0ZW5jeSxcbiAgY3JlYXRlU3BlY2llcyxcbiAgaW1wb3J0U3BlY2llcyxcbiAgbGlzdEFkbWluU3BlY2llcyxcbiAgdXBkYXRlU3BlY2llcyxcbiAgdXBkYXRlU3BlY2llc1N0YXR1cyxcbiAgdXBsb2FkU3BlY2llc0ltYWdlLFxufSBmcm9tICcuLi8uLi9hcGkvYWRtaW4nXG5cbmNvbnN0IHNwZWNpZXMgPSByZWYoW10pXG5jb25zdCBwYWdlID0gcmVmKDApXG5jb25zdCB0b3RhbFBhZ2VzID0gcmVmKDApXG5jb25zdCB0b3RhbCA9IHJlZigwKVxuY29uc3QgbG9hZGluZyA9IHJlZihmYWxzZSlcbmNvbnN0IGVycm9yID0gcmVmKCcnKVxuY29uc3Qgbm90aWNlID0gcmVmKCcnKVxuXG5jb25zdCBrZXl3b3JkID0gcmVmKCcnKVxuY29uc3Qga2V5d29yZElucHV0ID0gcmVmKCcnKVxuY29uc3QgZW5hYmxlZCA9IHJlZihudWxsKVxuY29uc3QgZW5hYmxlZElucHV0ID0gcmVmKCcnKVxuXG5jb25zdCBlZGl0aW5nID0gcmVmKGZhbHNlKVxuY29uc3QgZm9ybUlkID0gcmVmKG51bGwpXG5jb25zdCBzYXZpbmcgPSByZWYoZmFsc2UpXG5jb25zdCBpbWFnZVN0YXRlID0gcmVmKCcnKVxuY29uc3QgZm9ybSA9IHJlYWN0aXZlKHsgY2xhc3NJZDogbnVsbCwgY2hpbmVzZU5hbWU6ICcnLCBlbmdsaXNoTmFtZTogJycsIHNjaWVudGlmaWNOYW1lOiAnJywgZGVzY3JpcHRpb246ICcnLCBkaXN0cmlidXRpb246ICcnIH0pXG5cbmNvbnN0IGJ1c3kgPSByZWYoZmFsc2UpXG5jb25zdCBjb25zaXN0ZW5jeSA9IHJlZihudWxsKVxuXG5mdW5jdGlvbiBidWlsZFBhcmFtcygpIHtcbiAgY29uc3QgcGFyYW1zID0geyBwYWdlOiBwYWdlLnZhbHVlLCBzaXplOiAyMCB9XG4gIGlmIChrZXl3b3JkLnZhbHVlKSBwYXJhbXMua2V5d29yZCA9IGtleXdvcmQudmFsdWVcbiAgaWYgKGVuYWJsZWQudmFsdWUgIT09IG51bGwpIHBhcmFtcy5lbmFibGVkID0gZW5hYmxlZC52YWx1ZVxuICByZXR1cm4gcGFyYW1zXG59XG5cbmFzeW5jIGZ1bmN0aW9uIGxvYWQoKSB7XG4gIGxvYWRpbmcudmFsdWUgPSB0cnVlXG4gIGVycm9yLnZhbHVlID0gJydcbiAgdHJ5IHtcbiAgICBjb25zdCBib2R5ID0gYXdhaXQgbGlzdEFkbWluU3BlY2llcyhidWlsZFBhcmFtcygpKVxuICAgIGNvbnN0IGRhdGEgPSBib2R5LmRhdGEgfHwge31cbiAgICBzcGVjaWVzLnZhbHVlID0gZGF0YS5jb250ZW50IHx8IFtdXG4gICAgdG90YWxQYWdlcy52YWx1ZSA9IGRhdGEudG90YWxQYWdlcyB8fCAwXG4gICAgdG90YWwudmFsdWUgPSBkYXRhLnRvdGFsRWxlbWVudHMgfHwgMFxuICAgIGlmIChwYWdlLnZhbHVlID4gMCAmJiBwYWdlLnZhbHVlID49IHRvdGFsUGFnZXMudmFsdWUpIHtcbiAgICAgIHBhZ2UudmFsdWUgPSBNYXRoLm1heCh0b3RhbFBhZ2VzLnZhbHVlIC0gMSwgMClcbiAgICAgIHJldHVybiBsb2FkKClcbiAgICB9XG4gIH0gY2F0Y2ggKGV4Y2VwdGlvbikge1xuICAgIGVycm9yLnZhbHVlID0gZXhjZXB0aW9uLm1lc3NhZ2VcbiAgfSBmaW5hbGx5IHtcbiAgICBsb2FkaW5nLnZhbHVlID0gZmFsc2VcbiAgfVxufVxuXG5mdW5jdGlvbiBhcHBseUZpbHRlcigpIHtcbiAga2V5d29yZC52YWx1ZSA9IGtleXdvcmRJbnB1dC52YWx1ZS50cmltKClcbiAgZW5hYmxlZC52YWx1ZSA9IGVuYWJsZWRJbnB1dC52YWx1ZSA9PT0gJycgPyBudWxsIDogZW5hYmxlZElucHV0LnZhbHVlID09PSAndHJ1ZSdcbiAgcGFnZS52YWx1ZSA9IDBcbiAgbG9hZCgpXG59XG5cbmZ1bmN0aW9uIGNoYW5nZVBhZ2UobmV4dCkge1xuICBwYWdlLnZhbHVlID0gbmV4dFxuICBsb2FkKClcbn1cblxuZnVuY3Rpb24gc3RhcnRDcmVhdGUoKSB7XG4gIGZvcm1JZC52YWx1ZSA9IG51bGxcbiAgZm9ybS5jbGFzc0lkID0gbnVsbFxuICBmb3JtLmNoaW5lc2VOYW1lID0gJydcbiAgZm9ybS5lbmdsaXNoTmFtZSA9ICcnXG4gIGZvcm0uc2NpZW50aWZpY05hbWUgPSAnJ1xuICBmb3JtLmRlc2NyaXB0aW9uID0gJydcbiAgZm9ybS5kaXN0cmlidXRpb24gPSAnJ1xuICBpbWFnZVN0YXRlLnZhbHVlID0gJydcbiAgZWRpdGluZy52YWx1ZSA9IHRydWVcbiAgbm90aWNlLnZhbHVlID0gJydcbn1cblxuZnVuY3Rpb24gc3RhcnRFZGl0KGl0ZW0pIHtcbiAgZm9ybUlkLnZhbHVlID0gaXRlbS5pZFxuICBmb3JtLmNsYXNzSWQgPSBpdGVtLmNsYXNzSWRcbiAgZm9ybS5jaGluZXNlTmFtZSA9IGl0ZW0uY2hpbmVzZU5hbWUgfHwgJydcbiAgZm9ybS5lbmdsaXNoTmFtZSA9IGl0ZW0uZW5nbGlzaE5hbWUgfHwgJydcbiAgZm9ybS5zY2llbnRpZmljTmFtZSA9IGl0ZW0uc2NpZW50aWZpY05hbWUgfHwgJydcbiAgZm9ybS5kZXNjcmlwdGlvbiA9IGl0ZW0uZGVzY3JpcHRpb24gfHwgJydcbiAgZm9ybS5kaXN0cmlidXRpb24gPSBpdGVtLmRpc3RyaWJ1dGlvbiB8fCAnJ1xuICBpbWFnZVN0YXRlLnZhbHVlID0gaXRlbS5pbWFnZVVybCA/ICflvZPliY3mnInnpLrkvovlm74nIDogJ+W9k+WJjeaXoOekuuS+i+WbvidcbiAgZWRpdGluZy52YWx1ZSA9IHRydWVcbiAgbm90aWNlLnZhbHVlID0gJydcbn1cblxuZnVuY3Rpb24gY2FuY2VsRWRpdCgpIHtcbiAgZWRpdGluZy52YWx1ZSA9IGZhbHNlXG4gIGZvcm1JZC52YWx1ZSA9IG51bGxcbn1cblxuZnVuY3Rpb24gcGF5bG9hZCgpIHtcbiAgcmV0dXJuIHtcbiAgICBjbGFzc0lkOiBOdW1iZXIoZm9ybS5jbGFzc0lkKSxcbiAgICBjaGluZXNlTmFtZTogZm9ybS5jaGluZXNlTmFtZS50cmltKCksXG4gICAgZW5nbGlzaE5hbWU6IGZvcm0uZW5nbGlzaE5hbWUudHJpbSgpLFxuICAgIHNjaWVudGlmaWNOYW1lOiBmb3JtLnNjaWVudGlmaWNOYW1lLnRyaW0oKSxcbiAgICBkZXNjcmlwdGlvbjogZm9ybS5kZXNjcmlwdGlvbi50cmltKCksXG4gICAgZGlzdHJpYnV0aW9uOiBmb3JtLmRpc3RyaWJ1dGlvbi50cmltKCksXG4gIH1cbn1cblxuYXN5bmMgZnVuY3Rpb24gc2F2ZSgpIHtcbiAgc2F2aW5nLnZhbHVlID0gdHJ1ZVxuICBlcnJvci52YWx1ZSA9ICcnXG4gIG5vdGljZS52YWx1ZSA9ICcnXG4gIHRyeSB7XG4gICAgaWYgKGZvcm1JZC52YWx1ZSkge1xuICAgICAgYXdhaXQgdXBkYXRlU3BlY2llcyhmb3JtSWQudmFsdWUsIHBheWxvYWQoKSlcbiAgICAgIG5vdGljZS52YWx1ZSA9ICfpuJ/np43lt7Lmm7TmlrAnXG4gICAgfSBlbHNlIHtcbiAgICAgIGF3YWl0IGNyZWF0ZVNwZWNpZXMocGF5bG9hZCgpKVxuICAgICAgbm90aWNlLnZhbHVlID0gJ+m4n+enjeW3suWIm+W7uidcbiAgICB9XG4gICAgZWRpdGluZy52YWx1ZSA9IGZhbHNlXG4gICAgZm9ybUlkLnZhbHVlID0gbnVsbFxuICAgIGF3YWl0IGxvYWQoKVxuICB9IGNhdGNoIChleGNlcHRpb24pIHtcbiAgICBlcnJvci52YWx1ZSA9IGV4Y2VwdGlvbi5tZXNzYWdlXG4gIH0gZmluYWxseSB7XG4gICAgc2F2aW5nLnZhbHVlID0gZmFsc2VcbiAgfVxufVxuXG5hc3luYyBmdW5jdGlvbiB0b2dnbGVTdGF0dXMoaXRlbSkge1xuICBlcnJvci52YWx1ZSA9ICcnXG4gIG5vdGljZS52YWx1ZSA9ICcnXG4gIHRyeSB7XG4gICAgYXdhaXQgdXBkYXRlU3BlY2llc1N0YXR1cyhpdGVtLmlkLCAhaXRlbS5lbmFibGVkKVxuICAgIG5vdGljZS52YWx1ZSA9IGl0ZW0uZW5hYmxlZCA/IGDlt7LnpoHnlKggJHtpdGVtLmNoaW5lc2VOYW1lfWAgOiBg5bey5ZCv55SoICR7aXRlbS5jaGluZXNlTmFtZX1gXG4gICAgYXdhaXQgbG9hZCgpXG4gIH0gY2F0Y2ggKGV4Y2VwdGlvbikge1xuICAgIGVycm9yLnZhbHVlID0gZXhjZXB0aW9uLm1lc3NhZ2VcbiAgfVxufVxuXG5hc3luYyBmdW5jdGlvbiBvbkltYWdlUGljayhldmVudCkge1xuICBjb25zdCBmaWxlID0gZXZlbnQudGFyZ2V0LmZpbGVzICYmIGV2ZW50LnRhcmdldC5maWxlc1swXVxuICBpZiAoIWZpbGUgfHwgIWZvcm1JZC52YWx1ZSkgcmV0dXJuXG4gIHNhdmluZy52YWx1ZSA9IHRydWVcbiAgZXJyb3IudmFsdWUgPSAnJ1xuICBub3RpY2UudmFsdWUgPSAnJ1xuICB0cnkge1xuICAgIGF3YWl0IHVwbG9hZFNwZWNpZXNJbWFnZShmb3JtSWQudmFsdWUsIGZpbGUpXG4gICAgaW1hZ2VTdGF0ZS52YWx1ZSA9ICfnpLrkvovlm77lt7Lmm7TmlrAnXG4gICAgbm90aWNlLnZhbHVlID0gJ+ekuuS+i+WbvueJh+W3suabtOaWsCdcbiAgICBhd2FpdCBsb2FkKClcbiAgfSBjYXRjaCAoZXhjZXB0aW9uKSB7XG4gICAgZXJyb3IudmFsdWUgPSBleGNlcHRpb24ubWVzc2FnZVxuICB9IGZpbmFsbHkge1xuICAgIHNhdmluZy52YWx1ZSA9IGZhbHNlXG4gICAgZXZlbnQudGFyZ2V0LnZhbHVlID0gJydcbiAgfVxufVxuXG5hc3luYyBmdW5jdGlvbiBpbXBvcnRBbGwoKSB7XG4gIGJ1c3kudmFsdWUgPSB0cnVlXG4gIGVycm9yLnZhbHVlID0gJydcbiAgbm90aWNlLnZhbHVlID0gJydcbiAgdHJ5IHtcbiAgICBjb25zdCBib2R5ID0gYXdhaXQgaW1wb3J0U3BlY2llcygpXG4gICAgY29uc3QgcmVzdWx0ID0gYm9keS5kYXRhIHx8IHt9XG4gICAgbm90aWNlLnZhbHVlID0gYOaooeWei+exu+WIq+W3suWvvOWFpe+8muaWsOWiniAke3Jlc3VsdC5jcmVhdGVkfe+8jOi3s+i/hyAke3Jlc3VsdC5za2lwcGVkfWBcbiAgICBhd2FpdCBsb2FkKClcbiAgfSBjYXRjaCAoZXhjZXB0aW9uKSB7XG4gICAgZXJyb3IudmFsdWUgPSBleGNlcHRpb24ubWVzc2FnZVxuICB9IGZpbmFsbHkge1xuICAgIGJ1c3kudmFsdWUgPSBmYWxzZVxuICB9XG59XG5cbmFzeW5jIGZ1bmN0aW9uIGNoZWNrQ29uc2lzdGVuY3koKSB7XG4gIGJ1c3kudmFsdWUgPSB0cnVlXG4gIGVycm9yLnZhbHVlID0gJydcbiAgbm90aWNlLnZhbHVlID0gJydcbiAgdHJ5IHtcbiAgICBjb25zdCBib2R5ID0gYXdhaXQgY2hlY2tTcGVjaWVzQ29uc2lzdGVuY3koKVxuICAgIGNvbnNpc3RlbmN5LnZhbHVlID0gYm9keS5kYXRhIHx8IG51bGxcbiAgfSBjYXRjaCAoZXhjZXB0aW9uKSB7XG4gICAgZXJyb3IudmFsdWUgPSBleGNlcHRpb24ubWVzc2FnZVxuICB9IGZpbmFsbHkge1xuICAgIGJ1c3kudmFsdWUgPSBmYWxzZVxuICB9XG59XG5cbm9uTW91bnRlZChsb2FkKVxuPC9zY3JpcHQ+XG5cbjxzdHlsZSBzY29wZWQ+XG4uY29uc2lzdGVuY3kge1xuICBtYXJnaW4tdG9wOiAxMnB4O1xufVxuXG4uZGlmZi1saXN0IHtcbiAgbWFyZ2luOiA4cHggMCAwO1xuICBwYWRkaW5nLWxlZnQ6IDIwcHg7XG4gIGZvbnQtc2l6ZTogMTNweDtcbiAgY29sb3I6IHZhcigtLW11dGVkKTtcbn1cbjwvc3R5bGU+XG4iXSwibWFwcGluZ3MiOiJBQXdJQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUM3QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3ZELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDUCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2YsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDZixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNsQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNmLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3JCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7Ozs7Ozs7O0FBRXZCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDeEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNuQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7QUFFckIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMzQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7QUFFM0IsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdkIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDeEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7O0FBRWhJLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7QUFFNUIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3ZCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDOUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMzRCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDZDs7QUFFQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3JCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNqQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNOLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNyRCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQy9CLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzFELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25ELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDSixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDWixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENBQUM7QUFDRjs7QUFFQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdkIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDakYsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDZixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1A7O0FBRUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzFCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDUDs7QUFFQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdkIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3BCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN2QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3JCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCOztBQUVBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDekIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3ZCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDNUIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDaEQsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzVDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdkQsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEI7O0FBRUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQjs7QUFFQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25CLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1QsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDakMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDOUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMxQyxDQUFDLENBQUM7QUFDRjs7QUFFQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDakIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDTixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDakQsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDM0IsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1gsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25DLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzNCLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDSixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2YsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1osQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3ZCLENBQUMsQ0FBQztBQUNGOztBQUVBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ04sQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwRCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEYsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDZixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDO0FBQ0Y7O0FBRUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNsQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6RCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbkMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3BCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNqQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNsQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNOLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMvQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUM5QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMzQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNmLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNsQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNaLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN2QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUIsQ0FBQyxDQUFDO0FBQ0Y7O0FBRUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDM0IsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ04sQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNyQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNqQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNyRSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNmLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNsQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNaLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3JCLENBQUMsQ0FBQztBQUNGOztBQUVBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ04sQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQy9DLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDeEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1osQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckIsQ0FBQyxDQUFDO0FBQ0Y7O0FBRUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDOzs7Ozs7Ozs7O3FCQTdVSCxLQUFLLEVBQUMsTUFBTTtxQkFFZCxLQUFLLEVBQUMsT0FBTzs7O0VBQ0EsS0FBSyxFQUFDLGVBQWU7Ozs7RUFDcEIsS0FBSyxFQUFDLFlBQVk7O3FCQUU5QixLQUFLLEVBQUMsT0FBTztxQkFDWCxLQUFLLEVBQUMsU0FBUzs7Ozs7RUFLSSxLQUFLLEVBQUMsYUFBYTs7OztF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
