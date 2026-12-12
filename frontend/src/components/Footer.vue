<template>
  <footer class="site-footer">
    <div class="wrap">
      <Brand />
      <span>非物质文化遗产数字化传播系统</span>
      <RouterLink to="/front/notice">系统公告</RouterLink>
      <RouterLink to="/front/feedback">意见反馈</RouterLink>
    </div>
  </footer>
</template>
<script setup>
import Brand from './Brand.vue'
</script>
<style scoped>
.site-footer{margin-top:auto;background:var(--jade);color:#fcf4e4}
.wrap{display:flex;align-items:center;gap:24px;padding-block:34px;flex-wrap:wrap}
.brand{font-size:19px}
.wrap>span:nth-child(2){color:#d9ddcf;margin-right:auto}
@media(max-width:700px){.wrap>span:nth-child(2){display:none}.brand{margin-right:auto}.wrap{gap:14px;font-size:12px}}
</style>
