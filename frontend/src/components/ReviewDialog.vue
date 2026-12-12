<template>
  <el-dialog v-model="visible" :title="editing ? '编辑评价' : '写评价'" width="500px"
    destroy-on-close :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
    <h3 class="review-subject">{{ subject.activityName }}</h3>
    <el-input v-model="content" type="textarea" :rows="5" maxlength="255" show-word-limit aria-label="评价内容" :disabled="saving"
      placeholder="分享你参加活动的感受…" />
    <template #footer>
      <el-button :disabled="saving" @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" :disabled="!content.trim()" @click="submit">
        {{ editing ? '保存修改' : '发布评价' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const props = defineProps({ editing: Boolean })
const emit = defineEmits(['saved'])
const visible = ref(false)
const subject = ref({})
const content = ref('')
const saving = ref(false)

function open(item) {
  subject.value = item
  content.value = props.editing ? item.content || '' : ''
  visible.value = true
}
defineExpose({ open })
async function submit() {
  if (saving.value || !content.value.trim()) return
  saving.value = true
  try {
    const { id, activityId } = subject.value
    const payload = { activityId, content: content.value.trim(), userId: JSON.parse(localStorage.getItem('xm-user')).id }
    const res = props.editing
      ? await request.put('/evaluate/update', { ...payload, id })
      : await request.post('/evaluate/add', payload)
    if (res.code !== 200) return ElMessage.error(res.msg)
    visible.value = false
    ElMessage.success(props.editing ? '评价已更新' : '评价已发布')
    emit('saved')
  } catch {
    // 网络错误由请求拦截器提示，保留评价草稿。
  } finally {
    saving.value = false
  }
}
</script>
<style scoped>
.review-subject{font:600 19px/1.5 var(--song);color:var(--jade);margin:0 0 16px;overflow-wrap:anywhere}
</style>
