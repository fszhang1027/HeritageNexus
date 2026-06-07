<template>
  <div class="login-container">
    <div class="login-box card">
      <div class="login-title">欢 迎 登 录</div>
      <el-form ref="formRef" :model="data.form" :rules="data.rules">
        <el-form-item prop="userName">
          <el-input :prefix-icon="User" size="large" v-model="data.form.userName" placeholder="请输入账号"></el-input>
        </el-form-item>
        <el-form-item prop="passWord">
          <el-input show-password :prefix-icon="Lock" size="large" v-model="data.form.passWord" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item prop="role">
          <el-select size="large" v-model="data.form.role" style="width: 100%">
            <el-option value="USER" label="用户"></el-option>
            <el-option value="ADMIN" label="管理员"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="large" class="login-btn" @click="login">登 录</el-button>
        </el-form-item>
        <div class="login-link">
          还没有账号？请 <a href="/register">注册</a>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { User, Lock } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

const data = reactive({
  dialogVisible: true,
  form: { role: 'USER' },
  rules: {
    userName: [
      { required: true, message: '请输入账号', trigger: 'blur' }
    ],
    passWord: [
      { required: true, message: '请输入密码', trigger: 'blur' }
    ]
  }
})

const formRef = ref()

const login = () => {
  formRef.value.validate(valid => {
    if (valid) {
      request.post('/auth/login', data.form).then(res => {
        if (res.code === 200) {
          ElMessage.success('登录成功')
          // 存储用户信息到浏览器的缓存
          localStorage.setItem('xm-user', JSON.stringify(res.data))
          if(res.data.role === 'ADMIN'){
            router.push('/manager/home')
          }else{
            router.push('/front/home')
          }

        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  background-image: url("@/assets/imgs/bg.jpg");
  background-size: cover;
  background-position: center;
}

.login-box {
  width: 380px;
  padding: 36px 32px;
  background-color: rgba(255, 255, 255, 0.92);
}

.login-title {
  font-weight: 600;
  font-size: 24px;
  text-align: center;
  margin-bottom: 32px;
  color: #C64130;
  letter-spacing: 4px;
}

.login-btn {
  width: 100%;
  border-color: #C64130;
  background-color: #C64130;
  color: #fff;
  font-weight: 500;
}

.login-btn:hover {
  border-color: #B03A2A;
  background-color: #B03A2A;
}

.login-link {
  text-align: right;
  font-size: 13px;
  color: #666;
}

.login-link a {
  color: #C64130;
  font-weight: 500;
}

.login-link a:hover {
  color: #B03A2A;
}
</style>