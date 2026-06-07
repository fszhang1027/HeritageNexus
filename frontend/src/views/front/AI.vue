<template>
  <div class="main-content" style="display: flex; justify-content: center; padding: 30px 20px 60px; min-height: 100vh;">
    <div class="card" style="width: 640px; display: flex; flex-direction: column; overflow: hidden;">
      <div style="text-align: center; padding: 28px 24px 20px; border-bottom: 1px solid #eee;">
        <h2 style="margin: 0; font-size: 20px; color: #333;">非遗智能助手</h2>
        <p style="margin: 4px 0 0; font-size: 13px; color: #999;">探索非遗文化，随时为您解答</p>
      </div>

      <div style="padding: 24px; min-height: 200px; max-height: 420px; overflow-y: auto; flex: 1;">
        <div v-if="!answer" style="text-align: center; padding: 60px 0;">
          <p style="margin: 0; font-size: 14px; color: #999;">请输入您想了解的非遗知识...</p>
        </div>

        <div v-if="answer" style="display: flex; gap: 12px;">
          <div style="width: 38px; height: 38px; border-radius: 50%; background: #5495f8; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: bold; flex-shrink: 0;">AI</div>
          <div style="padding: 14px 18px; border-radius: 4px 16px 16px 16px; font-size: 14px; line-height: 1.8; white-space: pre-wrap; max-width: 85%; background: #f8f8ff; color: #333; border: 1px solid #eee;">{{ answer }}</div>
        </div>
      </div>

      <div style="padding: 16px 24px 20px; border-top: 1px solid #eee; background: #fafafa;">
        <div style="display: flex; gap: 12px; align-items: flex-start;">
          <el-input
            v-model="question"
            type="textarea"
            :rows="2"
            placeholder="请输入您想了解的非遗知识..."
            style="flex: 1;"
          />
          <el-button
            type="primary"
            @click="askAI"
            :loading="loading"
            style="height: 52px; flex-shrink: 0;"
          >
            <span v-if="!loading">发送问题</span>
            <span v-else>思考中...</span>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import request from '@/utils/request.js'

const question = ref('')
const answer = ref('')
const loading = ref(false)

const askAI = async () => {
  if (!question.value.trim()) return
  loading.value = true
  answer.value = '思考中...'
  try {
    const res = await request.post('/aiChat', { prompt: question.value })
    const data = res || {}
    if (data.choices && data.choices.length > 0) {
      answer.value = data.choices[0].message.content
    } else {
      answer.value = 'AI 服务连接成功，但未返回有效内容'
    }
  } catch (err) {
    answer.value = '请求失败：' + err.message
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
</style>