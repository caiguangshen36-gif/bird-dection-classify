<template>
  <div class="shell">
    <aside class="sidebar">
      <BrandMark subtitle="上传图片，查看检测结果" compact />

      <div class="sidebar-scroll">
        <nav class="nav-group" aria-label="用户功能">
          <p class="nav-label">工作</p>
          <router-link class="nav-link" to="/recognize">识别</router-link>
          <router-link class="nav-link" to="/records">记录</router-link>
          <router-link class="nav-link" to="/species">图鉴</router-link>
          <router-link class="nav-link" to="/stats">统计</router-link>
        </nav>

        <nav v-if="auth.isAdmin" class="nav-group" aria-label="管理功能">
          <p class="nav-label">管理</p>
          <router-link class="nav-link" to="/admin/users">用户</router-link>
          <router-link class="nav-link" to="/admin/records">全部记录</router-link>
          <router-link class="nav-link" to="/admin/species">图鉴管理</router-link>
          <router-link class="nav-link" to="/admin/stats">全局统计</router-link>
          <router-link class="nav-link" to="/admin/models">模型管理</router-link>
          <router-link class="nav-link" to="/admin/operation-logs">操作日志</router-link>
        </nav>
      </div>

      <div class="sidebar-foot">
        <div class="user-line">{{ auth.displayName }}</div>
        <router-link class="nav-link" to="/account">账号</router-link>
        <button class="btn secondary" type="button" @click="logout">退出</button>
      </div>
    </aside>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import BrandMark from '../components/BrandMark.vue'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.clear()
  router.push('/login')
}
</script>
