<template>
  <div>
    <div class="main-content">
      <div class="card" style="padding: 20px; margin-top: 20px;">
        <div class="detail-top" style="display: flex; gap: 30px;">
          <img :src="data.activity.img" alt="" style="width: 300px; height: 300px; border-radius: 5px; object-fit: cover;">
          <div style="flex: 1;">
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <h1 class="section-title">{{ data.activity.name }}</h1>
              <el-button @click="addCollect" :disabled="collectPending" :aria-label="data.activity.userCollect ? '取消收藏' : '收藏活动'" text style="font-size: 24px; padding: 0;">
                <span v-if="!data.activity.userCollect" style="color: #ccc;">☆</span>
                <span v-else style="color: #C64130;">★</span>
              </el-button>
            </div>

            <div style="margin-top: 20px; font-size: 14px; color: #666;">
              <div style="margin-bottom: 10px;">
                <span style="color: #999;">活动时间：</span>
                {{ data.activity.startTime }} ~ {{ data.activity.endTime }}
                <el-tag :type="data.activity.status === '报名中' ? 'success' : data.activity.status === '进行中' ? 'warning' : 'info'" style="margin-left: 10px;">{{ data.activity.status }}</el-tag>
              </div>
              <div style="margin-bottom: 10px;">
                <span style="color: #999;">报名人数：</span>
                目前已有 <span style="color: #C64130; font-weight: bold;">{{ data.activity.num }}</span> 人报名
              </div>
            </div>

            <div style="margin-top: 20px; font-size: 14px; color: #666; line-height: 1.8;">{{ data.activity.introduce }}</div>

            <div style="margin-top: 20px;">
              <el-button
                @click="handleAdd"
                :disabled="data.activity.status !== '报名中'"
                type="primary"
                size="large"
              >
                我要报名
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div style="margin-top: 20px;">
        <el-tabs v-model="data.activeName">
          <el-tab-pane label="活动详情" name="活动详情">
            <div class="card" style="padding: 20px;">
              <div style="color: #333; line-height: 2;" v-html="data.activity.content"></div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="用户评价" name="用户评价">
            <div class="card" style="padding: 20px;">
              <div v-if="data.evaluateList.length">
                <div v-for="item in data.evaluateList" :key="item.id" style="display: flex; gap: 10px; padding: 15px 0; border-bottom: 1px solid #eee;">
                  <img :src="item.userAvatar" alt="" style="width: 40px; height: 40px; border-radius: 50%;">
                  <div>
                    <div style="font-size: 14px; color: #666;">
                      <span style="font-weight: bold; color: #333;">{{ item.userName }}</span>
                      <span style="margin-left: 10px;">{{ item.time }}</span>
                    </div>
                    <div style="font-size: 14px; color: #333; margin-top: 5px;">{{ item.content }}</div>
                  </div>
                </div>
              </div>
              <div v-else style="text-align: center; color: #999; padding: 40px 0;">暂无评价</div>

              <div v-if="data.total" style="margin-top: 20px; display: flex; justify-content: center;">
                <el-pagination
                  @current-change="loadEvaluate"
                  layout="total, prev, pager, next"
                  :page-size="data.pageSize"
                  v-model:current-page="data.pageNum"
                  :total="data.total"
                />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <el-dialog title="报名信息" v-model="data.formVisible" width="420px" destroy-on-close top="8vh">
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="70px" style="padding: 10px 0;">
        <el-form-item label="活动时间">
          <span style="font-size: 14px; color: #333;">{{ data.activity.startTime }} ~ {{ data.activity.endTime }}</span>
        </el-form-item>
        <el-form-item prop="name" label="姓名">
          <el-input v-model="data.form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item prop="phone" label="电话">
          <el-input v-model="data.form.phone" placeholder="请输入电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" @click="add">确定报名</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  id: router.currentRoute.value.query.id,
  activity: {},
  activeName: '活动详情',
  formVisible: false,
  form: {},
  rules: {
    name: [
      { required: true, message: '请输入姓名', trigger: 'blur' }
    ],
    phone: [
      { required: true, message: '请输入电话', trigger: 'blur' }
    ]
  },
  pageNum: 1,
  pageSize: 5,
  total: 0,
  evaluateList: []
})

const formRef = ref()

const collectPending = ref(false)
const addCollect = async () => {
  if (collectPending.value) return
  collectPending.value = true
  try {
    const res = await request.post('/collect/add', { activityId: data.id })
    if (res.code !== 200) return ElMessage.error(res.msg)
    await loadActivity()
    ElMessage.success(data.activity.userCollect ? '已收藏' : '已取消收藏')
  } catch {
    // 请求拦截器已显示网络错误。
  } finally {
    collectPending.value = false
  }
}

const loadEvaluate = () => {
  request.get('/evaluate/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      activityId: data.id
    }
  }).then(res => {
    data.evaluateList = res.data?.list
    data.total = res.data.total
  })
}
loadEvaluate()

const loadActivity = () => {
  return request.get('/activity/selectById/' + data.id).then(res => {
    data.activity = res.data
  })
}
loadActivity()

const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

const add = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.activityId = data.activity.id
      request.post('/enroll/add', data.form).then(res => {
        if (res.code === 200) {
          ElMessage.success('操作成功')
          data.formVisible = false
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

const statusClass = (status) => {
  if (status === '报名中') return 'tag-open'
  if (status === '进行中') return 'tag-ongoing'
  return 'tag-ended'
}
</script>

<style scoped>
</style>