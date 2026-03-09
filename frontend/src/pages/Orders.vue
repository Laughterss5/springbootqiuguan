<template>
  <el-card class="card">
    <template #header><b>我的预约中心</b></template>
    <el-tabs v-model="tab">
      <el-tab-pane label="待支付" name="PENDING_PAYMENT" />
      <el-tab-pane label="已预约" name="SCHEDULED" />
      <el-tab-pane label="进行中" name="ONGOING" />
      <el-tab-pane label="已完成" name="COMPLETED" />
      <el-tab-pane label="已取消/过期" name="CANCELLED" />
    </el-tabs>
    <el-table :data="filtered" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="场馆信息" min-width="200">
        <template #default="{ row }">
          <div style="font-weight:bold">{{ row.venueName }}</div>
          <div style="font-size:12px; color:#666">{{ row.courtName }}</div>
          <div style="font-size:12px; color:#999">{{ row.address }}</div>
        </template>
      </el-table-column>
      <el-table-column label="预约时间" width="180">
        <template #default="{ row }">
          <div>{{ row.date }}</div>
          <div style="color:#409eff">{{ row.startTime }} - {{ row.endTime }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="100">
        <template #default="{ row }">¥{{ row.amount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="tag(row.status)">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button v-if="row.status==='PENDING_PAYMENT'" type="primary" size="small" @click="pay(row)" round>支付</el-button>
          <el-button v-if="row.status==='PENDING_PAYMENT' || row.status==='SCHEDULED'" size="small" @click="cancel(row)" round>取消</el-button>
          <el-button v-if="row.status==='PAID' || row.status==='SCHEDULED'" size="small" @click="openReschedule(row)" round>改签</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="show" title="改签" width="520px" :append-to-body="true">
      <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
        <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" :clearable="false" />
        <el-button type="primary" @click="loadSlots" round>查时段</el-button>
      </div>
      <el-table :data="slots" height="300" stripe>
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="startTime" label="开始" width="120" />
        <el-table-column prop="endTime" label="结束" width="120" />
        <el-table-column prop="price" label="价格" width="120" />
        <el-table-column label="选择" width="120">
          <template #default="{ row }"><el-button size="small" @click="rescheduleTo(row.id)" round>改签到此</el-button></template>
        </el-table-column>
      </el-table>
      <template #footer><el-button @click="show=false">关闭</el-button></template>
    </el-dialog>
  </el-card>
</template>
<script setup>
import { ref, onMounted, computed } from 'vue'
import { myReservations } from '../services/reservations'
import http from '../services/http'
import { ElMessage } from 'element-plus'
const orders = ref([])
const tab = ref('PENDING_PAYMENT')
const filtered = computed(() => orders.value.filter(o => {
  if (tab.value === 'CANCELLED') return o.status === 'CANCELLED' || o.status === 'EXPIRED'
  if (tab.value === 'SCHEDULED') return o.status === 'SCHEDULED' || o.status === 'PAID'
  return o.status === tab.value
}))
const loadOrders = async () => { const { data } = await myReservations(); orders.value = data }
onMounted(loadOrders)
const tag = (s) => s==='PENDING_PAYMENT'?'warning':s==='SCHEDULED'?'info':s==='ONGOING'?'success':s==='COMPLETED'?'success':'info'
const pay = async (row) => { 
  try {
    await http.post(`/reservations/${row.id}/pay`)
    ElMessage.success('支付成功')
    const { data } = await myReservations()
    orders.value = data
    // Update balance in user bar
    window.dispatchEvent(new CustomEvent('balance-updated'))
  } catch (e) {
    const msg = e.response?.data?.message || '支付失败，请检查余额'
    ElMessage.error(msg)
  }
}
const cancel = async (row) => { await http.post(`/reservations/${row.id}/cancel`); ElMessage.success('已取消'); const { data } = await myReservations(); orders.value = data }
const show = ref(false)
const date = ref(new Date().toISOString().slice(0,10))
const slots = ref([])
let current = null
const openReschedule = async (row) => { current = row; show.value=true; date.value = new Date().toISOString().slice(0,10); slots.value=[] }
const loadSlots = async () => { 
  if (!current || !current.timeslotId) return
  const { data:ts } = await http.get(`/timeslots/${current.timeslotId}`)
  const { data } = await http.get(`/timeslots/available/${ts.courtId}`, { params: { date: date.value }})
  slots.value = data 
}
const rescheduleTo = async (newId) => { await http.post(`/reservations/${current.id}/reschedule`, null, { params: { newTimeslotId: newId }}); ElMessage.success('改签成功'); show.value=false; const { data } = await myReservations(); orders.value = data }
</script>
