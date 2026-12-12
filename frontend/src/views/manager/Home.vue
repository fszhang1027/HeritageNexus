<template>
  <section class="welcome">
    <h1 class="section-title">{{ name }}，您好！</h1>
    <p>欢迎回到非遗拾光管理后台</p>
  </section>
  <OverviewStats />
  <div class="desk">
    <section class="sheet">
      <div class="section-head"><h2>常用功能</h2></div>
      <div class="quick">
        <RouterLink v-for="[path,label,icon] in shortcuts" :key="path" :to="'/manager/'+path">
          <el-icon><component :is="icon" /></el-icon>{{ label }}
        </RouterLink>
      </div>
    </section>
    <section class="sheet">
      <div class="section-head"><h2>系统公告</h2><RouterLink to="/manager/notice">管理公告 <el-icon><Right /></el-icon></RouterLink></div>
      <ul class="bulletin">
        <li v-for="item in notices" :key="item.id">
          <details><summary>{{ item.title || item.content?.slice(0,30) }} <time>{{ item.time?.slice(0,10) }}</time></summary>
          <p>{{ item.content }}</p></details>
        </li>
      </ul>
      <p v-if="!notices.length">暂无公告</p>
    </section>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { Collection, Calendar, Tickets, Edit, User, ChatLineSquare, Right } from '@element-plus/icons-vue'
import OverviewStats from '@/components/OverviewStats.vue'
import request from '@/utils/request'
const account=JSON.parse(localStorage.getItem('xm-user') || '{}')
const name=account.name || account.userName || '管理员'
const shortcuts=[['heritage','非遗管理',Collection],['activity','活动管理',Calendar],['enroll','报名审核',Tickets],
  ['news','资讯管理',Edit],['user','用户管理',User],['feedback','反馈处理',ChatLineSquare]]
const notices=ref([])
onMounted(async()=>{const result=await request.get('/notice/selectAll');notices.value=result.data || []})
</script>
