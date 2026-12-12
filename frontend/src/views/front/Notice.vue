<template>
  <div class="main-content" style="max-width: 720px; margin: 0 auto; padding: 30px 20px 60px;">
    <div class="card" style="padding: 30px;">
      <div class="section-head"><h1>系统公告</h1></div>

      <div v-if="data.noticeData.length">
        <el-timeline style="padding:12px 0 0 6px">
          <el-timeline-item
            v-for="(item, index) in data.noticeData"
            :key="index"
            :timestamp="item.time" type="primary" placement="top"
          >
            <strong v-if="item.title">{{ item.title }}</strong>
            <p style="white-space:pre-wrap;margin:6px 0;line-height:1.9">{{ item.content }}</p>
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