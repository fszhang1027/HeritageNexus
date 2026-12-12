import axios from "axios";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

const request = axios.create({
    baseURL: import.meta.env.VITE_BASE_URL,
    timeout: 30000  // 后台接口超时时间
})

export function sessionToken() {
    return JSON.parse(localStorage.getItem('xm-user') || '{}')?.token || ''
}

request.interceptors.request.use(config => {
    const token = sessionToken()
    if (token) config.headers.token = token
    return config
})

export function expireSession() {
    if (localStorage.getItem('xm-user')) {
        localStorage.removeItem('xm-user')
        ElMessage.warning('登录已过期，请重新登录')
    }
    if (router.currentRoute.value.path !== '/login') router.replace('/login')
}

request.interceptors.response.use(
    response => {
        if (response.data?.code === 401) expireSession()
        return response.data
    },
    error => {
        const status = error.response?.status
        if (status === 401) expireSession()
        else if (status === 403) ElMessage.error('没有操作权限')
        else if (status === 404) ElMessage.error('未找到请求接口')
        else if (error.code === 'ECONNABORTED') ElMessage.error('请求超时，请稍后重试')
        else if (!error.response) ElMessage.error('网络连接失败，请检查网络')
        else ElMessage.error('请求失败，请稍后重试')
        return Promise.reject(error)
    }
)

export default request
