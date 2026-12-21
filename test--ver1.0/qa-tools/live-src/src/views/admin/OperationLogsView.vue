import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/admin/OperationLogsView.vue");import { onMounted, ref } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"
import PageHeader from "/src/components/PageHeader.vue"
import { listOperationLogs } from "/src/api/admin.js"
import { formatTime } from "/src/utils/format.js"


const _sfc_main = {
  __name: 'OperationLogsView',
  setup(__props, { expose: __expose }) {
  __expose();

const logs = ref([])
const page = ref(0)
const totalPages = ref(0)
const total = ref(0)
const loading = ref(false)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const body = await listOperationLogs(page.value, 20)
    const data = body.data || {}
    logs.value = data.content || []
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

function changePage(next) {
  page.value = next
  load()
}

onMounted(load)

const __returned__ = { logs, page, totalPages, total, loading, error, load, changePage, onMounted, ref, PageHeader, get listOperationLogs() { return listOperationLogs }, get formatTime() { return formatTime } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createVNode as _createVNode, toDisplayString as _toDisplayString, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, createElementVNode as _createElementVNode, renderList as _renderList, Fragment as _Fragment } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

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
  return (_openBlock(), _createElementBlock("section", _hoisted_1, [
    _createVNode($setup["PageHeader"], {
      title: "æä½æ¥å¿",
      description: "ç®¡çåå¨åå°çå³é®æä½ï¼é¸ç§ç»´æ¤ãç¨æ·å¯åãè®°å½å é¤ç­ï¼ä¼è®°å½å¨è¿éã"
    }),
    _createElementVNode("div", _hoisted_2, [
      ($setup.error)
        ? (_openBlock(), _createElementBlock("p", _hoisted_3, _toDisplayString($setup.error), 1 /* TEXT */))
        : ($setup.loading)
          ? (_openBlock(), _createElementBlock("p", _hoisted_4, "æ­£å¨è¯»åæ¥å¿ã"))
          : ($setup.logs.length === 0)
            ? (_openBlock(), _createElementBlock("p", _hoisted_5, "è¿æ²¡ææä½æ¥å¿ã"))
            : (_openBlock(), _createElementBlock(_Fragment, { key: 3 }, [
                ($setup.totalPages <= 1)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_6, "å± " + _toDisplayString($setup.total) + " æ¡", 1 /* TEXT */))
                  : _createCommentVNode("v-if", true),
                _createElementVNode("div", _hoisted_7, [
                  _createElementVNode("table", null, [
                    _cache[2] || (_cache[2] = _createElementVNode("thead", null, [
                      _createElementVNode("tr", null, [
                        _createElementVNode("th", null, "æ¶é´"),
                        _createElementVNode("th", null, "æä½äºº"),
                        _createElementVNode("th", null, "æä½"),
                        _createElementVNode("th", null, "å¯¹è±¡"),
                        _createElementVNode("th", null, "è¯¦æ")
                      ])
                    ], -1 /* CACHED */)),
                    _createElementVNode("tbody", null, [
                      (_openBlock(true), _createElementBlock(_Fragment, null, _renderList($setup.logs, (item) => {
                        return (_openBlock(), _createElementBlock("tr", {
                          key: item.id
                        }, [
                          _createElementVNode("td", null, _toDisplayString($setup.formatTime(item.createdAt)), 1 /* TEXT */),
                          _createElementVNode("td", null, _toDisplayString(item.operator), 1 /* TEXT */),
                          _createElementVNode("td", null, _toDisplayString(item.operation), 1 /* TEXT */),
                          _createElementVNode("td", null, _toDisplayString(item.targetType) + _toDisplayString(item.targetId != null ? ' #' + item.targetId : ''), 1 /* TEXT */),
                          _createElementVNode("td", null, _toDisplayString(item.detail || 'â'), 1 /* TEXT */)
                        ]))
                      }), 128 /* KEYED_FRAGMENT */))
                    ])
                  ])
                ])
              ], 64 /* STABLE_FRAGMENT */)),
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


_sfc_main.__hmrId = "39571124"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__file',"D:/test_data/code/web-platform/frontend/src/views/admin/OperationLogsView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiT3BlcmF0aW9uTG9nc1ZpZXcudnVlIl0sInNvdXJjZXNDb250ZW50IjpbIjx0ZW1wbGF0ZT5cbiAgPHNlY3Rpb24gY2xhc3M9XCJwYWdlXCI+XG4gICAgPFBhZ2VIZWFkZXIgdGl0bGU9XCLmk43kvZzml6Xlv5dcIiBkZXNjcmlwdGlvbj1cIueuoeeQhuWRmOWcqOWQjuWPsOeahOWFs+mUruaTjeS9nO+8iOm4n+enjee7tOaKpOOAgeeUqOaIt+WQr+WBnOOAgeiusOW9leWIoOmZpOetie+8ieS8muiusOW9leWcqOi/memHjOOAglwiIC8+XG4gICAgPGRpdiBjbGFzcz1cInBhbmVsXCI+XG4gICAgICA8cCB2LWlmPVwiZXJyb3JcIiBjbGFzcz1cIm1lc3NhZ2UgZXJyb3JcIj57eyBlcnJvciB9fTwvcD5cbiAgICAgIDxwIHYtZWxzZS1pZj1cImxvYWRpbmdcIiBjbGFzcz1cImVtcHR5XCI+5q2j5Zyo6K+75Y+W5pel5b+X44CCPC9wPlxuICAgICAgPHAgdi1lbHNlLWlmPVwibG9ncy5sZW5ndGggPT09IDBcIiBjbGFzcz1cImVtcHR5XCI+6L+Y5rKh5pyJ5pON5L2c5pel5b+X44CCPC9wPlxuICAgICAgPHRlbXBsYXRlIHYtZWxzZT5cbiAgICAgICAgPHAgdi1pZj1cInRvdGFsUGFnZXMgPD0gMVwiIGNsYXNzPVwiaGludFwiPuWFsSB7eyB0b3RhbCB9fSDmnaE8L3A+XG4gICAgICAgIDxkaXYgY2xhc3M9XCJ0YWJsZS13cmFwXCI+XG4gICAgICAgICAgPHRhYmxlPlxuICAgICAgICAgICAgPHRoZWFkPlxuICAgICAgICAgICAgICA8dHI+XG4gICAgICAgICAgICAgICAgPHRoPuaXtumXtDwvdGg+XG4gICAgICAgICAgICAgICAgPHRoPuaTjeS9nOS6ujwvdGg+XG4gICAgICAgICAgICAgICAgPHRoPuaTjeS9nDwvdGg+XG4gICAgICAgICAgICAgICAgPHRoPuWvueixoTwvdGg+XG4gICAgICAgICAgICAgICAgPHRoPuivpuaDhTwvdGg+XG4gICAgICAgICAgICAgIDwvdHI+XG4gICAgICAgICAgICA8L3RoZWFkPlxuICAgICAgICAgICAgPHRib2R5PlxuICAgICAgICAgICAgICA8dHIgdi1mb3I9XCJpdGVtIGluIGxvZ3NcIiA6a2V5PVwiaXRlbS5pZFwiPlxuICAgICAgICAgICAgICAgIDx0ZD57eyBmb3JtYXRUaW1lKGl0ZW0uY3JlYXRlZEF0KSB9fTwvdGQ+XG4gICAgICAgICAgICAgICAgPHRkPnt7IGl0ZW0ub3BlcmF0b3IgfX08L3RkPlxuICAgICAgICAgICAgICAgIDx0ZD57eyBpdGVtLm9wZXJhdGlvbiB9fTwvdGQ+XG4gICAgICAgICAgICAgICAgPHRkPnt7IGl0ZW0udGFyZ2V0VHlwZSB9fXt7IGl0ZW0udGFyZ2V0SWQgIT0gbnVsbCA/ICcgIycgKyBpdGVtLnRhcmdldElkIDogJycgfX08L3RkPlxuICAgICAgICAgICAgICAgIDx0ZD57eyBpdGVtLmRldGFpbCB8fCAn4oCUJyB9fTwvdGQ+XG4gICAgICAgICAgICAgIDwvdHI+XG4gICAgICAgICAgICA8L3Rib2R5PlxuICAgICAgICAgIDwvdGFibGU+XG4gICAgICAgIDwvZGl2PlxuICAgICAgPC90ZW1wbGF0ZT5cbiAgICAgIDxkaXYgdi1pZj1cIiFlcnJvciAmJiB0b3RhbFBhZ2VzID4gMVwiIGNsYXNzPVwicGFnZXJcIj5cbiAgICAgICAgPHNwYW4+56ysIHt7IHBhZ2UgKyAxIH19IC8ge3sgdG90YWxQYWdlcyB9fSDpobXvvIzlhbEge3sgdG90YWwgfX0g5p2hPC9zcGFuPlxuICAgICAgICA8ZGl2IGNsYXNzPVwiYWN0aW9uc1wiPlxuICAgICAgICAgIDxidXR0b24gY2xhc3M9XCJidG4gc2Vjb25kYXJ5XCIgdHlwZT1cImJ1dHRvblwiIDpkaXNhYmxlZD1cInBhZ2UgPT09IDAgfHwgbG9hZGluZ1wiIEBjbGljaz1cImNoYW5nZVBhZ2UocGFnZSAtIDEpXCI+5LiK5LiA6aG1PC9idXR0b24+XG4gICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0biBzZWNvbmRhcnlcIiB0eXBlPVwiYnV0dG9uXCIgOmRpc2FibGVkPVwicGFnZSArIDEgPj0gdG90YWxQYWdlcyB8fCBsb2FkaW5nXCIgQGNsaWNrPVwiY2hhbmdlUGFnZShwYWdlICsgMSlcIj7kuIvkuIDpobU8L2J1dHRvbj5cbiAgICAgICAgPC9kaXY+XG4gICAgICA8L2Rpdj5cbiAgICA8L2Rpdj5cbiAgPC9zZWN0aW9uPlxuPC90ZW1wbGF0ZT5cblxuPHNjcmlwdCBzZXR1cD5cbmltcG9ydCB7IG9uTW91bnRlZCwgcmVmIH0gZnJvbSAndnVlJ1xuaW1wb3J0IFBhZ2VIZWFkZXIgZnJvbSAnLi4vLi4vY29tcG9uZW50cy9QYWdlSGVhZGVyLnZ1ZSdcbmltcG9ydCB7IGxpc3RPcGVyYXRpb25Mb2dzIH0gZnJvbSAnLi4vLi4vYXBpL2FkbWluJ1xuaW1wb3J0IHsgZm9ybWF0VGltZSB9IGZyb20gJy4uLy4uL3V0aWxzL2Zvcm1hdCdcblxuY29uc3QgbG9ncyA9IHJlZihbXSlcbmNvbnN0IHBhZ2UgPSByZWYoMClcbmNvbnN0IHRvdGFsUGFnZXMgPSByZWYoMClcbmNvbnN0IHRvdGFsID0gcmVmKDApXG5jb25zdCBsb2FkaW5nID0gcmVmKGZhbHNlKVxuY29uc3QgZXJyb3IgPSByZWYoJycpXG5cbmFzeW5jIGZ1bmN0aW9uIGxvYWQoKSB7XG4gIGxvYWRpbmcudmFsdWUgPSB0cnVlXG4gIGVycm9yLnZhbHVlID0gJydcbiAgdHJ5IHtcbiAgICBjb25zdCBib2R5ID0gYXdhaXQgbGlzdE9wZXJhdGlvbkxvZ3MocGFnZS52YWx1ZSwgMjApXG4gICAgY29uc3QgZGF0YSA9IGJvZHkuZGF0YSB8fCB7fVxuICAgIGxvZ3MudmFsdWUgPSBkYXRhLmNvbnRlbnQgfHwgW11cbiAgICB0b3RhbFBhZ2VzLnZhbHVlID0gZGF0YS50b3RhbFBhZ2VzIHx8IDBcbiAgICB0b3RhbC52YWx1ZSA9IGRhdGEudG90YWxFbGVtZW50cyB8fCAwXG4gICAgaWYgKHBhZ2UudmFsdWUgPiAwICYmIHBhZ2UudmFsdWUgPj0gdG90YWxQYWdlcy52YWx1ZSkge1xuICAgICAgcGFnZS52YWx1ZSA9IE1hdGgubWF4KHRvdGFsUGFnZXMudmFsdWUgLSAxLCAwKVxuICAgICAgcmV0dXJuIGxvYWQoKVxuICAgIH1cbiAgfSBjYXRjaCAoZXhjZXB0aW9uKSB7XG4gICAgZXJyb3IudmFsdWUgPSBleGNlcHRpb24ubWVzc2FnZVxuICB9IGZpbmFsbHkge1xuICAgIGxvYWRpbmcudmFsdWUgPSBmYWxzZVxuICB9XG59XG5cbmZ1bmN0aW9uIGNoYW5nZVBhZ2UobmV4dCkge1xuICBwYWdlLnZhbHVlID0gbmV4dFxuICBsb2FkKClcbn1cblxub25Nb3VudGVkKGxvYWQpXG48L3NjcmlwdD5cbiJdLCJtYXBwaW5ncyI6IkFBNENBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNuQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3ZELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNsRCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDOzs7Ozs7OztBQUU5QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25CLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbkIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7O0FBRXBCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ04sQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN2RCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQy9CLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzFELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25ELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xCLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDSixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDWixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENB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
