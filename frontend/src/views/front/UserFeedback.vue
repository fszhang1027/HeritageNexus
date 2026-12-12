<template>
  <PersonalRecords ref="records" resource="feedback" empty="还没有提交反馈">
    <template #actions>
      <RouterLink to="/front/feedback" class="write-link"><el-icon><EditPen /></el-icon>写反馈</RouterLink>
    </template>
    <template #default="{ items }">
      <article v-for="item in items" :key="item.id" class="personal-entry feedback-entry">
        <header>
          <h2>{{ item.title }}</h2>
          <span class="record-status" :class="item.answer ? 'accepted' : 'pending'">{{ item.answer ? '已回复' : '待回复' }}</span>
        </header>
        <p>{{ item.content }}</p>
        <el-image v-if="item.img" :src="item.img" :preview-src-list="[item.img]" fit="cover" alt="反馈附件" preview-teleported />
        <div v-if="item.answer" class="feedback-reply">
          <strong><el-icon><ChatDotRound /></el-icon>平台回复</strong>
          <p>{{ item.answer }}</p>
        </div>
        <footer>
          <time>{{ item.time }}</time>
          <button @click="remove(item.id)"><el-icon><Delete /></el-icon>删除</button>
        </footer>
      </article>
    </template>
  </PersonalRecords>
</template>

<script setup>
import { ref } from 'vue'
import { EditPen, Delete, ChatDotRound } from '@element-plus/icons-vue'
import PersonalRecords from '@/components/PersonalRecords.vue'
import request from '@/utils/request'
import { confirmRecord } from '@/utils/confirmRecord'
const records = ref()
function remove(id) {
  confirmRecord('删除反馈', '删除后无法恢复，确定删除这条反馈吗？',
    () => request.delete('/feedback/delete/' + id), () => records.value?.load())
}
</script>
