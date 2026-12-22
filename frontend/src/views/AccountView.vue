<template>
  <section class="page">
    <PageHeader title="账号" description="修改密码后需要重新登录。旧的登录状态会失效。" />
    <div class="panel narrow">
      <dl class="meta">
        <dt>用户名</dt>
        <dd>{{ auth.user?.username }}</dd>
        <dt>昵称</dt>
        <dd>{{ auth.user?.nickname || '—' }}</dd>
        <dt>角色</dt>
        <dd>{{ auth.isAdmin ? '管理员' : '普通用户' }}</dd>
      </dl>
      <form class="form" @submit.prevent="submit">
        <label class="field">
          <span>原密码</span>
          <input v-model="form.oldPassword" type="password" autocomplete="current-password" required />
        </label>
        <label class="field">
          <span>新密码</span>
          <input v-model="form.newPassword" type="password" autocomplete="new-password" required minlength="8" maxlength="64" />
        </label>
        <p v-if="error" class="message error">{{ error }}</p>
        <button class="btn primary-lg" type="submit" :disabled="submitting">
          {{ submitting ? '提交中' : '修改密码' }}
        </button>
      </form>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import PageHeader from '../components/PageHeader.vue'
import { changePassword } from '../api/auth'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const form = reactive({ oldPassword: '', newPassword: '' })
const error = ref('')
const submitting = ref(false)

async function submit() {
  error.value = ''
  if (form.oldPassword === form.newPassword) {
    error.value = '新密码不能与原密码相同'
    return
  }
  submitting.value = true
  try {
    await changePassword(form)
    auth.clear()
    router.push({ path: '/login', query: { notice: '密码已修改，请重新登录' } })
  } catch (exception) {
    error.value = exception.message
  } finally {
    submitting.value = false
  }
}
</script>
