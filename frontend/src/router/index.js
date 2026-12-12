import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/manager',
      component: () => import('@/views/Manager.vue'),
      children: [
        { path: 'home', meta: { name: '系统首页' }, component: () => import('@/views/manager/Home.vue'),  },
        { path: 'admin', meta: { name: '管理员' }, component: () => import('@/views/manager/Admin.vue'), },
        { path: 'notice', meta: { name: '系统公告' }, component: () => import('@/views/manager/Notice.vue'), },
        { path: 'person', meta: { name: '个人资料' }, component: () => import('@/views/manager/Person.vue'), },
        { path: 'password', meta: { name: '修改密码' }, component: () => import('@/views/manager/PassWord.vue'), },
        { path: 'user', meta: { name: '普通用户' }, component: () => import('@/views/manager/User.vue'), },
        { path: 'classify', meta: { name: '非遗分类' }, component: () => import('@/views/manager/Classify.vue'), },
        { path: 'heritage', meta: { name: '非遗信息' }, component: () => import('@/views/manager/Heritage.vue'), },
        { path: 'activity', meta: { name: '活动信息' }, component: () => import('@/views/manager/Activity.vue'), },
        { path: 'promote', meta: { name: '宣传视频信息' }, component: () => import('@/views/manager/Promote.vue'), },
        { path: 'carousel', meta: { name: '轮播图信息' }, component: () => import('@/views/manager/Carousel.vue'), },
        { path: 'news', meta: { name: '资讯信息' }, component: () => import('@/views/manager/News.vue'), },
        { path: 'operationLog', meta: { name: '操作日志' }, component: () => import('@/views/manager/OperationLog.vue') },
        { path: 'feedback', meta: { name: '意见反馈' }, component: () => import('@/views/manager/Feedback.vue'), },
        { path: 'enroll', meta: { name: '活动报名' }, component: () => import('@/views/manager/Enroll.vue'), },
        { path: 'evaluate', meta: { name: '活动评价' }, component: () => import('@/views/manager/Evaluate.vue'), },
        { path: 'collect', meta: { name: '活动收藏' }, component: () => import('@/views/manager/Collect.vue'), },
        { path: 'data', meta: { name: '数据统计' }, component: () => import('@/views/manager/Data.vue'), },
      ]
    },
    {
      path: '/front',
      component: () => import('@/views/Front.vue'),
      children: [
        { path: 'home', component: () => import('@/views/front/Home.vue'), },
        { path: 'person', component: () => import('@/views/front/Person.vue'), },
        { path: 'password', component: () => import('@/views/front/PassWord.vue'), },
        { path: 'heritage', component: () => import('@/views/front/Heritage.vue'), },
        { path: 'heritageDetail', component: () => import('@/views/front/HeritageDetail.vue'), },
        { path: 'news', component: () => import('@/views/front/News.vue'), },
        { path: 'newsDetail', component: () => import('@/views/front/NewsDetail.vue'), },
        { path: 'promote', component: () => import('@/views/front/Promote.vue'), },
        { path: 'promoteDetail', component: () => import('@/views/front/PromoteDetail.vue'), },
        { path: 'activity', component: () => import('@/views/front/Activity.vue'), },
        { path: 'activityDetail', component: () => import('@/views/front/ActivityDetail.vue'), },
        { path: 'feedback', component: () => import('@/views/front/Feedback.vue'), },
        { path: 'userFeedback', component: () => import('@/views/front/UserFeedback.vue'), },
        { path: 'userEnroll', component: () => import('@/views/front/UserEnroll.vue'), },
        { path: 'notice', component: () => import('@/views/front/Notice.vue'), },
        { path: 'userEvaluate', component: () => import('@/views/front/UserEvaluate.vue'), },
        { path: 'userCollect', component: () => import('@/views/front/UserCollect.vue'), },
        { path: 'AI', component: () => import('@/views/front/AI.vue'), },
      ]
    },
    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/register', component: () => import('@/views/Register.vue') },
    { path: '/404', component: () => import('@/views/404.vue') },
    { path: '/:pathMatch(.*)', redirect: '/404' }
  ]
})

router.beforeEach(to => {
  const area = to.matched[0]?.path
  if (area !== '/manager' && area !== '/front') return
  let user
  try {
    user = JSON.parse(localStorage.getItem('xm-user') || '{}')
  } catch {
    localStorage.removeItem('xm-user')
  }
  if (!user?.token || !['ADMIN', 'USER'].includes(user.role)) return '/login'
  const home = user.role === 'ADMIN' ? '/manager' : '/front'
  if (area !== home || to.path === area) return home + '/home'
})

router.afterEach(() => window.scroll({ behavior: 'smooth', top: 0 }))

export default router
