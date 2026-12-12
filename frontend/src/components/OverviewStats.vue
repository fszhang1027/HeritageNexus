<template>
  <section :class="detailed ? 'metric-grid' : 'sheet overview'" aria-label="平台数据">
    <RouterLink v-for="[key,label,icon] in metrics" :key="key" :to="'/manager/' + key">
      <el-icon><component :is="icon" /></el-icon>
      <span>{{ label }}<b>{{ (counts || homeCounts)[key] ?? '—' }}</b></span>
    </RouterLink>
  </section>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Collection, User, Calendar, Tickets } from '@element-plus/icons-vue'
import request from '@/utils/request'

const props = defineProps({ counts: Object, detailed: Boolean })
const metrics = [
  ['heritage', '非遗项目', Collection], ['user', '注册用户', User],
  ['activity', '文化活动', Calendar], ['enroll', '审核通过人次', Tickets]
]
const homeCounts = ref({})
onMounted(async () => {
  if (props.counts) return
  try {
    const res = await request.get('/dataCount')
    homeCounts.value = res.data || {}
  } catch {
    // 请求拦截器显示网络错误，保留占位符。
  }
})
</script>

<style scoped>
.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--gap);
}
.metric-grid a {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: linear-gradient(115deg, #fffcf6, #fcf4e7);
  padding: clamp(16px, 1.6vw, 28px);
  color: var(--jade);
  font: 600 clamp(16px, 1.2vw, 20px)/1.5 var(--song);
  transition: border-color .2s, box-shadow .2s;
}
.metric-grid a:hover { border-color: #c8ab7a; box-shadow: 0 5px 18px #6b4b1810 }
.metric-grid span { text-shadow: 0 0 4px #fffcf6, 0 0 8px #fffcf6 }
.metric-grid .el-icon { vertical-align: -.16em; font-size: 1.24em; margin-right: .5em }
.metric-grid b {
  display: block;
  color: #2e281e;
  font: 600 clamp(34px, 3.5vw, 58px)/1.25 Georgia, serif;
  margin-top: 12px;
  overflow-wrap: anywhere;
  text-shadow: 0 1px 4px #fffaf2;
}
.metric-grid a:after {
  content: '';
  position: absolute;
  z-index: -1;
  width: min(66%, 192px);
  aspect-ratio: 1.5;
  right: -9%;
  bottom: -4%;
  background: url('../assets/imgs/personal.jpg') var(--x, 33.333%) var(--y, 33.333%) / 400% 400%;
  mix-blend-mode: multiply;
  mask-image: radial-gradient(ellipse closest-side, black 54%, transparent 100%);
  opacity: .78;
}
.metric-grid a:nth-child(2) { --x: 100% }
.metric-grid a:nth-child(3) { --x: 100%; --y: 66.666% }
.metric-grid a:nth-child(4) { --x: 66.666%; --y: 66.666% }
@media (min-width: 921px) and (max-height: 810px) {
  .metric-grid a { padding-block: 14px }
  .metric-grid b { font-size: 40px; margin-top: 7px }
  .metric-grid a:after { max-width: 142px }
}
@media (max-width: 760px) {
  .metric-grid { grid-template-columns: repeat(2,minmax(0,1fr)) }
  .metric-grid a { padding: 13px; font-size: 15px }
  .metric-grid b { font-size: 30px; margin-top: 7px }
  .metric-grid a:after { max-width: 98px; opacity: .64 }
}
@media (max-width: 400px) {
  .metric-grid a { font-size: 14px; padding: 10px }
  .metric-grid .el-icon { margin-right: 5px }
}
</style>
