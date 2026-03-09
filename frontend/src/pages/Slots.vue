<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:16px; display:flex; justify-content:space-between; align-items:center">
      <b>可预约时段</b>
      <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" @change="load" :clearable="false" style="width:160px" />
    </div>
    
    <el-table :data="slots" stripe v-loading="loadingData">
      <el-table-column prop="date" label="日期" width="120" />
      <el-table-column prop="startTime" label="开始时间" width="120" />
      <el-table-column prop="endTime" label="结束时间" width="120" />
      <el-table-column prop="price" label="价格" width="100">
         <template #default="{row}">¥{{row.price}}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="200">
        <template #default="{ row }">
          <div style="display:flex; align-items:center; gap:8px">
            <el-select v-model="selected[row.id]" placeholder="选择教练（可选）" style="width:160px" clearable>
              <el-option v-for="c in coaches" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <el-button type="primary" size="small" @click="openBook(row)" round>预约</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="我要预约" width="500px" destroy-on-close>
      <el-form :model="form" label-width="80px" label-position="left">
        <el-form-item label="开始时间">
           <el-input :value="date + ' ' + currentSlot?.startTime" disabled />
        </el-form-item>
        <el-form-item label="结束时间">
           <el-input :value="date + ' ' + currentSlot?.endTime" disabled />
        </el-form-item>
        <el-form-item label="客户姓名" required>
           <el-input v-model="form.customerName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="联系电话" required>
           <el-input v-model="form.customerPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="预约内容">
           <el-input v-model="form.note" type="textarea" :rows="3" placeholder="请输入预约内容/备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmBook" :loading="submitting">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { listAvailable } from '../services/timeslots'
import { createReservation } from '../services/reservations'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../services/http'

const route = useRoute(); const router = useRouter()
const date = ref(new Date().toISOString().slice(0,10))
const slots = ref([])
const coaches = ref([])
const selected = reactive({})
const loadingData = ref(false)

const dialogVisible = ref(false)
const submitting = ref(false)
const currentSlot = ref(null)
const form = reactive({ customerName: '', customerPhone: '', note: '' })

const load = async () => {
  loadingData.value = true
  try {
    const { data } = await listAvailable(Number(route.params.id), date.value); slots.value = data
    const courtId = Number(route.params.id)
    const { data: court } = await http.get(`/courts/${courtId}`)
    const venueId = court?.venueId || null
    if (venueId) {
      const cs = await http.get(`/venues/${venueId}/coaches`)
      coaches.value = cs.data || []
      if (!coaches.value || coaches.value.length === 0) {
        const fallback = await http.get('/coaches', { params: { page: 1, size: 5 } })
        coaches.value = fallback.data.records || []
      }
    } else {
      const fallback = await http.get('/coaches', { params: { page: 1, size: 5 } })
      coaches.value = fallback.data.records || []
    }
    // Auto-select coach if passed in query
    const targetCoachId = Number(route.query.coachId)
    if (targetCoachId && coaches.value.find(c => c.id === targetCoachId)) {
      slots.value.forEach(s => selected[s.id] = targetCoachId)
    }
  } catch (e) {
    coaches.value = []
  } finally {
    loadingData.value = false
  }
}

onMounted(load)

const openBook = (row) => {
  currentSlot.value = row
  // Pre-fill user info if available (mock)
  form.customerName = '宋小诸' // Mock default
  form.customerPhone = ''
  form.note = ''
  dialogVisible.value = true
}

const confirmBook = async () => {
  if (!form.customerName || !form.customerPhone) {
     ElMessage.warning('请填写姓名和电话')
     return
  }
  submitting.value = true
  try {
    const payload = {
       timeslotId: currentSlot.value.id,
       customerName: form.customerName,
       customerPhone: form.customerPhone,
       note: form.note
    }
    const { data:res } = await createReservation(payload)
    if (!res || !res.id) throw new Error('预约创建失败')
    
    // Coach booking
    const coachId = selected[currentSlot.value.id]
    if (coachId) {
      const startAt = `${date.value}T${currentSlot.value.startTime}`
      try {
        await http.post(`/coaches/${coachId}/appointments`, { startTime: startAt, note: '通过场馆预约', status:'PENDING' })
      } catch (e2) {
        ElMessage.warning('已创建场馆预约，但教练预约失败')
      }
    }
    
    ElMessage.success('已提交预约，待支付/审批')
    dialogVisible.value = false
    await load()
    router.push('/orders')
  } catch (e) {
    const msg = e?.response?.data?.message || '预约失败，请稍后重试'
    ElMessage.error(msg)
  } finally {
    submitting.value = false
  }
}
</script>
