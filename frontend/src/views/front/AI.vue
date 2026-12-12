<template>
  <section class="assistant sheet">
    <header>
      <h1 class="section-title">非遗智能助手</h1>
      <p>聊一门手艺，读懂它背后的故事。</p>
    </header>
    <div class="conversation">
      <div v-if="!asked" class="suggestions">
        <p>你可以这样问</p>
        <button v-for="example in examples" :key="example" @click="choose(example)">
          {{ example }} <el-icon><TopLeft /></el-icon>
        </button>
      </div>
      <template v-else>
        <div class="prompt">{{ asked }}</div>
        <p v-if="availability" class="availability">{{ availability }}</p>
        <div class="answer" aria-live="polite">
          <img src="@/assets/imgs/seal.svg" width="34" height="34" alt="非遗智能助手">
          <div class="text">
            <p v-if="answer" :class="{writing:loading}">{{ answer }}</p>
            <p v-else-if="loading" class="waiting">{{ sources.length ? '已找到相关资料，正在组织回答…' : '正在查找站内资料…' }}</p>
            <div v-if="message" class="message">{{ message }}
              <el-button v-if="!loading" link type="primary" @click="askAI">重新提问</el-button>
            </div>
          </div>
        </div>
        <aside v-if="sources.length" aria-label="相关资料">
          <h2>站内参考资料</h2>
          <RouterLink v-for="(source, index) in sources" :key="source.kind + source.id"
            :to="{path:'/front/' + source.kind + 'Detail', query:{id:source.id}}" target="_blank" rel="noopener">
            <b>[{{ index + 1 }}]</b>
            <div><strong>{{ source.title }}</strong><p>{{ source.excerpt }}</p></div>
            <span>{{ kinds[source.kind] }} <el-icon><TopRight /></el-icon></span>
          </RouterLink>
        </aside>
      </template>
    </div>
    <form @submit.prevent="askAI">
      <el-input ref="editor" v-model="question" type="textarea" maxlength="1000" :rows="3" resize="none"
        placeholder="想了解哪项非遗？" :disabled="loading" @keydown.ctrl.enter.prevent="askAI" />
      <div class="send">
        <small>回答由 AI 生成，仅供参考</small>
        <el-button v-if="loading" native-type="button" @click="stop">停止生成</el-button>
        <el-button v-else type="primary" native-type="submit" :disabled="!question.trim()">发送问题</el-button>
      </div>
    </form>
  </section>
</template>
<script setup>
import {onBeforeUnmount, ref} from 'vue'
import {TopLeft, TopRight} from '@element-plus/icons-vue'
import {expireSession, sessionToken} from '@/utils/request'
import {readEvents} from '@/utils/readEvents'

const examples = ['最近有哪些可以报名的活动？','剪纸里的鱼和莲花有什么寓意？','昆曲和京剧的唱腔有什么区别？']
const kinds = {heritage:'非遗', news:'资讯', activity:'活动'}
const sources = ref([])
const message = ref('')
const availability = ref('')
let controller
const editor = ref()
const question = ref('')
const asked = ref('')
const answer = ref('')
const loading = ref(false)

function choose(example) {
  question.value = example
  editor.value.focus()
}
function stop() {
  controller?.abort()
}
onBeforeUnmount(stop)

async function askAI() {
  if (loading.value || !question.value.trim()) return
  asked.value = question.value.trim()
  answer.value = ''
  message.value = ''
  availability.value = ''
  sources.value = []
  loading.value = true
  controller = new AbortController()
  try {
    const response = await fetch(import.meta.env.VITE_BASE_URL + '/aiChat/stream', {
      method: 'POST',
      headers: {'Content-Type':'application/json', Accept:'text/event-stream, application/json', token:sessionToken()},
      body: JSON.stringify({prompt:asked.value}),
      signal: controller.signal
    })
    if (response.status === 401) return expireSession()
    if (!response.ok || !response.headers.get('content-type')?.includes('text/event-stream')) throw new Error()
    await readEvents(response.body, (event, data) => {
      if (event === 'sources') sources.value = data.filter(source => Object.hasOwn(kinds, source.kind))
      if (event === 'availability') availability.value = data.message
      if (event === 'delta') answer.value += data.text
      if (event === 'error') message.value = data.message
      if (event === 'done') question.value = ''
    })
  } catch {
    message.value = controller.signal.aborted ? '已停止生成' : '回答中断，请稍后重试。'
  } finally {
    controller = null
    loading.value = false
  }
}
</script>
<style scoped>
.assistant{max-width:860px;margin:auto;padding:0;overflow:hidden;--space:clamp(16px,3vw,38px)}
header{padding:var(--space);background:linear-gradient(90deg,#fbefdb 16%,#fbefdbdf 45%,transparent),url('@/assets/imgs/cranes.jpg') center 75%/cover}
header p{margin:10px 0 0;color:#60513f}
.conversation{padding:var(--space);overflow-wrap:anywhere}
.suggestions p{color:var(--muted);margin:0 0 12px}
.suggestions button{background:#fbf7ef;color:var(--jade);border:1px solid var(--line);border-radius:8px;display:flex;align-items:center;gap:12px;text-align:left;cursor:pointer;margin-top:10px;padding:10px 16px}
.suggestions button:hover{color:var(--red);border-color:currentColor}
.prompt{background:var(--jade);color:white;width:fit-content;max-width:90%;margin:0 0 28px auto;padding:12px 18px;border-radius:14px 14px 2px 14px}
.answer{display:flex;gap:14px}
.answer p{margin:0;white-space:pre-wrap;font-size:16px;line-height:2;min-width:0}
form{padding:0 var(--space) var(--space)}
.send{display:flex;justify-content:space-between;align-items:center;margin-top:14px;color:var(--muted)}
.text{min-width:0}
.availability{padding:10px 14px;margin:0 0 20px;border-radius:8px;background:#eaf3ee;color:var(--jade);font-size:14px}
.waiting,.message{color:var(--muted);line-height:2}
.writing:after{display:inline-block;content:'';height:1em;width:2px;margin-left:4px;vertical-align:middle;background:var(--jade);animation:blink 1s steps(2) infinite}
@keyframes blink{50%{opacity:0}}
@media(prefers-reduced-motion:reduce){.writing:after{animation:none}}
aside{margin:24px 0 0 48px;border-top:1px solid var(--line)}
aside h2{font:600 17px var(--song);margin:20px 0 14px}
aside a{display:flex;align-items:baseline;gap:12px;color:var(--ink);padding:14px 16px;background:#faf7ef;border-radius:10px;margin-top:8px}
aside a:hover{background:#f5efdf}
aside a div{min-width:0;flex:1}
aside a b,aside a span{color:var(--jade);font-size:13px;flex:none}
aside a strong{font-weight:500}
aside a p{color:var(--muted);font-size:13px;margin:6px 0 0;line-height:1.6;overflow:hidden;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical}
@media(max-width:600px){aside{margin-left:0}aside a{gap:8px;padding:12px}.answer{gap:10px}.send{gap:10px}}
</style>
