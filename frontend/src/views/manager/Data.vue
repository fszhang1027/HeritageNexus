<template>
  <div class="statistics" :aria-busy="loading">
    <header class="stats-heading">
      <h1 class="section-title">平台概览</h1>
      <span role="status">{{ loading ? '正在更新…' : updated ? '更新于 ' + updated : '部分数据未更新' }}</span>
      <el-button :icon="Refresh" :loading="loading" @click="refresh">刷新</el-button>
    </header>
    <OverviewStats detailed :counts="counts" />
    <p class="stats-error" v-if="errors.counts">平台概览加载失败，请点击刷新重试。</p>

    <div class="stats-panels">
      <section class="sheet trend-panel">
        <header>
          <h2>活动报名趋势</h2>
          <span class="period">近 7 天</span>
          <span v-if="days.length" class="range">{{ days[0] }} 至 {{ days[days.length - 1] }}</span>
        </header>
        <div v-if="!days.length" class="chart-message" role="status">
          {{ placeholder(errors.trend, '暂无报名记录') }}
        </div>
        <template v-else>
          <StatisticsChart class="line-chart" :options="lineOptions" :description="dailyDescription" />
          <dl class="summary">
            <div><dt>累计报名</dt><dd>{{ total }}</dd></div>
            <div><dt>日均报名</dt><dd>{{ average }}</dd></div>
            <div><dt>单日最高</dt><dd>{{ peak }}</dd></div>
          </dl>
        </template>
        <p class="note">按报名时间统计，含待审核和审核通过的报名，单位为人次。</p>
      </section>

      <section class="sheet category-panel">
        <header>
          <h2>非遗项目分类</h2>
          <RouterLink to="/manager/classify">分类管理 <el-icon><ArrowRight /></el-icon></RouterLink>
        </header>
        <div v-if="!categories.length" class="chart-message" role="status">
          {{ placeholder(errors.categories, '暂无非遗分类') }}
        </div>
        <template v-else>
          <div class="ring">
            <StatisticsChart v-if="classified" class="ring-chart" :options="pieOptions" description="非遗分类占比，具体数值见下表" />
            <div v-else class="empty-ring"></div>
            <div class="ring-center"><b>{{ classified }}</b>已分类项目</div>
          </div>
          <div class="breakdown" tabindex="0" role="region" aria-label="分类数量与占比">
            <table>
              <thead><tr><th>类别<span v-if="categories.length > 6">（共 {{ categories.length }} 类）</span></th><th>项目数</th><th>占比</th></tr></thead>
              <tbody>
                <tr v-for="item in categories" :key="item.name">
                  <th scope="row"><i :style="{background: item.color}"></i>{{ item.name }}</th>
                  <td>{{ item.value }}</td>
                  <td>{{ classified ? (100 * item.value / classified).toFixed(1) + '%' : '—' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </template>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ArrowRight, Refresh } from '@element-plus/icons-vue'
import OverviewStats from '@/components/OverviewStats.vue'
import StatisticsChart from '@/components/StatisticsChart.vue'
import request from '@/utils/request'

const counts = ref({})
const trend = ref({date: [], count: []})
const categories = ref([])
const loading = ref(false)
const updated = ref('')
const errors = reactive({ counts: false, trend: false, categories: false })
const palette = ['#267868', '#d9a556', '#b84f40', '#91a877', '#7294b4', '#946c57', '#a48ba6', '#4b929c', '#d38864', '#626e52']

async function getData(key, url) {
  errors[key] = false
  try {
    const res = await request.get(url)
    if (res.code === 200 && res.data != null) return res.data
  } catch {
    // 每个面板独立显示失败状态，其他请求仍可完成。
  }
  errors[key] = true
  return null
}

async function refresh() {
  if (loading.value) return
  loading.value = true
  try {
    const [overview, line, pie] = await Promise.all([
      getData('counts', '/dataCount'), getData('trend', '/selectLine'), getData('categories', '/selectPie')
    ])
    counts.value = overview || {}
    trend.value = { date: line?.date || [], count: (line?.count || []).map(Number) }
    categories.value = (pie || []).slice().sort((a,b) => b.value - a.value).map((item, index) => ({
      name: item.name, value: Number(item.value), color: palette[index % palette.length]
    }))
    updated.value = Object.values(errors).some(Boolean) ? '' :
      new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false })
  } finally {
    loading.value = false
  }
}
onMounted(refresh)

function placeholder(failed, empty) {
  if (loading.value) return '加载中…'
  return failed ? '加载失败，请点击刷新重试' : empty
}

const days = computed(() => trend.value.date)
const daily = computed(() => trend.value.count)
const total = computed(() => daily.value.reduce((sum, value) => sum + value, 0))
const average = computed(() => daily.value.length ? Number((total.value / daily.value.length).toFixed(1)) : 0)
const peak = computed(() => Math.max(0, ...daily.value))
const dailyDescription = computed(() => days.value.map((day, i) => day + ' 报名 ' + daily.value[i] + ' 人次').join('，'))
const classified = computed(() => categories.value.reduce((sum, item) => sum + item.value, 0))

const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
const tooltip = { confine: true, renderMode: 'richText', backgroundColor: '#fffdf8', borderColor: '#e4d5be' }
const lineOptions = computed(() => ({
  animation: !reducedMotion,
  animationDuration: 450,
  tooltip: { ...tooltip, trigger: 'axis', valueFormatter: value => value + ' 人次' },
  grid: { top: 20, bottom: 12, left: 4, right: 9, containLabel: true },
  xAxis: {
    type: 'category', data: days.value,
    axisLabel: { color: '#655e53', hideOverlap: true, margin: 13 },
    axisTick: { show: false }, axisLine: { lineStyle: { color: '#cfc6b8' } }
  },
  yAxis: {
    type: 'value', min: 0, minInterval: 1, max: peak.value ? undefined : 5,
    axisLabel: { color: '#655e53' },
    splitLine: { lineStyle: { type: 'dashed', color: '#dfdbcf' } }
  },
  series: [{
    type: 'line', name: '报名', data: daily.value, symbol: 'circle', symbolSize: 9,
    showAllSymbol: true, lineStyle: { width: 3, color: '#217461' },
    itemStyle: { color: '#fffdf8', borderColor: '#217461', borderWidth: 2 },
    areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
      colorStops: [{offset: 0, color: '#80bfa7'}, {offset: 1, color: '#80bfa70d'}] } }
  }]
}))
const pieOptions = computed(() => ({
  animation: !reducedMotion,
  animationDuration: 450,
  tooltip: { ...tooltip, trigger: 'item', formatter: '{b}  {c} 项（{d}%）' },
  series: [{
    type: 'pie', radius: ['58%', '93%'], label: { show: false }, emphasis: { scaleSize: 3 },
    itemStyle: { borderColor: '#fffdf8', borderWidth: 2 },
    data: categories.value.filter(item => item.value > 0).map(({name, value, color}) =>
      ({name, value, itemStyle: {color}}))
  }]
}))
</script>

<style scoped>
.statistics {
  --gap: clamp(14px, 1.4vw, 24px);
  --border: #e1d4c0;
  display: grid;
  gap: var(--gap);
  grid-template-columns: minmax(0,1fr);
}
.stats-heading,.stats-panels header,.category-panel a { display: flex; align-items: center; gap: 14px }
.stats-heading { margin-bottom: 3px }
.stats-heading span,.range,.note,.chart-message { font-size: 13px; color: var(--muted) }
.stats-heading .el-button { margin-left: auto; color: var(--jade); border-color: #76928a; background: var(--sheet) }
.stats-heading .el-button:hover { background: #eaf1e9 }
.stats-error { margin: 0; color: var(--red) }
.stats-panels { display: grid; grid-template-columns: minmax(0,1.28fr) minmax(0,1fr); gap: var(--gap) }
.stats-panels .sheet {
  display: flex; flex-direction: column; min-width: 0;
  padding: clamp(17px,1.7vw,30px); border-color: var(--border);
}
.stats-panels header { gap: 10px; flex-wrap: wrap; margin-bottom: 14px }
.stats-panels h2 { margin: 0; font: 700 clamp(20px,1.65vw,26px)/1.4 var(--song); letter-spacing: .03em }
.category-panel a { margin-left: auto; gap: 4px; font-size: 14px; color: #215e50 }
.category-panel a:hover { text-decoration: underline }
.period { color: #466043; border: 1px solid #cad4bb; background: #eff2e6; padding: 1px 8px; border-radius: 5px; font-size: 13px }
.range { margin-left: auto; font-variant-numeric: tabular-nums }
.chart-message { flex: 1; display: grid; place-items: center; min-height: 230px }
.line-chart { flex: 1 0 250px; min-height: 250px }
.summary { display: grid; grid-template-columns: repeat(3,minmax(0,1fr)); border-top: 1px solid var(--border); margin: 16px 0 0; padding: 19px 0; text-align: center }
.summary div + div { border-left: 1px solid var(--border) }
.summary dt { color: #64594b }
.summary dd,.ring-center b { font: 600 32px/1.2 Georgia,serif; color: #231f19; margin: 4px 0 0 }
.note { margin: 0 }
.ring { position: relative; margin-bottom: 6px; display: grid; place-items: center; height: clamp(172px,22vh,228px) }
.ring-chart { position: absolute; inset: 0 }
.ring-center { display: grid; text-align: center; pointer-events: none; position: relative; font-size: 13px; color: var(--muted) }
.empty-ring { position: absolute; height: 93%; aspect-ratio: 1; border-radius: 50%; background: radial-gradient(closest-side, transparent 62%, #ebe4d8 63%) }
.breakdown { max-height: 224px; overflow-y: auto; scrollbar-width: thin; scrollbar-color: #c8bba3 transparent; background: linear-gradient(var(--sheet) 40%, transparent) top / 100% 32px local, linear-gradient(transparent, var(--sheet) 60%) bottom / 100% 32px local, linear-gradient(transparent, #75451015) bottom / 100% 14px scroll; background-repeat: no-repeat }
table { width: 100%; border-collapse: collapse; table-layout: fixed; font-variant-numeric: tabular-nums }
th,td { padding: 6px 3px; text-align: right; font-weight: normal; line-height: 1.35; border-bottom: 1px solid var(--line) }
th:first-child { width: 54%; text-align: left; overflow-wrap: anywhere }
thead th { position: sticky; top: 0; background: var(--sheet); color: var(--muted); font-size: 13px; box-shadow: inset 0 -1px var(--border) }
td { font-weight: 500 }
tbody tr:hover { background: #faf4e9 }
th i { display: inline-block; width: 11px; height: 11px; margin-right: 10px; border-radius: 50% }
@media(min-width: 921px) and (max-height: 810px) {
  .statistics { --gap: 14px }
  .stats-panels .sheet { padding: 17px 20px }
  .stats-panels header { margin-bottom: 7px }
  .ring { height: 154px }
  .ring-center b { font-size: 26px }
  .line-chart { min-height: 210px; flex-basis: 210px }
  .summary { padding: 13px 0 }
  .breakdown { max-height: 196px }
  th,td { padding-block: 4px }
}
@media(max-width:1100px) {
  .stats-panels { grid-template-columns: minmax(0,1.12fr) minmax(0,1fr) }
  .stats-panels h2 { font-size: 19px }
  .stats-panels header { gap: 7px }
}
@media(max-width:760px), (min-width:921px) and (max-width:1000px) {
  .stats-panels { grid-template-columns: minmax(0,1fr) }
  .line-chart { min-height: 218px; flex-basis: 218px }
}
@media(max-width:550px) {
  .statistics { --gap: 12px }
  .stats-heading { gap: 9px }
  .stats-heading h1 { font-size: 21px; gap: 8px }
  .stats-heading .el-button { padding-inline: 10px }
  .stats-heading span,.range,.summary dt,.note { font-size: 12px }
  .summary { padding: 14px 0; margin-top: 8px }
  .summary dd { font-size: 25px }
  .stats-panels .sheet { padding: 14px }
  .stats-panels header { margin-bottom: 6px }
}
@media(max-width:370px) {
  .stats-heading { flex-wrap: wrap }
  .stats-heading span { order: 1; width: 100% }
  .range { margin-left: 0; width: 100% }
}
</style>
