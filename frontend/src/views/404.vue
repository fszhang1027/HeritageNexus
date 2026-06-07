<template>
  <div class="not-found">
    <div class="card not-found-card">
      <div class="code">404</div>
      <div class="message">找不到页面啦！</div>
      <div class="hint">您访问的页面不存在或已被移除</div>
      <router-link to="/">
        <el-button type="primary" class="home-btn">返回首页</el-button>
      </router-link>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f8f8ff;
}

.not-found-card {
  text-align: center;
  padding: 56px 48px;
}

.code {
  font-size: 80px;
  font-weight: 700;
  color: #C64130;
  margin-bottom: 12px;
  line-height: 1;
  letter-spacing: 4px;
}

.message {
  font-size: 18px;
  color: #333;
  font-weight: 500;
  margin-bottom: 8px;
}

.hint {
  font-size: 14px;
  color: #999;
  margin-bottom: 32px;
}
</style>