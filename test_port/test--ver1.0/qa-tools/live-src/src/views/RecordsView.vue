import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/RecordsView.vue");import { onMounted, ref } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"
import PageHeader from "/src/components/PageHeader.vue"
import { listRecords } from "/src/api/recognition.js"
import { formatDuration, formatTime, statusClass, statusLabel } from "/src/utils/format.js"


const _sfc_main = {
  __name: 'RecordsView',
  setup(__props, { expose: __expose }) {
  __expose();

const records = ref([])
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listRecords(page.value, 10)
    const data = body.data
    records.value = (data.content || []).map((item) => withoutStoredPath(item))
    totalPages.value = data.totalPages || 0
    total.value = data.totalElements || 0
  } catch (exception) {
    error.value = exception.message
  } finally {
    loading.value = false
  }
}

function withoutStoredPath(item) {
  const copy = { ...item }
  delete copy.imagePath
  delete copy.storedPath
  return copy
}

function changePage(next) {
  page.value = next
  load()
}

onMounted(load)

const __returned__ = { records, page, totalPages, total, loading, error, load, withoutStoredPath, changePage, onMounted, ref, PageHeader, get listRecords() { return listRecords }, get formatDuration() { return formatDuration }, get formatTime() { return formatTime }, get statusClass() { return statusClass }, get statusLabel() { return statusLabel } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createVNode as _createVNode, toDisplayString as _toDisplayString, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, createTextVNode as _createTextVNode, resolveComponent as _resolveComponent, withCtx as _withCtx, createElementVNode as _createElementVNode, renderList as _renderList, Fragment as _Fragment, normalizeClass as _normalizeClass } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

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
  key: 3,
  class: "hint"
}
const _hoisted_7 = {
  key: 4,
  class: "table-wrap"
}
const _hoisted_8 = {
  key: 5,
  class: "pager"
}
const _hoisted_9 = { class: "actions" }
const _hoisted_10 = ["disabled"]
const _hoisted_11 = ["disabled"]

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_router_link = _resolveComponent("router-link")

  return (_openBlock(), _createElementBlock("section", _hoisted_1, [
    _createVNode($setup["PageHeader"], {
      title: "è®°å½",
      description: "è¿éåªæ¾ç¤ºå½åè´¦å·ä¸ä¼ è¿çè¯å«è®°å½ã"
    }),
    _createElementVNode("div", _hoisted_2, [
      ($setup.error)
        ? (_openBlock(), _createElementBlock("p", _hoisted_3, _toDisplayString($setup.error), 1 /* TEXT */))
        : ($setup.loading)
          ? (_openBlock(), _createElementBlock("p", _hoisted_4, "æ­£å¨è¯»åè®°å½ã"))
          : ($setup.records.length === 0)
            ? (_openBlock(), _createElementBlock("p", _hoisted_5, [
                _cache[3] || (_cache[3] = _createTextVNode(" è¿æ²¡æè¯å«è®°å½ãå¯ä»¥åå» ", -1 /* CACHED */)),
                _createVNode(_component_router_link, { to: "/recognize" }, {
                  default: _withCtx(() => [...(_cache[2] || (_cache[2] = [
                    _createTextVNode("ä¸ä¼ ä¸å¼ å¾ç", -1 /* CACHED */)
                  ]))]),
                  _: 1 /* STABLE */
                }),
                _cache[4] || (_cache[4] = _createTextVNode("ã ", -1 /* CACHED */))
              ]))
            : _createCommentVNode("v-if", true),
      (!$setup.error && !$setup.loading && $setup.records.length > 0 && $setup.totalPages <= 1)
        ? (_openBlock(), _createElementBlock("p", _hoisted_6, "å± " + _toDisplayString($setup.total) + " æ¡", 1 /* TEXT */))
        : _createCommentVNode("v-if", true),
      (!$setup.error && !$setup.loading && $setup.records.length > 0)
        ? (_openBlock(), _createElementBlock("div", _hoisted_7, [
            _createElementVNode("table", null, [
              _cache[6] || (_cache[6] = _createElementVNode("thead", null, [
                _createElementVNode("tr", null, [
                  _createElementVNode("th", null, "æä»¶"),
                  _createElementVNode("th", null, "ç¶æ"),
                  _createElementVNode("th", null, "ç®æ æ°"),
                  _createElementVNode("th", null, "èæ¶"),
                  _createElementVNode("th", null, "æ¶é´"),
                  _createElementVNode("th")
                ])
              ], -1 /* CACHED */)),
              _createElementVNode("tbody", null, [
                (_openBlock(true), _createElementBlock(_Fragment, null, _renderList($setup.records, (item) => {
                  return (_openBlock(), _createElementBlock("tr", {
                    key: item.id
                  }, [
                    _createElementVNode("td", null, _toDisplayString(item.originalName), 1 /* TEXT */),
                    _createElementVNode("td", {
                      class: _normalizeClass($setup.statusClass(item.status))
                    }, _toDisplayString($setup.statusLabel(item.status)), 3 /* TEXT, CLASS */),
                    _createElementVNode("td", null, _toDisplayString(item.detectionCount), 1 /* TEXT */),
                    _createElementVNode("td", null, _toDisplayString($setup.formatDuration(item.inferenceTimeMs)), 1 /* TEXT */),
                    _createElementVNode("td", null, _toDisplayString($setup.formatTime(item.createdAt)), 1 /* TEXT */),
                    _createElementVNode("td", null, [
                      _createVNode(_component_router_link, {
                        to: `/records/${item.id}`
                      }, {
                        default: _withCtx(() => [...(_cache[5] || (_cache[5] = [
                          _createTextVNode("è¯¦æ", -1 /* CACHED */)
                        ]))]),
                        _: 1 /* STABLE */
                      }, 8 /* PROPS */, ["to"])
                    ])
                  ]))
                }), 128 /* KEYED_FRAGMENT */))
              ])
            ])
          ]))
        : _createCommentVNode("v-if", true),
      (!$setup.error && $setup.totalPages > 1)
        ? (_openBlock(), _createElementBlock("div", _hoisted_8, [
            _createElementVNode("span", null, "ç¬¬ " + _toDisplayString($setup.page + 1) + " / " + _toDisplayString($setup.totalPages) + " é¡µï¼å± " + _toDisplayString($setup.total) + " æ¡", 1 /* TEXT */),
            _createElementVNode("div", _hoisted_9, [
              _createElementVNode("button", {
                class: "btn secondary",
                type: "button",
                disabled: $setup.page === 0 || $setup.loading,
                onClick: _cache[0] || (_cache[0] = $event => ($setup.changePage($setup.page - 1)))
              }, "ä¸ä¸é¡µ", 8 /* PROPS */, _hoisted_10),
              _createElementVNode("button", {
                class: "btn secondary",
                type: "button",
                disabled: $setup.page + 1 >= $setup.totalPages || $setup.loading,
                onClick: _cache[1] || (_cache[1] = $event => ($setup.changePage($setup.page + 1)))
              }, "ä¸ä¸é¡µ", 8 /* PROPS */, _hoisted_11)
            ])
          ]))
        : _createCommentVNode("v-if", true)
    ])
  ]))
}

import "/src/views/RecordsView.vue?vue&type=style&index=0&scoped=0da5e194&lang.css"

_sfc_main.__hmrId = "0da5e194"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__scopeId',"data-v-0da5e194"],['__file',"D:/test_data/code/web-platform/frontend/src/views/RecordsView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiUmVjb3Jkc1ZpZXcudnVlIl0sInNvdXJjZXNDb250ZW50IjpbIjx0ZW1wbGF0ZT5cbiAgPHNlY3Rpb24gY2xhc3M9XCJwYWdlXCI+XG4gICAgPFBhZ2VIZWFkZXIgdGl0bGU9XCLorrDlvZVcIiBkZXNjcmlwdGlvbj1cIui/memHjOWPquaYvuekuuW9k+WJjei0puWPt+S4iuS8oOi/h+eahOivhuWIq+iusOW9leOAglwiIC8+XG4gICAgPGRpdiBjbGFzcz1cInBhbmVsXCI+XG4gICAgICA8cCB2LWlmPVwiZXJyb3JcIiBjbGFzcz1cIm1lc3NhZ2UgZXJyb3JcIj57eyBlcnJvciB9fTwvcD5cbiAgICAgIDxwIHYtZWxzZS1pZj1cImxvYWRpbmdcIiBjbGFzcz1cImVtcHR5XCI+5q2j5Zyo6K+75Y+W6K6w5b2V44CCPC9wPlxuICAgICAgPHAgdi1lbHNlLWlmPVwicmVjb3Jkcy5sZW5ndGggPT09IDBcIiBjbGFzcz1cImVtcHR5XCI+XG4gICAgICAgIOi/mOayoeacieivhuWIq+iusOW9leOAguWPr+S7peWFiOWOuyA8cm91dGVyLWxpbmsgdG89XCIvcmVjb2duaXplXCI+5LiK5Lyg5LiA5byg5Zu+54mHPC9yb3V0ZXItbGluaz7jgIJcbiAgICAgIDwvcD5cbiAgICAgIDxwIHYtaWY9XCIhZXJyb3IgJiYgIWxvYWRpbmcgJiYgcmVjb3Jkcy5sZW5ndGggPiAwICYmIHRvdGFsUGFnZXMgPD0gMVwiIGNsYXNzPVwiaGludFwiPuWFsSB7eyB0b3RhbCB9fSDmnaE8L3A+XG4gICAgICA8ZGl2IHYtaWY9XCIhZXJyb3IgJiYgIWxvYWRpbmcgJiYgcmVjb3Jkcy5sZW5ndGggPiAwXCIgY2xhc3M9XCJ0YWJsZS13cmFwXCI+XG4gICAgICAgIDx0YWJsZT5cbiAgICAgICAgICA8dGhlYWQ+XG4gICAgICAgICAgICA8dHI+XG4gICAgICAgICAgICAgIDx0aD7mlofku7Y8L3RoPlxuICAgICAgICAgICAgICA8dGg+54q25oCBPC90aD5cbiAgICAgICAgICAgICAgPHRoPuebruagh+aVsDwvdGg+XG4gICAgICAgICAgICAgIDx0aD7ogJfml7Y8L3RoPlxuICAgICAgICAgICAgICA8dGg+5pe26Ze0PC90aD5cbiAgICAgICAgICAgICAgPHRoPjwvdGg+XG4gICAgICAgICAgICA8L3RyPlxuICAgICAgICAgIDwvdGhlYWQ+XG4gICAgICAgICAgPHRib2R5PlxuICAgICAgICAgICAgPHRyIHYtZm9yPVwiaXRlbSBpbiByZWNvcmRzXCIgOmtleT1cIml0ZW0uaWRcIj5cbiAgICAgICAgICAgICAgPHRkPnt7IGl0ZW0ub3JpZ2luYWxOYW1lIH19PC90ZD5cbiAgICAgICAgICAgICAgPHRkIDpjbGFzcz1cInN0YXR1c0NsYXNzKGl0ZW0uc3RhdHVzKVwiPnt7IHN0YXR1c0xhYmVsKGl0ZW0uc3RhdHVzKSB9fTwvdGQ+XG4gICAgICAgICAgICAgIDx0ZD57eyBpdGVtLmRldGVjdGlvbkNvdW50IH19PC90ZD5cbiAgICAgICAgICAgICAgPHRkPnt7IGZvcm1hdER1cmF0aW9uKGl0ZW0uaW5mZXJlbmNlVGltZU1zKSB9fTwvdGQ+XG4gICAgICAgICAgICAgIDx0ZD57eyBmb3JtYXRUaW1lKGl0ZW0uY3JlYXRlZEF0KSB9fTwvdGQ+XG4gICAgICAgICAgICAgIDx0ZD48cm91dGVyLWxpbmsgOnRvPVwiYC9yZWNvcmRzLyR7aXRlbS5pZH1gXCI+6K+m5oOFPC9yb3V0ZXItbGluaz48L3RkPlxuICAgICAgICAgICAgPC90cj5cbiAgICAgICAgICA8L3Rib2R5PlxuICAgICAgICA8L3RhYmxlPlxuICAgICAgPC9kaXY+XG4gICAgICA8ZGl2IHYtaWY9XCIhZXJyb3IgJiYgdG90YWxQYWdlcyA+IDFcIiBjbGFzcz1cInBhZ2VyXCI+XG4gICAgICAgIDxzcGFuPuesrCB7eyBwYWdlICsgMSB9fSAvIHt7IHRvdGFsUGFnZXMgfX0g6aG177yM5YWxIHt7IHRvdGFsIH19IOadoTwvc3Bhbj5cbiAgICAgICAgPGRpdiBjbGFzcz1cImFjdGlvbnNcIj5cbiAgICAgICAgICA8YnV0dG9uIGNsYXNzPVwiYnRuIHNlY29uZGFyeVwiIHR5cGU9XCJidXR0b25cIiA6ZGlzYWJsZWQ9XCJwYWdlID09PSAwIHx8IGxvYWRpbmdcIiBAY2xpY2s9XCJjaGFuZ2VQYWdlKHBhZ2UgLSAxKVwiPuS4iuS4gOmhtTwvYnV0dG9uPlxuICAgICAgICAgIDxidXR0b24gY2xhc3M9XCJidG4gc2Vjb25kYXJ5XCIgdHlwZT1cImJ1dHRvblwiIDpkaXNhYmxlZD1cInBhZ2UgKyAxID49IHRvdGFsUGFnZXMgfHwgbG9hZGluZ1wiIEBjbGljaz1cImNoYW5nZVBhZ2UocGFnZSArIDEpXCI+5LiL5LiA6aG1PC9idXR0b24+XG4gICAgICAgIDwvZGl2PlxuICAgICAgPC9kaXY+XG4gICAgPC9kaXY+XG4gIDwvc2VjdGlvbj5cbjwvdGVtcGxhdGU+XG5cbjxzY3JpcHQgc2V0dXA+XG5pbXBvcnQgeyBvbk1vdW50ZWQsIHJlZiB9IGZyb20gJ3Z1ZSdcbmltcG9ydCBQYWdlSGVhZGVyIGZyb20gJy4uL2NvbXBvbmVudHMvUGFnZUhlYWRlci52dWUnXG5pbXBvcnQgeyBsaXN0UmVjb3JkcyB9IGZyb20gJy4uL2FwaS9yZWNvZ25pdGlvbidcbmltcG9ydCB7IGZvcm1hdER1cmF0aW9uLCBmb3JtYXRUaW1lLCBzdGF0dXNDbGFzcywgc3RhdHVzTGFiZWwgfSBmcm9tICcuLi91dGlscy9mb3JtYXQnXG5cbmNvbnN0IHJlY29yZHMgPSByZWYoW10pXG5jb25zdCBwYWdlID0gcmVmKDApXG5jb25zdCB0b3RhbFBhZ2VzID0gcmVmKDApXG5jb25zdCB0b3RhbCA9IHJlZigwKVxuY29uc3QgbG9hZGluZyA9IHJlZihmYWxzZSlcbmNvbnN0IGVycm9yID0gcmVmKCcnKVxuXG5hc3luYyBmdW5jdGlvbiBsb2FkKCkge1xuICBsb2FkaW5nLnZhbHVlID0gdHJ1ZVxuICBlcnJvci52YWx1ZSA9ICcnXG4gIHRyeSB7XG4gICAgY29uc3QgYm9keSA9IGF3YWl0IGxpc3RSZWNvcmRzKHBhZ2UudmFsdWUsIDEwKVxuICAgIGNvbnN0IGRhdGEgPSBib2R5LmRhdGFcbiAgICByZWNvcmRzLnZhbHVlID0gKGRhdGEuY29udGVudCB8fCBbXSkubWFwKChpdGVtKSA9PiB3aXRob3V0U3RvcmVkUGF0aChpdGVtKSlcbiAgICB0b3RhbFBhZ2VzLnZhbHVlID0gZGF0YS50b3RhbFBhZ2VzIHx8IDBcbiAgICB0b3RhbC52YWx1ZSA9IGRhdGEudG90YWxFbGVtZW50cyB8fCAwXG4gIH0gY2F0Y2ggKGV4Y2VwdGlvbikge1xuICAgIGVycm9yLnZhbHVlID0gZXhjZXB0aW9uLm1lc3NhZ2VcbiAgfSBmaW5hbGx5IHtcbiAgICBsb2FkaW5nLnZhbHVlID0gZmFsc2VcbiAgfVxufVxuXG5mdW5jdGlvbiB3aXRob3V0U3RvcmVkUGF0aChpdGVtKSB7XG4gIGNvbnN0IGNvcHkgPSB7IC4uLml0ZW0gfVxuICBkZWxldGUgY29weS5pbWFnZVBhdGhcbiAgZGVsZXRlIGNvcHkuc3RvcmVkUGF0aFxuICByZXR1cm4gY29weVxufVxuXG5mdW5jdGlvbiBjaGFuZ2VQYWdlKG5leHQpIHtcbiAgcGFnZS52YWx1ZSA9IG5leHRcbiAgbG9hZCgpXG59XG5cbm9uTW91bnRlZChsb2FkKVxuPC9zY3JpcHQ+XG5cbjxzdHlsZSBzY29wZWQ+XG4uaGludCB7XG4gIG1hcmdpbi1ib3R0b206IDhweDtcbn1cbjwvc3R5bGU+XG4iXSwibWFwcGluZ3MiOiJBQThDQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbkMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwRCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDL0MsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7Ozs7Ozs7QUFFckYsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNsQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25CLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDekIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDOztBQUVwQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3JCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNqQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNOLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDakQsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUM5RSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMxQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNsQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNaLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQztBQUNGOztBQUVBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2pDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDekIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdkIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDWjs7QUFFQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNQOztBQUVBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxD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W119
