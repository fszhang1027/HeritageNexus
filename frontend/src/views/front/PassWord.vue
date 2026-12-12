<template>
  <PersonalCenter>
    <el-form ref="formRef" class="personal-form password-form" :model="form" :rules="rules"
      size="large" :disabled="saving" label-position="top" @submit.prevent="update">
      <div class="profile-grid">
        <el-form-item class="original" prop="passWord" label="原密码">
          <el-input v-model="form.passWord" type="password" show-password :prefix-icon="Lock"
            autocomplete="current-password" placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item prop="newPassWord" label="新密码">
          <el-input v-model="form.newPassWord" type="password" show-password :prefix-icon="Key"
            autocomplete="new-password" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item prop="confirmPassWord" label="确认密码">
          <el-input v-model="form.confirmPassWord" type="password" show-password :prefix-icon="CircleCheck"
            autocomplete="new-password" placeholder="请再次输入新密码" />
        </el-form-item>
      </div>
      <div class="form-controls">
        <span><el-icon><InfoFilled /></el-icon> 修改成功后需重新登录</span>
        <el-button type="primary" native-type="submit" :loading="saving">保存修改</el-button>
      </div>
    </el-form>
  </PersonalCenter>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, Key, CircleCheck, InfoFilled } from '@element-plus/icons-vue'
import PersonalCenter from '@/components/PersonalCenter.vue'
import request from '@/utils/request'

const router = useRouter()
const formRef = ref()
const saving = ref(false)
const form = reactive({passWord: '', newPassWord: '', confirmPassWord: ''})
const rules = {
  passWord: [{required: true, message: '请输入原密码', trigger: 'blur'}],
  newPassWord: [{required: true, message: '请输入新密码', trigger: 'blur'}],
  confirmPassWord: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (_, value, done) => done(value === form.newPassWord ? undefined : new Error('两次输入的新密码不一致')), trigger: 'blur' }
  ]
}
async function update() {
  if (saving.value || !await formRef.value.validate().catch(() => false)) return
  saving.value = true
  try {
    const { userName, role } = JSON.parse(localStorage.getItem('xm-user'))
    const res = await request.put('/auth/updatePassWord', { userName, role, passWord: form.passWord, newPassWord: form.newPassWord })
    if (res.code !== 200) return ElMessage.error(res.msg)
    localStorage.removeItem('xm-user')
    ElMessage.success('密码已修改，请重新登录')
    await router.replace('/login')
  } catch {
    // 由请求拦截器提示网络错误。
  } finally {
    saving.value = false
  }
}
</script>
