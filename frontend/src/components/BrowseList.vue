<template>
  <section class="browse">
    <div class="section-head">
      <h1>{{ labels[type] }}</h1>
      <form @submit.prevent="search">
        <el-input v-model="keyword" clearable :prefix-icon="Search" :placeholder="placeholders[type]" @clear="search" />
        <el-button type="primary" native-type="submit">搜索</el-button>
      </form>
    </div>
    <el-tabs v-if="heritage" v-model="category" @tab-change="search">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane v-for="item in categories" :key="item.id" :name="String(item.id)" :label="item.name" />
    </el-tabs>
    <el-skeleton v-if="pending" animated :rows="6" />
    <el-empty v-else-if="!items.length" :description="failed ? '数据加载失败' : '暂无相关内容'">
      <el-button v-if="failed" @click="load">重新加载</el-button>
    </el-empty>
    <div v-else class="collection">
      <RouterLink v-for="item in items" :key="item.id" :to="'/front/'+type+'Detail?id='+item.id">
        <div class="frame"><CoverImage :src="item.img" alt="" /></div>
        <div class="description">
          <h3 class="line1" :title="item[field]">{{ item[field] }}</h3>
          <p class="line2">{{ item.introduce }}</p>
          <small v-if="type === 'news'">{{ item.time }} · {{ item.views || 0 }} 次浏览</small>
          <small v-else-if="heritage"><el-icon><View /></el-icon>{{ item.views || 0 }} 次浏览</small>
          <small v-else>
            <el-tag size="small" :type="item.status === '报名中' ? 'success' : 'info'">{{ item.status }}</el-tag>
            {{ item.startTime?.slice(0,10) }} 至 {{ item.endTime?.slice(0,10) }}
          </small>
        </div>
      </RouterLink>
    </div>
    <el-pagination v-if="total" v-model:current-page="page" layout="total, prev, pager, next"
      :pager-count="5" :page-size="8" :total="total" @current-change="load" />
  </section>
</template>
<script setup>
import { ref } from 'vue'
import { View, Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import CoverImage from './CoverImage.vue'
const {type} = defineProps({type:String})
const heritage = type === 'heritage'
const labels = { heritage:'文化遗产', activity:'文化活动', news:'文化资讯' }
const placeholders = { heritage:'搜索非遗名称', activity:'搜索活动名称', news:'搜索资讯标题' }
const field = type === 'news' ? 'title' : 'name'
const categories = ref([])
const items = ref([])
const keyword = ref('')
const category = ref('all')
const page = ref(1)
const total = ref(0)
const pending = ref(true)
const failed = ref(false)
let sequence = 0
function search() {
  page.value=1
  load()
}
async function load() {
  const current = ++sequence
  pending.value=true
  const params={pageNum:page.value,pageSize:8,[field]:keyword.value.trim() || undefined}
  if (category.value !== 'all') params.classifyId = category.value
  try {
    const res = await request.get('/'+type+'/selectPage',{params})
    if (current !== sequence) return
    failed.value = res.code !== 200
    items.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch {
    if (current !== sequence) return
    items.value=[]
    total.value=0
    failed.value=true
  } finally {
    if(current === sequence) pending.value=false
  }
}
if (heritage) request.get('/classify/selectAll').then(res=>{ categories.value = res.data || [] }).catch(()=>{ categories.value = [] })
load()
</script>
