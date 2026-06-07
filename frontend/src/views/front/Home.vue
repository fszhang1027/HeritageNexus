<template>
  <div class="main-content">
    <div>
      <el-carousel height="400px" indicator-position="outside">
        <el-carousel-item v-for="item in data.carouselList" :key="item.id">
          <img :src="item.img" alt="" style="width: 100%; height: 100%;" @click="router.push('/front/heritageDetail?id=' + item.id)">
        </el-carousel-item>
      </el-carousel>
    </div>

    <div style="margin: 30px 0;">
      <div style="font-size: 30px; font-weight: bold; color: #333; text-align: center; margin-bottom: 20px;">热门非遗</div>
      <div style="display: flex; justify-content: flex-end; margin-bottom: 10px;">
        <span style="color: #5495f8; cursor: pointer;" @click="router.push('/front/heritage')">查看全部</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in data.heritageList.slice(0, 12)" :key="item.id">
          <div class="card item" @click="router.push('/front/heritageDetail?id=' + item.id)" style="margin-bottom: 20px;">
            <img :src="item.img" alt="" style="width: 100%; height: 260px; border-radius: 5px; margin-bottom: 5px; object-fit: cover;">
            <div class="line1" style="font-size: 16px; font-weight: bold; color: #333;">【{{ item.name }}】</div>
            <div class="line2" style="font-size: 13px; color: #666; margin-top: 5px;">{{ item.introduce }}</div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div style="margin: 30px 0;">
      <div style="font-size: 30px; font-weight: bold; color: #333; text-align: center; margin-bottom: 20px;">热门活动</div>
      <div style="display: flex; justify-content: flex-end; margin-bottom: 10px;">
        <span style="color: #5495f8; cursor: pointer;" @click="router.push('/front/activity')">查看全部</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in data.activityList.slice(0, 12)" :key="item.id">
          <div class="card item" @click="router.push('/front/activityDetail?id=' + item.id)" style="margin-bottom: 20px;">
            <img :src="item.img" alt="" style="width: 100%; height: 260px; border-radius: 5px; margin-bottom: 5px; object-fit: cover;">
            <div class="line1" style="font-size: 16px; font-weight: bold; color: #333;">{{ item.name }}</div>
            <div class="line2" style="font-size: 13px; color: #666; margin-top: 5px;">{{ item.introduce }}</div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";

const data = reactive({
  carouselList: [],
  heritageList: [],
  activityList: [],
})

request.get('/carousel/selectAll').then(res => {
  data.carouselList = res.data
})

request.get('/heritage/selectAll').then(res => {
  data.heritageList = res.data
  data.heritageList = data.heritageList.sort((h1, h2) => h2.views - h1.views)
})

request.get('/activity/selectAll').then(res => {
  data.activityList = res.data
  data.activityList = data.activityList.sort((a1, a2) => a2.num - a1.num)
})
</script>

<style scoped>
</style>