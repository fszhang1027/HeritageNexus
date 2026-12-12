<template>
  <div class="reader">
    <RouterLink :to="'/front/'+type"><el-icon><Back /></el-icon>返回{{ heritage ? '文化遗产' : '文化资讯' }}</RouterLink>
    <el-skeleton v-if="pending" animated :rows="8" />
    <el-empty v-else-if="!article" description="文章暂时无法查看" />
    <article v-else class="card">
      <h1>{{ heritage ? article.name : article.title }}</h1>
      <div class="metadata">
        <time>{{ article.time }}</time>
        <span><el-icon><View /></el-icon> {{ article.views || 0 }} 次浏览</span>
      </div>
      <img v-if="heritage && article.img" class="cover" :src="article.img" :alt="article.name">
      <div class="prose" v-html="article.content"></div>
    </article>
  </div>
</template>
<script setup>
import {ref, watch} from 'vue'
import {useRoute} from 'vue-router'
import {Back, View} from '@element-plus/icons-vue'
import request from '@/utils/request'

const props = defineProps({type:String})
const heritage = props.type === 'heritage'
const route = useRoute()
const article = ref()
const pending = ref(true)

watch(() => route.query.id, async (id, previous, onCleanup) => {
  let active = true
  onCleanup(() => { active = false })
  pending.value = true
  article.value = null
  try {
    if (!id) return
    const res = await request.get('/'+props.type+'/selectById/'+encodeURIComponent(id))
    if (active && res.code === 200) article.value = res.data
  } catch {
    // 保留返回列表的入口，网络异常由请求拦截器提示。
  } finally {
    if (active) pending.value = false
  }
}, {immediate:true})
</script>
<style scoped>
.reader{max-width:960px;margin:auto}
.reader>a,.metadata,.metadata span{display:flex;align-items:center;gap:7px}
.reader>a{width:fit-content;color:var(--red);margin-bottom:18px}
.reader .card{padding:clamp(24px,5vw,64px)}
h1{font-size:clamp(24px,2.6vw,38px);line-height:1.5;margin:0;text-align:center}
.metadata{color:var(--muted);justify-content:center;gap:20px;flex-wrap:wrap;margin:14px 0 24px;padding-bottom:22px;border-bottom:1px solid var(--line);font-size:13px}
.cover{display:block;max-height:480px;margin:0 auto 28px;border-radius:8px}
.prose{font-size:16px;line-height:2;overflow-x:auto}
.prose :deep(img){height:auto!important;border-radius:6px}
</style>
