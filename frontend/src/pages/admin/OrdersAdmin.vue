<template>
  <div class="page-container">
    <div class="filter-container">
      <div class="filter-item">
        <span class="filter-label">状态筛选:</span>
        <el-select v-model="status" placeholder="全部状态" clearable style="width:160px; margin-right: 16px">
          <el-option label="全部" value="" />
          <el-option label="已创建" value="CREATED" />
          <el-option label="已支付" value="PAID" />
          <el-option label="已发货" value="SHIPPED" />
        </el-select>
        
        <span class="filter-label">用户ID:</span>
        <el-input 
          v-model.number="userId" 
          placeholder="请输入用户ID..." 
          clearable 
          class="filter-input" 
          style="width: 200px"
          @keyup.enter="onSearch"
        >
          <template #append>
            <el-button type="primary" @click="onSearch" icon="Search">搜索</el-button>
          </template>
        </el-input>
      </div>
    </div>

    <div class="table-container">
      <el-table 
        :data="list" 
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa', color: '#333', fontWeight: 'bold' }"
        height="calc(100vh - 220px)"
      >
        <el-table-column type="selection" width="40" align="center" />
        <el-table-column prop="id" label="订单号" width="100" align="center" sortable>
          <template #default="{ row }">
            <span style="font-weight: 500; color: #909399">{{ row.id }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="userId" label="用户ID" width="100" align="center" />

        <el-table-column prop="amount" label="订单金额" width="120" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.amount }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="light">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createdAt" label="创建时间" min-width="160" align="center" sortable>
          <template #default="{ row }">
            <span style="color: #606266">{{ row.createdAt?.replace('T', ' ').substring(0, 19) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'PAID'"
              link 
              type="success" 
              icon="Van" 
              @click="ship(row)"
            >发货</el-button>
            <span v-else style="color: #909399; font-size: 12px">无需操作</span>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <span class="total-text">共 {{ total }} 条</span>
        <el-pagination 
          background 
          layout="prev, pager, next, jumper" 
          :current-page="page" 
          :page-size="size" 
          :total="total" 
          @current-change="onPage" 
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import http from '../../services/http'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Van } from '@element-plus/icons-vue'

const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const status = ref('')
const userId = ref()

const load = async () => {
  const { data } = await http.get('/admin/orders', { params: { page: page.value, size: size.value, status: status.value || undefined, userId: userId.value || undefined } })
  list.value = data.records || data
  total.value = data.total ?? (list.value?.length||0)
}

onMounted(load)

const onPage = (p) => { page.value = p; load() }
const onSearch = () => { page.value = 1; load() }

const ship = (row) => {
  ElMessageBox.confirm('确认已完成发货？', '发货确认', {
    confirmButtonText: '确认发货',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    await http.post(`/admin/orders/${row.id}/ship`)
    ElMessage.success('发货成功')
    await load()
  })
}

const getStatusType = (s) => {
  const map = { 'CREATED': 'info', 'PAID': 'warning', 'SHIPPED': 'success', 'COMPLETED': 'success', 'CANCELLED': 'danger' }
  return map[s] || ''
}

const getStatusText = (s) => {
  const map = { 'CREATED': '待支付', 'PAID': '待发货', 'SHIPPED': '已发货', 'COMPLETED': '已完成', 'CANCELLED': '已取消' }
  return map[s] || s
}
</script>

<style scoped>
.page-container { padding: 24px; background-color: #f0f2f5; min-height: calc(100vh - 84px); }
.filter-container { background: #fff; padding: 20px; margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center; border-radius: 2px; }
.filter-item { display: flex; align-items: center; }
.filter-label { font-size: 14px; color: #606266; margin-right: 12px; }
.filter-input { width: 300px; }
:deep(.filter-input .el-input-group__append) { background-color: #333; border-color: #333; color: #fff; }
:deep(.filter-input .el-input-group__append:hover) { background-color: #000; }
.table-container { background: #fff; padding: 20px; border-radius: 2px; height: calc(100vh - 160px); display: flex; flex-direction: column; }
.pagination-wrapper { margin-top: auto; padding-top: 20px; display: flex; justify-content: flex-start; align-items: center; gap: 16px; }
.total-text { font-size: 14px; color: #606266; }
</style>
