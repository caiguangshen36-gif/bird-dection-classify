import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/SpeciesDetailView.vue");import { ref, watch } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"
import { useRoute } from "/node_modules/.vite/deps/vue-router.js?v=1e8cd903"
import PageHeader from "/src/components/PageHeader.vue"
import { getSpecies } from "/src/api/species.js"
import { formatTime } from "/src/utils/format.js"


const _sfc_main = {
  __name: 'SpeciesDetailView',
  setup(__props, { expose: __expose }) {
  __expose();

const route = useRoute()
const species = ref(null)
const loading = ref(false)
const error = ref('')
const imageBroken = ref(false)

async function load(id) {
  imageBroken.value = false
  species.value = null
  error.value = ''
  if (!/^[1-9]\d*$/.test(String(id || ''))) {
    error.value = 'é¸ç§ä¸å­å¨'
    return
  }
  loading.value = true
  try {
    const body = await getSpecies(id)
    species.value = body.data || null
  } catch (exception) {
    error.value = exception.message || 'é¸ç§ä¸å­å¨'
  } finally {
    loading.value = false
  }
}

watch(() => route.params.id, (id) => load(id), { immediate: true })

const __returned__ = { route, species, loading, error, imageBroken, load, ref, watch, get useRoute() { return useRoute }, PageHeader, get getSpecies() { return getSpecies }, get formatTime() { return formatTime } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createVNode as _createVNode, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, toDisplayString as _toDisplayString, createElementVNode as _createElementVNode, createTextVNode as _createTextVNode, resolveComponent as _resolveComponent, withCtx as _withCtx, createBlock as _createBlock } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "page" }
const _hoisted_2 = {
  key: 0,
  class: "empty"
}
const _hoisted_3 = {
  key: 1,
  class: "message error"
}
const _hoisted_4 = {
  key: 2,
  class: "grid-2"
}
const _hoisted_5 = { class: "panel" }
const _hoisted_6 = { class: "meta" }
const _hoisted_7 = {
  key: 0,
  class: "sub"
}
const _hoisted_8 = {
  key: 1,
  class: "body"
}
const _hoisted_9 = {
  key: 2,
  class: "sub"
}
const _hoisted_10 = {
  key: 3,
  class: "body"
}
const _hoisted_11 = { class: "panel" }
const _hoisted_12 = ["src"]
const _hoisted_13 = {
  key: 1,
  class: "empty"
}

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_router_link = _resolveComponent("router-link")

  return (_openBlock(), _createElementBlock("section", _hoisted_1, [
    _createVNode($setup["PageHeader"], {
      title: "é¸ç§è¯¦æ",
      description: "ç®ä»ãåå¸åç¤ºä¾å¾çç±å¾é´ç®¡çç»´æ¤ã"
    }),
    ($setup.loading)
      ? (_openBlock(), _createElementBlock("p", _hoisted_2, "æ­£å¨è¯»åé¸ç§ã"))
      : ($setup.error)
        ? (_openBlock(), _createElementBlock("p", _hoisted_3, _toDisplayString($setup.error), 1 /* TEXT */))
        : ($setup.species)
          ? (_openBlock(), _createElementBlock("div", _hoisted_4, [
              _createElementVNode("div", _hoisted_5, [
                _createElementVNode("h2", null, _toDisplayString($setup.species.chineseName), 1 /* TEXT */),
                _createElementVNode("dl", _hoisted_6, [
                  _cache[1] || (_cache[1] = _createElementVNode("dt", null, "ç±»å«ç¼å·", -1 /* CACHED */)),
                  _createElementVNode("dd", null, _toDisplayString($setup.species.classId), 1 /* TEXT */),
                  _cache[2] || (_cache[2] = _createElementVNode("dt", null, "è±æå", -1 /* CACHED */)),
                  _createElementVNode("dd", null, _toDisplayString($setup.species.englishName || 'â'), 1 /* TEXT */),
                  _cache[3] || (_cache[3] = _createElementVNode("dt", null, "å­¦å", -1 /* CACHED */)),
                  _createElementVNode("dd", null, _toDisplayString($setup.species.scientificName || 'â'), 1 /* TEXT */),
                  _cache[4] || (_cache[4] = _createElementVNode("dt", null, "æ´æ°æ¶é´", -1 /* CACHED */)),
                  _createElementVNode("dd", null, _toDisplayString($setup.formatTime($setup.species.updatedAt)), 1 /* TEXT */)
                ]),
                ($setup.species.description)
                  ? (_openBlock(), _createElementBlock("h3", _hoisted_7, "ç®ä»"))
                  : _createCommentVNode("v-if", true),
                ($setup.species.description)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_8, _toDisplayString($setup.species.description), 1 /* TEXT */))
                  : _createCommentVNode("v-if", true),
                ($setup.species.distribution)
                  ? (_openBlock(), _createElementBlock("h3", _hoisted_9, "åå¸"))
                  : _createCommentVNode("v-if", true),
                ($setup.species.distribution)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_10, _toDisplayString($setup.species.distribution), 1 /* TEXT */))
                  : _createCommentVNode("v-if", true)
              ]),
              _createElementVNode("div", _hoisted_11, [
                _cache[5] || (_cache[5] = _createElementVNode("h2", null, "ç¤ºä¾å¾ç", -1 /* CACHED */)),
                ($setup.species.imageUrl && !$setup.imageBroken)
                  ? (_openBlock(), _createElementBlock("img", {
                      key: 0,
                      src: $setup.species.imageUrl,
                      alt: "ç¤ºä¾å¾ç",
                      class: "species-img",
                      onError: _cache[0] || (_cache[0] = $event => ($setup.imageBroken = true))
                    }, null, 40 /* PROPS, NEED_HYDRATION */, _hoisted_12))
                  : _createCommentVNode("v-if", true),
                (!$setup.species.imageUrl || $setup.imageBroken)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_13, "ææ ç¤ºä¾å¾çã"))
                  : _createCommentVNode("v-if", true)
              ])
            ]))
          : _createCommentVNode("v-if", true),
    ($setup.species)
      ? (_openBlock(), _createBlock(_component_router_link, {
          key: 3,
          to: "/species"
        }, {
          default: _withCtx(() => [...(_cache[6] || (_cache[6] = [
            _createTextVNode("è¿åå¾é´", -1 /* CACHED */)
          ]))]),
          _: 1 /* STABLE */
        }))
      : _createCommentVNode("v-if", true)
  ]))
}

import "/src/views/SpeciesDetailView.vue?vue&type=style&index=0&scoped=c284055c&lang.css"

_sfc_main.__hmrId = "c284055c"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__scopeId',"data-v-c284055c"],['__file',"D:/test_data/code/web-platform/frontend/src/views/SpeciesDetailView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiU3BlY2llc0RldGFpbFZpZXcudnVlIl0sInNvdXJjZXNDb250ZW50IjpbIjx0ZW1wbGF0ZT5cbiAgPHNlY3Rpb24gY2xhc3M9XCJwYWdlXCI+XG4gICAgPFBhZ2VIZWFkZXIgdGl0bGU9XCLpuJ/np43or6bmg4VcIiBkZXNjcmlwdGlvbj1cIueugOS7i+OAgeWIhuW4g+WSjOekuuS+i+WbvueJh+eUseWbvumJtOeuoeeQhue7tOaKpOOAglwiIC8+XG4gICAgPHAgdi1pZj1cImxvYWRpbmdcIiBjbGFzcz1cImVtcHR5XCI+5q2j5Zyo6K+75Y+W6bif56eN44CCPC9wPlxuICAgIDxwIHYtZWxzZS1pZj1cImVycm9yXCIgY2xhc3M9XCJtZXNzYWdlIGVycm9yXCI+e3sgZXJyb3IgfX08L3A+XG4gICAgPGRpdiB2LWVsc2UtaWY9XCJzcGVjaWVzXCIgY2xhc3M9XCJncmlkLTJcIj5cbiAgICAgIDxkaXYgY2xhc3M9XCJwYW5lbFwiPlxuICAgICAgICA8aDI+e3sgc3BlY2llcy5jaGluZXNlTmFtZSB9fTwvaDI+XG4gICAgICAgIDxkbCBjbGFzcz1cIm1ldGFcIj5cbiAgICAgICAgICA8ZHQ+57G75Yir57yW5Y+3PC9kdD5cbiAgICAgICAgICA8ZGQ+e3sgc3BlY2llcy5jbGFzc0lkIH19PC9kZD5cbiAgICAgICAgICA8ZHQ+6Iux5paH5ZCNPC9kdD5cbiAgICAgICAgICA8ZGQ+e3sgc3BlY2llcy5lbmdsaXNoTmFtZSB8fCAn4oCUJyB9fTwvZGQ+XG4gICAgICAgICAgPGR0PuWtpuWQjTwvZHQ+XG4gICAgICAgICAgPGRkPnt7IHNwZWNpZXMuc2NpZW50aWZpY05hbWUgfHwgJ+KAlCcgfX08L2RkPlxuICAgICAgICAgIDxkdD7mm7TmlrDml7bpl7Q8L2R0PlxuICAgICAgICAgIDxkZD57eyBmb3JtYXRUaW1lKHNwZWNpZXMudXBkYXRlZEF0KSB9fTwvZGQ+XG4gICAgICAgIDwvZGw+XG4gICAgICAgIDxoMyB2LWlmPVwic3BlY2llcy5kZXNjcmlwdGlvblwiIGNsYXNzPVwic3ViXCI+566A5LuLPC9oMz5cbiAgICAgICAgPHAgdi1pZj1cInNwZWNpZXMuZGVzY3JpcHRpb25cIiBjbGFzcz1cImJvZHlcIj57eyBzcGVjaWVzLmRlc2NyaXB0aW9uIH19PC9wPlxuICAgICAgICA8aDMgdi1pZj1cInNwZWNpZXMuZGlzdHJpYnV0aW9uXCIgY2xhc3M9XCJzdWJcIj7liIbluIM8L2gzPlxuICAgICAgICA8cCB2LWlmPVwic3BlY2llcy5kaXN0cmlidXRpb25cIiBjbGFzcz1cImJvZHlcIj57eyBzcGVjaWVzLmRpc3RyaWJ1dGlvbiB9fTwvcD5cbiAgICAgIDwvZGl2PlxuICAgICAgPGRpdiBjbGFzcz1cInBhbmVsXCI+XG4gICAgICAgIDxoMj7npLrkvovlm77niYc8L2gyPlxuICAgICAgICA8aW1nXG4gICAgICAgICAgdi1pZj1cInNwZWNpZXMuaW1hZ2VVcmwgJiYgIWltYWdlQnJva2VuXCJcbiAgICAgICAgICA6c3JjPVwic3BlY2llcy5pbWFnZVVybFwiXG4gICAgICAgICAgYWx0PVwi56S65L6L5Zu+54mHXCJcbiAgICAgICAgICBjbGFzcz1cInNwZWNpZXMtaW1nXCJcbiAgICAgICAgICBAZXJyb3I9XCJpbWFnZUJyb2tlbiA9IHRydWVcIlxuICAgICAgICAvPlxuICAgICAgICA8cCB2LWlmPVwiIXNwZWNpZXMuaW1hZ2VVcmwgfHwgaW1hZ2VCcm9rZW5cIiBjbGFzcz1cImVtcHR5XCI+5pqC5peg56S65L6L5Zu+54mH44CCPC9wPlxuICAgICAgPC9kaXY+XG4gICAgPC9kaXY+XG4gICAgPHJvdXRlci1saW5rIHYtaWY9XCJzcGVjaWVzXCIgdG89XCIvc3BlY2llc1wiPui/lOWbnuWbvumJtDwvcm91dGVyLWxpbms+XG4gIDwvc2VjdGlvbj5cbjwvdGVtcGxhdGU+XG5cbjxzY3JpcHQgc2V0dXA+XG5pbXBvcnQgeyByZWYsIHdhdGNoIH0gZnJvbSAndnVlJ1xuaW1wb3J0IHsgdXNlUm91dGUgfSBmcm9tICd2dWUtcm91dGVyJ1xuaW1wb3J0IFBhZ2VIZWFkZXIgZnJvbSAnLi4vY29tcG9uZW50cy9QYWdlSGVhZGVyLnZ1ZSdcbmltcG9ydCB7IGdldFNwZWNpZXMgfSBmcm9tICcuLi9hcGkvc3BlY2llcydcbmltcG9ydCB7IGZvcm1hdFRpbWUgfSBmcm9tICcuLi91dGlscy9mb3JtYXQnXG5cbmNvbnN0IHJvdXRlID0gdXNlUm91dGUoKVxuY29uc3Qgc3BlY2llcyA9IHJlZihudWxsKVxuY29uc3QgbG9hZGluZyA9IHJlZihmYWxzZSlcbmNvbnN0IGVycm9yID0gcmVmKCcnKVxuY29uc3QgaW1hZ2VCcm9rZW4gPSByZWYoZmFsc2UpXG5cbmFzeW5jIGZ1bmN0aW9uIGxvYWQoaWQpIHtcbiAgaW1hZ2VCcm9rZW4udmFsdWUgPSBmYWxzZVxuICBzcGVjaWVzLnZhbHVlID0gbnVsbFxuICBlcnJvci52YWx1ZSA9ICcnXG4gIGlmICghL15bMS05XVxcZCokLy50ZXN0KFN0cmluZyhpZCB8fCAnJykpKSB7XG4gICAgZXJyb3IudmFsdWUgPSAn6bif56eN5LiN5a2Y5ZyoJ1xuICAgIHJldHVyblxuICB9XG4gIGxvYWRpbmcudmFsdWUgPSB0cnVlXG4gIHRyeSB7XG4gICAgY29uc3QgYm9keSA9IGF3YWl0IGdldFNwZWNpZXMoaWQpXG4gICAgc3BlY2llcy52YWx1ZSA9IGJvZHkuZGF0YSB8fCBudWxsXG4gIH0gY2F0Y2ggKGV4Y2VwdGlvbikge1xuICAgIGVycm9yLnZhbHVlID0gZXhjZXB0aW9uLm1lc3NhZ2UgfHwgJ+m4n+enjeS4jeWtmOWcqCdcbiAgfSBmaW5hbGx5IHtcbiAgICBsb2FkaW5nLnZhbHVlID0gZmFsc2VcbiAgfVxufVxuXG53YXRjaCgoKSA9PiByb3V0ZS5wYXJhbXMuaWQsIChpZCkgPT4gbG9hZChpZCksIHsgaW1tZWRpYXRlOiB0cnVlIH0pXG48L3NjcmlwdD5cblxuPHN0eWxlIHNjb3BlZD5cbi5zdWIge1xuICBtYXJnaW4tdG9wOiAxNnB4O1xuICBmb250LXNpemU6IDE0cHg7XG4gIGZvbnQtd2VpZ2h0OiA2NTA7XG59XG5cbi5ib2R5IHtcbiAgbWFyZ2luLXRvcDogNnB4O1xuICBjb2xvcjogdmFyKC0tbXV0ZWQpO1xuICB3aGl0ZS1zcGFjZTogcHJlLXdyYXA7XG59XG5cbi5zcGVjaWVzLWltZyB7XG4gIGRpc3BsYXk6IGJsb2NrO1xuICBtYXgtd2lkdGg6IDEwMCU7XG4gIGhlaWdodDogYXV0bztcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tbGluZSk7XG59XG48L3N0eWxlPlxuIl0sIm1hcHBpbmdzIjoiQUF3Q0EsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMvQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3BELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7Ozs7Ozs7O0FBRTNDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN2QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7O0FBRTdCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMxQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNyQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDakIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzVDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1QsQ0FBQyxDQUFDO0FBQ0YsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDTixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3RCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzdDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ1osQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDeEIsQ0FBQyxDQUFDO0FBQ0Y7O0FBRUEsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7Ozs7Ozs7Ozs7cUJBdEV2RCxLQUFLLEVBQUMsTUFBTTs7O0VBRUQsS0FBSyxFQUFDLE9BQU87Ozs7RUFDVixLQUFLLEVBQUMsZUFBZTs7OztFQUNqQixLQUFLLEVBQUMsUUFBUTs7cUJBQ2hDLEtBQUssRUFBQyxPQUFPO3FCQUVaLEtBQUssRUFBQyxNQUFNOzs7RUFVZSxLQUFLLEVBQUMsS0FBSzs7OztFQUNaLEtBQUssRUFBQyxNQUFNOzs7O0VBQ1YsS0FBSyxFQUFDLEtBQUs7Ozs7RUFDWixLQUFLLEVBQUMsTUFBTTs7c0JBRXhDLEtBQUssRUFBQyxPQUFPOzs7O0VBUzJCLEtBQUssRUFBQyxPQUFPOzs7Ozs7d0JBL0I5RCxvQkFtQ1UsV0FuQ1YsVUFtQ1U7SUFsQ1IsYUFBNEQ7TUFBaEQsS0FBSyxFQUFDLE1BQU07TUFBQyxXQUFXLEVBQUMsb0JBQW9COztLQUNoRCxjQUFPO3VCQUFoQixvQkFBMkMsS0FBM0MsVUFBMkMsRUFBWCxTQUFPO1NBQ3pCLFlBQUs7eUJBQW5CLG9CQUEwRCxLQUExRCxVQUEwRCxtQkFBWixZQUFLO1dBQ25DLGNBQU87MkJBQXZCLG9CQTZCTSxPQTdCTixVQTZCTTtjQTVCSixvQkFnQk0sT0FoQk4sVUFnQk07Z0JBZkosb0JBQWtDLDZCQUEzQixjQUFPLENBQUMsV0FBVztnQkFDMUIsb0JBU0ssTUFUTCxVQVNLOzRDQVJILG9CQUFhLFlBQVQsTUFBSTtrQkFDUixvQkFBOEIsNkJBQXZCLGNBQU8sQ0FBQyxPQUFPOzRDQUN0QixvQkFBWSxZQUFSLEtBQUc7a0JBQ1Asb0JBQXlDLDZCQUFsQyxjQUFPLENBQUMsV0FBVzs0Q0FDMUIsb0JBQVcsWUFBUCxJQUFFO2tCQUNOLG9CQUE0Qyw2QkFBckMsY0FBTyxDQUFDLGNBQWM7NENBQzdCLG9CQUFhLFlBQVQsTUFBSTtrQkFDUixvQkFBNEMsNkJBQXJDLGlCQUFVLENBQUMsY0FBTyxDQUFDLFNBQVM7O2lCQUUzQixjQUFPLENBQUMsV0FBVzttQ0FBN0Isb0JBQWtELE1BQWxELFVBQWtELEVBQVAsSUFBRTs7aUJBQ3BDLGNBQU8sQ0FBQyxXQUFXO21DQUE1QixvQkFBd0UsS0FBeEUsVUFBd0UsbUJBQTFCLGNBQU8sQ0FBQyxXQUFXOztpQkFDdkQsY0FBTyxDQUFDLFlBQVk7bUNBQTlCLG9CQUFtRCxNQUFuRCxVQUFtRCxFQUFQLElBQUU7O2lCQUNyQyxjQUFPLENBQUMsWUFBWTttQ0FBN0Isb0JBQTBFLEtBQTFFLFdBQTBFLG1CQUEzQixjQUFPLENBQUMsWUFBWTs7O2NBRXJFLG9CQVVNLE9BVk4sV0FVTTswQ0FUSixvQkFBYSxZQUFULE1BQUk7aUJBRUEsY0FBTyxDQUFDLFFBQVEsS0FBSyxrQkFBVzttQ0FEeEMsb0JBTUU7O3NCQUpDLEdBQUcsRUFBRSxjQUFPLENBQUMsUUFBUTtzQkFDdEIsR0FBRyxFQUFDLE1BQU07c0JBQ1YsS0FBSyxFQUFDLGFBQWE7c0JBQ2xCLE9BQUssdUNBQUUsa0JBQVc7OztrQkFFWCxjQUFPLENBQUMsUUFBUSxJQUFJLGtCQUFXO21DQUF6QyxvQkFBb0UsS0FBcEUsV0FBb0UsRUFBWCxTQUFPOzs7OztLQUdqRCxjQUFPO3VCQUExQixhQUE0RDs7VUFBaEMsRUFBRSxFQUFDLFVBQVU7OzRCQUFDLENBQUk7NkJBQUosTUFBSSIsImlnbm9yZUxpc3QiOltdfQ==
