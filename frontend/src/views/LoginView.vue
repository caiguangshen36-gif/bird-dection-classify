<template>
  <section class="auth-page">
    <div class="auth-card">
      <BrandMark stacked subtitle="鸟类检测识别系统" />
      <h1>登录</h1>
      <p class="lead">使用已有账号上传图片，并查看自己的识别记录。</p>
      <p v-if="notice" class="message ok">{{ notice }}</p>
      <form class="form" @submit.prevent="submit">
        <label class="field">
          <span>用户名</span>
          <input v-model.trim="form.username" type="text" autocomplete="username" required />
        </label>
        <label class="field">
          <span>密码</span>
          <input v-model="form.password" type="password" autocomplete="current-password" required />
        </label>
        <p v-if="error" class="message error">{{ error }}</p>
        <div class="actions">
          <button class="btn primary-lg" type="submit" :disabled="submitting">
            {{ submitting ? '登录中' : '登录' }}
          </button>
          <router-link to="/register">注册账号</router-link>
        </div>
      </form>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BrandMark from '../components/BrandMark.vue'
import { useAuthStore } from '../stores/auth'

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
</script>
