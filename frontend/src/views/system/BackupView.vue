<template>
  <div class="backup-view">
    <!-- 操作栏 -->
    <el-card shadow="never" class="search-card">
      <div class="toolbar">
        <el-button
          type="primary"
          :icon="Upload"
          :loading="backupLoading"
          @click="handleBackup"
        >
          手动备份
        </el-button>
        <el-button :icon="Refresh" @click="getList">刷新</el-button>
      </div>
    </el-card>

    <!-- 备份记录列表 -->
    <el-card shadow="never" class="table-card">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="backupType" label="备份类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.backupType === 'MANUAL' ? 'warning' : 'info'">
              {{ row.backupType === 'MANUAL' ? '手动' : '自动' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="filePath"
          label="文件路径"
          min-width="240"
          show-overflow-tooltip
        />
        <el-table-column prop="fileSize" label="大小" width="120" align="center">
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'SUCCESS' || row.status === 1 ? 'success' : 'danger'"
            >
              {{ row.status === 'SUCCESS' || row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="createdAt"
          label="备份时间"
          width="180"
          align="center"
        />
        <el-table-column label="操作" width="100" fixed="right" align="center">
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
          <el-empty description="暂无备份记录" />
        </template>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Refresh, Download } from '@element-plus/icons-vue'
import { backup, getBackupList, downloadBackup } from '../../api/system'

const loading = ref(false)
const backupLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10 })

// 获取备份列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getBackupList(queryParams)
    const data = res.data || res
    tableData.value = data.records || data.list || data.rows || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

// 手动备份
const handleBackup = async () => {
  try {
    await ElMessageBox.confirm('确定要执行手动备份吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    backupLoading.value = true
    await backup()
    ElMessage.success('备份成功')
    getList()
  } finally {
    backupLoading.value = false
  }
}

// 文件大小格式化
const formatFileSize = (size) => {
  if (!size) return '-'
  if (size < 1024) return size + 'B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + 'KB'
  if (size < 1024 * 1024 * 1024)
    return (size / 1024 / 1024).toFixed(2) + 'MB'
  return (size / 1024 / 1024 / 1024).toFixed(2) + 'GB'
}

// 下载备份文件
const handleDownload = async (row) => {
  try {
    const res = await downloadBackup(row.backupId)
    const blob = new Blob([res])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const fileName = row.filePath?.split('/').pop() || `backup_${row.backupId}.sql`
    link.download = fileName
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (e) {
    // 错误由拦截器处理
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}
.table-card {
  margin-bottom: 16px;
}
.toolbar {
  display: flex;
  gap: 8px;
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
