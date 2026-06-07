<template>
  <div class="main-content">
    <div>
      <el-tabs v-model="data.name" @tab-change="load">
        <el-tab-pane label="全部" name=""></el-tab-pane>
        <el-tab-pane v-for="item in data.classifyList" :label="item.name" :name="item.name" :key="item.id"></el-tab-pane>
      </el-tabs>
    </div>

    <div style="display: flex; margin-top: 20px; margin-bottom: 20px;">
      <el-input
        clearable
        @clear="load"
        v-model="data.search"
        placeholder="请输入非遗名称搜索"
        style="width: 200px; margin-right: 10px;"
      />
      <el-button type="primary" @click="load">搜索</el-button>
    </div>

    <el-row :gutter="20" v-if="data.tableData.length">
      <el-col :span="6" v-for="item in data.tableData" :key="item.id">
        <div class="card item" style="padding: 10px; border-radius: 5px; box-shadow: 0 0 10px rgba(0,0,0,.1); margin-bottom: 20px; cursor: pointer;" @click="router.push('/front/heritageDetail?id=' + item.id)">
          <img :src="item.img" alt="" style="width: 100%; height: 300px; object-fit: cover; border-radius: 5px;">
          <div style="margin-top: 10px;">
            <el-tag type="warning" size="large">{{ item.name }}</el-tag>
          </div>
          <div class="line1" style="font-size: 20px; font-weight: bold; color: #333; margin-top: 8px;">{{ item.title }}</div>
          <div class="line2" style="font-size: 13px; color: #666; margin-top: 5px;">{{ item.introduce }}</div>
          <div style="display: flex; justify-content: flex-end; margin-top: 10px; font-size: 12px; color: #999;">
            <span>{{ item.views }} 次浏览</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <div v-if="!data.tableData.length" style="text-align: center; padding: 50px 0; color: #999;">暂无相关非遗数据</div>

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
  tableData: [],
  pageNum: 1,
  pageSize: 8,
  name: null,
  classifyList: [],
  search: null,
})

const load = () => {
  request.get('/heritage/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      search: data.search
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

request.get('/classify/selectAll').then(res => {
  if (res.code === 200) {
    data.classifyList = res.data
  }
})
</script>

<style scoped>
</style>