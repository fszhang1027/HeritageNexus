<template>
  <div class="main-content" style="max-width: 720px; margin: 0 auto; padding: 30px 20px 60px;">
    <div class="card" style="padding: 30px;">
      <div style="text-align: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 1px solid #eee;">
        <h2 style="margin: 0; font-size: 20px; color: #333;">系统公告</h2>
        <p style="margin: 6px 0 0; font-size: 13px; color: #999;">最新动态与重要通知</p>
      </div>

      <div v-if="data.noticeData.length">
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in data.noticeData"
            :key="index"
            :timestamp="item.time"
          >
            {{ item.content }}
          </el-timeline-item>
        </el-timeline>
      </div>

      <div v-if="!data.noticeData.length" style="text-align: center; padding: 60px 0; color: #999;">
        <p>暂无公告</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const data = reactive({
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