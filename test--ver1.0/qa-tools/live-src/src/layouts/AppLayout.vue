import { createHotContext as __vite__createHotContext } from "/@vite/client";import.meta.hot = __vite__createHotContext("/src/layouts/AppLayout.vue");import { useRouter } from "/node_modules/.vite/deps/vue-router.js?v=1e8cd903"
import { useAuthStore } from "/src/stores/auth.js"


const _sfc_main = {
  __name: 'AppLayout',
  setup(__props, { expose: __expose }) {
  __expose();

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.clear()
  router.push('/login')
}

const __returned__ = { auth, router, logout, get useRouter() { return useRouter }, get useAuthStore() { return useAuthStore } }
Object.defineProperty(__returned__, '__isScriptSetup', { enumerable: false, value: true })
return __returned__
}

}
import { createElementVNode as _createElementVNode, createTextVNode as _createTextVNode, resolveComponent as _resolveComponent, withCtx as _withCtx, createVNode as _createVNode, openBlock as _openBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, toDisplayString as _toDisplayString } from "/node_modules/.vite/deps/vue.js?v=1e8cd903"

const _hoisted_1 = { class: "shell" }
const _hoisted_2 = { class: "sidebar" }
const _hoisted_3 = {
  class: "nav-group",
  "aria-label": "ç¨æ·åè½"
}
const _hoisted_4 = {
  key: 0,
  class: "nav-group",
  "aria-label": "ç®¡çåè½"
}
const _hoisted_5 = { class: "sidebar-foot" }
const _hoisted_6 = { class: "user-line" }
const _hoisted_7 = { class: "main" }

function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_router_link = _resolveComponent("router-link")
  const _component_router_view = _resolveComponent("router-view")

  return (_openBlock(), _createElementBlock("div", _hoisted_1, [
    _createElementVNode("aside", _hoisted_2, [
      _cache[12] || (_cache[12] = _createElementVNode("div", { class: "brand" }, [
        _createElementVNode("strong", null, "é¸ç±»æ£æµä¸è¯å«"),
        _createElementVNode("span", null, "ä¸ä¼ å¾çï¼æ¥çæ£æµç»æ")
      ], -1 /* CACHED */)),
      _createElementVNode("nav", _hoisted_3, [
        _cache[4] || (_cache[4] = _createElementVNode("p", { class: "nav-label" }, "å·¥ä½", -1 /* CACHED */)),
        _createVNode(_component_router_link, {
          class: "nav-link",
          to: "/recognize"
        }, {
          default: _withCtx(() => [...(_cache[0] || (_cache[0] = [
            _createTextVNode("è¯å«", -1 /* CACHED */)
          ]))]),
          _: 1 /* STABLE */
        }),
        _createVNode(_component_router_link, {
          class: "nav-link",
          to: "/records"
        }, {
          default: _withCtx(() => [...(_cache[1] || (_cache[1] = [
            _createTextVNode("è®°å½", -1 /* CACHED */)
          ]))]),
          _: 1 /* STABLE */
        }),
        _createVNode(_component_router_link, {
          class: "nav-link",
          to: "/species"
        }, {
          default: _withCtx(() => [...(_cache[2] || (_cache[2] = [
            _createTextVNode("å¾é´", -1 /* CACHED */)
          ]))]),
          _: 1 /* STABLE */
        }),
        _createVNode(_component_router_link, {
          class: "nav-link",
          to: "/stats"
        }, {
          default: _withCtx(() => [...(_cache[3] || (_cache[3] = [
            _createTextVNode("ç»è®¡", -1 /* CACHED */)
          ]))]),
          _: 1 /* STABLE */
        })
      ]),
      ($setup.auth.isAdmin)
        ? (_openBlock(), _createElementBlock("nav", _hoisted_4, [
            _cache[10] || (_cache[10] = _createElementVNode("p", { class: "nav-label" }, "ç®¡ç", -1 /* CACHED */)),
            _createVNode(_component_router_link, {
              class: "nav-link",
              to: "/admin/users"
            }, {
              default: _withCtx(() => [...(_cache[5] || (_cache[5] = [
                _createTextVNode("ç¨æ·", -1 /* CACHED */)
              ]))]),
              _: 1 /* STABLE */
            }),
            _createVNode(_component_router_link, {
              class: "nav-link",
              to: "/admin/records"
            }, {
              default: _withCtx(() => [...(_cache[6] || (_cache[6] = [
                _createTextVNode("å¨é¨è®°å½", -1 /* CACHED */)
              ]))]),
              _: 1 /* STABLE */
            }),
            _createVNode(_component_router_link, {
              class: "nav-link",
              to: "/admin/species"
            }, {
              default: _withCtx(() => [...(_cache[7] || (_cache[7] = [
                _createTextVNode("å¾é´ç®¡ç", -1 /* CACHED */)
              ]))]),
              _: 1 /* STABLE */
            }),
            _createVNode(_component_router_link, {
              class: "nav-link",
              to: "/admin/stats"
            }, {
              default: _withCtx(() => [...(_cache[8] || (_cache[8] = [
                _createTextVNode("å¨å±ç»è®¡", -1 /* CACHED */)
              ]))]),
              _: 1 /* STABLE */
            }),
            _createVNode(_component_router_link, {
              class: "nav-link",
              to: "/admin/operation-logs"
            }, {
              default: _withCtx(() => [...(_cache[9] || (_cache[9] = [
                _createTextVNode("æä½æ¥å¿", -1 /* CACHED */)
              ]))]),
              _: 1 /* STABLE */
            })
          ]))
        : _createCommentVNode("v-if", true),
      _createElementVNode("div", _hoisted_5, [
        _createElementVNode("div", _hoisted_6, _toDisplayString($setup.auth.displayName), 1 /* TEXT */),
        _createVNode(_component_router_link, {
          class: "nav-link",
          to: "/account"
        }, {
          default: _withCtx(() => [...(_cache[11] || (_cache[11] = [
            _createTextVNode("è´¦å·", -1 /* CACHED */)
          ]))]),
          _: 1 /* STABLE */
        }),
        _createElementVNode("button", {
          class: "btn secondary",
          type: "button",
          onClick: $setup.logout
        }, "éåº")
      ])
    ]),
    _createElementVNode("main", _hoisted_7, [
      _createVNode(_component_router_view)
    ])
  ]))
}


_sfc_main.__hmrId = "e7291ef4"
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
export default /*#__PURE__*/_export_sfc(_sfc_main, [['render',_sfc_render],['__file',"D:/test_data/code/web-platform/frontend/src/layouts/AppLayout.vue"]])
//# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJuYW1lcyI6W10sInNvdXJjZXMiOlsiQXBwTGF5b3V0LnZ1ZSJdLCJzb3VyY2VzQ29udGVudCI6WyI8dGVtcGxhdGU+XG4gIDxkaXYgY2xhc3M9XCJzaGVsbFwiPlxuICAgIDxhc2lkZSBjbGFzcz1cInNpZGViYXJcIj5cbiAgICAgIDxkaXYgY2xhc3M9XCJicmFuZFwiPlxuICAgICAgICA8c3Ryb25nPum4n+exu+ajgOa1i+S4juivhuWIqzwvc3Ryb25nPlxuICAgICAgICA8c3Bhbj7kuIrkvKDlm77niYfvvIzmn6XnnIvmo4DmtYvnu5Pmnpw8L3NwYW4+XG4gICAgICA8L2Rpdj5cblxuICAgICAgPG5hdiBjbGFzcz1cIm5hdi1ncm91cFwiIGFyaWEtbGFiZWw9XCLnlKjmiLflip/og71cIj5cbiAgICAgICAgPHAgY2xhc3M9XCJuYXYtbGFiZWxcIj7lt6XkvZw8L3A+XG4gICAgICAgIDxyb3V0ZXItbGluayBjbGFzcz1cIm5hdi1saW5rXCIgdG89XCIvcmVjb2duaXplXCI+6K+G5YirPC9yb3V0ZXItbGluaz5cbiAgICAgICAgPHJvdXRlci1saW5rIGNsYXNzPVwibmF2LWxpbmtcIiB0bz1cIi9yZWNvcmRzXCI+6K6w5b2VPC9yb3V0ZXItbGluaz5cbiAgICAgICAgPHJvdXRlci1saW5rIGNsYXNzPVwibmF2LWxpbmtcIiB0bz1cIi9zcGVjaWVzXCI+5Zu+6Ym0PC9yb3V0ZXItbGluaz5cbiAgICAgICAgPHJvdXRlci1saW5rIGNsYXNzPVwibmF2LWxpbmtcIiB0bz1cIi9zdGF0c1wiPue7n+iuoTwvcm91dGVyLWxpbms+XG4gICAgICA8L25hdj5cblxuICAgICAgPG5hdiB2LWlmPVwiYXV0aC5pc0FkbWluXCIgY2xhc3M9XCJuYXYtZ3JvdXBcIiBhcmlhLWxhYmVsPVwi566h55CG5Yqf6IO9XCI+XG4gICAgICAgIDxwIGNsYXNzPVwibmF2LWxhYmVsXCI+566h55CGPC9wPlxuICAgICAgICA8cm91dGVyLWxpbmsgY2xhc3M9XCJuYXYtbGlua1wiIHRvPVwiL2FkbWluL3VzZXJzXCI+55So5oi3PC9yb3V0ZXItbGluaz5cbiAgICAgICAgPHJvdXRlci1saW5rIGNsYXNzPVwibmF2LWxpbmtcIiB0bz1cIi9hZG1pbi9yZWNvcmRzXCI+5YWo6YOo6K6w5b2VPC9yb3V0ZXItbGluaz5cbiAgICAgICAgPHJvdXRlci1saW5rIGNsYXNzPVwibmF2LWxpbmtcIiB0bz1cIi9hZG1pbi9zcGVjaWVzXCI+5Zu+6Ym0566h55CGPC9yb3V0ZXItbGluaz5cbiAgICAgICAgPHJvdXRlci1saW5rIGNsYXNzPVwibmF2LWxpbmtcIiB0bz1cIi9hZG1pbi9zdGF0c1wiPuWFqOWxgOe7n+iuoTwvcm91dGVyLWxpbms+XG4gICAgICAgIDxyb3V0ZXItbGluayBjbGFzcz1cIm5hdi1saW5rXCIgdG89XCIvYWRtaW4vb3BlcmF0aW9uLWxvZ3NcIj7mk43kvZzml6Xlv5c8L3JvdXRlci1saW5rPlxuICAgICAgPC9uYXY+XG5cbiAgICAgIDxkaXYgY2xhc3M9XCJzaWRlYmFyLWZvb3RcIj5cbiAgICAgICAgPGRpdiBjbGFzcz1cInVzZXItbGluZVwiPnt7IGF1dGguZGlzcGxheU5hbWUgfX08L2Rpdj5cbiAgICAgICAgPHJvdXRlci1saW5rIGNsYXNzPVwibmF2LWxpbmtcIiB0bz1cIi9hY2NvdW50XCI+6LSm5Y+3PC9yb3V0ZXItbGluaz5cbiAgICAgICAgPGJ1dHRvbiBjbGFzcz1cImJ0biBzZWNvbmRhcnlcIiB0eXBlPVwiYnV0dG9uXCIgQGNsaWNrPVwibG9nb3V0XCI+6YCA5Ye6PC9idXR0b24+XG4gICAgICA8L2Rpdj5cbiAgICA8L2FzaWRlPlxuICAgIDxtYWluIGNsYXNzPVwibWFpblwiPlxuICAgICAgPHJvdXRlci12aWV3IC8+XG4gICAgPC9tYWluPlxuICA8L2Rpdj5cbjwvdGVtcGxhdGU+XG5cbjxzY3JpcHQgc2V0dXA+XG5pbXBvcnQgeyB1c2VSb3V0ZXIgfSBmcm9tICd2dWUtcm91dGVyJ1xuaW1wb3J0IHsgdXNlQXV0aFN0b3JlIH0gZnJvbSAnLi4vc3RvcmVzL2F1dGgnXG5cbmNvbnN0IGF1dGggPSB1c2VBdXRoU3RvcmUoKVxuY29uc3Qgcm91dGVyID0gdXNlUm91dGVyKClcblxuZnVuY3Rpb24gbG9nb3V0KCkge1xuICBhdXRoLmNsZWFyKClcbiAgcm91dGVyLnB1c2goJy9sb2dpbicpXG59XG48L3NjcmlwdD5cbiJdLCJtYXBwaW5ncyI6IkFBc0NBLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDckMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDOzs7Ozs7OztBQUU1QyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUM7QUFDMUIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQzs7QUFFekIsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFDLENBQUMsQ0FBQyxDQUFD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
