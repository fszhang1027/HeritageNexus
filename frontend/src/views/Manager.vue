<template>
  <div class="console" @keydown.esc="open=false">
    <button v-if="open" class="shade" aria-label="收起菜单" @click="open=false" />
    <aside class="rail" :class="{open}">
      <RouterLink class="console-brand" to="/manager/home" @click="open=false"><Brand /></RouterLink>
      <nav aria-label="后台管理">
        <section v-for="group in groups" :key="group.title">
          <h2 v-if="group.title">{{ group.title }}</h2>
          <RouterLink v-for="[path,label,icon] in group.links" :key="path" :to="'/manager/'+path" @click="open=false">
            <el-icon><component :is="icon" /></el-icon>{{ label }}
          </RouterLink>
        </section>
      </nav>
    </aside>
    <div class="workspace">
      <header class="workspace-bar">
        <button class="menu-toggle" aria-label="管理菜单" :aria-expanded="open" @click="open=!open"><el-icon><Menu /></el-icon></button>
        <RouterLink to="/manager/home">管理后台</RouterLink><span>/</span>
        <strong>{{ route.meta.name }}</strong>
        <AccountMenu ref="account" />
      </header>
      <main class="workspace-view"><RouterView v-on="route.path === '/manager/person' ? {updateUser: refreshAccount} : {}" /></main>
    </div>
  </div>
</template>
<script setup>
import {ref} from 'vue'
import {useRoute} from 'vue-router'
import { House, DataLine, Collection, Grid, Picture, VideoCamera, Reading, Bell, ChatLineSquare,
  Calendar, Tickets, ChatDotRound, Star, User, UserFilled, Notebook, Menu } from '@element-plus/icons-vue'
import Brand from '@/components/Brand.vue'
import AccountMenu from '@/components/AccountMenu.vue'
import '@/assets/css/manager.css'
const account=ref()
const refreshAccount = () => account.value?.update()
const route=useRoute()
const open=ref(false)
const groups=[
  {title:'',links:[['home','工作台',House],['data','数据统计',DataLine]]},
  {title:'内容管理',links:[['heritage','非遗信息',Collection],['classify','非遗分类',Grid],['promote','宣传视频',VideoCamera],
    ['carousel','轮播图',Picture],['news','文化资讯',Reading]]},
  {title:'活动管理',links:[['activity','活动信息',Calendar],['enroll','活动报名',Tickets],['evaluate','活动评价',ChatDotRound],['collect','活动收藏',Star]]},
  {title:'消息管理',links:[['notice','系统公告',Bell],['feedback','意见反馈',ChatLineSquare]]},
  {title:'用户管理',links:[['user','普通用户',User],['admin','管理员',UserFilled]]},
  {title:'系统管理',links:[['operationLog','操作日志',Notebook]]}
]
</script>
