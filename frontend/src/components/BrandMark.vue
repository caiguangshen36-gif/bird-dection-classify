<template>
  <div class="brand-mark" :class="{ compact, stacked }">
    <img src="/logo-bird.png" alt="" width="48" height="64" />
    <div v-if="showText" class="brand-copy">
      <strong>鸟类检测与识别</strong>
      <span v-if="subtitle">{{ subtitle }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  subtitle: { type: String, default: '' },
  compact: { type: Boolean, default: false },
  stacked: { type: Boolean, default: false },
  showText: { type: Boolean, default: true },
})
</script>
