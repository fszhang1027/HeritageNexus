<template>
  <div class="main-content" style="display: flex; justify-content: center; padding: 30px 20px 60px;">
    <div class="card" style="max-width: 600px; width: 100%; padding: 30px;">
      <div style="text-align: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 1px solid #eee;">
        <h2 style="margin: 0; font-size: 20px; color: #333;">意见反馈</h2>
        <p style="margin: 6px 0 0; font-size: 13px; color: #999;">您的每一条建议，都是我们进步的动力</p>
      </div>

      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="90px">
        <el-form-item prop="title" label="反馈标题">
          <el-input v-model="data.form.title" placeholder="请输入反馈标题"></el-input>
        </el-form-item>
        <el-form-item prop="content" label="反馈内容">
          <el-input type="textarea" :rows="5" v-model="data.form.content" placeholder="请详细描述您遇到的问题或建议..."></el-input>
        </el-form-item>
        <el-form-item prop="img" label="反馈图片">
          <el-upload
              :action="baseUrl + '/files/upload'"
              :headers="{ 'token': data.user.token }"
              :on-success="handleFileUpload"
              list-type="picture"
              :show-file-list="false"
          >
            <img v-if="data.form.img" style="width: 200px; height: 120px; border-radius: 5px; object-fit: cover;" :src="data.form.img" alt="">
            <div v-else style="width: 200px; height: 120px; border: 1px dashed #ccc; border-radius: 5px; display: flex; flex-direction: column; align-items: center; justify-content: center; cursor: pointer; color: #999; font-size: 13px;">
              <el-icon style="font-size: 26px; color: #ccc; margin-bottom: 4px;"><Plus /></el-icon>
              <span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <div style="text-align: center; margin-top: 10px;">
          <el-button size="large" type="primary" @click="add">提交反馈</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  form: {},
  rules: {
    title: {
      required: true, message: '请输入反馈标题', trigger: 'blur'
    },
    content: {
      required: true, message: '请输入反馈内容', trigger: 'blur'
    },
  }
})

const baseUrl = import.meta.env.VITE_BASE_URL
const handleFileUpload = (res) => {
  data.form.img = res.data
}

const formRef = ref()

const add = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.userId = data.user.id
      request.post('/feedback/add', data.form).then(res => {
        if (res.code === 200) {
          ElMessage.success('提交成功')
          data.form = {}
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}
</script>

<style scoped>
</style>