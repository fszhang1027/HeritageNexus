<template>
  <div>
    <div class="card" style="margin-bottom: 12px">
      <div style="display: flex; align-items: center; gap: 10px; flex-wrap: wrap">
        <el-input v-model="data.title" prefix-icon="Search" style="width: 240px" placeholder="请输入标题查询"></el-input>
        <el-button type="primary" @click="load">
          <el-icon style="margin-right: 4px"><Search /></el-icon>查询
        </el-button>
        <el-button @click="reset">
          <el-icon style="margin-right: 4px"><Refresh /></el-icon>重置
        </el-button>
      </div>
    </div>
    <div class="card" style="margin-bottom: 12px">
      <el-button type="primary" @click="handleAdd">
        <el-icon style="margin-right: 4px"><Plus /></el-icon>新增
      </el-button>
      <el-button type="danger" @click="delBatch" plain>
        <el-icon style="margin-right: 4px"><Delete /></el-icon>批量删除
      </el-button>
    </div>

    <div class="card" style="margin-bottom: 12px">
      <el-table stripe :data="data.tableData" @selection-change="handleSelectionChange" class="hb-table">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="标题"></el-table-column>
        <el-table-column prop="img" label="图片">
          <template #default="scope">
            <el-image style="width: 100px; height: 100px; display: block; border-radius: 8px" :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="video" label="视频">
          <template #default="scope">
            <video controls :src="scope.row.video" style="width: 200px; height: 120px; border-radius: 8px"></video>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="时间"></el-table-column>
        <el-table-column prop="views" label="浏览量"></el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template v-slot="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button type="danger" link @click="del(scope.row.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="data.total" style="margin-top: 16px; display: flex; justify-content: flex-end">
        <el-pagination @current-change="load" background layout="prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
      </div>
    </div>

    <el-dialog title="宣传视频信息" v-model="data.formVisible" width="40%" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="70px" style="padding: 20px">
        <el-form-item prop="title" label="标题">
          <el-input v-model="data.form.title" placeholder="请输入标题"></el-input>
        </el-form-item>
        <el-form-item prop="img" label="图片">
          <el-upload
              :action="baseUrl + '/files/upload'"
              :headers="{ 'token': data.user.token }"
              :on-success="handleFileUpload"
              list-type="picture"
              :show-file-list="false"
          >
            <img v-if="data.form.img" style="width: 200px; height: 100px; border-radius: 8px; object-fit: cover" :src="data.form.img" alt="">
            <div v-else style="width: 200px; height: 120px; border: 1px dashed #ccc; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #ccc; font-size: 13px; cursor: pointer;">
              <el-icon style="font-size: 28px; color: #ccc"><Plus /></el-icon>
              <span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item prop="video" label="视频">
          <el-upload
              :action="baseUrl + '/files/upload'"
              :headers="{ 'token': data.user.token }"
              :on-success="handleVideoUpload"
          >
            <el-button type="primary">上传</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>

import {reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {Delete, Edit, Search, Refresh, Plus} from "@element-plus/icons-vue";


const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  formVisible: false,
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 5,
  total: 0,
  title: null,
  ids: [],
  rules: {
    title: [
      { required: true, message: '请输入标题', trigger: 'blur' }
    ],
    img: [
      { required: true, message: '请上传封面', trigger: 'blur' }
    ],
    video: [
      { required: true, message: '请上传视频', trigger: 'blur' }
    ]
  }
})

const baseUrl = import.meta.env.VITE_BASE_URL
const handleFileUpload = (res) => {
  if (res.code !== 200) return ElMessage.error(res.msg || '文件上传失败')
  data.form.img = res.data
}
const handleVideoUpload = (res) => {
  if (res.code !== 200) return ElMessage.error(res.msg || '文件上传失败')
  data.form.video = res.data
}

const formRef = ref()

const load = () => {
  request.get('/promote/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      title: data.title
    }
  }).then(res => {
    if (res.code === 200) {
      data.tableData = res.data?.list || []
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

const add = () => {
  request.post('/promote/add', data.form).then(res => {
    if (res.code === 200) {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const update = () => {
  request.put('/promote/update', data.form).then(res => {
    if (res.code === 200) {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? update() : add()
    }
  })
}

const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/promote/delete/' + id).then(res => {
      if (res.code === 200) {
        ElMessage.success("删除成功")
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}
const delBatch = () => {
  if (!data.ids.length) {
    ElMessage.warning("请选择数据")
    return
  }
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/promote/delete/batch", {data: data.ids}).then(res => {
      if (res.code === 200) {
        ElMessage.success('操作成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}
const handleSelectionChange = (rows) => {
  data.ids = rows.map(v => v.id)
}

const reset = () => {
  data.title = null
  load()
}
load()
</script>

<style scoped>
</style>