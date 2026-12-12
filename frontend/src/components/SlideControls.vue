<template>
  <div class="slide-controls" v-if="count > 1">
    <button type="button" aria-label="上一张" @click="move(-1)"><el-icon><Back /></el-icon></button>
    <span>{{ String(index + 1).padStart(2,'0') }} <i/> {{ String(count).padStart(2,'0') }}</span>
    <button type="button" aria-label="下一张" @click="move(1)"><el-icon><Right /></el-icon></button>
    <div v-if="count <= 5" class="dots">
      <button v-for="n in count" :key="n" type="button" :aria-label="'第' + n + '张'" :aria-current="n-1 === index" @click="index = n - 1" />
    </div>
  </div>
</template>
<script setup>
import { Back, Right } from '@element-plus/icons-vue'
const index = defineModel({type: Number, required:true})
const props = defineProps({count:Number})
function move(step) { index.value = (index.value + step + props.count) % props.count }
</script>
<style scoped>
.slide-controls,span,.dots,button{display:flex;align-items:center}
.slide-controls{gap:16px;color:#fff9ed;width:min(100%,360px)}
button{background:none;color:inherit;font-size:20px;justify-content:center;border:none;cursor:pointer;padding:0;width:32px;height:38px}
button:hover{color:#f5cf90}
span{gap:12px;font:17px Georgia,serif;letter-spacing:1px}
span>i{background:currentColor;height:1px;width:26px}
.dots{margin-left:auto}
.dots button{width:23px}
.dots button:after{content:'';border-radius:50%;width:8px;height:8px;background:currentColor;opacity:.46}
.dots button[aria-current=true]:after{opacity:1;transform:scale(1.25)}
</style>
