<template>
  <div v-loading="loading" class="archive-detail-view">
    <el-page-header
      title="返回"
      content="档案详情"
      style="margin-bottom: 16px"
      @back="goBack"
    />

    <el-card v-if="detail" shadow="never">
      <el-descriptions title="基本信息" :column="2" border>
        <el-descriptions-item label="产品名称">
          {{ detail.productName }}
        </el-descriptions-item>
        <el-descriptions-item label="产品型号">
          {{ detail.productModel }}
        </el-descriptions-item>
        <el-descriptions-item label="产品分类">
          {{ detail.categoryName }}
        </el-descriptions-item>
        <el-descriptions-item label="标准单价">
          {{ formatPrice(detail.standardPrice) }}
        </el-descriptions-item>
        <el-descriptions-item label="所属项目">
          {{ detail.projectName }}
        </el-descriptions-item>
        <el-descriptions-item label="项目编号">
          {{ detail.projectCode }}
        </el-descriptions-item>
        <el-descriptions-item label="项目负责人">
          {{ detail.projectLeader }}
        </el-descriptions-item>
        <el-descriptions-item label="创建人">
          {{ detail.createdBy }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ detail.createdAt }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ detail.updatedAt }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ detail.remarks || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">附件列表</el-divider>
      <el-table :data="detail.attachments || []" border>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column
          prop="name"
          label="文件名"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column prop="size" label="大小" width="120" align="center">
          <template #default="{ row }">
            {{ formatFileSize(row.size) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              :icon="Download"
              @click="handleDownload(row)"
            >
              下载
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无附件" />
        </template>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Download } from '@element-plus/icons-vue'
import { getArchiveById } from '../../api/archive'
import { downloadFile } from '../../api/system'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const detail = ref(null)

// 价格格式化 - VIEWER 隐藏价格
const formatPrice = (price) => {
  if (userStore.isViewer) return '***'
  if (price === null || price === undefined || price === '') return '-'
  return Number(price).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const formatFileSize = (size) => {
  if (!size) return '-'
  if (size < 1024) return size + 'B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + 'KB'
  return (size / 1024 / 1024).toFixed(2) + 'MB'
}

// 附件下载
const handleDownload = async (row) => {
  if (!row.attachmentId) return
  try {
    const res = await downloadFile(row.attachmentId)
    const blob = new Blob([res])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = row.name || row.fileName || 'download'
    link.click()
    window.URL.revokeObjectURL(url)
  } catch (e) {
    // 错误由拦截器处理
  }
}

const goBack = () => {
  router.back()
}

// 获取详情
const getDetail = async () => {
  loading.value = true
  try {
    const res = await getArchiveById(route.params.id)
    detail.value = res.data || res
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getDetail()
})
</script>

<style scoped>
.archive-detail-view {
  background: #fff;
  padding: 16px;
  border-radius: 4px;
}
</style>
