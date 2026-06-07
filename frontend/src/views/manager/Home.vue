<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <div style="display: flex; align-items: center; gap: 10px;">
        <div style="font-size: 14px; color: #666;">欢迎回来</div>
        <div style="font-size: 18px; font-weight: bold; color: #333;">{{ data.user?.name }}，祝您工作愉快！</div>
      </div>
    </div>
    <div class="card" style="margin-bottom: 5px;">
      <div style="font-weight: bold; font-size: 16px; color: #333; padding-bottom: 10px; border-bottom: 1px solid #eee; margin-bottom: 10px;">系统公告</div>
      <el-timeline style="max-width: 600px;">
        <el-timeline-item
            v-for="(item, index) in data.noticeData" :key="index" :timestamp="item.time"
            placement="top">
          <div style="color: #333; font-size: 14px; line-height: 1.6;">{{ item.content }}</div>
        </el-timeline-item>
      </el-timeline>
      <div v-if="!data.noticeData.length" style="text-align: center; padding: 40px 0; color: #999;">暂无公告</div>
    </div>
  </div>
</template>

<script setup>

import {reactive} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  noticeData: []
})

const loadNotice = () => {
  request.get('/notice/selectAll').then(res => {
    if (res.code === 200) {
      data.noticeData = res.data
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadNotice()
</script>

<style scoped>
</style>