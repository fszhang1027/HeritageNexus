<template>
  <div class="personal">
    <header class="personal-cover">
      <el-avatar class="portrait" :key="account.avatar" :src="account.avatar || undefined">
        {{ displayName.slice(0, 1) }}
      </el-avatar>
      <div class="identity">
        <strong class="line1">{{ displayName }}</strong>
        <div class="line1" v-if="account.userName">@{{ account.userName }}</div>
        <slot name="portrait" />
      </div>
      <span class="personal-seal">个人中心</span>
    </header>
    <div class="personal-body">
      <nav aria-label="个人中心">
        <RouterLink v-for="[path, label, icon] in pages" :key="path" :to="'/front/' + path">
          <el-icon><component :is="icon" /></el-icon>
          {{ label }}
          <el-icon class="indicator"><ArrowRight /></el-icon>
        </RouterLink>
      </nav>
      <section class="personal-panel">
        <header class="personal-heading">
          <div>
            <h1 class="section-title">{{ current[1] }}</h1>
            <span v-if="total != null">共 {{ total }} 条</span>
          </div>
          <slot name="actions" />
        </header>
        <slot />
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { User, Calendar, Star, ChatDotSquare, EditPen, Lock, ArrowRight } from '@element-plus/icons-vue'
import '@/assets/css/personal.css'

const props = defineProps({ profile: Object, total: Number })
const saved = JSON.parse(localStorage.getItem('xm-user') || '{}')
const account = computed(() => props.profile || saved)
const displayName = computed(() => account.value.name || account.value.userName || '我')
const route = useRoute()
const pages = [
  ['person', '个人资料', User],
  ['userEnroll', '我的报名', Calendar],
  ['userCollect', '我的收藏', Star],
  ['userEvaluate', '我的评价', ChatDotSquare],
  ['userFeedback', '我的反馈', EditPen],
  ['password', '修改密码', Lock]
]
const current = computed(() => pages.find(([path]) => route.path === '/front/' + path) || pages[0])
</script>
