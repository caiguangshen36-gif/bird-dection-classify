import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/StatsView.vue");import PageHeader from "/src/components/PageHeader.vue"
import StatisticsPanel from "/src/components/StatisticsPanel.vue"
import { getMyStats } from "/src/api/stats.js"


const _sfc_main = {
  __name: 'StatsView',
  setup(__props, { expose: __expose }) {
  __expose();

function loadStats(granularity) {
  return getMyStats(granularity)
}

const __returned__ = { loadStats, PageHeader, StatisticsPanel, get getMyStats() { return getMyStats } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createVNode as _createVNode, openBlock as _openBlock, createElementBlock as _createElementBlock } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "page" }

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return (_openBlock(), _createElementBlock("section", _hoisted_1, [
    _createVNode($setup["PageHeader"], {
      title: "ç»è®¡",
      description: "ç»è®¡å½åè´¦å·çè¯å«æ¬¡æ°ãé¸ç§åå¸åè¯å«è¶å¿ã"
    }),
    _createVNode($setup["StatisticsPanel"], { load: $setup.loadStats })
  ]))
}


_sfc_main.__hmrId = "a19ac338"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__file',"D:/test_data/code/web-platform/frontend/src/views/StatsView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiU3RhdHNWaWV3LnZ1ZSJdLCJzb3VyY2VzQ29udGVudCI6WyI8dGVtcGxhdGU+XG4gIDxzZWN0aW9uIGNsYXNzPVwicGFnZVwiPlxuICAgIDxQYWdlSGVhZGVyIHRpdGxlPVwi57uf6K6hXCIgZGVzY3JpcHRpb249XCLnu5/orqHlvZPliY3otKblj7fnmoTor4bliKvmrKHmlbDjgIHpuJ/np43liIbluIPlkozor4bliKvotovlir/jgIJcIiAvPlxuICAgIDxTdGF0aXN0aWNzUGFuZWwgOmxvYWQ9XCJsb2FkU3RhdHNcIiAvPlxuICA8L3NlY3Rpb24+XG48L3RlbXBsYXRlPlxuXG48c2NyaXB0IHNldHVwPlxuaW1wb3J0IFBhZ2VIZWFkZXIgZnJvbSAnLi4vY29tcG9uZW50cy9QYWdlSGVhZGVyLnZ1ZSdcbmltcG9ydCBTdGF0aXN0aWNzUGFuZWwgZnJvbSAnLi4vY29tcG9uZW50cy9TdGF0aXN0aWNzUGFuZWwudnVlJ1xuaW1wb3J0IHsgZ2V0TXlTdGF0cyB9IGZyb20gJy4uL2FwaS9zdGF0cydcblxuZnVuY3Rpb24gbG9hZFN0YXRzKGdyYW51bGFyaXR5KSB7XG4gIHJldHVybiBnZXRNeVN0YXRzKGdyYW51bGFyaXR5KVxufVxuPC9zY3JpcHQ+XG4iXSwibWFwcGluZ3MiOiJBQVFBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDcEQsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzlELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7Ozs7Ozs7O0FBRXhDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNoQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQy9COzs7Ozs7Ozs7O3FCQWJXLEtBQUssRUFBQyxNQUFNOzs7d0JBQXJCLG9CQUdVLFdBSFYsVUFHVTtJQUZSLGFBQThEO01BQWxELEtBQUssRUFBQyxJQUFJO01BQUMsV0FBVyxFQUFDLHdCQUF3Qjs7SUFDM0QsYUFBcUMsNkJBQW5CLElBQUksRUFBRSxnQkFBUyIsImlnbm9yZUxpc3QiOltdfQ==
