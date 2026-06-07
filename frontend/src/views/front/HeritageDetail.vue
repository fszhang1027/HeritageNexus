<template>
  <div>
    <div v-if="data.heritage.img" style="width: 100%;">
      <img :src="data.heritage.img" alt="" style="width: 100%; height: 350px; object-fit: cover;">
    </div>

    <div class="main-content">
      <div class="card" style="padding: 20px; margin-top: 20px;">
        <div style="font-size: 24px; font-weight: bold; color: #333; margin-bottom: 15px;">【{{ data.heritage.name }}】</div>
        <div style="font-size: 13px; color: #999; margin-bottom: 20px;">
          发布时间：{{ data.heritage.time }}
          <span style="margin-left: 20px;">{{ data.heritage.views }} 次浏览</span>
        </div>
        <div style="color: #333; line-height: 2;" v-html="data.heritage.content"></div>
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
  heritage: {}
})


request.get('/heritage/selectById/' + data.id).then(res => {
  data.heritage = res.data
})
</script>

<style scoped>
</style>