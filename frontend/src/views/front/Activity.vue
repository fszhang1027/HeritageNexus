<template>
  <div class="main-content">
    <div style="display: flex; margin-bottom: 20px;">
      <el-input
        clearable
        @clear="load"
        v-model="data.name"
        placeholder="请输入活动名称搜索"
        style="width: 200px; margin-right: 10px;"
      />
      <el-button type="primary" @click="load">搜索</el-button>
    </div>

    <el-row :gutter="20" v-if="data.tableData.length">
      <el-col :span="6" v-for="item in data.tableData" :key="item.id">
        <div class="card item" style="padding: 0; overflow: hidden; margin-bottom: 20px; cursor: pointer;" @click="router.push('/front/activityDetail?id=' + item.id)">
          <img :src="item.img" alt="" style="width: 100%; height: 200px; object-fit: cover;">
          <div style="padding: 10px;">
            <el-tag :type="item.status === '报名中' ? 'success' : item.status === '进行中' ? 'warning' : 'info'">{{ item.status }}</el-tag>
            <div class="line1" style="font-size: 16px; font-weight: bold; color: #333; margin-top: 8px;">{{ item.name }}</div>
            <div style="font-size: 12px; color: #999; margin-top: 5px;">{{ item.startTime?.substring(0, 10) }} ~ {{ item.endTime?.substring(0, 10) }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <div v-if="!data.tableData.length" style="text-align: center; padding: 50px 0; color: #999;">暂无相关活动</div>

    <div v-if="data.total" style="margin-top: 20px; display: flex; justify-content: center;">
      <el-pagination
        @current-change="load"
        layout="total, prev, pager, next"
        :page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
      />
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 8,
  name: null
})

const load = () => {
  request.get('/activity/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name
    }
  }).then(res => {
    if (res.code === 200) {
      data.tableData = res.data?.list || []
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}
load()

const statusClass = (status) => {
  if (status === '报名中') return 'status-open'
  if (status === '进行中') return 'status-ongoing'
  return 'status-ended'
}
</script>

<style scoped>
</style>