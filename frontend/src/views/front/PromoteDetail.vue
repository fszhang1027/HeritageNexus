<template>
  <div>
    <div class="main-content" style="width: 60%;">
      <div style="margin: 10px 0 20px;">
        <el-button @click="router.push('/front/promote')">← 返回视频列表</el-button>
      </div>

      <div class="card" style="padding: 20px;">
        <div style="text-align: center; margin-bottom: 20px;">
          <div style="font-size: 22px; font-weight: bold; color: #333; margin-bottom: 10px;">{{ data.promote.title }}</div>
          <div style="font-size: 13px; color: #999;">
            {{ data.promote.views }} 次播放
            <span style="margin-left: 15px;">{{ data.promote.time }}</span>
          </div>
        </div>
        <div style="border-top: 1px solid #eee; padding-top: 20px;">
          <video
            controls
            :src="data.promote.video"
            style="width: 100%; border-radius: 5px;"
          ></video>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  id: router.currentRoute.value.query.id,
  promote: {}
})


request.get('/promote/selectById/' + data.id).then(res => {
  data.promote = res.data
})
</script>

<style scoped>
</style>