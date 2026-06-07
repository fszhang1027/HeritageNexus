<template>
  <div class="manager-container">
    <header class="manager-header">
      <div class="manager-header-left">
        <img src="@/assets/imgs/logo.png" alt="">
        <div class="title">非遗系统管理端</div>
      </div>
      <div class="manager-header-center">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/manager/home' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>
            {{ router.currentRoute.value.meta?.name || '未知页面' }}
          </el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="manager-header-right">
        <el-dropdown trigger="click">
          <div style="display: flex; align-items: center; cursor: pointer;">
            <img :src="data.user.avatar" alt="" style="width: 30px; height: 30px; border-radius: 50%;">
            <span style="margin-left: 5px; color: #423f3f;">{{ data.user.name }}</span>
            <el-icon><arrow-down /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/manager/person')">个人资料</el-dropdown-item>
              <el-dropdown-item @click="router.push('/manager/password')">修改密码</el-dropdown-item>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <div class="manager-main" style="display: flex;">
      <aside class="manager-main-left">
        <el-menu :default-active="router.currentRoute.value.path"
                 :default-openeds="['1', '2']"
                 router
        >
          <el-menu-item index="/manager/home">
            <el-icon><HomeFilled /></el-icon>
            <span>系统首页</span>
          </el-menu-item>
          <el-menu-item index="/manager/data">
            <el-icon><DataLine /></el-icon>
            <span>数据统计</span>
          </el-menu-item>
          <el-sub-menu index="1">
            <template #title>
              <el-icon><Menu /></el-icon>
              <span>信息管理</span>
            </template>
            <el-menu-item index="/manager/activity">活动信息</el-menu-item>
            <el-menu-item index="/manager/enroll">活动报名</el-menu-item>
            <el-menu-item index="/manager/evaluate">活动评价</el-menu-item>
            <el-menu-item index="/manager/collect">活动收藏</el-menu-item>
            <el-menu-item index="/manager/classify">非遗分类</el-menu-item>
            <el-menu-item index="/manager/heritage">非遗信息</el-menu-item>
            <el-menu-item index="/manager/promote">宣传视频信息</el-menu-item>
            <el-menu-item index="/manager/carousel">轮播图信息</el-menu-item>
            <el-menu-item index="/manager/news">资讯信息</el-menu-item>
            <el-menu-item index="/manager/notice">系统公告</el-menu-item>
            <el-menu-item index="/manager/feedback">意见反馈</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="2">
            <template #title>
              <el-icon><UserFilled /></el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/manager/user">普通用户</el-menu-item>
            <el-menu-item index="/manager/admin">管理员</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </aside>
      <main class="manager-main-right">
        <RouterView @updateUser="updateUser" />
      </main>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router/index.js";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}')
})

if (data.user.role !== 'ADMIN') {
  ElMessage.error('当前用户无权限访问!')
  router.push('/login')
}

const logout = () => {
  localStorage.removeItem('xm-user')
  router.push('/login')
}

const updateUser = () => {
  data.user =  JSON.parse(localStorage.getItem('xm-user') || '{}')
}

if (!data.user.id) {
  logout()
  ElMessage.error('请登录！')
}
</script>

<style scoped>
@import "@/assets/css/manager.css";
</style>