<template>
  <div class="portal">
    <header class="site-header">
      <div class="wrap bar">
        <RouterLink to="/front/home"><Brand /></RouterLink>
        <nav aria-label="主导航">
          <RouterLink v-for="(label,key) in nav" :key="key" :to="'/front/'+key"
            :class="{secondary: extra.includes(key),current: route.path === '/front/'+key+'Detail'}">{{ label }}</RouterLink>
          <el-dropdown class="more-nav" trigger="click" @command="path => router.push('/front/'+path)">
            <button type="button" :class="{current: extra.some(key => route.path === '/front/'+key)}">
              更多 <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="key in extra" :key="key" :command="key">{{ nav[key] }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </nav>
        <div class="user-tools">
          <RouterLink class="ask-link" to="/front/AI" aria-label="非遗智能助手">
            <el-icon><ChatDotRound /></el-icon><span>问非遗</span>
          </RouterLink>
          <AccountMenu ref="account" />
        </div>
      </div>
    </header>
    <main :class="route.path === '/front/home' ? '' : 'wrap inner'">
      <RouterView :key="route.path" v-on="route.path === '/front/person' ? {updateUser: refreshAccount} : {}" />
    </main>
    <Footer />

  </div>
</template>
<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown, ChatDotRound } from '@element-plus/icons-vue'
import Brand from '@/components/Brand.vue'
import AccountMenu from '@/components/AccountMenu.vue'
import Footer from '@/components/Footer.vue'
import '@/assets/css/front.css'
const account = ref()
const refreshAccount = () => account.value?.update()
const route = useRoute()
const router = useRouter()
const extra = ['promote','feedback','notice']
const nav = {home:'首页',heritage:'文化遗产',news:'文化资讯',promote:'非遗宣传',activity:'文化活动',feedback:'意见反馈',notice:'系统公告'}
</script>
