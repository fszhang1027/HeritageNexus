<template>
  <el-dropdown trigger="click" @command="navigate">
    <button class="account" aria-label="个人菜单">
      <el-avatar :size="34" :src="user.avatar || undefined">{{ (user.name || user.userName || '我').slice(0,1) }}</el-avatar>
      <span class="line1">{{ user.name || user.userName }}</span><el-icon><ArrowDown /></el-icon>
    </button>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item command="person">个人资料</el-dropdown-item>
        <template v-if="!admin">
          <el-dropdown-item command="userEnroll">我的报名</el-dropdown-item>
          <el-dropdown-item command="userCollect">我的收藏</el-dropdown-item>
          <el-dropdown-item command="userEvaluate">我的评价</el-dropdown-item>
          <el-dropdown-item command="userFeedback">我的反馈</el-dropdown-item>
        </template>
        <el-dropdown-item command="password">修改密码</el-dropdown-item>
        <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const user = ref({})
const update = () => user.value = JSON.parse(localStorage.getItem('xm-user') || '{}')
update()
defineExpose({update})
const admin = user.value.role === 'ADMIN'
function navigate(command) {
  if (command === 'logout') {
    localStorage.removeItem('xm-user')
    return router.replace('/login')
  }
  router.push((admin ? '/manager/' : '/front/') + command)
}
</script>
<style scoped>
.account{display:flex;gap:8px;align-items:center;cursor:pointer;background:none;border:0;color:inherit;padding:3px}
.el-avatar{background:#f5e6cd;color:var(--red);font-weight:bold}
.line1{max-width:106px}
@media(max-width:660px){.line1{display:none}}
</style>
