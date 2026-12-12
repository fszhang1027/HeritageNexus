import test from 'node:test'
import assert from 'node:assert/strict'
import {readEvents} from '../src/utils/readEvents.js'

function bytes(text) {
  return new ReadableStream({
    start(controller) {
      for (const byte of new TextEncoder().encode(text)) controller.enqueue(Uint8Array.of(byte))
      controller.close()
    }
  })
}

test('中文、换行和事件分隔符跨网络分片时仍能逐项拼接', async () => {
  const stream = bytes(': ping\r\n\r\nevent:sources\r\ndata:[]\r\n\r\n' +
    'event:delta\ndata:{"text":\ndata:"剪纸\\n技艺"}\n\nevent:done\ndata:{}\n\n')
  const events = []
  await readEvents(stream, (...args) => events.push(args))
  assert.deepEqual(events, [['sources', []], ['delta', {text:'剪纸\n技艺'}], ['done', {}]])
})

test('保留已收到的文字并处理服务端错误', async () => {
  const events = []
  await readEvents(bytes('event:delta\ndata:{"text":"纸"}\n\nevent:error\ndata:{"message":"中断"}\n\n'),
    (name, value) => events.push([name, value]))
  assert.deepEqual(events, [['delta', {text:'纸'}], ['error', {message:'中断'}]])
})

test('连接提前关闭时提示中断', async () => {
  await assert.rejects(readEvents(bytes('event:sources\ndata:[]\n\n'), () => {}), /中断/)
})
