<template>
  <div ref="container" role="img" :aria-label="description"></div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { init, use } from 'echarts/core'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

use([LineChart, PieChart, GridComponent, TooltipComponent, CanvasRenderer])

const props = defineProps({ options: { type: Object, required: true }, description: String })
const container = ref()
let chart, observer
onMounted(() => {
  chart = init(container.value)
  chart.setOption(props.options)
  observer = new ResizeObserver(() => chart.resize())
  observer.observe(container.value)
})
watch(() => props.options, options => chart.setOption(options, { notMerge: true }))
onBeforeUnmount(() => {
  observer?.disconnect()
  chart?.dispose()
})
</script>
