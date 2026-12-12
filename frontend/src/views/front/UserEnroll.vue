<template>
  <PersonalRecords ref="records" resource="enroll" empty="还没有报名活动">
    <template #empty><RouterLink to="/front/activity">浏览文化活动 →</RouterLink></template>
    <template #default="{ items }">
      <article class="ticket" v-for="item in items" :key="item.id">
        <div class="ticket-date" :title="item.time">
          <template v-if="item.time">
            <strong>{{ item.time.slice(8, 10) }}</strong>
            <span>{{ item.time.slice(0, 7).replace('-', ' 年 ') }} 月</span>
          </template>
          <span v-else>暂无日期</span>
        </div>
        <div class="ticket-detail">
          <h2><RouterLink v-if="item.activityName" :to="'/front/activityDetail?id=' + item.activityId">{{ item.activityName }}</RouterLink>
            <template v-else>活动已下架</template>
          </h2>
          <div class="contact">
            <span><el-icon><User /></el-icon>{{ item.name }}</span>
            <span><el-icon><Phone /></el-icon>{{ item.phone }}</span>
          </div>
          <time>报名时间 {{ item.time || '暂无' }}</time>
          <p v-if="item.reason">审核原因 · {{ item.reason }}</p>
        </div>
        <div class="ticket-action">
          <span class="record-status" :class="statusStyle[item.status]">{{ item.status }}</span>
          <el-button v-if="item.status === '审核通过'" plain type="primary" @click="review.open(item)">写评价</el-button>
          <el-button v-if="item.status === '待审核'" plain @click="cancel(item)">取消报名</el-button>
        </div>
      </article>
    </template>
  </PersonalRecords>
  <ReviewDialog ref="review" />
</template>
<script setup>
import { ref } from 'vue'
import { Phone, User } from '@element-plus/icons-vue'
import PersonalRecords from '@/components/PersonalRecords.vue'
import ReviewDialog from '@/components/ReviewDialog.vue'
import request from '@/utils/request'
import { confirmRecord } from '@/utils/confirmRecord'

const records = ref()
const review = ref()
const statusStyle = { '审核通过': 'accepted', '待审核': 'pending', '审核拒绝': 'rejected' }
function cancel(item) {
  confirmRecord('取消报名', '确定取消「' + (item.activityName || '该活动') + '」的报名吗？',
    () => request.put('/enroll/cancel/' + item.id), () => records.value?.load())
}
</script>
