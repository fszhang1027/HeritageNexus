<template>
  <div>
    <div class="card" style="max-width: 540px;">
      <div style="font-weight: bold; font-size: 16px; color: #333; padding-bottom: 10px; border-bottom: 1px solid #eee; margin-bottom: 20px;">个人信息</div>
      <el-form ref="user" :model="data.user" label-width="70px">
        <el-form-item prop="avatar" label="头像">
          <el-upload
              :action="baseUrl + '/files/upload'"
              :headers="uploadHeaders"
              :on-success="handleFileUpload"
              :show-file-list="false"
              class="avatar-uploader"
          >
            <img v-if="data.user.avatar" :src="data.user.avatar" style="width: 100px; height: 100px; border-radius: 50%; display: block; object-fit: cover; border: 3px solid #eee;" />
            <el-icon v-else style="font-size: 26px; color: #ccc; width: 100px; height: 100px; text-align: center; line-height: 100px; border: 2px dashed #ccc; border-radius: 50%; cursor: pointer;"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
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

const uploadHeaders = { token: JSON.parse(localStorage.getItem('xm-user') || '{}').token }
const baseUrl = import.meta.env.VITE_BASE_URL

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}')
})

const handleFileUpload = (res) => {
  if (res.code !== 200) return ElMessage.error(res.msg || '文件上传失败')
  data.user.avatar = res.data
}

const emit = defineEmits(['updateUser'])
const update = () => {
  if (data.user.role === 'ADMIN') {
    request.put('/admin/update', data.user).then(res => {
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