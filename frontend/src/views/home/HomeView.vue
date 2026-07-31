<template>
  <div class="home-view">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline label-width="80px">
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="产品名称/型号/项目"
            clearable
            style="width: 240px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="产品分类">
          <el-select
            v-model="queryParams.categoryId"
            placeholder="全部分类"
            clearable
            style="width: 180px"
          >
            <el-option
              v-for="item in categoryList"
              :key="item.categoryId"
              :label="item.categoryName"
              :value="item.categoryId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="价格区间">
          <el-input
            v-model="queryParams.minPrice"
            placeholder="最低价"
            style="width: 100px"
            type="number"
            @blur="validatePriceRange"
          />
          <span style="margin: 0 8px; color: #909399">-</span>
          <el-input
            v-model="queryParams.maxPrice"
            placeholder="最高价"
            style="width: 100px"
            type="number"
            @blur="validatePriceRange"
          />
        </el-form-item>
        <el-form-item label="更新时间">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            查询
          </el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button
            v-if="!userStore.isViewer"
            type="success"
            :icon="Download"
            @click="handleExport"
          >
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据列表 -->
    <el-card shadow="never" class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column
          prop="productName"
          label="产品名称"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column
          prop="productModel"
          label="型号"
          width="140"
          show-overflow-tooltip
        />
        <el-table-column
          prop="standardPrice"
          label="单价(元)"
          width="120"
          align="right"
        >
          <template #default="{ row }">
            <span>{{ formatPrice(row.standardPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column
          prop="projectName"
          label="所属项目"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column
          prop="remarks"
          label="备注"
          min-width="160"
          show-overflow-tooltip
        />
        <el-table-column
          prop="updatedAt"
          label="更新时间"
          width="170"
          align="center"
        />
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              :icon="View"
              @click="handleDetail(row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无数据" />
        </template>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="档案详情" width="720px" top="5vh">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="产品名称">
          {{ detailData.productName }}
        </el-descriptions-item>
        <el-descriptions-item label="产品型号">
          {{ detailData.productModel }}
        </el-descriptions-item>
        <el-descriptions-item label="产品分类">
          {{ detailData.categoryName }}
        </el-descriptions-item>
        <el-descriptions-item label="标准单价">
          {{ formatPrice(detailData.standardPrice) }}
        </el-descriptions-item>
        <el-descriptions-item label="所属项目">
          {{ detailData.projectName }}
        </el-descriptions-item>
        <el-descriptions-item label="项目编号">
          {{ detailData.projectCode }}
        </el-descriptions-item>
        <el-descriptions-item label="项目负责人">
          {{ detailData.projectLeader }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ detailData.createdAt }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ detailData.updatedAt }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ detailData.remarks || '-' }}
        </el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">附件列表</el-divider>
      <el-table :data="detailData?.attachments || []" border>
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
        <el-table-column label="操作" width="100" align="center">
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
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, View } from '@element-plus/icons-vue'
import {
  getArchivePage,
  getArchiveById,
  exportArchives
} from '../../api/archive'
import { getCategoryList, downloadFile } from '../../api/system'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: '',
  minPrice: '',
  maxPrice: '',
  dateRange: []
})

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize,
      keyword: queryParams.keyword,
      categoryId: queryParams.categoryId,
      minPrice: queryParams.minPrice,
      maxPrice: queryParams.maxPrice,
      startDate: queryParams.dateRange?.[0] || '',
      endDate: queryParams.dateRange?.[1] || ''
    }
    const res = await getArchivePage(params)
    const data = res.data || res
    tableData.value = data.records || data.list || data.rows || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

// 价格区间校验：右区间不能小于左区间
const validatePriceRange = () => {
  const min = parseFloat(queryParams.minPrice)
  const max = parseFloat(queryParams.maxPrice)
  if (!isNaN(min) && !isNaN(max) && max < min) {
    ElMessage.warning('最高价不能小于最低价')
    queryParams.maxPrice = ''
    return false
  }
  return true
}

const handleSearch = () => {
  // 查询前校验价格区间
  if (!validatePriceRange()) return
  queryParams.pageNum = 1
  getList()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.categoryId = ''
  queryParams.minPrice = ''
  queryParams.maxPrice = ''
  queryParams.dateRange = []
  queryParams.pageNum = 1
  getList()
}

// 获取分类列表
const getCategoryListData = async () => {
  try {
    const res = await getCategoryList()
    const data = res.data || res
    categoryList.value = data.records || data.list || data || []
  } catch (e) {
    categoryList.value = []
  }
}

// 价格格式化 - VIEWER 角色隐藏价格
const formatPrice = (price) => {
  if (userStore.isViewer) return '***'
  if (price === null || price === undefined || price === '') return '-'
  return Number(price).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

// 文件大小格式化
const formatFileSize = (size) => {
  if (!size) return '-'
  if (size < 1024) return size + 'B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + 'KB'
  return (size / 1024 / 1024).toFixed(2) + 'MB'
}

// 详情弹窗
const detailVisible = ref(false)
const detailData = ref(null)

const handleDetail = async (row) => {
  try {
    const res = await getArchiveById(row.archiveId)
    detailData.value = res.data || res
    detailVisible.value = true
  } catch (e) {
    // 错误由拦截器处理
  }
}

// 导出
const handleExport = async () => {
  try {
    const params = {
      keyword: queryParams.keyword,
      categoryId: queryParams.categoryId,
      minPrice: queryParams.minPrice,
      maxPrice: queryParams.maxPrice,
      startDate: queryParams.dateRange?.[0] || '',
      endDate: queryParams.dateRange?.[1] || ''
    }
    const res = await exportArchives(params)
    const blob = new Blob([res], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `档案数据_${Date.now()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    // 错误由拦截器处理
  }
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

onMounted(() => {
  getCategoryListData()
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
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
