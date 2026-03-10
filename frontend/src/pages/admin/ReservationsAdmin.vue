<template>
  <div class="page-container">
    <div class="filter-container">
      <div class="filter-item">
        <span class="filter-label">状态筛选:</span>
        <el-select v-model="status" placeholder="全部状态" clearable style="width:160px; margin-right: 16px">
          <el-option label="全部" value="" />
          <el-option label="待支付" value="PENDING_PAYMENT" />
          <el-option label="已支付" value="PAID" />
          <el-option label="已审批" value="APPROVED" />
          <el-option label="已拒绝" value="REJECTED" />
          <el-option label="已过期" value="EXPIRED" />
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

    <el-tabs v-model="activeTab" class="res-tabs">
      <el-tab-pane label="订单列表" name="list">
        <div class="table-container">
          <el-table 
            :data="list" 
            style="width: 100%"
            :header-cell-style="{ background: '#f5f7fa', color: '#333', fontWeight: 'bold' }"
            height="calc(100vh - 300px)"
          >
            <el-table-column type="selection" width="40" align="center" />
            <el-table-column prop="id" label="ID" width="80" align="center" sortable>
              <template #default="{ row }">
                <span style="font-weight: 500; color: #909399">{{ row.id }}</span>
              </template>
            </el-table-column>
            
            <el-table-column prop="userId" label="用户ID" width="100" align="center" />

            <el-table-column prop="amount" label="金额" width="100" align="right">
              <template #default="{row}">
                <span style="color: #f56c6c; font-weight: bold">¥{{row.amount}}</span>
              </template>
            </el-table-column>

            <el-table-column prop="status" label="状态" width="120" align="center">
              <template #default="{row}">
                <el-tag :type="statusType(row.status)" effect="light">
                  {{ statusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="createdAt" label="创建时间" min-width="160" align="center" sortable>
              <template #default="{ row }">
                <span style="color: #606266">{{ row.createdAt?.replace('T', ' ').substring(0, 19) }}</span>
              </template>
            </el-table-column>

            <el-table-column label="操作" width="180" fixed="right" align="center">
              <template #default="{ row }">
                <template v-if="row.status === 'PENDING_PAYMENT'">
                  <el-button link type="success" icon="Check" @click="approve(row)">审批</el-button>
                  <el-button link type="danger" icon="Close" @click="reject(row)">拒绝</el-button>
                </template>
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
      </el-tab-pane>
      
      <el-tab-pane label="场地排期视图" name="matrix">
        <div class="matrix-toolbar">
           <div class="date-picker-wrapper">
             <span class="label">查看日期：</span>
             <el-date-picker 
               v-model="matrixDate" 
               type="date" 
               placeholder="选择日期" 
               value-format="YYYY-MM-DD" 
               :clearable="false" 
               @change="loadMatrix" 
               style="width: 160px"
             />
             <el-button type="primary" icon="Refresh" @click="loadMatrix" style="margin-left: 12px">刷新</el-button>
           </div>
           
           <div class="legend">
             <div class="legend-item"><div class="dot free"></div> 空闲</div>
             <div class="legend-item"><div class="dot paid"></div> 已支付/审批</div>
             <div class="legend-item"><div class="dot pending"></div> 待支付</div>
             <div class="legend-item"><div class="dot occupied"></div> 已占用</div>
           </div>
        </div>
        
        <div v-loading="loadingMatrix" class="matrix-content">
          <div v-for="v in venues" :key="v.id" class="venue-block">
            <div class="venue-title">
              {{ v.name }}
            </div>
            
            <div v-if="!v.courts || v.courts.length===0" class="empty-tip">暂无场地数据</div>
            
            <div v-else class="matrix-grid">
               <div class="timeline-header">
                 <div class="header-label">场地</div>
                 <div class="timeline-ticks">
                   <div v-for="h in hours" :key="h" class="tick" :style="{left: ((h-8)/14*100) + '%'}">{{ h }}:00</div>
                 </div>
               </div>
               
               <div v-for="c in v.courts" :key="c.id" class="court-row">
                 <div class="court-name" :title="c.name">{{ c.name }}</div>
                 <div class="slots-track">
                    <div v-for="h in hours" :key="'line-'+h" class="grid-line" :style="{left: ((h-8)/14*100) + '%'}"></div>
                    
                    <el-tooltip v-for="r in getReservations(c.id)" :key="r.id" 
                                :content="`用户: ${r.userId} | 状态: ${statusText(r.status)}`" placement="top">
                      <div class="res-block"
                           :class="statusClass(r.status)"
                           :style="getBlockStyle(r)"
                           @click="openDetail(r)">
                           <span v-if="getDuration(r)>1">{{ r.userId }}</span>
                      </div>
                    </el-tooltip>
                 </div>
               </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="resDialog.visible" title="预约详情" width="400px" align-center destroy-on-close class="custom-dialog">
       <div v-if="resDialog.data" class="detail-content">
         <div class="detail-item"><span class="label">订单ID：</span><span class="value">{{ resDialog.data.id }}</span></div>
         <div class="detail-item"><span class="label">用户ID：</span><span class="value">{{ resDialog.data.userId }}</span></div>
         <div class="detail-item">
           <span class="label">状态：</span>
           <el-tag size="small" :type="statusType(resDialog.data.status)">{{ statusText(resDialog.data.status) }}</el-tag>
         </div>
         <div class="detail-item"><span class="label">时间段：</span><span class="value">{{ resDialog.data.startTime }} - {{ resDialog.data.endTime }}</span></div>
       </div>
       <template #footer>
         <span class="dialog-footer">
           <el-button v-if="resDialog.data?.status==='PENDING_PAYMENT'" type="success" @click="approve(resDialog.data)">通过审批</el-button>
           <el-button v-if="resDialog.data?.status==='PENDING_PAYMENT'" type="danger" @click="reject(resDialog.data)">拒绝订单</el-button>
           <el-button @click="resDialog.visible=false">关闭</el-button>
         </span>
       </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import http from '../../services/http'
import { listVenues, listCourts } from '../../services/venues'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Check, Close, Refresh } from '@element-plus/icons-vue'

const activeTab = ref('list')

// List Mode
const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const status = ref('')
const userId = ref()

// Matrix Mode
const matrixDate = ref(new Date().toISOString().split('T')[0])
const loadingMatrix = ref(false)
const venues = ref([])
const matrixData = ref([])
const hours = [8,9,10,11,12,13,14,15,16,17,18,19,20,21,22]

const resDialog = ref({ visible: false, data: null })

const loadList = async () => {
  const { data } = await http.get('/admin/reservations', { params: { page: page.value, size: size.value, status: status.value || undefined, userId: userId.value || undefined } })
  list.value = data.records || data
  total.value = data.total ?? (list.value?.length||0)
}

const loadMatrix = async () => {
  loadingMatrix.value = true
  try {
    if (venues.value.length === 0) {
       const vRes = await listVenues({ page:1, size:100 })
       const vs = vRes.data.records || []
       for (let v of vs) {
         const cRes = await listCourts(v.id)
         v.courts = cRes.data || []
       }
       venues.value = vs
    }
    const mRes = await http.get('/admin/reservations/matrix', { params: { date: matrixDate.value } })
    matrixData.value = mRes.data || []
  } catch (e) {
    console.error(e)
    ElMessage.error('加载排期数据失败')
  } finally {
    loadingMatrix.value = false
  }
}

onMounted(() => {
  loadList()
  loadMatrix()
})

// Helpers
const onPage = (p) => { page.value = p; loadList() }
const onSearch = () => { page.value = 1; loadList() }

const approve = async (row) => { 
  await http.post(`/admin/reservations/${row.id}/approve`)
  ElMessage.success('已审批')
  resDialog.value.visible = false
  loadList()
  loadMatrix()
}
const reject = async (row) => { 
  ElMessageBox.confirm('确定要拒绝该订单吗？', '提示', { type: 'warning' }).then(async () => {
    await http.post(`/admin/reservations/${row.id}/reject`)
    ElMessage.success('已拒绝')
    resDialog.value.visible = false
    loadList()
    loadMatrix()
  })
}

const statusText = (s) => {
  const map = { 'PENDING_PAYMENT':'待支付', 'PAID':'已支付', 'APPROVED':'已审批', 'REJECTED':'已拒绝', 'EXPIRED':'已过期', 'COMPLETED':'已完成' }
  return map[s] || s
}
const statusType = (s) => {
  if (s==='PENDING_PAYMENT') return 'warning'
  if (s==='PAID' || s==='APPROVED') return 'success'
  if (s==='REJECTED' || s==='EXPIRED') return 'info'
  return ''
}
const statusClass = (s) => {
  if (s==='PENDING_PAYMENT') return 'bg-warning'
  if (s==='PAID' || s==='APPROVED') return 'bg-success'
  return 'bg-occupied'
}

// Matrix Helpers
const getReservations = (courtId) => {
  return matrixData.value.filter(r => r.courtId === courtId)
}
const getBlockStyle = (r) => {
  const parseTime = (t) => {
    const [h, m] = t.split(':').map(Number)
    return h + m/60
  }
  const start = parseTime(r.startTime)
  const end = parseTime(r.endTime)
  const duration = end - start
  
  const left = (start - 8) / 14 * 100
  const width = duration / 14 * 100
  
  return {
    left: `${left}%`,
    width: `${width}%`
  }
}
const getDuration = (r) => {
   const [h1] = r.startTime.split(':').map(Number)
   const [h2] = r.endTime.split(':').map(Number)
   return h2 - h1
}

const openDetail = (r) => {
  resDialog.value.data = r
  resDialog.value.visible = true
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
.table-container { background: #fff; padding: 20px; border-radius: 2px; display: flex; flex-direction: column; }
.pagination-wrapper { margin-top: auto; padding-top: 20px; display: flex; justify-content: flex-start; align-items: center; gap: 16px; }
.total-text { font-size: 14px; color: #606266; }

/* Matrix Styles */
.matrix-toolbar { margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center; background: #fff; padding: 16px; border-radius: 2px; }
.date-picker-wrapper { display: flex; align-items: center; }
.date-picker-wrapper .label { font-weight: bold; color: #606266; margin-right: 8px; font-size: 14px; }
.legend { display: flex; gap: 16px; font-size: 12px; color: #606266; }
.legend-item { display: flex; align-items: center; }
.dot { width: 8px; height: 8px; border-radius: 2px; margin-right: 6px; }
.dot.free { background: #e5e7eb; }
.dot.paid { background: #67C23A; }
.dot.pending { background: #E6A23C; }
.dot.occupied { background: #F56C6C; }

.matrix-content { min-height: 300px; background: #fff; padding: 20px; border-radius: 2px; }
.venue-block { margin-bottom: 32px; }
.venue-title { font-weight: 700; font-size: 16px; margin-bottom: 16px; border-left: 4px solid #333; padding-left: 10px; color: #303133; }
.empty-tip { color: #909399; font-size: 13px; padding-left: 14px; padding-bottom: 12px; }
.matrix-grid { border: 1px solid #e5e7eb; border-radius: 4px; overflow: hidden; }
.timeline-header { display: flex; height: 40px; background: #f9fafb; border-bottom: 1px solid #e5e7eb; }
.header-label { width: 120px; flex-shrink: 0; display: flex; align-items: center; justify-content: center; font-weight: 600; color: #606266; border-right: 1px solid #e5e7eb; }
.timeline-ticks { flex: 1; position: relative; }
.tick { position: absolute; top: 10px; font-size: 12px; color: #909399; transform: translateX(-50%); }
.court-row { display: flex; height: 50px; border-bottom: 1px solid #f0f0f0; }
.court-row:last-child { border-bottom: none; }
.court-name { width: 120px; flex-shrink: 0; display: flex; align-items: center; padding: 0 12px; font-size: 13px; color: #303133; border-right: 1px solid #e5e7eb; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; background: #fff; }
.slots-track { flex: 1; position: relative; background: #fff; }
.grid-line { position: absolute; top: 0; bottom: 0; width: 1px; background: #f5f7fa; transform: translateX(-50%); }
.res-block { position: absolute; top: 8px; bottom: 8px; border-radius: 2px; color: #fff; font-size: 12px; display: flex; align-items: center; justify-content: center; cursor: pointer; transition: transform 0.1s; overflow: hidden; z-index: 10; }
.res-block:hover { transform: scale(1.02); z-index: 11; }
.bg-warning { background: #E6A23C; }
.bg-success { background: #67C23A; }
.bg-occupied { background: #F56C6C; }

/* Detail Dialog */
.detail-content { padding: 0 10px; }
.detail-item { margin: 12px 0; display: flex; justify-content: space-between; align-items: center; font-size: 14px; }
.detail-item .label { color: #909399; }
.detail-item .value { color: #303133; font-weight: 500; }
</style>
