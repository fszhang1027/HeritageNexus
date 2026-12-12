<template>
  <PersonalCenter :total="failed ? undefined : total">
    <template #actions>
      <form class="personal-search" @submit.prevent="search">
        <el-input v-model="query" :placeholder="placeholder" :aria-label="placeholder"
          clearable @clear="search">
          <template #suffix>
            <button type="submit" aria-label="搜索"><el-icon><Search /></el-icon></button>
          </template>
        </el-input>
        <el-button v-if="keyword" text @click="reset">重置</el-button>
        <slot name="actions" />
      </form>
    </template>
    <el-skeleton v-if="pending" animated :rows="6" />
    <div v-else-if="failed || !items.length" class="personal-empty">
      <div aria-hidden="true"></div>
      <h2>{{ failed ? '记录加载失败' : keyword ? '没有找到相关记录' : empty }}</h2>
      <el-button v-if="failed" @click="load">重新加载</el-button>
      <el-button v-else-if="keyword" @click="reset">查看全部</el-button>
      <slot v-else name="empty" />
    </div>
    <slot v-else :items="items" />
    <el-pagination v-if="total > pageSize && !failed" :current-page="page" :page-size="pageSize"
      layout="prev, pager, next" :pager-count="5" :total="total" @current-change="goTo" />
  </PersonalCenter>
</template>

<script setup>
import { ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import PersonalCenter from './PersonalCenter.vue'

const props = defineProps({
  resource: { type: String, required: true },
  empty: String,
  pageSize: { type: Number, default: 10 }
})
const userId = JSON.parse(localStorage.getItem('xm-user')).id
const field = props.resource === 'feedback' ? 'title' : 'activityName'
const placeholder = field === 'title' ? '搜索反馈标题' : '搜索活动名称'
const items = ref([])
const page = ref(1)
const total = ref()
const query = ref('')
const keyword = ref('')
const pending = ref(true)
const failed = ref(false)
let latest = 0

function search() {
  keyword.value = query.value.trim()
  goTo(1)
}
function reset() {
  query.value = ''
  search()
}
function goTo(value) {
  page.value = value
  load()
}
async function load() {
  const sequence = ++latest
  pending.value = true
  failed.value = false
  try {
    const params = { userId, pageNum: page.value, pageSize: props.pageSize, [field]: keyword.value || undefined }
    const res = await request.get('/' + props.resource + '/selectPage', { params })
    if (sequence !== latest) return
    if (res.code !== 200) {
      failed.value = true
      return
    }
    total.value = res.data?.total || 0
    const last = Math.max(1, Math.ceil(total.value / props.pageSize))
    if (page.value > last) return goTo(last)
    items.value = res.data?.list || []
  } catch {
    if (sequence === latest) failed.value = true
  } finally {
    if (sequence === latest) pending.value = false
  }
}
defineExpose({ load })
load()
</script>
