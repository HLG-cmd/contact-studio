<template>
  <div class="avatar" :style="{ background: bg, color: fg, width: size + 'px', height: size + 'px' }">{{ text }}</div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ name: { type: String, default: '' }, size: { type: Number, default: 40 } })
const text = computed(() => (props.name || '?').slice(-2))
const hue = computed(() => {
  let h = 0
  for (const c of props.name || '') h = (h * 31 + c.charCodeAt(0)) % 360
  return h
})
const bg = computed(() => `hsl(${hue.value},45%,92%)`)
const fg = computed(() => `hsl(${hue.value},45%,32%)`)
</script>

<style scoped>
.avatar { border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 13px; font-weight: 600; flex-shrink: 0; }
</style>
