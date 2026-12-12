<template>
  <PersonalCenter :profile="profile">
    <template #portrait>
      <el-upload :action="baseUrl + '/files/upload'" :headers="{token: saved.token}"
        :show-file-list="false" accept="image/*" :disabled="uploading || saving"
        :before-upload="beforeUpload" :on-success="uploaded" :on-error="uploadFailed">
        <button type="button" class="change-avatar" :disabled="uploading || saving">
          <el-icon><Camera /></el-icon>{{ uploading ? '上传中…' : '更换头像' }}
        </button>
      </el-upload>
    </template>
    <el-form class="personal-form" :model="profile" label-position="top" size="large"
      :disabled="saving" @submit.prevent="update">
      <div class="profile-grid">
        <el-form-item label="用户名">
          <el-input :model-value="profile.userName" readonly :prefix-icon="User" :suffix-icon="Lock" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="profile.name" autocomplete="name" placeholder="请输入姓名" :prefix-icon="Postcard" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="profile.phone" type="tel" autocomplete="tel" placeholder="请输入电话" :prefix-icon="Phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profile.email" autocomplete="email" placeholder="请输入邮箱" :prefix-icon="Message" />
        </el-form-item>
      </div>
      <div class="form-controls">
        <span v-if="changed" role="status">有尚未保存的修改</span>
        <el-button :disabled="uploading || !changed" @click="profile = { ...saved }">重置</el-button>
        <el-button type="primary" native-type="submit" :disabled="uploading" :loading="saving">保存修改</el-button>
      </div>
    </el-form>
  </PersonalCenter>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Camera, Postcard, Phone, Message, Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'
import PersonalCenter from '@/components/PersonalCenter.vue'

const emit = defineEmits(['updateUser'])
const baseUrl = import.meta.env.VITE_BASE_URL
const saved = ref(JSON.parse(localStorage.getItem('xm-user')))
const profile = ref({ ...saved.value })
const changed = computed(() => ['avatar', 'name', 'phone', 'email'].some(key => profile.value[key] !== saved.value[key]))
const saving = ref(false)
const uploading = ref(false)
function beforeUpload() {
  if (uploading.value || saving.value) return false
  uploading.value = true
  return true
}
function uploadFailed() {
  uploading.value = false
  ElMessage.error('头像上传失败，请重试')
}
function uploaded(res) {
  if (res?.code !== 200 || !res.data) return uploadFailed()
  uploading.value = false
  profile.value.avatar = res.data
}
async function update() {
  if (saving.value || uploading.value) return
  saving.value = true
  try {
    const { id, userName, name, phone, email, avatar } = profile.value
    const res = await request.put('/user/update', { id, userName, name, phone, email, avatar })
    if (res.code !== 200) return ElMessage.error(res.msg)
    saved.value = { ...profile.value }
    localStorage.setItem('xm-user', JSON.stringify(saved.value))
    emit('updateUser')
    ElMessage.success('资料已保存')
  } catch {
    // 请求拦截器会提示网络错误，保留表单供重试。
  } finally {
    saving.value = false
  }
}
</script>
