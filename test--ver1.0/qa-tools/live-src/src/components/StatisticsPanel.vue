import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/components/StatisticsPanel.vue");import { computed, onMounted, ref } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"
import { formatDuration } from "/src/utils/format.js"


const _sfc_main = {
  __name: 'StatisticsPanel',
  props: {
  load: { type: Function, required: true },
},
  setup(__props, { expose: __expose }) {
  __expose();

const props = __props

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
  if (!period) return 'â'
  // æ¥ç²åº¦æ¯ YYYY-MM-DDï¼å±ç¤ºæ¶åç¼©æ MM-DDï¼æç²åº¦ä¿æ YYYY-MMã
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

const __returned__ = { props, stats, loading, error, granularity, speciesCounts, trend, maxSpecies, maxTrend, pct, formatPeriod, reload, setGranularity, computed, onMounted, ref, get formatDuration() { return formatDuration } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { toDisplayString as _toDisplayString, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, createElementVNode as _createElementVNode, renderList as _renderList, Fragment as _Fragment, normalizeStyle as _normalizeStyle } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "stack" }
const _hoisted_2 = {
  key: 0,
  class: "message error"
}
const _hoisted_3 = {
  key: 1,
  class: "empty"
}
const _hoisted_4 = { class: "stat-row" }
const _hoisted_5 = { class: "panel" }
const _hoisted_6 = { class: "panel" }
const _hoisted_7 = { class: "panel" }
const _hoisted_8 = { class: "panel" }
const _hoisted_9 = { class: "hint" }
const _hoisted_10 = {
  key: 0,
  class: "empty"
}
const _hoisted_11 = {
  key: 1,
  class: "bars"
}
const _hoisted_12 = ["title"]
const _hoisted_13 = { class: "bar-track" }
const _hoisted_14 = { class: "bar-value" }
const _hoisted_15 = { class: "panel" }
const _hoisted_16 = { class: "panel-actions" }
const _hoisted_17 = { class: "actions" }
const _hoisted_18 = ["disabled"]
const _hoisted_19 = ["disabled"]
const _hoisted_20 = {
  key: 0,
  class: "empty"
}
const _hoisted_21 = {
  key: 1,
  class: "bars"
}
const _hoisted_22 = ["title"]
const _hoisted_23 = { class: "bar-track" }
const _hoisted_24 = { class: "bar-value" }

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return (_openBlock(), _createElementBlock("div", _hoisted_1, [
    ($setup.error)
      ? (_openBlock(), _createElementBlock("p", _hoisted_2, _toDisplayString($setup.error), 1 /* TEXT */))
      : _createCommentVNode("v-if", true),
    ($setup.loading)
      ? (_openBlock(), _createElementBlock("p", _hoisted_3, "æ­£å¨è¯»åç»è®¡ã"))
      : ($setup.stats)
        ? (_openBlock(), _createElementBlock(_Fragment, { key: 2 }, [
            _createElementVNode("div", _hoisted_4, [
              _createElementVNode("article", _hoisted_5, [
                _cache[2] || (_cache[2] = _createElementVNode("span", null, "è¯å«æ¬¡æ°", -1 /* CACHED */)),
                _createElementVNode("strong", null, _toDisplayString($setup.stats.totalCount), 1 /* TEXT */)
              ]),
              _createElementVNode("article", _hoisted_6, [
                _cache[3] || (_cache[3] = _createElementVNode("span", null, "æå / å¤±è´¥", -1 /* CACHED */)),
                _createElementVNode("strong", null, _toDisplayString($setup.stats.successCount) + " / " + _toDisplayString($setup.stats.failedCount), 1 /* TEXT */)
              ]),
              _createElementVNode("article", _hoisted_7, [
                _cache[4] || (_cache[4] = _createElementVNode("span", null, "å¹³åèæ¶", -1 /* CACHED */)),
                _createElementVNode("strong", null, _toDisplayString($setup.formatDuration($setup.stats.averageInferenceTimeMs)), 1 /* TEXT */)
              ])
            ]),
            _createElementVNode("div", _hoisted_8, [
              _cache[5] || (_cache[5] = _createElementVNode("h2", null, "é¸ç§æ¬¡æ°", -1 /* CACHED */)),
              _createElementVNode("p", _hoisted_9, _toDisplayString($setup.stats.speciesCountRule), 1 /* TEXT */),
              ($setup.speciesCounts.length === 0)
                ? (_openBlock(), _createElementBlock("p", _hoisted_10, "è¿æ²¡æè¯å«æåçé¸ç§ã"))
                : (_openBlock(), _createElementBlock("div", _hoisted_11, [
                    (_openBlock(true), _createElementBlock(_Fragment, null, _renderList($setup.speciesCounts, (item) => {
                      return (_openBlock(), _createElementBlock("div", {
                        key: item.name,
                        class: "bar-row"
                      }, [
                        _createElementVNode("span", {
                          class: "bar-label",
                          title: item.name
                        }, _toDisplayString(item.name), 9 /* TEXT, PROPS */, _hoisted_12),
                        _createElementVNode("div", _hoisted_13, [
                          _createElementVNode("div", {
                            class: "bar-fill",
                            style: _normalizeStyle({ width: $setup.pct(item.count, $setup.maxSpecies) })
                          }, null, 4 /* STYLE */)
                        ]),
                        _createElementVNode("span", _hoisted_14, _toDisplayString(item.count), 1 /* TEXT */)
                      ]))
                    }), 128 /* KEYED_FRAGMENT */))
                  ]))
            ]),
            _createElementVNode("div", _hoisted_15, [
              _createElementVNode("div", _hoisted_16, [
                _cache[6] || (_cache[6] = _createElementVNode("h2", null, "è¯å«è¶å¿", -1 /* CACHED */)),
                _createElementVNode("div", _hoisted_17, [
                  _createElementVNode("button", {
                    class: "btn secondary",
                    type: "button",
                    disabled: $setup.granularity === 'day',
                    onClick: _cache[0] || (_cache[0] = $event => ($setup.setGranularity('day')))
                  }, "ææ¥", 8 /* PROPS */, _hoisted_18),
                  _createElementVNode("button", {
                    class: "btn secondary",
                    type: "button",
                    disabled: $setup.granularity === 'month',
                    onClick: _cache[1] || (_cache[1] = $event => ($setup.setGranularity('month')))
                  }, "ææ", 8 /* PROPS */, _hoisted_19)
                ])
              ]),
              ($setup.trend.length === 0)
                ? (_openBlock(), _createElementBlock("p", _hoisted_20, "è¿æ²¡æè¶å¿æ°æ®ã"))
                : (_openBlock(), _createElementBlock("div", _hoisted_21, [
                    (_openBlock(true), _createElementBlock(_Fragment, null, _renderList($setup.trend, (item) => {
                      return (_openBlock(), _createElementBlock("div", {
                        key: item.period,
                        class: "bar-row"
                      }, [
                        _createElementVNode("span", {
                          class: "bar-label",
                          title: item.period
                        }, _toDisplayString($setup.formatPeriod(item.period)), 9 /* TEXT, PROPS */, _hoisted_22),
                        _createElementVNode("div", _hoisted_23, [
                          _createElementVNode("div", {
                            class: "bar-fill",
                            style: _normalizeStyle({ width: $setup.pct(item.count, $setup.maxTrend) })
                          }, null, 4 /* STYLE */)
                        ]),
                        _createElementVNode("span", _hoisted_24, _toDisplayString(item.count), 1 /* TEXT */)
                      ]))
                    }), 128 /* KEYED_FRAGMENT */))
                  ]))
            ])
          ], 64 /* STABLE_FRAGMENT */))
        : _createCommentVNode("v-if", true)
  ]))
}

import "/src/components/StatisticsPanel.vue?vue&type=style&index=0&scoped=d5c6f9d7&lang.css"

_sfc_main.__hmrId = "d5c6f9d7"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__scopeId',"data-v-d5c6f9d7"],['__file',"D:/test_data/code/web-platform/frontend/src/components/StatisticsPanel.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiU3RhdGlzdGljc1BhbmVsLnZ1ZSJdLCJzb3VyY2VzQ29udGVudCI6WyI8dGVtcGxhdGU+XG4gIDxkaXYgY2xhc3M9XCJzdGFja1wiPlxuICAgIDxwIHYtaWY9XCJlcnJvclwiIGNsYXNzPVwibWVzc2FnZSBlcnJvclwiPnt7IGVycm9yIH19PC9wPlxuICAgIDxwIHYtaWY9XCJsb2FkaW5nXCIgY2xhc3M9XCJlbXB0eVwiPuato+WcqOivu+WPlue7n+iuoeOAgjwvcD5cbiAgICA8dGVtcGxhdGUgdi1lbHNlLWlmPVwic3RhdHNcIj5cbiAgICAgIDxkaXYgY2xhc3M9XCJzdGF0LXJvd1wiPlxuICAgICAgICA8YXJ0aWNsZSBjbGFzcz1cInBhbmVsXCI+XG4gICAgICAgICAgPHNwYW4+6K+G5Yir5qyh5pWwPC9zcGFuPlxuICAgICAgICAgIDxzdHJvbmc+e3sgc3RhdHMudG90YWxDb3VudCB9fTwvc3Ryb25nPlxuICAgICAgICA8L2FydGljbGU+XG4gICAgICAgIDxhcnRpY2xlIGNsYXNzPVwicGFuZWxcIj5cbiAgICAgICAgICA8c3Bhbj7miJDlip8gLyDlpLHotKU8L3NwYW4+XG4gICAgICAgICAgPHN0cm9uZz57eyBzdGF0cy5zdWNjZXNzQ291bnQgfX0gLyB7eyBzdGF0cy5mYWlsZWRDb3VudCB9fTwvc3Ryb25nPlxuICAgICAgICA8L2FydGljbGU+XG4gICAgICAgIDxhcnRpY2xlIGNsYXNzPVwicGFuZWxcIj5cbiAgICAgICAgICA8c3Bhbj7lubPlnYfogJfml7Y8L3NwYW4+XG4gICAgICAgICAgPHN0cm9uZz57eyBmb3JtYXREdXJhdGlvbihzdGF0cy5hdmVyYWdlSW5mZXJlbmNlVGltZU1zKSB9fTwvc3Ryb25nPlxuICAgICAgICA8L2FydGljbGU+XG4gICAgICA8L2Rpdj5cblxuICAgICAgPGRpdiBjbGFzcz1cInBhbmVsXCI+XG4gICAgICAgIDxoMj7puJ/np43mrKHmlbA8L2gyPlxuICAgICAgICA8cCBjbGFzcz1cImhpbnRcIj57eyBzdGF0cy5zcGVjaWVzQ291bnRSdWxlIH19PC9wPlxuICAgICAgICA8cCB2LWlmPVwic3BlY2llc0NvdW50cy5sZW5ndGggPT09IDBcIiBjbGFzcz1cImVtcHR5XCI+6L+Y5rKh5pyJ6K+G5Yir5oiQ5Yqf55qE6bif56eN44CCPC9wPlxuICAgICAgICA8ZGl2IHYtZWxzZSBjbGFzcz1cImJhcnNcIj5cbiAgICAgICAgICA8ZGl2IHYtZm9yPVwiaXRlbSBpbiBzcGVjaWVzQ291bnRzXCIgOmtleT1cIml0ZW0ubmFtZVwiIGNsYXNzPVwiYmFyLXJvd1wiPlxuICAgICAgICAgICAgPHNwYW4gY2xhc3M9XCJiYXItbGFiZWxcIiA6dGl0bGU9XCJpdGVtLm5hbWVcIj57eyBpdGVtLm5hbWUgfX08L3NwYW4+XG4gICAgICAgICAgICA8ZGl2IGNsYXNzPVwiYmFyLXRyYWNrXCI+XG4gICAgICAgICAgICAgIDxkaXYgY2xhc3M9XCJiYXItZmlsbFwiIDpzdHlsZT1cInsgd2lkdGg6IHBjdChpdGVtLmNvdW50LCBtYXhTcGVjaWVzKSB9XCI+PC9kaXY+XG4gICAgICAgICAgICA8L2Rpdj5cbiAgICAgICAgICAgIDxzcGFuIGNsYXNzPVwiYmFyLXZhbHVlXCI+e3sgaXRlbS5jb3VudCB9fTwvc3Bhbj5cbiAgICAgICAgICA8L2Rpdj5cbiAgICAgICAgPC9kaXY+XG4gICAgICA8L2Rpdj5cblxuICAgICAgPGRpdiBjbGFzcz1cInBhbmVsXCI+XG4gICAgICAgIDxkaXYgY2xhc3M9XCJwYW5lbC1hY3Rpb25zXCI+XG4gICAgICAgICAgPGgyPuivhuWIq+i2i+WKvzwvaDI+XG4gICAgICAgICAgPGRpdiBjbGFzcz1cImFjdGlvbnNcIj5cbiAgICAgICAgICAgIDxidXR0b24gY2xhc3M9XCJidG4gc2Vjb25kYXJ5XCIgdHlwZT1cImJ1dHRvblwiIDpkaXNhYmxlZD1cImdyYW51bGFyaXR5ID09PSAnZGF5J1wiIEBjbGljaz1cInNldEdyYW51bGFyaXR5KCdkYXknKVwiPuaMieaXpTwvYnV0dG9uPlxuICAgICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0biBzZWNvbmRhcnlcIiB0eXBlPVwiYnV0dG9uXCIgOmRpc2FibGVkPVwiZ3JhbnVsYXJpdHkgPT09ICdtb250aCdcIiBAY2xpY2s9XCJzZXRHcmFudWxhcml0eSgnbW9udGgnKVwiPuaMieaciDwvYnV0dG9uPlxuICAgICAgICAgIDwvZGl2PlxuICAgICAgICA8L2Rpdj5cbiAgICAgICAgPHAgdi1pZj1cInRyZW5kLmxlbmd0aCA9PT0gMFwiIGNsYXNzPVwiZW1wdHlcIj7ov5jmsqHmnInotovlir/mlbDmja7jgII8L3A+XG4gICAgICAgIDxkaXYgdi1lbHNlIGNsYXNzPVwiYmFyc1wiPlxuICAgICAgICAgIDxkaXYgdi1mb3I9XCJpdGVtIGluIHRyZW5kXCIgOmtleT1cIml0ZW0ucGVyaW9kXCIgY2xhc3M9XCJiYXItcm93XCI+XG4gICAgICAgICAgICA8c3BhbiBjbGFzcz1cImJhci1sYWJlbFwiIDp0aXRsZT1cIml0ZW0ucGVyaW9kXCI+e3sgZm9ybWF0UGVyaW9kKGl0ZW0ucGVyaW9kKSB9fTwvc3Bhbj5cbiAgICAgICAgICAgIDxkaXYgY2xhc3M9XCJiYXItdHJhY2tcIj5cbiAgICAgICAgICAgICAgPGRpdiBjbGFzcz1cImJhci1maWxsXCIgOnN0eWxlPVwieyB3aWR0aDogcGN0KGl0ZW0uY291bnQsIG1heFRyZW5kKSB9XCI+PC9kaXY+XG4gICAgICAgICAgICA8L2Rpdj5cbiAgICAgICAgICAgIDxzcGFuIGNsYXNzPVwiYmFyLXZhbHVlXCI+e3sgaXRlbS5jb3VudCB9fTwvc3Bhbj5cbiAgICAgICAgICA8L2Rpdj5cbiAgICAgICAgPC9kaXY+XG4gICAgICA8L2Rpdj5cbiAgICA8L3RlbXBsYXRlPlxuICA8L2Rpdj5cbjwvdGVtcGxhdGU+XG5cbjxzY3JpcHQgc2V0dXA+XG5pbXBvcnQgeyBjb21wdXRlZCwgb25Nb3VudGVkLCByZWYgfSBmcm9tICd2dWUnXG5pbXBvcnQgeyBmb3JtYXREdXJhdGlvbiB9IGZyb20gJy4uL3V0aWxzL2Zvcm1hdCdcblxuY29uc3QgcHJvcHMgPSBkZWZpbmVQcm9wcyh7XG4gIGxvYWQ6IHsgdHlwZTogRnVuY3Rpb24sIHJlcXVpcmVkOiB0cnVlIH0sXG59KVxuXG5jb25zdCBzdGF0cyA9IHJlZihudWxsKVxuY29uc3QgbG9hZGluZyA9IHJlZihmYWxzZSlcbmNvbnN0IGVycm9yID0gcmVmKCcnKVxuY29uc3QgZ3JhbnVsYXJpdHkgPSByZWYoJ2RheScpXG5cbmNvbnN0IHNwZWNpZXNDb3VudHMgPSBjb21wdXRlZCgoKSA9PiBzdGF0cy52YWx1ZT8uc3BlY2llc0NvdW50cyB8fCBbXSlcbmNvbnN0IHRyZW5kID0gY29tcHV0ZWQoKCkgPT4ge1xuICBjb25zdCBsaXN0ID0gc3RhdHMudmFsdWU/LnRyZW5kIHx8IFtdXG4gIHJldHVybiBbLi4ubGlzdF0uc29ydCgoYSwgYikgPT4gKGEucGVyaW9kIDwgYi5wZXJpb2QgPyAtMSA6IDEpKVxufSlcbmNvbnN0IG1heFNwZWNpZXMgPSBjb21wdXRlZCgoKSA9PiBNYXRoLm1heCgxLCAuLi5zcGVjaWVzQ291bnRzLnZhbHVlLm1hcCgoaXRlbSkgPT4gaXRlbS5jb3VudCkpKVxuY29uc3QgbWF4VHJlbmQgPSBjb21wdXRlZCgoKSA9PiBNYXRoLm1heCgxLCAuLi50cmVuZC52YWx1ZS5tYXAoKGl0ZW0pID0+IGl0ZW0uY291bnQpKSlcblxuZnVuY3Rpb24gcGN0KHZhbHVlLCBtYXgpIHtcbiAgcmV0dXJuIGAke01hdGgubWF4KDIsIE1hdGgucm91bmQoKHZhbHVlIC8gbWF4KSAqIDEwMCkpfSVgXG59XG5cbmZ1bmN0aW9uIGZvcm1hdFBlcmlvZChwZXJpb2QpIHtcbiAgaWYgKCFwZXJpb2QpIHJldHVybiAn4oCUJ1xuICAvLyDml6XnspLluqbmmK8gWVlZWS1NTS1ERO+8jOWxleekuuaXtuWOi+e8qeaIkCBNTS1ERO+8m+aciOeykuW6puS/neaMgSBZWVlZLU1N44CCXG4gIHJldHVybiBwZXJpb2QubGVuZ3RoID09PSAxMCA/IHBlcmlvZC5zbGljZSg1KSA6IHBlcmlvZFxufVxuXG5hc3luYyBmdW5jdGlvbiByZWxvYWQoKSB7XG4gIGxvYWRpbmcudmFsdWUgPSB0cnVlXG4gIGVycm9yLnZhbHVlID0gJydcbiAgdHJ5IHtcbiAgICBjb25zdCBib2R5ID0gYXdhaXQgcHJvcHMubG9hZChncmFudWxhcml0eS52YWx1ZSlcbiAgICBzdGF0cy52YWx1ZSA9IGJvZHkuZGF0YSB8fCBudWxsXG4gIH0gY2F0Y2ggKGV4Y2VwdGlvbikge1xuICAgIGVycm9yLnZhbHVlID0gZXhjZXB0aW9uLm1lc3NhZ2VcbiAgfSBmaW5hbGx5IHtcbiAgICBsb2FkaW5nLnZhbHVlID0gZmFsc2VcbiAgfVxufVxuXG5mdW5jdGlvbiBzZXRHcmFudWxhcml0eShuZXh0KSB7XG4gIGlmIChncmFudWxhcml0eS52YWx1ZSA9PT0gbmV4dCkgcmV0dXJuXG4gIGdyYW51bGFyaXR5LnZhbHVlID0gbmV4dFxuICByZWxvYWQoKVxufVxuXG5vbk1vdW50ZWQocmVsb2FkKVxuPC9zY3JpcHQ+XG5cbjxzdHlsZSBzY29wZWQ+XG4ucGFuZWwtYWN0aW9ucyB7XG4gIGRpc3BsYXk6IGZsZXg7XG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcbiAgZ2FwOiAxMnB4O1xuICBtYXJnaW4tYm90dG9tOiAxMnB4O1xufVxuXG4ucGFuZWwtYWN0aW9ucyBoMiB7XG4gIG1hcmdpbi1ib3R0b206IDA7XG59XG5cbi5oaW50IHtcbiAgbWFyZ2luOiAwIDAgMTJweDtcbiAgY29sb3I6IHZhcigtLW11dGVkKTtcbiAgZm9udC1zaXplOiAxMnB4O1xufVxuXG4uYmFycyB7XG4gIGRpc3BsYXk6IGZsZXg7XG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XG4gIGdhcDogOHB4O1xufVxuXG4uYmFyLXJvdyB7XG4gIGRpc3BsYXk6IGdyaWQ7XG4gIGdyaWQtdGVtcGxhdGUtY29sdW1uczogMTQwcHggMWZyIDQ4cHg7XG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XG4gIGdhcDogMTBweDtcbn1cblxuLmJhci1sYWJlbCB7XG4gIGZvbnQtc2l6ZTogMTNweDtcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcbiAgb3ZlcmZsb3c6IGhpZGRlbjtcbiAgdGV4dC1vdmVyZmxvdzogZWxsaXBzaXM7XG59XG5cbi5iYXItdHJhY2sge1xuICBoZWlnaHQ6IDE0cHg7XG4gIGJhY2tncm91bmQ6IHZhcigtLW1vc3Mtc29mdCk7XG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLWxpbmUpO1xufVxuXG4uYmFyLWZpbGwge1xuICBoZWlnaHQ6IDEwMCU7XG4gIGJhY2tncm91bmQ6IHZhcigtLW1vc3MpO1xufVxuXG4uYmFyLXZhbHVlIHtcbiAgZm9udC1zaXplOiAxM3B4O1xuICBjb2xvcjogdmFyKC0tbXV0ZWQpO1xuICB0ZXh0LWFsaWduOiByaWdodDtcbn1cbjwvc3R5bGU+XG4iXSwibWFwcGluZ3MiOiJBQTJEQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUM3QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7Ozs7Ozs7Ozs7O0FBRS9DLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7QUFJZCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDekIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3BCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7QUFFN0IsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckUsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzdCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2hFLENBQUM7QUFDRCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDL0YsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7QUFFckYsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzFEOztBQUVBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzlCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMvQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3ZEOztBQUVBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3JCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNqQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNOLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25ELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN0QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1osQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDeEIsQ0FBQyxDQUFDO0FBQ0Y7O0FBRUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDOUIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFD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
