<template>
  <PersonalRecords ref="records" resource="evaluate" empty="还没有发表评价">
    <template #empty><RouterLink to="/front/userEnroll">前往我的报名 →</RouterLink></template>
    <template #default="{ items }">
      <article v-for="item in items" :key="item.id" class="personal-entry review-entry">
        <header>
          <h2><RouterLink v-if="item.activityName" :to="'/front/activityDetail?id=' + item.activityId">{{ item.activityName }}</RouterLink>
            <template v-else>活动已下架</template>
          </h2>
          <time>{{ item.time }}</time>
        </header>
        <p>{{ item.content }}</p>
        <footer>
          <button @click="dialog.open(item)"><el-icon><EditPen /></el-icon>编辑</button>
          <button @click="remove(item.id)"><el-icon><Delete /></el-icon>删除</button>
        </footer>
      </article>
    </template>
  </PersonalRecords>
  <ReviewDialog ref="dialog" editing @saved="records.load()" />
</template>

<script setup>
import { ref } from 'vue'
import { EditPen, Delete } from '@element-plus/icons-vue'
import PersonalRecords from '@/components/PersonalRecords.vue'
import ReviewDialog from '@/components/ReviewDialog.vue'
import request from '@/utils/request'
import { confirmRecord } from '@/utils/confirmRecord'

const dialog = ref()
const records = ref()
function remove(id) {
  confirmRecord('删除评价', '删除后无法恢复，确定删除这条评价吗？',
    () => request.delete('/evaluate/delete/' + id), () => records.value?.load())
}
</script>
