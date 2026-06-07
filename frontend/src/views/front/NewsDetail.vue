<template>
  <div>
    <div class="main-content">
      <div style="margin: 10px 0 20px;">
        <el-button @click="router.push('/front/news')">← 返回新闻列表</el-button>
      </div>

      <div class="card" style="padding: 30px;">
        <h1 style="font-size: 24px; color: #333; text-align: center; margin-bottom: 15px; line-height: 1.4;">{{ data.news.title }}</h1>
        <div style="text-align: center; font-size: 13px; color: #999; margin-bottom: 20px; padding-bottom: 20px; border-bottom: 1px solid #eee;">
          发布时间：{{ data.news.time }}
          <span style="margin-left: 20px;">{{ data.news.views }} 次浏览</span>
        </div>
        <div style="color: #333; line-height: 2;" v-html="data.news.content"></div>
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
  news: {}
})


request.get('/news/selectById/' + data.id).then(res => {
  data.news = res.data
})
</script>

<style scoped>
</style>