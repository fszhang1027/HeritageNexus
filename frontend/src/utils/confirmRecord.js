import { ElMessage, ElMessageBox } from 'element-plus'

// 仅在服务端确认成功后刷新当前列表。
export async function confirmRecord(action, message, send, refresh) {
  const confirmed = await ElMessageBox.confirm(message, action, {
    confirmButtonText: action, cancelButtonText: '返回', type: 'warning'
  }).catch(() => false)
  if (!confirmed) return
  try {
    const res = await send()
    if (res.code !== 200) return ElMessage.error(res.msg || '操作失败')
    ElMessage.success(action + '成功')
    refresh()
  } catch {
    // 网络异常由统一请求拦截器处理。
  }
}
