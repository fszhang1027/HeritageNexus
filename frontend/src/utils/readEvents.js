// 先拼接 UTF-8 字节与跨网络分片的行，再按空行分隔 SSE 事件。
export async function readEvents(body, receive) {
  const reader = body.getReader()
  const decoder = new TextDecoder()
  let pending = ''
  try {
    while (true) {
      const {done, value} = await reader.read()
      pending += decoder.decode(value, {stream: !done})
      let separator
      while ((separator = /\r?\n\r?\n/.exec(pending))) {
        const lines = pending.slice(0, separator.index).split(/\r?\n/)
        pending = pending.slice(separator.index + separator[0].length)
        const event = lines.find(line => line.startsWith('event:'))?.slice(6).trim()
        const data = lines.filter(line => line.startsWith('data:')).map(line => line.slice(5)).join('\n')
        if (!event || !data) continue
        receive(event, JSON.parse(data))
        if (event === 'done' || event === 'error') return
      }
      if (done) throw new Error('流式回答意外中断')
    }
  } finally {
    await reader.cancel().catch(() => {})
    reader.releaseLock()
  }
}
