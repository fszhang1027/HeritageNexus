<template>
  <div>
    <div class="card" style="max-width: 480px">
      <div style="font-weight: bold; font-size: 16px; color: #333; padding-bottom: 10px; border-bottom: 1px solid #eee; margin-bottom: 20px;">
        <el-icon style="vertical-align: -2px; margin-right: 6px;"><Lock /></el-icon>
        修改密码
      </div>
      <el-form ref="formRef" :rules="data.rules" :model="data.user" label-width="80px">
        <el-form-item label="原密码" prop="passWord">
          <el-input v-model="data.user.passWord" placeholder="请输入原密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassWord">
          <el-input v-model="data.user.newPassWord" placeholder="请输入新密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassWord">
          <el-input v-model="data.user.confirmPassWord" placeholder="请确认新密码" show-password></el-input>
        </el-form-item>
        <div style="text-align: center; padding-top: 8px">
          <el-button type="primary" @click="updatePassWord" style="min-width: 120px">保 存</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

const formRef = ref()

const validatePass = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请确认密码'))
  } else {
    if (value !== data.user.newPassWord) {
      callback(new Error("确认密码跟新密码不一致!"))
    }
    callback()
  }
}
const data = reactive({
  user: {
     passWord: '',
     newPassWord: '',
     confirmPassWord: '',
     userName: JSON.parse(localStorage.getItem('xm-user')).userName,
     role: JSON.parse(localStorage.getItem('xm-user')).role,
  },
  rules: {
    passWord: [
      { required: true, message: '请输入原密码', trigger: 'blur' },
    ],
    newPassWord: [
      { required: true, message: '请输入新密码', trigger: 'blur' },
    ],
    confirmPassWord: [
      { validator: validatePass, trigger: 'blur' }
    ]
  }
})

const updatePassWord = () => {
  formRef.value.validate(valid => {
    if (valid) {
      request.put('/auth/updatePassWord', data.user).then(res => {
        if (res.code === 200) {
          ElMessage.success('保存成功')
          logout()
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

const logout = () => {
  localStorage.removeItem('xm-user')
  router.push('/login')
}
</script>

<style scoped>
</style>