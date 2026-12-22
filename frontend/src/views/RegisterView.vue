<template>
  <section class="auth-page">
    <div class="auth-card">
      <BrandMark stacked subtitle="鸟类检测识别系统" />
      <h1>注册</h1>
      <p class="lead">注册后的角色是普通用户。管理员账号由后端启动时创建。</p>
      <form class="form" @submit.prevent="submit">
        <label class="field">
          <span>用户名</span>
          <input v-model.trim="form.username" type="text" autocomplete="username" required minlength="4" maxlength="50" />
          <small class="hint">4 到 50 位，只能使用字母、数字和下划线。</small>
        </label>
        <label class="field">
          <span>昵称</span>
          <input v-model.trim="form.nickname" type="text" maxlength="50" />
        </label>
        <label class="field">
          <span>密码</span>
          <input v-model="form.password" type="password" autocomplete="new-password" required minlength="8" maxlength="64" />
          <small class="hint">8 到 64 位。</small>
        </label>
        <p v-if="error" class="message error">{{ error }}</p>
        <div class="actions">
          <button class="btn primary-lg" type="submit" :disabled="submitting">
            {{ submitting ? '提交中' : '注册并登录' }}
          </button>
          <router-link to="/login">已有账号</router-link>
        </div>
      </form>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import BrandMark from '../components/BrandMark.vue'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const form = reactive({ username: '', nickname: '', password: '' })
const error = ref('')
const submitting = ref(false)

async function submit() {
  error.value = ''
  if (!/^[a-zA-Z0-9_]+$/.test(form.username)) {
    error.value = '用户名只能包含字母、数字和下划线'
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
</script>
