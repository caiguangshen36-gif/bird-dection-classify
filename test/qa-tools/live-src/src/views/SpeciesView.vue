import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/SpeciesView.vue");import { onMounted, ref } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"
import PageHeader from "/src/components/PageHeader.vue"
import { listSpecies } from "/src/api/species.js"


const _sfc_main = {
  __name: 'SpeciesView',
  setup(__props, { expose: __expose }) {
  __expose();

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

const __returned__ = { species, keyword, keywordInput, page, totalPages, total, loading, error, load, applySearch, changePage, onMounted, ref, PageHeader, get listSpecies() { return listSpecies } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createVNode as _createVNode, vModelText as _vModelText, createElementVNode as _createElementVNode, withDirectives as _withDirectives, withModifiers as _withModifiers, toDisplayString as _toDisplayString, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, renderList as _renderList, Fragment as _Fragment, createTextVNode as _createTextVNode, resolveComponent as _resolveComponent, withCtx as _withCtx } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "page" }
const _hoisted_2 = { class: "panel" }
const _hoisted_3 = {
  key: 0,
  class: "message error"
}
const _hoisted_4 = {
  key: 1,
  class: "empty"
}
const _hoisted_5 = {
  key: 2,
  class: "empty"
}
const _hoisted_6 = {
  key: 0,
  class: "hint"
}
const _hoisted_7 = { class: "table-wrap" }
const _hoisted_8 = {
  key: 4,
  class: "pager"
}
const _hoisted_9 = { class: "actions" }
const _hoisted_10 = ["disabled"]
const _hoisted_11 = ["disabled"]

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_router_link = _resolveComponent("router-link")

  return (_openBlock(), _createElementBlock("section", _hoisted_1, [
    _createVNode($setup["PageHeader"], {
      title: "å¾é´",
      description: "æä¸­æåãè±æåæå­¦åæ¥æ¾é¸ç§ï¼ç¹å»æ¥çç®ä»ãåå¸åç¤ºä¾å¾çã"
    }),
    _createElementVNode("div", _hoisted_2, [
      _createElementVNode("form", {
        class: "filters",
        onSubmit: _withModifiers($setup.applySearch, ["prevent"])
      }, [
        _withDirectives(_createElementVNode("input", {
          "onUpdate:modelValue": _cache[0] || (_cache[0] = $event => (($setup.keywordInput) = $event)),
          type: "search",
          placeholder: "ä¸­æå / è±æå / å­¦å"
        }, null, 512 /* NEED_PATCH */), [
          [_vModelText, $setup.keywordInput]
        ]),
        _cache[3] || (_cache[3] = _createElementVNode("button", {
          class: "btn",
          type: "submit"
        }, "æç´¢", -1 /* CACHED */))
      ], 32 /* NEED_HYDRATION */),
      ($setup.error)
        ? (_openBlock(), _createElementBlock("p", _hoisted_3, _toDisplayString($setup.error), 1 /* TEXT */))
        : ($setup.loading)
          ? (_openBlock(), _createElementBlock("p", _hoisted_4, "æ­£å¨è¯»åå¾é´ã"))
          : ($setup.species.length === 0)
            ? (_openBlock(), _createElementBlock("p", _hoisted_5, "æ²¡ææ¾å°å¹éçé¸ç§ã"))
            : (_openBlock(), _createElementBlock(_Fragment, { key: 3 }, [
                ($setup.totalPages <= 1)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_6, "å± " + _toDisplayString($setup.total) + " ç§", 1 /* TEXT */))
                  : _createCommentVNode("v-if", true),
                _createElementVNode("div", _hoisted_7, [
                  _createElementVNode("table", null, [
                    _cache[5] || (_cache[5] = _createElementVNode("thead", null, [
                      _createElementVNode("tr", null, [
                        _createElementVNode("th", null, "ç±»å«ç¼å·"),
                        _createElementVNode("th", null, "ä¸­æå"),
                        _createElementVNode("th", null, "è±æå"),
                        _createElementVNode("th", null, "å­¦å"),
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
                          _createElementVNode("td", null, [
                            _createVNode(_component_router_link, {
                              to: `/species/${item.id}`
                            }, {
                              default: _withCtx(() => [...(_cache[4] || (_cache[4] = [
                                _createTextVNode("è¯¦æ", -1 /* CACHED */)
                              ]))]),
                              _: 1 /* STABLE */
                            }, 8 /* PROPS */, ["to"])
                          ])
                        ]))
                      }), 128 /* KEYED_FRAGMENT */))
                    ])
                  ])
                ])
              ], 64 /* STABLE_FRAGMENT */)),
      (!$setup.error && $setup.totalPages > 1)
        ? (_openBlock(), _createElementBlock("div", _hoisted_8, [
            _createElementVNode("span", null, "ç¬¬ " + _toDisplayString($setup.page + 1) + " / " + _toDisplayString($setup.totalPages) + " é¡µï¼å± " + _toDisplayString($setup.total) + " ç§", 1 /* TEXT */),
            _createElementVNode("div", _hoisted_9, [
              _createElementVNode("button", {
                class: "btn secondary",
                type: "button",
                disabled: $setup.page === 0 || $setup.loading,
                onClick: _cache[1] || (_cache[1] = $event => ($setup.changePage($setup.page - 1)))
              }, "ä¸ä¸é¡µ", 8 /* PROPS */, _hoisted_10),
              _createElementVNode("button", {
                class: "btn secondary",
                type: "button",
                disabled: $setup.page + 1 >= $setup.totalPages || $setup.loading,
                onClick: _cache[2] || (_cache[2] = $event => ($setup.changePage($setup.page + 1)))
              }, "ä¸ä¸é¡µ", 8 /* PROPS */, _hoisted_11)
            ])
          ]))
        : _createCommentVNode("v-if", true)
    ])
  ]))
}


_sfc_main.__hmrId = "ad27ba7d"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__file',"D:/test_data/code/web-platform/frontend/src/views/SpeciesView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiU3BlY2llc1ZpZXcudnVlIl0sInNvdXJjZXNDb250ZW50IjpbIjx0ZW1wbGF0ZT5cbiAgPHNlY3Rpb24gY2xhc3M9XCJwYWdlXCI+XG4gICAgPFBhZ2VIZWFkZXIgdGl0bGU9XCLlm77pibRcIiBkZXNjcmlwdGlvbj1cIuaMieS4reaWh+WQjeOAgeiLseaWh+WQjeaIluWtpuWQjeafpeaJvum4n+enje+8jOeCueWHu+afpeeci+eugOS7i+OAgeWIhuW4g+WSjOekuuS+i+WbvueJh+OAglwiIC8+XG4gICAgPGRpdiBjbGFzcz1cInBhbmVsXCI+XG4gICAgICA8Zm9ybSBjbGFzcz1cImZpbHRlcnNcIiBAc3VibWl0LnByZXZlbnQ9XCJhcHBseVNlYXJjaFwiPlxuICAgICAgICA8aW5wdXQgdi1tb2RlbD1cImtleXdvcmRJbnB1dFwiIHR5cGU9XCJzZWFyY2hcIiBwbGFjZWhvbGRlcj1cIuS4reaWh+WQjSAvIOiLseaWh+WQjSAvIOWtpuWQjVwiIC8+XG4gICAgICAgIDxidXR0b24gY2xhc3M9XCJidG5cIiB0eXBlPVwic3VibWl0XCI+5pCc57SiPC9idXR0b24+XG4gICAgICA8L2Zvcm0+XG4gICAgICA8cCB2LWlmPVwiZXJyb3JcIiBjbGFzcz1cIm1lc3NhZ2UgZXJyb3JcIj57eyBlcnJvciB9fTwvcD5cbiAgICAgIDxwIHYtZWxzZS1pZj1cImxvYWRpbmdcIiBjbGFzcz1cImVtcHR5XCI+5q2j5Zyo6K+75Y+W5Zu+6Ym044CCPC9wPlxuICAgICAgPHAgdi1lbHNlLWlmPVwic3BlY2llcy5sZW5ndGggPT09IDBcIiBjbGFzcz1cImVtcHR5XCI+5rKh5pyJ5om+5Yiw5Yy56YWN55qE6bif56eN44CCPC9wPlxuICAgICAgPHRlbXBsYXRlIHYtZWxzZT5cbiAgICAgICAgPHAgdi1pZj1cInRvdGFsUGFnZXMgPD0gMVwiIGNsYXNzPVwiaGludFwiPuWFsSB7eyB0b3RhbCB9fSDnp408L3A+XG4gICAgICAgIDxkaXYgY2xhc3M9XCJ0YWJsZS13cmFwXCI+XG4gICAgICAgICAgPHRhYmxlPlxuICAgICAgICAgICAgPHRoZWFkPlxuICAgICAgICAgICAgICA8dHI+XG4gICAgICAgICAgICAgICAgPHRoPuexu+WIq+e8luWPtzwvdGg+XG4gICAgICAgICAgICAgICAgPHRoPuS4reaWh+WQjTwvdGg+XG4gICAgICAgICAgICAgICAgPHRoPuiLseaWh+WQjTwvdGg+XG4gICAgICAgICAgICAgICAgPHRoPuWtpuWQjTwvdGg+XG4gICAgICAgICAgICAgICAgPHRoPjwvdGg+XG4gICAgICAgICAgICAgIDwvdHI+XG4gICAgICAgICAgICA8L3RoZWFkPlxuICAgICAgICAgICAgPHRib2R5PlxuICAgICAgICAgICAgICA8dHIgdi1mb3I9XCJpdGVtIGluIHNwZWNpZXNcIiA6a2V5PVwiaXRlbS5pZFwiPlxuICAgICAgICAgICAgICAgIDx0ZD57eyBpdGVtLmNsYXNzSWQgfX08L3RkPlxuICAgICAgICAgICAgICAgIDx0ZD57eyBpdGVtLmNoaW5lc2VOYW1lIH19PC90ZD5cbiAgICAgICAgICAgICAgICA8dGQ+e3sgaXRlbS5lbmdsaXNoTmFtZSB8fCAn4oCUJyB9fTwvdGQ+XG4gICAgICAgICAgICAgICAgPHRkPnt7IGl0ZW0uc2NpZW50aWZpY05hbWUgfHwgJ+KAlCcgfX08L3RkPlxuICAgICAgICAgICAgICAgIDx0ZD48cm91dGVyLWxpbmsgOnRvPVwiYC9zcGVjaWVzLyR7aXRlbS5pZH1gXCI+6K+m5oOFPC9yb3V0ZXItbGluaz48L3RkPlxuICAgICAgICAgICAgICA8L3RyPlxuICAgICAgICAgICAgPC90Ym9keT5cbiAgICAgICAgICA8L3RhYmxlPlxuICAgICAgICA8L2Rpdj5cbiAgICAgIDwvdGVtcGxhdGU+XG4gICAgICA8ZGl2IHYtaWY9XCIhZXJyb3IgJiYgdG90YWxQYWdlcyA+IDFcIiBjbGFzcz1cInBhZ2VyXCI+XG4gICAgICAgIDxzcGFuPuesrCB7eyBwYWdlICsgMSB9fSAvIHt7IHRvdGFsUGFnZXMgfX0g6aG177yM5YWxIHt7IHRvdGFsIH19IOenjTwvc3Bhbj5cbiAgICAgICAgPGRpdiBjbGFzcz1cImFjdGlvbnNcIj5cbiAgICAgICAgICA8YnV0dG9uIGNsYXNzPVwiYnRuIHNlY29uZGFyeVwiIHR5cGU9XCJidXR0b25cIiA6ZGlzYWJsZWQ9XCJwYWdlID09PSAwIHx8IGxvYWRpbmdcIiBAY2xpY2s9XCJjaGFuZ2VQYWdlKHBhZ2UgLSAxKVwiPuS4iuS4gOmhtTwvYnV0dG9uPlxuICAgICAgICAgIDxidXR0b24gY2xhc3M9XCJidG4gc2Vjb25kYXJ5XCIgdHlwZT1cImJ1dHRvblwiIDpkaXNhYmxlZD1cInBhZ2UgKyAxID49IHRvdGFsUGFnZXMgfHwgbG9hZGluZ1wiIEBjbGljaz1cImNoYW5nZVBhZ2UocGFnZSArIDEpXCI+5LiL5LiA6aG1PC9idXR0b24+XG4gICAgICAgIDwvZGl2PlxuICAgICAgPC9kaXY+XG4gICAgPC9kaXY+XG4gIDwvc2VjdGlvbj5cbjwvdGVtcGxhdGU+XG5cbjxzY3JpcHQgc2V0dXA+XG5pbXBvcnQgeyBvbk1vdW50ZWQsIHJlZiB9IGZyb20gJ3Z1ZSdcbmltcG9ydCBQYWdlSGVhZGVyIGZyb20gJy4uL2NvbXBvbmVudHMvUGFnZUhlYWRlci52dWUnXG5pbXBvcnQgeyBsaXN0U3BlY2llcyB9IGZyb20gJy4uL2FwaS9zcGVjaWVzJ1xuXG5jb25zdCBzcGVjaWVzID0gcmVmKFtdKVxuY29uc3Qga2V5d29yZCA9IHJlZignJylcbmNvbnN0IGtleXdvcmRJbnB1dCA9IHJlZignJylcbmNvbnN0IHBhZ2UgPSByZWYoMClcbmNvbnN0IHRvdGFsUGFnZXMgPSByZWYoMClcbmNvbnN0IHRvdGFsID0gcmVmKDApXG5jb25zdCBsb2FkaW5nID0gcmVmKGZhbHNlKVxuY29uc3QgZXJyb3IgPSByZWYoJycpXG5cbmFzeW5jIGZ1bmN0aW9uIGxvYWQoKSB7XG4gIGxvYWRpbmcudmFsdWUgPSB0cnVlXG4gIGVycm9yLnZhbHVlID0gJydcbiAgdHJ5IHtcbiAgICBjb25zdCBib2R5ID0gYXdhaXQgbGlzdFNwZWNpZXMoa2V5d29yZC52YWx1ZSwgcGFnZS52YWx1ZSwgMjApXG4gICAgY29uc3QgZGF0YSA9IGJvZHkuZGF0YSB8fCB7fVxuICAgIHNwZWNpZXMudmFsdWUgPSBkYXRhLmNvbnRlbnQgfHwgW11cbiAgICB0b3RhbFBhZ2VzLnZhbHVlID0gZGF0YS50b3RhbFBhZ2VzIHx8IDBcbiAgICB0b3RhbC52YWx1ZSA9IGRhdGEudG90YWxFbGVtZW50cyB8fCAwXG4gICAgaWYgKHBhZ2UudmFsdWUgPiAwICYmIHBhZ2UudmFsdWUgPj0gdG90YWxQYWdlcy52YWx1ZSkge1xuICAgICAgcGFnZS52YWx1ZSA9IE1hdGgubWF4KHRvdGFsUGFnZXMudmFsdWUgLSAxLCAwKVxuICAgICAgcmV0dXJuIGxvYWQoKVxuICAgIH1cbiAgfSBjYXRjaCAoZXhjZXB0aW9uKSB7XG4gICAgZXJyb3IudmFsdWUgPSBleGNlcHRpb24ubWVzc2FnZVxuICB9IGZpbmFsbHkge1xuICAgIGxvYWRpbmcudmFsdWUgPSBmYWxzZVxuICB9XG59XG5cbmZ1bmN0aW9uIGFwcGx5U2VhcmNoKCkge1xuICBrZXl3b3JkLnZhbHVlID0ga2V5d29yZElucHV0LnZhbHVlLnRyaW0oKVxuICBwYWdlLnZhbHVlID0gMFxuICBsb2FkKClcbn1cblxuZnVuY3Rpb24gY2hhbmdlUGFnZShuZXh0KSB7XG4gIHBhZ2UudmFsdWUgPSBuZXh0XG4gIGxvYWQoKVxufVxuXG5vbk1vdW50ZWQobG9hZClcbjwvc2NyaXB0PlxuIl0sIm1hcHBpbmdzIjoiQUFnREEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25DLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDcEQsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7Ozs7Ozs7QUFFM0MsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzNCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbkIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7O0FBRXBCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ04sQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNoRSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQy9CLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzFELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25ELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDSixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDWixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENBQUM7QUFDRjs7QUFFQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdkIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDZixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1A7O0FBRUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzFCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDUDs7QUFFQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7Ozs7Ozs7Ozs7cUJBM0ZILEtBQUssRUFBQyxNQUFNO3FCQUVkLEtBQUssRUFBQyxPQUFPOzs7RUFLQSxLQUFLLEVBQUMsZUFBZTs7OztFQUNkLEtBQUssRUFBQyxPQUFPOzs7O0VBQ0EsS0FBSyxFQUFDLE9BQU87Ozs7RUFFckIsS0FBSyxFQUFDLE1BQU07O3FCQUNqQyxLQUFLLEVBQUMsWUFBWTs7O0VBdUJZLEtBQUssRUFBQyxPQUFPOztxQkFFM0MsS0FBSyxFQUFDLFNBQVM7Ozs7Ozs7d0JBckMxQixvQkEyQ1UsV0EzQ1YsVUEyQ1U7SUExQ1IsYUFBdUU7TUFBM0QsS0FBSyxFQUFDLElBQUk7TUFBQyxXQUFXLEVBQUMsaUNBQWlDOztJQUNwRSxvQkF3Q00sT0F4Q04sVUF3Q007TUF2Q0osb0JBR087UUFIRCxLQUFLLEVBQUMsU0FBUztRQUFFLFFBQU0saUJBQVUsa0JBQVc7O3dCQUNoRCxvQkFBMkU7dUVBQTNELG1CQUFZO1VBQUUsSUFBSSxFQUFDLFFBQVE7VUFBQyxXQUFXLEVBQUMsZ0JBQWdCOzt3QkFBeEQsbUJBQVk7O2tDQUM1QixvQkFBNkM7VUFBckMsS0FBSyxFQUFDLEtBQUs7VUFBQyxJQUFJLEVBQUMsUUFBUTtXQUFDLElBQUU7O09BRTdCLFlBQUs7eUJBQWQsb0JBQXFELEtBQXJELFVBQXFELG1CQUFaLFlBQUs7V0FDaEMsY0FBTzsyQkFBckIsb0JBQWdELEtBQWhELFVBQWdELEVBQVgsU0FBTzthQUM5QixjQUFPLENBQUMsTUFBTTs2QkFBNUIsb0JBQWdFLEtBQWhFLFVBQWdFLEVBQWQsWUFBVTs2QkFDNUQsb0JBd0JXO2lCQXZCQSxpQkFBVTttQ0FBbkIsb0JBQTBELEtBQTFELFVBQTBELEVBQW5CLElBQUUsb0JBQUcsWUFBSyxJQUFHLElBQUU7O2dCQUN0RCxvQkFxQk0sT0FyQk4sVUFxQk07a0JBcEJKLG9CQW1CUTs4Q0FsQk4sb0JBUVE7c0JBUE4sb0JBTUs7d0JBTEgsb0JBQWEsWUFBVCxNQUFJO3dCQUNSLG9CQUFZLFlBQVIsS0FBRzt3QkFDUCxvQkFBWSxZQUFSLEtBQUc7d0JBQ1Asb0JBQVcsWUFBUCxJQUFFO3dCQUNOLG9CQUFTOzs7b0JBR2Isb0JBUVE7eUNBUE4sb0JBTUssNkJBTmMsY0FBTyxHQUFmLElBQUk7OENBQWYsb0JBTUs7MEJBTndCLEdBQUcsRUFBRSxJQUFJLENBQUMsRUFBRTs7MEJBQ3ZDLG9CQUEyQiw2QkFBcEIsSUFBSSxDQUFDLE9BQU87MEJBQ25CLG9CQUErQiw2QkFBeEIsSUFBSSxDQUFDLFdBQVc7MEJBQ3ZCLG9CQUFzQyw2QkFBL0IsSUFBSSxDQUFDLFdBQVc7MEJBQ3ZCLG9CQUF5Qyw2QkFBbEMsSUFBSSxDQUFDLGNBQWM7MEJBQzFCLG9CQUFrRTs0QkFBOUQsYUFBeUQ7OEJBQTNDLEVBQUUsY0FBYyxJQUFJLENBQUMsRUFBRTs7Z0RBQUksQ0FBRTtpREFBRixJQUFFOzs7Ozs7Ozs7OztRQU03QyxZQUFLLElBQUksaUJBQVU7eUJBQS9CLG9CQU1NLE9BTk4sVUFNTTtZQUxKLG9CQUFrRSxjQUE1RCxJQUFFLG9CQUFHLFdBQUksUUFBTyxLQUFHLG9CQUFHLGlCQUFVLElBQUcsT0FBSyxvQkFBRyxZQUFLLElBQUcsSUFBRTtZQUMzRCxvQkFHTSxPQUhOLFVBR007Y0FGSixvQkFBd0g7Z0JBQWhILEtBQUssRUFBQyxlQUFlO2dCQUFDLElBQUksRUFBQyxRQUFRO2dCQUFFLFFBQVEsRUFBRSxXQUFJLFVBQVUsY0FBTztnQkFBRyxPQUFLLHVDQUFFLGlCQUFVLENBQUMsV0FBSTtpQkFBTyxLQUFHO2NBQy9HLG9CQUFvSTtnQkFBNUgsS0FBSyxFQUFDLGVBQWU7Z0JBQUMsSUFBSSxFQUFDLFFBQVE7Z0JBQUUsUUFBUSxFQUFFLFdBQUksUUFBUSxpQkFBVSxJQUFJLGNBQU87Z0JBQUcsT0FBSyx1Q0FBRSxpQkFBVSxDQUFDLFdBQUk7aUJBQU8sS0FBRyIsImlnbm9yZUxpc3QiOltdfQ==
