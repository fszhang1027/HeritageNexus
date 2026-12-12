<template>
  <PersonalRecords ref="records" resource="collect" :page-size="9" empty="还没有收藏活动">
    <template #empty><RouterLink to="/front/activity">浏览文化活动 →</RouterLink></template>
    <template #default="{ items }">
      <div class="saved-grid">
        <article v-for="item in items" :key="item.id">
          <RouterLink :to="'/front/activityDetail?id=' + item.activityId">
            <div><CoverImage :src="item.activityImg" alt="" /></div>
            <h2 class="line2">{{ item.activityName || '活动已下架' }}</h2>
          </RouterLink>
          <footer>
            <time>{{ item.time?.slice(0, 10) }} 收藏</time>
            <button type="button" aria-label="取消收藏" title="取消收藏" @click="remove(item)">
              <el-icon><StarFilled /></el-icon>已收藏
            </button>
          </footer>
        </article>
      </div>
    </template>
  </PersonalRecords>
</template>
<script setup>
import { ref } from 'vue'
import { StarFilled } from '@element-plus/icons-vue'
import PersonalRecords from '@/components/PersonalRecords.vue'
import CoverImage from '@/components/CoverImage.vue'
import request from '@/utils/request'
import { confirmRecord } from '@/utils/confirmRecord'
const records = ref()
function remove(item) {
  confirmRecord('取消收藏', '确定将「' + (item.activityName || '该活动') + '」移出收藏吗？',
    () => request.delete('/collect/delete/' + item.id), () => records.value?.load())
}
</script>
