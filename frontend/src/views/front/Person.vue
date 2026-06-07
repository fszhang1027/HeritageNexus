<template>
  <div class="main-content" style="display: flex; justify-content: center; padding: 30px 20px 60px; min-height: 100vh;">
    <div class="card" style="width: 480px; padding: 30px;">
      <div style="text-align: center; margin-bottom: 28px;">
        <h2 style="margin: 0; font-size: 22px; color: #333;">个人资料</h2>
        <p style="margin: 6px 0 0; font-size: 13px; color: #999;">完善您的个人信息</p>
      </div>

      <div style="text-align: center; margin-bottom: 30px;">
        <el-upload
            :action="baseUrl + '/files/upload'"
            :on-success="handleFileUpload"
            :show-file-list="false"
            class="avatar-uploader"
        >
          <img v-if="data.user.avatar" :src="data.user.avatar" style="width: 100px; height: 100px; border-radius: 50%; display: block; object-fit: cover; border: 3px solid #eee;" />
          <el-icon v-else style="font-size: 26px; color: #ccc; width: 100px; height: 100px; text-align: center; line-height: 100px; border: 2px dashed #ccc; border-radius: 50%; cursor: pointer;"><Plus /></el-icon>
        </el-upload>
        <p style="margin: 10px 0 0; font-size: 12px; color: #999;">点击更换头像</p>
      </div>

      <el-form ref="user" :model="data.user" label-width="60px">
        <el-form-item prop="userName" label="用户名">
          <el-input disabled v-model="data.user.userName" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item prop="name" label="姓名">
          <el-input v-model="data.user.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item prop="phone" label="电话">
          <el-input v-model="data.user.phone" placeholder="请输入电话"></el-input>
        </el-form-item>
        <el-form-item prop="email" label="邮箱">
          <el-input v-model="data.user.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <div style="text-align: center; margin-top: 10px;">
          <el-button type="primary" @click="update">保 存</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const baseUrl = import.meta.env.VITE_BASE_URL

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}')
})

const handleFileUpload = (res) => {
  data.user.avatar = res.data
}

const emit = defineEmits(['updateUser'])
const update = () => {
  if (data.user.role === 'USER') {
    request.put('/user/update', data.user).then(res => {
      if (res.code === 200) {
        ElMessage.success('保存成功')
        localStorage.setItem('xm-user', JSON.stringify(data.user))
        emit('updateUser')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }
}
</script>

<style scoped>
</style>