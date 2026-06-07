<template>
  <div class="main-content" style="padding: 30px 20px 60px;">
    <div style="margin-bottom: 24px;">
      <h2 style="margin: 0; font-size: 20px; color: #333;">我收藏的活动</h2>
      <p style="margin: 4px 0 0; font-size: 13px; color: #999;">共 <span style="color: #5495f8; font-weight: bold;">{{ data.total }}</span> 项</p>
    </div>

    <div v-if="data.tableData.length" style="display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px;">
      <div class="item" v-for="item in data.tableData" :key="item.id" style="border-radius: 5px; overflow: hidden; background: #fff; box-shadow: 0 0 10px rgba(0,0,0,.1);">
        <div style="width: 100%; height: 200px; overflow: hidden; cursor: pointer;" @click="router.push('/front/activityDetail?id=' + item.activityId)">
          <img :src="item.activityImg" alt="" style="width: 100%; height: 100%; object-fit: cover;">
        </div>
        <div style="padding: 10px; display: flex; align-items: center; justify-content: space-between;">
          <div class="line1" style="font-size: 15px; color: #333;" :title="item.activityName">{{ item.activityName }}</div>
          <el-button text type="danger" size="small" @click="delCollect(item.id)">取消收藏</el-button>
        </div>
      </div>
    </div>

    <div v-if="data.total" style="margin-top: 24px; display: flex; justify-content: center;">
      <el-pagination @current-change="load" layout="total, prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <div v-if="!data.tableData.length" style="text-align: center; padding: 80px 0; color: #999;">
      <p>暂无收藏的活动</p>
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

const delCollect = (id) => {
  request.delete('/collect/delete/' + id).then(res => {
    ElMessage.success('取消收藏成功')
    load()
  })
}

const load = () => {
  request.get('/collect/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userId: data.user.id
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
</script>

<style scoped>
</style>