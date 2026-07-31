<template>
  <el-upload
    ref="uploadRef"
    :action="uploadUrl"
    :headers="uploadHeaders"
    :data="uploadData"
    :multiple="multiple"
    :limit="limit"
    :accept="accept"
    :file-list="fileList"
    :auto-upload="autoUpload"
    :on-success="handleSuccess"
    :on-error="handleError"
    :on-remove="handleRemove"
    :on-change="handleChange"
    :on-exceed="handleExceed"
    :before-upload="beforeUpload"
  >
    <el-button type="primary" :icon="UploadFilled">
      {{ buttonText }}
    </el-button>
    <template v-if="tip" #tip>
      <div class="el-upload__tip">{{ tip }}</div>
    </template>
  </el-upload>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { useUserStore } from '../store/user'

const props = defineProps({
  // 双向绑定的文件列表
  modelValue: { type: Array, default: () => [] },
  // 上传地址
  action: { type: String, default: '/api/file/upload' },
  // 额外的上传参数
  data: { type: Object, default: () => ({}) },
  // 是否支持多文件
  multiple: { type: Boolean, default: true },
  // 最大上传数量
  limit: { type: Number, default: 10 },
  // 接受的文件类型
  accept: { type: String, default: '' },
  // 单个文件大小限制（MB）
  maxFileSize: { type: Number, default: 50 },
  // 是否自动上传
  autoUpload: { type: Boolean, default: true },
  // 按钮文字
  buttonText: { type: String, default: '点击上传' },
  // 提示文字
  tip: { type: String, default: '支持多文件上传，单个文件不超过50MB' }
})

const emit = defineEmits(['update:modelValue', 'success', 'change'])

const uploadRef = ref()
const fileList = ref([...props.modelValue])

watch(
  () => props.modelValue,
  (val) => {
    fileList.value = [...val]
  },
  { deep: true }
)

const userStore = useUserStore()

const uploadUrl = computed(() => props.action)
const uploadHeaders = computed(() => {
  const token = userStore.token
  return token ? { Authorization: `Bearer ${token}` } : {}
})
const uploadData = computed(() => props.data)

// 上传前校验文件大小
const beforeUpload = (file) => {
  const limit = props.maxFileSize
  if (file.size / 1024 / 1024 > limit) {
    ElMessage.error(`文件 ${file.name} 超过 ${limit}MB 限制`)
    return false
  }
  return true
}

const handleSuccess = (response, file, files) => {
  ElMessage.success(`${file.name} 上传成功`)
  emit('success', response, file, files)
  emitUpdate(files)
}

const handleError = (err, file) => {
  ElMessage.error(`${file.name} 上传失败`)
}

const handleRemove = (file, files) => {
  emitUpdate(files)
}

const handleChange = (file, files) => {
  emit('change', file, files)
  if (!props.autoUpload) {
    emitUpdate(files)
  }
}

const handleExceed = () => {
  ElMessage.warning(`最多只能上传 ${props.limit} 个文件`)
}

// 统一更新外部值
const emitUpdate = (files) => {
  const list = files.map((f) => ({
    name: f.name,
    url: f.url || f.response?.data?.url || f.response?.data || '',
    uid: f.uid,
    size: f.size,
    raw: f.raw,
    response: f.response
  }))
  emit('update:modelValue', list)
}

// 手动触发上传
const submit = () => {
  uploadRef.value.submit()
}

// 清空文件列表
const clearFiles = () => {
  uploadRef.value.clearFiles()
  emit('update:modelValue', [])
}

defineExpose({ submit, clearFiles, fileList })
</script>
