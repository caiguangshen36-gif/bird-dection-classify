<template>
  <section class="auth-page">
    <div class="auth-card">
      <BrandMark stacked />
      <h1>页面不存在</h1>
      <p class="lead">这个地址没有对应页面。</p>
      <p class="actions back-row">
        <router-link class="btn" to="/recognize">回到识别</router-link>
      </p>
    </div>
  </section>
</template>

<script setup>
import BrandMark from '../components/BrandMark.vue'
</script>
