import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/admin/StatsView.vue");import PageHeader from "/src/components/PageHeader.vue"
import StatisticsPanel from "/src/components/StatisticsPanel.vue"
import { getGlobalStats } from "/src/api/stats.js"


const _sfc_main = {
  __name: 'StatsView',
  setup(__props, { expose: __expose }) {
  __expose();

function loadStats(granularity) {
  return getGlobalStats(granularity)
}

const __returned__ = { loadStats, PageHeader, StatisticsPanel, get getGlobalStats() { return getGlobalStats } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createVNode as _createVNode, openBlock as _openBlock, createElementBlock as _createElementBlock } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "page" }

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return (_openBlock(), _createElementBlock("section", _hoisted_1, [
    _createVNode($setup["PageHeader"], {
      title: "å¨å±ç»è®¡",
      description: "ç»è®¡ææç¨æ·çè¯å«æåµã"
    }),
    _createVNode($setup["StatisticsPanel"], { load: $setup.loadStats })
  ]))
}


_sfc_main.__hmrId = "b531a488"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__file',"D:/test_data/code/web-platform/frontend/src/views/admin/StatsView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiU3RhdHNWaWV3LnZ1ZSJdLCJzb3VyY2VzQ29udGVudCI6WyI8dGVtcGxhdGU+XG4gIDxzZWN0aW9uIGNsYXNzPVwicGFnZVwiPlxuICAgIDxQYWdlSGVhZGVyIHRpdGxlPVwi5YWo5bGA57uf6K6hXCIgZGVzY3JpcHRpb249XCLnu5/orqHmiYDmnInnlKjmiLfnmoTor4bliKvmg4XlhrXjgIJcIiAvPlxuICAgIDxTdGF0aXN0aWNzUGFuZWwgOmxvYWQ9XCJsb2FkU3RhdHNcIiAvPlxuICA8L3NlY3Rpb24+XG48L3RlbXBsYXRlPlxuXG48c2NyaXB0IHNldHVwPlxuaW1wb3J0IFBhZ2VIZWFkZXIgZnJvbSAnLi4vLi4vY29tcG9uZW50cy9QYWdlSGVhZGVyLnZ1ZSdcbmltcG9ydCBTdGF0aXN0aWNzUGFuZWwgZnJvbSAnLi4vLi4vY29tcG9uZW50cy9TdGF0aXN0aWNzUGFuZWwudnVlJ1xuaW1wb3J0IHsgZ2V0R2xvYmFsU3RhdHMgfSBmcm9tICcuLi8uLi9hcGkvc3RhdHMnXG5cbmZ1bmN0aW9uIGxvYWRTdGF0cyhncmFudWxhcml0eSkge1xuICByZXR1cm4gZ2V0R2xvYmFsU3RhdHMoZ3JhbnVsYXJpdHkpXG59XG48L3NjcmlwdD5cbiJdLCJtYXBwaW5ncyI6IkFBUUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN2RCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDakUsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDOzs7Ozs7OztBQUUvQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDaEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ25DOzs7Ozs7Ozs7O3FCQWJXLEtBQUssRUFBQyxNQUFNOzs7d0JBQXJCLG9CQUdVLFdBSFYsVUFHVTtJQUZSLGFBQXNEO01BQTFDLEtBQUssRUFBQyxNQUFNO01BQUMsV0FBVyxFQUFDLGNBQWM7O0lBQ25ELGFBQXFDLDZCQUFuQixJQUFJLEVBQUUsZ0JBQVMiLCJpZ25vcmVMaXN0IjpbXX0=
