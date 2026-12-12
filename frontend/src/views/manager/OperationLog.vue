<template>
  <section class="sheet ledger">
    <header>
      <h1 class="section-title">操作日志</h1>
      <span v-if="!failed">共 {{ total }} 条记录</span>
    </header>
    <form @submit.prevent="load(1)">
      <el-input v-model="keyword" clearable maxlength="100" placeholder="搜索管理员、模块或操作"
        :prefix-icon="Search" aria-label="搜索操作日志" @clear="load(1)" />
      <el-select v-model="outcome" aria-label="执行结果" @change="load(1)">
        <el-option label="全部结果" value="" />
        <el-option label="成功" value="yes" />
        <el-option label="失败" value="no" />
      </el-select>
      <el-button type="primary" native-type="submit">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </form>
    <div v-loading="loading" class="records">
      <div class="row labels" aria-hidden="true">
        <span>操作时间</span><span>管理员</span><span>所属模块</span><span>操作</span><span>执行结果</span><span>耗时</span>
      </div>
      <article v-for="item in rows" :key="item.id" class="row">
        <time :datetime="item.createdAt">{{ item.createdAt.replace('T',' ') }}</time>
        <strong>{{ item.username }} <small>#{{ item.adminId }}</small></strong>
        <span>{{ item.module }}</span>
        <span>{{ item.action }}</span>
        <span class="badge" :class="{failed: !item.success}">{{ item.success ? '成功' : '失败' }}</span>
        <span class="duration">{{ item.durationMs }} ms</span>
      </article>
      <div v-if="!loading && !rows.length" class="empty">
        <el-icon><Notebook /></el-icon>
        <p>{{ failed ? '日志加载失败' : filtered ? '未找到匹配的操作' : '暂无管理员操作记录' }}</p>
        <el-button v-if="failed" @click="load(page)">重新加载</el-button>
        <el-button v-else-if="filtered" @click="reset">清除筛选</el-button>
        <span v-else>新增、编辑或删除数据后，记录会显示在这里。</span>
      </div>
    </div>
    <el-pagination v-if="total > size" background layout="prev, pager, next" :pager-count="5"
      :current-page="page" :page-size="size" :total="total" @current-change="load" />
  </section>
</template>

<script setup>
import {onMounted, ref} from 'vue'
import {Notebook, Search} from '@element-plus/icons-vue'
import request from '@/utils/request'

const keyword = ref('')
const outcome = ref('')
const rows = ref([])
const page = ref(1)
const total = ref(0)
const loading = ref(false)
const failed = ref(false)
const filtered = ref(false)
const size = 10
let sequence = 0

async function load(number) {
  const id = ++sequence
  loading.value = true
  const params = {pageNum: number, pageSize: size, keyword: keyword.value.trim()}
  if (outcome.value) params.success = outcome.value === 'yes'
  try {
    const result = await request.get('/operationLog/selectPage', {params})
    if (id !== sequence) return
    if (result?.code !== 200) throw new Error()
    failed.value = false
    filtered.value = Boolean(params.keyword || params.success !== undefined)
    page.value = number
    rows.value = result.data.list
    total.value = result.data.total
  } catch {
    if (id !== sequence) return
    failed.value = true
    rows.value = []
    total.value = 0
  } finally {
    if (id === sequence) loading.value = false
  }
}
function reset() {
  keyword.value = ''
  outcome.value = ''
  load(1)
}
onMounted(() => load(1))
</script>

<style scoped>
.ledger{padding:clamp(16px,2.3vw,34px)}
header,form{display:flex;align-items:center;gap:12px}
header span,.empty,small,time,.duration{color:var(--muted);font-size:13px}
header span{margin-left:auto}
form{margin:24px 0;flex-wrap:wrap;gap:10px}
form .el-input{width:min(320px,100%)}
form .el-select{width:134px}
form .el-button{margin:0}
.records{min-height:200px;font-size:14px}
.row{display:grid;grid-template-columns:1.45fr 1.3fr 1fr 1fr .8fr .7fr;align-items:center;gap:12px;min-height:60px;border-bottom:1px solid var(--line);padding:12px 16px;overflow-wrap:anywhere;font-variant-numeric:tabular-nums}
.labels{min-height:44px;background:#f6f3eb;color:var(--muted);font-size:13px;border:0;border-radius:8px}
.row>*:last-child{text-align:right}
.row strong{font-weight:500}
small{margin-left:4px}
.badge{display:flex;gap:6px;align-items:center;background:#e7f2ec;color:#206553;width:fit-content;padding:4px 10px;border-radius:16px;font-size:13px}
.badge:before{content:'';width:6px;height:6px;border-radius:50%;background:currentColor}
.failed{color:var(--red);background:#fbece6}
.empty{text-align:center;padding:54px 0}
.empty .el-icon{font-size:32px;color:var(--jade)}
.empty p{font-size:16px;color:var(--ink)}
.el-pagination{justify-content:flex-end;margin-top:20px;overflow:auto}
@media(max-width:1050px){
  .labels{display:none}
  article.row{grid-template-columns:auto 1fr auto;padding:16px 0;gap:12px}
  time{grid-column:1/3;grid-row:3}
  .badge{grid-column:3;grid-row:1}
  .duration{grid-column:3;grid-row:3}
  .row strong{grid-column:1/3;grid-row:1;color:var(--jade)}
}
@media(max-width:600px){
  form .el-input{width:100%}
  form .el-select{width:auto;min-width:105px;flex:1}
  form .el-button{padding-inline:12px}
  .el-pagination{justify-content:flex-start;--el-pagination-button-width:26px}
}
</style>
