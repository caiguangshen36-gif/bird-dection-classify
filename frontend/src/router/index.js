import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import AppLayout from '../layouts/AppLayout.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import RecognizeView from '../views/RecognizeView.vue'
import RecordsView from '../views/RecordsView.vue'
import RecordDetailView from '../views/RecordDetailView.vue'
import SpeciesView from '../views/SpeciesView.vue'
import SpeciesDetailView from '../views/SpeciesDetailView.vue'
import StatsView from '../views/StatsView.vue'
import AccountView from '../views/AccountView.vue'
import AdminUsersView from '../views/admin/UsersView.vue'
import AdminRecordsView from '../views/admin/RecordsView.vue'
import AdminRecordDetailView from '../views/admin/RecordDetailView.vue'
import AdminSpeciesView from '../views/admin/SpeciesView.vue'
import AdminStatsView from '../views/admin/StatsView.vue'
import AdminOperationLogsView from '../views/admin/OperationLogsView.vue'
import AdminModelsView from '../views/admin/ModelsView.vue'
import NotFoundView from '../views/NotFoundView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView, meta: { guest: true, title: '登录' } },
    { path: '/register', component: RegisterView, meta: { guest: true, title: '注册' } },
    {
      path: '/',
      component: AppLayout,
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/recognize' },
        { path: 'recognize', component: RecognizeView, meta: { title: '识别' } },
        { path: 'records', component: RecordsView, meta: { title: '记录' } },
        { path: 'records/:id', component: RecordDetailView, meta: { title: '记录详情' } },
        { path: 'species', component: SpeciesView, meta: { title: '图鉴' } },
        { path: 'species/:id', component: SpeciesDetailView, meta: { title: '鸟种详情' } },
        { path: 'stats', component: StatsView, meta: { title: '统计' } },
        { path: 'account', component: AccountView, meta: { title: '账号' } },
        { path: 'admin/users', component: AdminUsersView, meta: { title: '用户', admin: true } },
        { path: 'admin/records', component: AdminRecordsView, meta: { title: '全部记录', admin: true } },
        { path: 'admin/records/:id', component: AdminRecordDetailView, meta: { title: '记录详情', admin: true } },
        { path: 'admin/species', component: AdminSpeciesView, meta: { title: '图鉴管理', admin: true } },
        { path: 'admin/stats', component: AdminStatsView, meta: { title: '全局统计', admin: true } },
        { path: 'admin/operation-logs', component: AdminOperationLogsView, meta: { title: '操作日志', admin: true } },
        { path: 'admin/models', component: AdminModelsView, meta: { title: '模型管理', admin: true } },
      ],
    },
    { path: '/:pathMatch(.*)*', component: NotFoundView, meta: { title: '页面不存在' } },
  ],
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.matched.some((record) => record.meta.admin) && !auth.isAdmin) {
    return { path: '/recognize' }
  }
  if (to.meta.guest && auth.isLoggedIn) {
    return { path: '/recognize' }
  }
  return true
})

router.afterEach((to) => {
  const title = to.meta.title
  document.title = title ? `${title} · 鸟类检测与识别` : '鸟类检测与识别'
})

export default router
