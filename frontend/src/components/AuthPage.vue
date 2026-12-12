<template>
  <main class="auth">
    <aside class="painting" :class="{photo: slide !== 0}" aria-label="非遗主题画廊">
      <img class="art" :key="slide" :src="gallery[slide].src" :alt="gallery[slide].alt">
      <Brand />
      <div class="caption">
        <p aria-live="polite">{{ gallery[slide].title }}</p>
        <SlideControls v-model="slide" :count="gallery.length" />
      </div>
    </aside>
    <section class="entry">
      <div class="auth-inner">
        <h1>{{ register ? '创建账号' : '欢迎回来' }}</h1>
        <p class="intro">{{ register ? '加入非遗拾光，收藏喜爱的传统技艺' : '登录非遗拾光，探索传统文化' }}</p>
        <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent="submit" :disabled="busy" size="large">
          <div v-if="!register" class="roles" role="group" aria-label="登录身份">
            <button v-for="(label,key) in roles" :key="key" type="button" :aria-pressed="form.role === key" @click="form.role = key">{{ label }}</button>
          </div>
          <el-form-item prop="userName">
            <el-input v-model.trim="form.userName" placeholder="账号" aria-label="账号" autocomplete="username" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="passWord">
            <el-input v-model="form.passWord" placeholder="密码" aria-label="密码" show-password :autocomplete="register ? 'new-password' : 'current-password'" :prefix-icon="Lock" />
          </el-form-item>
          <el-form-item v-if="register" prop="confirmPassWord">
            <el-input v-model="form.confirmPassWord" placeholder="确认密码" aria-label="确认密码" show-password autocomplete="new-password" :prefix-icon="Lock" />
          </el-form-item>
          <el-button type="primary" native-type="submit" class="submit" :loading="busy">
            {{ register ? '注册' : '登录' }} <el-icon><Right /></el-icon>
          </el-button>
          <p class="alternate">{{ register ? '已有账号？' : '还没有账号？' }}
            <RouterLink :to="register ? '/login' : '/register'">{{ register ? '立即登录' : '立即注册' }}</RouterLink>
          </p>
        </el-form>
      </div>
    </section>
  </main>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User, Right } from '@element-plus/icons-vue'
import Brand from './Brand.vue'
import SlideControls from './SlideControls.vue'
import request from '@/utils/request'
import cranes from '@/assets/imgs/cranes.jpg'
import paper from '@/assets/imgs/papercut.jpg'
import porcelain from '@/assets/imgs/celadon.jpg'

const props = defineProps({register:Boolean})
const router = useRouter()
const gallery = [
  {src:cranes, alt:'青绿山水间两只丹顶鹤展翅飞翔', title:'让非遗，走进日常。'},
  {src:paper, alt:'中国剪纸', title:'一纸一剪，万象生花。'},
  {src:porcelain, alt:'龙泉青瓷', title:'一抹青釉，千年窑火。'}
]
const slide = ref(0)
const roles = {USER:'用户登录',ADMIN:'管理员登录'}
const formRef = ref()
const busy = ref(false)
const form = reactive({ userName:'', passWord:'', confirmPassWord:'', role:'USER' })
const rules = {
  userName:[{required:true, message:'请输入账号', trigger:'blur'}],
  passWord:[{required:true, message:'请输入密码', trigger:'blur'}],
  confirmPassWord:[{trigger:'blur', validator:(_, value, done) => {
    if (!value) return done(new Error('请确认密码'))
    done(value === form.passWord ? undefined : new Error('两次密码不一致'))
  }}]
}
async function submit() {
  if (busy.value || !await formRef.value.validate().catch(() => false)) return
  busy.value = true
  try {
    const {userName, passWord, role} = form
    const res = props.register
      ? await request.post('/auth/register', {userName, passWord})
      : await request.post('/auth/login', {userName, passWord, role})
    if (res.code !== 200) return ElMessage.error(res.msg)
    if (props.register) {
      ElMessage.success('注册成功，请登录')
      return router.replace('/login')
    }
    localStorage.setItem('xm-user', JSON.stringify(res.data))
    await router.replace(res.data.role === 'ADMIN' ? '/manager/home' : '/front/home')
  } catch {
    // 网络异常由统一请求拦截器提示。
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.auth{display:grid;grid-template-columns:56fr 44fr;min-height:100vh;min-height:100dvh;background:#fffaf1}
.painting{isolation:isolate;position:relative;overflow:hidden;display:flex;flex-direction:column;justify-content:space-between;padding:clamp(32px,4vw,76px);background:#e5ca97}
.art,.painting:after{position:absolute;inset:0;width:100%;height:100%;object-fit:cover;z-index:-2}
.painting:after{content:'';background:linear-gradient(0deg,#051c20c9,transparent 33%,transparent 78%,#fff1ce55);z-index:-1}
.photo:after{background:linear-gradient(0deg,#071616e0,transparent 55%,#0a171a99)}
.brand{font-size:clamp(24px,2vw,36px)}
.photo .brand{color:white}
.caption{color:#fff6df;align-self:flex-start}
.caption p{font:clamp(30px,3vw,58px)/1.5 'STKaiti','KaiTi',var(--song);letter-spacing:.08em;margin:0 0 12px;border-bottom:1px solid #ddb972;padding-bottom:16px}
.entry{position:relative;isolation:isolate;display:grid;place-items:center;padding:62px 12%;background:radial-gradient(ellipse at center,#fffdf8,#f9efdf)}
.entry:after{content:'';position:absolute;inset:auto 0 0;height:22%;background:url('@/assets/imgs/cranes.jpg') center 82%/cover;filter:sepia(85%);opacity:.26;mask-image:radial-gradient(ellipse at bottom right,black,transparent 72%);z-index:-1}
.auth-inner{width:100%;max-width:430px}
h1{margin:0;font:700 clamp(36px,3.3vw,54px)/1.25 var(--song);letter-spacing:.07em}
.intro{color:#665846;font:clamp(15px,1.2vw,20px)/1.6 var(--song);letter-spacing:.06em;margin:12px 0 36px}
.roles{display:flex;margin-bottom:28px}
.roles button{flex:1;background:none;border:0;border-bottom:1px solid #dccdb8;color:#786c5a;cursor:pointer;font:600 16px var(--song);padding:12px 0 15px}
.roles button[aria-pressed=true]{color:var(--red);box-shadow:inset 0 -2px var(--red);border-color:var(--red)}
.auth :deep(.el-input__wrapper){height:52px;border-radius:7px;background:#fffcf680}
.auth :deep(.el-input__icon){font-size:19px;color:#806e5b}
.auth :deep(.el-form-item){margin-bottom:22px}
.submit.el-button{width:100%;height:54px;margin-top:8px;font:700 19px var(--song);letter-spacing:.24em;border-radius:7px;background:linear-gradient(100deg,#a32d1b,#bd3a22);border:0}
.submit:hover{filter:brightness(1.09)}
.submit .el-icon{margin-left:14px;font-size:22px}
.alternate{text-align:center;margin:24px 0 0;color:#67594e;font-size:15px}
.alternate a{color:var(--red);font-weight:600}
@media(max-width:950px){.entry{padding-inline:8%}}
@media(max-width:740px){
.auth{grid-template-columns:100%;grid-template-rows:clamp(166px,30svh,300px) auto}
.painting{padding:16px 5%}.brand{font-size:18px}.art{object-position:center 26%}.painting:not(.photo):after{background:linear-gradient(0deg,#051c20c9,transparent 32%),radial-gradient(ellipse at top left,#fff0cb 10%,transparent 50%)}
.caption p{display:none}.caption{width:100%}.caption :deep(.slide-controls){max-width:100%}
.entry{padding:36px 8% 54px;align-items:start}.intro{margin:8px 0 18px}.roles{margin-bottom:22px}h1{font-size:33px}
}
</style>
