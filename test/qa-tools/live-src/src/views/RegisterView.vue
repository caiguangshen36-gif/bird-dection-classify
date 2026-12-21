import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/views/RegisterView.vue");import { reactive, ref } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"
import { useRouter } from "/node_modules/.vite/deps/vue-router.js?v=1e8cd903"
import { useAuthStore } from "/src/stores/auth.js"


const _sfc_main = {
  __name: 'RegisterView',
  setup(__props, { expose: __expose }) {
  __expose();

const auth = useAuthStore()
const router = useRouter()
const form = reactive({ username: '', nickname: '', password: '' })
const error = ref('')
const submitting = ref(false)

async function submit() {
  error.value = ''
  if (!/^[a-zA-Z0-9_]+$/.test(form.username)) {
    error.value = 'ç¨æ·ååªè½åå«å­æ¯ãæ°å­åä¸åçº¿'
    return
  }
  submitting.value = true
  try {
    await auth.register({
      username: form.username,
      password: form.password,
      nickname: form.nickname || null,
    })
    router.push('/recognize')
  } catch (exception) {
    error.value = exception.message
  } finally {
    submitting.value = false
  }
}

const __returned__ = { auth, router, form, error, submitting, submit, reactive, ref, get useRouter() { return useRouter }, get useAuthStore() { return useAuthStore } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createElementVNode as _createElementVNode, vModelText as _vModelText, withDirectives as _withDirectives, toDisplayString as _toDisplayString, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, createTextVNode as _createTextVNode, resolveComponent as _resolveComponent, withCtx as _withCtx, createVNode as _createVNode, withModifiers as _withModifiers } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "auth-page" }
const _hoisted_2 = { class: "auth-card" }
const _hoisted_3 = { class: "field" }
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
      _cache[9] || (_cache[9] = _createElementVNode("h1", null, "æ³¨å", -1 /* CACHED */)),
      _cache[10] || (_cache[10] = _createElementVNode("p", { class: "lead" }, "æ³¨ååçè§è²æ¯æ®éç¨æ·ãç®¡çåè´¦å·ç±åç«¯å¯å¨æ¶åå»ºã", -1 /* CACHED */)),
      _createElementVNode("form", {
        class: "form",
        onSubmit: _withModifiers($setup.submit, ["prevent"])
      }, [
        _createElementVNode("label", _hoisted_3, [
          _cache[3] || (_cache[3] = _createElementVNode("span", null, "ç¨æ·å", -1 /* CACHED */)),
          _withDirectives(_createElementVNode("input", {
            "onUpdate:modelValue": _cache[0] || (_cache[0] = $event => (($setup.form.username) = $event)),
            type: "text",
            autocomplete: "username",
            required: "",
            minlength: "4",
            maxlength: "50"
          }, null, 512 /* NEED_PATCH */), [
            [
              _vModelText,
              $setup.form.username,
              void 0,
              { trim: true }
            ]
          ]),
          _cache[4] || (_cache[4] = _createElementVNode("small", { class: "hint" }, "4 å° 50 ä½ï¼åªè½ä½¿ç¨å­æ¯ãæ°å­åä¸åçº¿ã", -1 /* CACHED */))
        ]),
        _createElementVNode("label", _hoisted_4, [
          _cache[5] || (_cache[5] = _createElementVNode("span", null, "æµç§°", -1 /* CACHED */)),
          _withDirectives(_createElementVNode("input", {
            "onUpdate:modelValue": _cache[1] || (_cache[1] = $event => (($setup.form.nickname) = $event)),
            type: "text",
            maxlength: "50"
          }, null, 512 /* NEED_PATCH */), [
            [
              _vModelText,
              $setup.form.nickname,
              void 0,
              { trim: true }
            ]
          ])
        ]),
        _createElementVNode("label", _hoisted_5, [
          _cache[6] || (_cache[6] = _createElementVNode("span", null, "å¯ç ", -1 /* CACHED */)),
          _withDirectives(_createElementVNode("input", {
            "onUpdate:modelValue": _cache[2] || (_cache[2] = $event => (($setup.form.password) = $event)),
            type: "password",
            autocomplete: "new-password",
            required: "",
            minlength: "8",
            maxlength: "64"
          }, null, 512 /* NEED_PATCH */), [
            [_vModelText, $setup.form.password]
          ]),
          _cache[7] || (_cache[7] = _createElementVNode("small", { class: "hint" }, "8 å° 64 ä½ã", -1 /* CACHED */))
        ]),
        ($setup.error)
          ? (_openBlock(), _createElementBlock("p", _hoisted_6, _toDisplayString($setup.error), 1 /* TEXT */))
          : _createCommentVNode("v-if", true),
        _createElementVNode("div", _hoisted_7, [
          _createElementVNode("button", {
            class: "btn",
            type: "submit",
            disabled: $setup.submitting
          }, _toDisplayString($setup.submitting ? 'æäº¤ä¸­' : 'æ³¨åå¹¶ç»å½'), 9 /* TEXT, PROPS */, _hoisted_8),
          _createVNode(_component_router_link, { to: "/login" }, {
            default: _withCtx(() => [...(_cache[8] || (_cache[8] = [
              _createTextVNode("å·²æè´¦å·", -1 /* CACHED */)
            ]))]),
            _: 1 /* STABLE */
          })
        ])
      ], 32 /* NEED_HYDRATION */)
    ])
  ]))
}


_sfc_main.__hmrId = "bf0653ef"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__file',"D:/test_data/code/web-platform/frontend/src/views/RegisterView.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiUmVnaXN0ZXJWaWV3LnZ1ZSJdLCJzb3VyY2VzQ29udGVudCI6WyI8dGVtcGxhdGU+XG4gIDxzZWN0aW9uIGNsYXNzPVwiYXV0aC1wYWdlXCI+XG4gICAgPGRpdiBjbGFzcz1cImF1dGgtY2FyZFwiPlxuICAgICAgPGgxPuazqOWGjDwvaDE+XG4gICAgICA8cCBjbGFzcz1cImxlYWRcIj7ms6jlhozlkI7nmoTop5LoibLmmK/mma7pgJrnlKjmiLfjgILnrqHnkIblkZjotKblj7fnlLHlkI7nq6/lkK/liqjml7bliJvlu7rjgII8L3A+XG4gICAgICA8Zm9ybSBjbGFzcz1cImZvcm1cIiBAc3VibWl0LnByZXZlbnQ9XCJzdWJtaXRcIj5cbiAgICAgICAgPGxhYmVsIGNsYXNzPVwiZmllbGRcIj5cbiAgICAgICAgICA8c3Bhbj7nlKjmiLflkI08L3NwYW4+XG4gICAgICAgICAgPGlucHV0IHYtbW9kZWwudHJpbT1cImZvcm0udXNlcm5hbWVcIiB0eXBlPVwidGV4dFwiIGF1dG9jb21wbGV0ZT1cInVzZXJuYW1lXCIgcmVxdWlyZWQgbWlubGVuZ3RoPVwiNFwiIG1heGxlbmd0aD1cIjUwXCIgLz5cbiAgICAgICAgICA8c21hbGwgY2xhc3M9XCJoaW50XCI+NCDliLAgNTAg5L2N77yM5Y+q6IO95L2/55So5a2X5q+N44CB5pWw5a2X5ZKM5LiL5YiS57q/44CCPC9zbWFsbD5cbiAgICAgICAgPC9sYWJlbD5cbiAgICAgICAgPGxhYmVsIGNsYXNzPVwiZmllbGRcIj5cbiAgICAgICAgICA8c3Bhbj7mmLXnp7A8L3NwYW4+XG4gICAgICAgICAgPGlucHV0IHYtbW9kZWwudHJpbT1cImZvcm0ubmlja25hbWVcIiB0eXBlPVwidGV4dFwiIG1heGxlbmd0aD1cIjUwXCIgLz5cbiAgICAgICAgPC9sYWJlbD5cbiAgICAgICAgPGxhYmVsIGNsYXNzPVwiZmllbGRcIj5cbiAgICAgICAgICA8c3Bhbj7lr4bnoIE8L3NwYW4+XG4gICAgICAgICAgPGlucHV0IHYtbW9kZWw9XCJmb3JtLnBhc3N3b3JkXCIgdHlwZT1cInBhc3N3b3JkXCIgYXV0b2NvbXBsZXRlPVwibmV3LXBhc3N3b3JkXCIgcmVxdWlyZWQgbWlubGVuZ3RoPVwiOFwiIG1heGxlbmd0aD1cIjY0XCIgLz5cbiAgICAgICAgICA8c21hbGwgY2xhc3M9XCJoaW50XCI+OCDliLAgNjQg5L2N44CCPC9zbWFsbD5cbiAgICAgICAgPC9sYWJlbD5cbiAgICAgICAgPHAgdi1pZj1cImVycm9yXCIgY2xhc3M9XCJtZXNzYWdlIGVycm9yXCI+e3sgZXJyb3IgfX08L3A+XG4gICAgICAgIDxkaXYgY2xhc3M9XCJhY3Rpb25zXCI+XG4gICAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0blwiIHR5cGU9XCJzdWJtaXRcIiA6ZGlzYWJsZWQ9XCJzdWJtaXR0aW5nXCI+XG4gICAgICAgICAgICB7eyBzdWJtaXR0aW5nID8gJ+aPkOS6pOS4rScgOiAn5rOo5YaM5bm255m75b2VJyB9fVxuICAgICAgICAgIDwvYnV0dG9uPlxuICAgICAgICAgIDxyb3V0ZXItbGluayB0bz1cIi9sb2dpblwiPuW3suaciei0puWPtzwvcm91dGVyLWxpbms+XG4gICAgICAgIDwvZGl2PlxuICAgICAgPC9mb3JtPlxuICAgIDwvZGl2PlxuICA8L3NlY3Rpb24+XG48L3RlbXBsYXRlPlxuXG48c2NyaXB0IHNldHVwPlxuaW1wb3J0IHsgcmVhY3RpdmUsIHJlZiB9IGZyb20gJ3Z1ZSdcbmltcG9ydCB7IHVzZVJvdXRlciB9IGZyb20gJ3Z1ZS1yb3V0ZXInXG5pbXBvcnQgeyB1c2VBdXRoU3RvcmUgfSBmcm9tICcuLi9zdG9yZXMvYXV0aCdcblxuY29uc3QgYXV0aCA9IHVzZUF1dGhTdG9yZSgpXG5jb25zdCByb3V0ZXIgPSB1c2VSb3V0ZXIoKVxuY29uc3QgZm9ybSA9IHJlYWN0aXZlKHsgdXNlcm5hbWU6ICcnLCBuaWNrbmFtZTogJycsIHBhc3N3b3JkOiAnJyB9KVxuY29uc3QgZXJyb3IgPSByZWYoJycpXG5jb25zdCBzdWJtaXR0aW5nID0gcmVmKGZhbHNlKVxuXG5hc3luYyBmdW5jdGlvbiBzdWJtaXQoKSB7XG4gIGVycm9yLnZhbHVlID0gJydcbiAgaWYgKCEvXlthLXpBLVowLTlfXSskLy50ZXN0KGZvcm0udXNlcm5hbWUpKSB7XG4gICAgZXJyb3IudmFsdWUgPSAn55So5oi35ZCN5Y+q6IO95YyF5ZCr5a2X5q+N44CB5pWw5a2X5ZKM5LiL5YiS57q/J1xuICAgIHJldHVyblxuICB9XG4gIHN1Ym1pdHRpbmcudmFsdWUgPSB0cnVlXG4gIHRyeSB7XG4gICAgYXdhaXQgYXV0aC5yZWdpc3Rlcih7XG4gICAgICB1c2VybmFtZTogZm9ybS51c2VybmFtZSxcbiAgICAgIHBhc3N3b3JkOiBmb3JtLnBhc3N3b3JkLFxuICAgICAgbmlja25hbWU6IGZvcm0ubmlja25hbWUgfHwgbnVsbCxcbiAgICB9KVxuICAgIHJvdXRlci5wdXNoKCcvcmVjb2duaXplJylcbiAgfSBjYXRjaCAoZXhjZXB0aW9uKSB7XG4gICAgZXJyb3IudmFsdWUgPSBleGNlcHRpb24ubWVzc2FnZVxuICB9IGZpbmFsbHkge1xuICAgIHN1Ym1pdHRpbmcudmFsdWUgPSBmYWxzZVxuICB9XG59XG48L3NjcmlwdD5cbiJdLCJtYXBwaW5ncyI6IkFBaUNBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbEMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNyQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7Ozs7Ozs7O0FBRTVDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUMxQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3pCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ2xFLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNwQixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDOztBQUU1QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDakIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUM5QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDbkMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDVCxDQUFDLENBQUM7QUFDRixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUN4QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNOLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDO0FBQ3hCLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUM3QixDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDN0IsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQztBQUNyQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDTCxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENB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
