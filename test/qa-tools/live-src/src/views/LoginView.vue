import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/LoginView.vue");import { reactive, ref } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"
import { useRoute, useRouter } from "/node_modules/.vite/deps/vue-router.js?v=1e8cd903"
import { useAuthStore } from "/src/stores/auth.js"


const _sfc_main = {
  __name: 'LoginView',
  setup(__props, { expose: __expose }) {
  __expose();

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const form = reactive({ username: '', password: '' })
const error = ref('')
const submitting = ref(false)
const notice = route.query.notice || ''

async function submit() {
  error.value = ''
  submitting.value = true
  try {
    await auth.login(form)
    router.push(typeof route.query.redirect === 'string' ? route.query.redirect : '/recognize')
  } catch (exception) {
    error.value = exception.message
  } finally {
    submitting.value = false
  }
}

const __returned__ = { auth, route, router, form, error, submitting, notice, submit, reactive, ref, get useRoute() { return useRoute }, get useRouter() { return useRouter }, get useAuthStore() { return useAuthStore } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createElementVNode as _createElementVNode, toDisplayString as _toDisplayString, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, vModelText as _vModelText, withDirectives as _withDirectives, createTextVNode as _createTextVNode, resolveComponent as _resolveComponent, withCtx as _withCtx, createVNode as _createVNode, withModifiers as _withModifiers } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "auth-page" }
const _hoisted_2 = { class: "auth-card" }
const _hoisted_3 = {
  key: 0,
  class: "message ok"
}
const _hoisted_4 = { class: "field" }
const _hoisted_5 = { class: "field" }
const _hoisted_6 = {
  key: 0,
  class: "message error"
}
const _hoisted_7 = { class: "actions" }
const _hoisted_8 = ["disabled"]

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_router_link = _resolveComponent("router-link")

  return (_openBlock(), _createElementBlock("section", _hoisted_1, [
    _createElementVNode("div", _hoisted_2, [
      _cache[5] || (_cache[5] = _createElementVNode("h1", null, "ç»å½", -1 /* CACHED */)),
      _cache[6] || (_cache[6] = _createElementVNode("p", { class: "lead" }, "ä½¿ç¨å·²æè´¦å·ä¸ä¼ å¾çï¼å¹¶æ¥çèªå·±çè¯å«è®°å½ã", -1 /* CACHED */)),
      ($setup.notice)
        ? (_openBlock(), _createElementBlock("p", _hoisted_3, _toDisplayString($setup.notice), 1 /* TEXT */))
        : _createCommentVNode("v-if", true),
      _createElementVNode("form", {
        class: "form",
        onSubmit: _withModifiers($setup.submit, ["prevent"])
      }, [
        _createElementVNode("label", _hoisted_4, [
          _cache[2] || (_cache[2] = _createElementVNode("span", null, "ç¨æ·å", -1 /* CACHED */)),
          _withDirectives(_createElementVNode("input", {
            "onUpdate:modelValue": _cache[0] || (_cache[0] = $event => (($setup.form.username) = $event)),
            type: "text",
            autocomplete: "username",
            required: ""
          }, null, 512 /* NEED_PATCH */), [
            [
              _vModelText,
              $setup.form.username,
              void 0,
              { trim: true }
            ]
          ])
        ]),
        _createElementVNode("label", _hoisted_5, [
          _cache[3] || (_cache[3] = _createElementVNode("span", null, "å¯ç ", -1 /* CACHED */)),
          _withDirectives(_createElementVNode("input", {
            "onUpdate:modelValue": _cache[1] || (_cache[1] = $event => (($setup.form.password) = $event)),
            type: "password",
            autocomplete: "current-password",
            required: ""
          }, null, 512 /* NEED_PATCH */), [
            [_vModelText, $setup.form.password]
          ])
        ]),
        ($setup.error)
          ? (_openBlock(), _createElementBlock("p", _hoisted_6, _toDisplayString($setup.error), 1 /* TEXT */))
          : _createCommentVNode("v-if", true),
        _createElementVNode("div", _hoisted_7, [
          _createElementVNode("button", {
            class: "btn",
            type: "submit",
            disabled: $setup.submitting
          }, _toDisplayString($setup.submitting ? 'ç»å½ä¸­' : 'ç»å½'), 9 /* TEXT, PROPS */, _hoisted_8),
          _createVNode(_component_router_link, { to: "/register" }, {
            default: _withCtx(() => [...(_cache[4] || (_cache[4] = [
              _createTextVNode("æ³¨åè´¦å·", -1 /* CACHED */)
            ]))]),
            _: 1 /* STABLE */
          })
        ])
      ], 32 /* NEED_HYDRATION */)
    ])
  ]))
}


_sfc_main.__hmrId = "45f5edd7"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__file',"D:/test_data/code/web-platform/frontend/src/views/LoginView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiTG9naW5WaWV3LnZ1ZSJdLCJzb3VyY2VzQ29udGVudCI6WyI8dGVtcGxhdGU+XG4gIDxzZWN0aW9uIGNsYXNzPVwiYXV0aC1wYWdlXCI+XG4gICAgPGRpdiBjbGFzcz1cImF1dGgtY2FyZFwiPlxuICAgICAgPGgxPueZu+W9lTwvaDE+XG4gICAgICA8cCBjbGFzcz1cImxlYWRcIj7kvb/nlKjlt7LmnInotKblj7fkuIrkvKDlm77niYfvvIzlubbmn6XnnIvoh6rlt7HnmoTor4bliKvorrDlvZXjgII8L3A+XG4gICAgICA8cCB2LWlmPVwibm90aWNlXCIgY2xhc3M9XCJtZXNzYWdlIG9rXCI+e3sgbm90aWNlIH19PC9wPlxuICAgICAgPGZvcm0gY2xhc3M9XCJmb3JtXCIgQHN1Ym1pdC5wcmV2ZW50PVwic3VibWl0XCI+XG4gICAgICAgIDxsYWJlbCBjbGFzcz1cImZpZWxkXCI+XG4gICAgICAgICAgPHNwYW4+55So5oi35ZCNPC9zcGFuPlxuICAgICAgICAgIDxpbnB1dCB2LW1vZGVsLnRyaW09XCJmb3JtLnVzZXJuYW1lXCIgdHlwZT1cInRleHRcIiBhdXRvY29tcGxldGU9XCJ1c2VybmFtZVwiIHJlcXVpcmVkIC8+XG4gICAgICAgIDwvbGFiZWw+XG4gICAgICAgIDxsYWJlbCBjbGFzcz1cImZpZWxkXCI+XG4gICAgICAgICAgPHNwYW4+5a+G56CBPC9zcGFuPlxuICAgICAgICAgIDxpbnB1dCB2LW1vZGVsPVwiZm9ybS5wYXNzd29yZFwiIHR5cGU9XCJwYXNzd29yZFwiIGF1dG9jb21wbGV0ZT1cImN1cnJlbnQtcGFzc3dvcmRcIiByZXF1aXJlZCAvPlxuICAgICAgICA8L2xhYmVsPlxuICAgICAgICA8cCB2LWlmPVwiZXJyb3JcIiBjbGFzcz1cIm1lc3NhZ2UgZXJyb3JcIj57eyBlcnJvciB9fTwvcD5cbiAgICAgICAgPGRpdiBjbGFzcz1cImFjdGlvbnNcIj5cbiAgICAgICAgICA8YnV0dG9uIGNsYXNzPVwiYnRuXCIgdHlwZT1cInN1Ym1pdFwiIDpkaXNhYmxlZD1cInN1Ym1pdHRpbmdcIj5cbiAgICAgICAgICAgIHt7IHN1Ym1pdHRpbmcgPyAn55m75b2V5LitJyA6ICfnmbvlvZUnIH19XG4gICAgICAgICAgPC9idXR0b24+XG4gICAgICAgICAgPHJvdXRlci1saW5rIHRvPVwiL3JlZ2lzdGVyXCI+5rOo5YaM6LSm5Y+3PC9yb3V0ZXItbGluaz5cbiAgICAgICAgPC9kaXY+XG4gICAgICA8L2Zvcm0+XG4gICAgPC9kaXY+XG4gIDwvc2VjdGlvbj5cbjwvdGVtcGxhdGU+XG5cbjxzY3JpcHQgc2V0dXA+XG5pbXBvcnQgeyByZWFjdGl2ZSwgcmVmIH0gZnJvbSAndnVlJ1xuaW1wb3J0IHsgdXNlUm91dGUsIHVzZVJvdXRlciB9IGZyb20gJ3Z1ZS1yb3V0ZXInXG5pbXBvcnQgeyB1c2VBdXRoU3RvcmUgfSBmcm9tICcuLi9zdG9yZXMvYXV0aCdcblxuY29uc3QgYXV0aCA9IHVzZUF1dGhTdG9yZSgpXG5jb25zdCByb3V0ZSA9IHVzZVJvdXRlKClcbmNvbnN0IHJvdXRlciA9IHVzZVJvdXRlcigpXG5jb25zdCBmb3JtID0gcmVhY3RpdmUoeyB1c2VybmFtZTogJycsIHBhc3N3b3JkOiAnJyB9KVxuY29uc3QgZXJyb3IgPSByZWYoJycpXG5jb25zdCBzdWJtaXR0aW5nID0gcmVmKGZhbHNlKVxuY29uc3Qgbm90aWNlID0gcm91dGUucXVlcnkubm90aWNlIHx8ICcnXG5cbmFzeW5jIGZ1bmN0aW9uIHN1Ym1pdCgpIHtcbiAgZXJyb3IudmFsdWUgPSAnJ1xuICBzdWJtaXR0aW5nLnZhbHVlID0gdHJ1ZVxuICB0cnkge1xuICAgIGF3YWl0IGF1dGgubG9naW4oZm9ybSlcbiAgICByb3V0ZXIucHVzaCh0eXBlb2Ygcm91dGUucXVlcnkucmVkaXJlY3QgPT09ICdzdHJpbmcnID8gcm91dGUucXVlcnkucmVkaXJlY3QgOiAnL3JlY29nbml6ZScpXG4gIH0gY2F0Y2ggKGV4Y2VwdGlvbikge1xuICAgIGVycm9yLnZhbHVlID0gZXhjZXB0aW9uLm1lc3NhZ2VcbiAgfSBmaW5hbGx5IHtcbiAgICBzdWJtaXR0aW5nLnZhbHVlID0gZmFsc2VcbiAgfVxufVxuPC9zY3JpcHQ+XG4iXSwibWFwcGluZ3MiOiJBQTRCQSxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMvQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7Ozs7Ozs7O0FBRTVDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMxQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDdkIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3BELENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQzVCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7QUFFdEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDeEIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ04sQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN6QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FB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
