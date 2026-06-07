<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <div style="display: flex; gap: 10px;">
        <div style="flex: 1; display: flex; align-items: center; gap: 10px; padding: 10px; background: #f8f8ff; border-radius: 5px;">
          <div style="width: 40px; height: 40px; border-radius: 5px; background: #e6f0ff; display: flex; align-items: center; justify-content: center;">
            <el-icon style="color: #5495f8; font-size: 20px;"><Stamp /></el-icon>
          </div>
          <div>
            <div style="font-size: 12px; color: #999;">非遗数量</div>
            <div style="font-size: 24px; font-weight: bold; color: #333;">{{ data.dataCount.heritage }}</div>
          </div>
        </div>
        <div style="flex: 1; display: flex; align-items: center; gap: 10px; padding: 10px; background: #f8f8ff; border-radius: 5px;">
          <div style="width: 40px; height: 40px; border-radius: 5px; background: #e6ffe6; display: flex; align-items: center; justify-content: center;">
            <el-icon style="color: #67c23a; font-size: 20px;"><User /></el-icon>
          </div>
          <div>
            <div style="font-size: 12px; color: #999;">用户数量</div>
            <div style="font-size: 24px; font-weight: bold; color: #333;">{{ data.dataCount.user }}</div>
          </div>
        </div>
        <div style="flex: 1; display: flex; align-items: center; gap: 10px; padding: 10px; background: #f8f8ff; border-radius: 5px;">
          <div style="width: 40px; height: 40px; border-radius: 5px; background: #fff0e6; display: flex; align-items: center; justify-content: center;">
            <el-icon style="color: #e6a23c; font-size: 20px;"><Calendar /></el-icon>
          </div>
          <div>
            <div style="font-size: 12px; color: #999;">活动数量</div>
            <div style="font-size: 24px; font-weight: bold; color: #333;">{{ data.dataCount.activity }}</div>
          </div>
        </div>
        <div style="flex: 1; display: flex; align-items: center; gap: 10px; padding: 10px; background: #f8f8ff; border-radius: 5px;">
          <div style="width: 40px; height: 40px; border-radius: 5px; background: #ffe6e6; display: flex; align-items: center; justify-content: center;">
            <el-icon style="color: #f56c6c; font-size: 20px;"><TrendCharts /></el-icon>
          </div>
          <div>
            <div style="font-size: 12px; color: #999;">累计参加人数</div>
            <div style="font-size: 24px; font-weight: bold; color: #333;">{{ data.dataCount.enroll }}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <div id="line" style="height: 400px;"></div>
    </div>
    <div class="card" style="margin-bottom: 5px;">
      <div id="pie" style="height: 400px;"></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request.js";
import * as echarts from 'echarts'

const lineOption = {
  title: {
    text: '近一周活动报名趋势图',
    left: 'center'
  },
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    left: 'left'
  },
  xAxis: {
    name: '日期',
    type: 'category',
    data: []
  },
  yAxis: {
    name: '报名数量',
    type: 'value'
  },
  grid: {
    top: '20%',
    bottom:'10%'
  },
  series: [
    {
      data: [],
      type: 'line',
      smooth: true,
      areaStyle: {
        opacity: 0.8,
        color: 'rgb(185,190,255)'
      },
      markPoint: {
        data: [
          { type: 'max', name: 'Max' },
          { type: 'min', name: 'Min' }
        ]
      },
      markLine: {
        data: [{ type: 'average', name: 'Avg' }]
      }
    },
  ]
}

const pieOption = {
  title: {
    text: '分类的非遗数量统计',
    subtext: '比例图',
    left: 'center'
  },
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      type: 'pie',
      center: ['50%', '55%'],
      radius: '50%',
      data: [],
      label: {
        show: true,
        formatter(param) {
          return param.name + ' (' + param.percent + '%)';
        }
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }
  ]
}

const data = reactive({
  dataCount: {}
})

request.get('/dataCount').then(res => {
  data.dataCount = res.data
})

onMounted(() => {
  let lineDom = document.getElementById('line')
  let lineChart = echarts.init(lineDom)
  request.get('/selectLine').then(res => {
    lineOption.xAxis.data = res.data.date || []
    lineOption.series[0].data = res.data.count || []
    lineChart.setOption(lineOption)
  })

  let pieDom = document.getElementById('pie')
  let pieChart = echarts.init(pieDom)
  request.get('/selectPie').then(res => {
    pieOption.series[0].data = res.data || []
    pieChart.setOption(pieOption)
  })

})
</script>

<style scoped>
</style>