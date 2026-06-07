<template>
  <div class="main-content">
    <div style="display: flex; margin-bottom: 20px;">
      <el-input
        clearable
        @clear="load"
        v-model="data.title"
        placeholder="请输入标题搜索"
        style="width: 200px; margin-right: 10px;"
      />
      <el-button type="primary" @click="load">搜索</el-button>
    </div>

    <div v-if="data.newsDate.length">
      <div v-for="news in data.newsDate" :key="news.id" class="card item" style="display: flex; gap: 20px; padding: 15px; margin-bottom: 15px; cursor: pointer;" @click="router.push('/front/newsDetail?id=' + news.id)">
        <img :src="news.img" alt="" style="width: 200px; height: 150px; object-fit: cover; border-radius: 5px;">
        <div style="flex: 1; min-width: 0;">
          <h3 style="font-size: 18px; color: #333; margin: 0 0 10px 0;" class="line1">{{ news.title }}</h3>
          <div style="font-size: 14px; color: #666; margin-bottom: 10px;" class="line2">{{ news.introduce }}</div>
          <div style="font-size: 12px; color: #999;">
            {{ news.time }}
            <span style="margin-left: 20px;">{{ news.views || 0 }} 次浏览</span>
          </div>
        </div>
      </div>
    </div>

    <div v-else style="text-align: center; padding: 50px 0; color: #999;">暂无相关新闻</div>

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
  newsDate: [],
  total: 0,
  pageNum: 1,
  pageSize: 8,
  title: null
})

const load = () => {
  request.get('/news/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      title: data.title
    }
  }).then(res => {
    if (res.code === 200) {
      data.newsDate = res.data?.list || []
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}
load()
</script>

<style scoped>
</style>