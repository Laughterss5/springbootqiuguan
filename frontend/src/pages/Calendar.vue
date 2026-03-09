<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>预约日历</b></div>
    <div style="display:flex; gap:12px; align-items:center; margin-bottom:12px">
      <el-date-picker v-model="start" type="date" placeholder="开始日期" />
      <el-select v-model="days" style="width:160px"><el-option :value="7" label="未来7天" /><el-option :value="14" label="未来14天" /></el-select>
      <el-button type="primary" @click="load" round>刷新</el-button>
    </div>
    <div class="grid">
      <el-card v-for="d in dataList" :key="d.date" class="card" shadow="hover" :style="{ borderColor: color(d.status) }">
        <div class="card-head"><b>{{ d.date }}</b><el-tag :type="tagType(d.status)">{{ label(d.status) }}</el-tag></div>
        <div style="margin-top:8px">
          <el-button size="small" type="primary" @click="toSlots(d.date)" round>选时段</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>
<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../services/http'
const route = useRoute(); const router = useRouter()
const days = ref(14)
const start = ref(new Date())
const dataList = ref([])
const load = async () => {
  const { data } = await http.get(`/timeslots/calendar/${route.params.id}`, { params: { days: days.value }})
  const today = new Date(start.value)
  const list = []
  Object.entries(data).forEach(([date,status]) => list.push({ date, status }))
  dataList.value = list
}
load()
const color = (s) => s==='AVAILABLE'?'#52c41a':s==='FULL'?'#f5222d':'#d9d9d9'
const tagType = (s) => s==='AVAILABLE'?'success':s==='FULL'?'danger':'info'
const label = (s) => s==='AVAILABLE'?'可预约':s==='FULL'?'已约满':'不可约'
const toSlots = (date) => router.push(`/courts/${route.params.id}/slots`)
</script>
