<template>
  <section class="feature" aria-label="精选非遗" @mouseenter="paused=true" @mouseleave="paused=false" @focusin="paused=true" @focusout="paused=false">
    <CoverImage :key="slide" :src="current?.img" alt="" loading="eager" class="feature-art" />
    <div class="wrap feature-inside">
      <div>
        <h1>{{ current?.heritageName || '让非遗，走进日常。' }}</h1>
        <p v-if="intro" class="line2">{{ intro }}</p>
        <RouterLink class="explore" :to="current?.heritageId ? '/front/heritageDetail?id='+current.heritageId : '/front/heritage'">
          {{ current?.heritageId ? '查看详情' : '浏览文化遗产' }} <el-icon><Right /></el-icon>
        </RouterLink>
      </div>
      <SlideControls v-model="slide" :count="slides.length" />
    </div>
  </section>
  <div class="wrap home">
    <section v-for="group in groups" :key="group.key">
      <div class="section-head">
        <h2>{{ group.label }}</h2>
        <RouterLink :to="'/front/'+group.key">查看全部 <el-icon><Right /></el-icon></RouterLink>
      </div>
      <el-skeleton animated :rows="3" v-if="group.loading" />
      <div v-else-if="group.items.length" :class="group.key === 'heritage' ? 'highlights' : 'experiences'">
        <RouterLink v-for="item in group.items" :key="item.id" :to="'/front/'+group.key+'Detail?id='+item.id">
          <CoverImage :src="item.img" alt="" />
          <div>
            <h3 class="line1">{{ item.name }}</h3>
            <p :class="group.key === 'heritage' ? 'line1' : 'line2'">{{ item.introduce }}</p>
          </div>
        </RouterLink>
      </div>
      <div v-else-if="group.failed">加载失败，<el-button link type="primary" @click="load(group)">重新加载</el-button></div>
      <p v-else>暂无{{ group.label }}</p>
    </section>
  </div>
</template>
<script setup>
import { computed, ref, reactive, onUnmounted } from 'vue'
import { Right } from '@element-plus/icons-vue'
import SlideControls from '@/components/SlideControls.vue'
import CoverImage from '@/components/CoverImage.vue'
import request from '@/utils/request'
const groups = reactive(['heritage','activity'].map((key,i)=>({key,label:i ? '热门活动':'热门非遗',items:[],loading:true})))
const slides = ref([])
const slide = ref(0)
const paused = ref(false)
const current = computed(()=>slides.value[slide.value])
const intro = computed(()=>groups[0].items.find(item=>item.id === current.value?.heritageId)?.introduce)
async function load(group) {
  group.loading=true
  try {
    const result = await request.get('/'+group.key+'/popular')
    group.failed = result.code !== 200
    group.items = result.data || []
  } catch { group.failed=true }
  finally { group.loading=false }
}
groups.forEach(load)
request.get('/carousel/selectAll').then(res=>{ slides.value=res.data || [] }).catch(()=>{ slides.value=[] })
const timer = setInterval(()=>{
  if (!paused.value && !document.hidden && slides.value.length > 1 && !matchMedia('(prefers-reduced-motion: reduce)').matches)
    slide.value=(slide.value+1)%slides.value.length
},7500)
onUnmounted(()=>clearInterval(timer))
</script>
