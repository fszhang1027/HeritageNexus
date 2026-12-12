<template>
  <div class="main-content">
    <h1 class="section-title">非遗宣传</h1>
    <div style="display: flex; margin-block: 20px;">
      <el-input
        clearable
        @clear="search" @keyup.enter="search"
        v-model="data.title"
        placeholder="请输入标题搜索"
        style="width: 200px; margin-right: 10px;"
      />
      <el-button type="primary" @click="search">搜索</el-button>
    </div>

    <div class="video-area" style="display: flex; gap: 30px;">
      <div style="flex: 1;">
        <el-row :gutter="20" v-if="data.tableData.length">
          <el-col :span="12" v-for="item in data.tableData" :key="item.id">
            <div class="card item" style="padding: 0; overflow: hidden; margin-bottom: 20px; cursor: pointer;" @click="router.push('/front/promoteDetail?id=' + item.id)">
              <img :src="item.img" alt="" style="width: 100%; height: 240px; object-fit: cover;">
              <div style="padding: 10px;">
                <div class="line1" style="font-size: 16px; font-weight: bold; color: #333;">{{ item.title }}</div>
                <div style="font-size: 12px; color: #999; margin-top: 5px;">
                  {{ item.views }} 次播放
                  <span style="margin-left: 10px;">{{ item.time }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>

        <div v-if="!data.tableData.length" style="text-align: center; padding: 50px 0; color: #999;">暂无相关视频</div>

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

      <div style="width: 300px;">
        <div class="card" style="padding: 15px;">
          <div style="font-size: 16px; font-weight: bold; color: #333; margin-bottom: 15px; padding-bottom: 10px; border-bottom: 1px solid #eee;">热度排行榜</div>
          <div
            v-for="(item, index) in data.hotList"
            :key="item.id"
            style="display: flex; align-items: center; gap: 10px; padding: 10px 0; cursor: pointer; border-bottom: 1px solid #f5f5f5;"
            @click="router.push('/front/promoteDetail?id=' + item.id)"
          >
            <span style="width: 24px; height: 24px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: bold; color: #fff; background: #999;" :style="{ backgroundColor: index < 3 ? data.colors[index] : '#999' }">{{ index + 1 }}</span>
            <div style="flex: 1; min-width: 0;">
              <div class="line1" style="font-size: 14px; color: #333;">{{ item.title }}</div>
              <div style="font-size: 12px; color: #999;">{{ item.views }} 次播放</div>
            </div>
          </div>
        </div>
      </div>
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
  pageSize: 4,
  title: null,
  hotList: [],
  colors: ['red', 'orange', '#9600e4']
})

const loadHot = () => {
  request.get('/promote/popular').then(res => {
    if (res.code === 200) {
      data.hotList = res.data || []
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadHot()

const search = () => { data.pageNum = 1; load() }
const load = () => {
  request.get('/promote/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      title: data.title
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

const rankClass = (index) => {
  if (index === 0) return 'rank-gold'
  if (index === 1) return 'rank-silver'
  if (index === 2) return 'rank-bronze'
  return 'rank-default'
}
</script>

<style scoped>
</style>