<template>
  <p class="note">{{ text }}</p>
</template>

<script setup>
defineProps({
  text: { type: String, required: true },
})
</script>
