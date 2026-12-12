<template>
  <img :src="src || fallback" loading="lazy" @error="onError">
</template>
<script setup>
import fallback from '@/assets/imgs/cranes.jpg'
defineProps({src:String})
function onError(event) {
  if (event.target.getAttribute('src') !== fallback) event.target.src = fallback
}
</script>
