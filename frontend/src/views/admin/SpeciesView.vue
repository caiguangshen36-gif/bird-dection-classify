<template>
  <section class="page">
    <PageHeader title="图鉴管理" description="维护鸟种中文名、英文名、学名、简介、分布和示例图片。类别编号不能重复。" />
    <div class="stack">
      <PendingNote text="鸟种管理接口还没有开发。表单只用来确认字段，现在不能保存。" />
      <form class="panel form" @submit.prevent>
        <label class="field">
          <span>中文名</span>
          <input type="text" disabled />
        </label>
        <label class="field">
          <span>英文名</span>
          <input type="text" disabled />
        </label>
        <label class="field">
          <span>学名</span>
          <input type="text" disabled />
        </label>
        <label class="field">
          <span>类别编号</span>
          <input type="text" disabled />
        </label>
        <label class="field">
          <span>简介</span>
          <textarea disabled></textarea>
        </label>
        <label class="field">
          <span>分布</span>
          <textarea disabled></textarea>
        </label>
        <label class="field">
          <span>示例图片</span>
          <input type="file" disabled />
        </label>
        <div class="actions">
          <button class="btn" type="button" disabled>保存</button>
          <button class="btn secondary" type="button" disabled>启用或禁用</button>
        </div>
      </form>
    </div>
  </section>
</template>

<script setup>
import PageHeader from '../../components/PageHeader.vue'
import PendingNote from '../../components/PendingNote.vue'
</script>

<style scoped>
.form {
  max-width: 640px;
  margin-top: 0;
}
</style>
