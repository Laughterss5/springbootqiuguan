<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>预约管理中心</b></div>
    
    <el-tabs v-model="activeTab" class="res-tabs">
      <!-- 列表模式 -->
      <el-tab-pane label="订单列表" name="list">
        <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
          <el-select v-model="status" placeholder="状态" clearable style="width:160px">
            <el-option label="全部" value="" />
            <el-option label="待支付" value="PENDING_PAYMENT" />
            <el-option label="已支付" value="PAID" />
            <el-option label="已审批" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已过期" value="EXPIRED" />
          </el-select>
          <el-input v-model.number="userId" placeholder="用户ID" style="width:160px" />
          <el-button type="primary" @click="onSearch" round>搜索</el-button>
        </div>
        <el-table :data="list" stripe border>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="userId" label="用户ID" width="100" />
          <el-table-column prop="amount" label="金额" width="100">
             <template #default="{row}">¥{{row.amount}}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="120">
             <template #default="{row}">
               <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
             </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" width="180" />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button size="small" type="success" :disabled="row.status!=='PENDING_PAYMENT'" @click="approve(row)">审批</el-button>
              <el-button size="small" type="danger" :disabled="row.status!=='PENDING_PAYMENT'" @click="reject(row)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="onPage" style="margin-top:12px" />
      </el-tab-pane>
      
      <!-- 排期视图 -->
      <el-tab-pane label="场地排期视图" name="matrix">
        <div style="margin-bottom:20px; display:flex; gap:12px; align-items:center; background:#f5f7fa; padding:12px; border-radius:8px">
           <span style="font-weight:bold; color:#606266">查看日期：</span>
           <el-date-picker v-model="matrixDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" :clearable="false" @change="loadMatrix" style="width:160px" />
           <el-button type="primary" @click="loadMatrix">刷新视图</el-button>
           
           <div style="margin-left:auto; display:flex; gap:16px; font-size:12px; color:#606266">
             <div style="display:flex; align-items:center"><div style="width:12px; height:12px; background:#e5e7eb; margin-right:6px; border-radius:2px"></div> 空闲</div>
             <div style="display:flex; align-items:center"><div style="width:12px; height:12px; background:#67C23A; margin-right:6px; border-radius:2px"></div> 已支付/审批</div>
             <div style="display:flex; align-items:center"><div style="width:12px; height:12px; background:#E6A23C; margin-right:6px; border-radius:2px"></div> 待支付</div>
             <div style="display:flex; align-items:center"><div style="width:12px; height:12px; background:#F56C6C; margin-right:6px; border-radius:2px"></div> 已占用</div>
           </div>
        </div>
        
        <div v-loading="loadingMatrix" style="min-height:300px">
          <div v-for="v in venues" :key="v.id" style="margin-bottom:32px">
            <div style="font-weight:700; font-size:16px; margin-bottom:12px; border-left:4px solid #409EFF; padding-left:10px; color:#303133">
              {{ v.name }}
            </div>
            
            <div v-if="!v.courts || v.courts.length===0" style="color:#909399; font-size:13px; padding-left:14px; padding-bottom:12px">暂无场地数据</div>
            
            <div v-else class="matrix-container">
               <!-- Timeline Header -->
               <div class="timeline-header">
                 <div class="header-label">场地</div>
                 <div class="timeline-ticks">
                   <div v-for="h in hours" :key="h" class="tick" :style="{left: ((h-8)/14*100) + '%'}">{{ h }}:00</div>
                 </div>
               </div>
               
               <!-- Rows -->
               <div v-for="c in v.courts" :key="c.id" class="court-row">
                 <div class="court-name" :title="c.name">{{ c.name }}</div>
                 <div class="slots-track">
                    <!-- Grid lines -->
                    <div v-for="h in hours" :key="'line-'+h" class="grid-line" :style="{left: ((h-8)/14*100) + '%'}"></div>
                    
                    <!-- Reservations -->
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
    
    <!-- 详情弹窗 -->
    <el-dialog v-model="resDialog.visible" title="预约详情" width="400px" align-center>
       <div v-if="resDialog.data" style="padding:0 10px">
         <div style="margin-bottom:12px; font-size:15px; font-weight:600; color:#303133">订单信息</div>
         <p style="margin:8px 0; display:flex; justify-content:space-between"><span style="color:#909399">订单ID：</span><span>{{ resDialog.data.id }}</span></p>
         <p style="margin:8px 0; display:flex; justify-content:space-between"><span style="color:#909399">用户ID：</span><span>{{ resDialog.data.userId }}</span></p>
         <p style="margin:8px 0; display:flex; justify-content:space-between"><span style="color:#909399">状态：</span><el-tag size="small" :type="statusType(resDialog.data.status)">{{ statusText(resDialog.data.status) }}</el-tag></p>
         <p style="margin:8px 0; display:flex; justify-content:space-between"><span style="color:#909399">时间段：</span><span>{{ resDialog.data.startTime }} - {{ resDialog.data.endTime }}</span></p>
         
         <div style="margin-top:24px; text-align:right; border-top:1px solid #f0f0f0; padding-top:16px">
           <el-button v-if="resDialog.data.status==='PENDING_PAYMENT'" type="success" @click="approve(resDialog.data)">通过审批</el-button>
           <el-button v-if="resDialog.data.status==='PENDING_PAYMENT'" type="danger" @click="reject(resDialog.data)">拒绝订单</el-button>
           <el-button @click="resDialog.visible=false">关闭</el-button>
         </div>
       </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import http from '../../services/http'
import { listVenues, listCourts } from '../../services/venues'
import { ElMessage } from 'element-plus'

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
    // 1. Load venues structure (if not loaded)
    if (venues.value.length === 0) {
       const vRes = await listVenues({ page:1, size:100 }) // Load all venues
       const vs = vRes.data.records || []
       // Load courts for each venue
       for (let v of vs) {
         const cRes = await listCourts(v.id)
         v.courts = cRes.data || []
       }
       venues.value = vs
    }
    
    // 2. Load reservations for date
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
  await http.post(`/admin/reservations/${row.id}/reject`)
  ElMessage.success('已拒绝')
  resDialog.value.visible = false
  loadList()
  loadMatrix()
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
  // Convert HH:mm:ss to float hours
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
.res-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
}
.matrix-container {
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  background: #fff;
  overflow: hidden;
}
.timeline-header {
  display: flex;
  height: 40px;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}
.header-label {
  width: 120px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  color: #606266;
  border-right: 1px solid #e5e7eb;
}
.timeline-ticks {
  flex: 1;
  position: relative;
}
.tick {
  position: absolute;
  top: 10px;
  font-size: 12px;
  color: #909399;
  transform: translateX(-50%);
}
.court-row {
  display: flex;
  height: 50px;
  border-bottom: 1px solid #f0f0f0;
}
.court-row:last-child {
  border-bottom: none;
}
.court-name {
  width: 120px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  padding: 0 12px;
  font-size: 13px;
  color: #303133;
  border-right: 1px solid #e5e7eb;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  background: #fff;
}
.slots-track {
  flex: 1;
  position: relative;
  background: #fff;
}
.grid-line {
  position: absolute;
  top: 0; bottom: 0;
  width: 1px;
  background: #f5f7fa;
  transform: translateX(-50%);
}
.res-block {
  position: absolute;
  top: 8px; bottom: 8px;
  border-radius: 4px;
  color: #fff;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  transition: transform 0.1s;
  overflow: hidden;
  z-index: 10;
}
.res-block:hover {
  transform: scale(1.02);
  z-index: 11;
}
.bg-warning { background: linear-gradient(135deg, #e6a23c, #f3d19e); }
.bg-success { background: linear-gradient(135deg, #67c23a, #95d475); }
.bg-occupied { background: linear-gradient(135deg, #f56c6c, #fab6b6); }
</style>
