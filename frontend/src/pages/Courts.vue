<template>
  <div class="grid">
    <el-card v-for="c in courts" :key="c.id" class="card" shadow="hover">
      <template #header>
        <div class="card-head"><b>{{ c.name }}</b><el-tag size="small" type="success">{{ c.type }}</el-tag></div>
      </template>
      <img :src="cover(c)" style="width:100%; height:150px; object-fit:cover; border-radius:8px" />
      <div style="color:#a1a1aa; margin-top:8px">场馆ID：{{ c.venueId }}</div>
      <div style="margin-top:12px">
        <el-button type="success" size="small" @click="toSlots(c.id)" round>查看时段</el-button>
        <el-button size="small" @click="toCalendar(c.id)" round style="margin-left:8px">查看日历</el-button>
      </div>
    </el-card>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { listCourts } from '../services/venues'
import { useRoute, useRouter } from 'vue-router'
const route = useRoute(); const router = useRouter()
const courts = ref([])
onMounted(async () => { const { data } = await listCourts(Number(route.params.id)); courts.value = data })
const toSlots = (id) => {
  const coachId = route.query.coachId
  router.push(coachId ? `/courts/${id}/slots?coachId=${coachId}` : `/courts/${id}/slots`)
}
const toCalendar = (id) => router.push(`/courts/${id}/calendar`)
const cover = (c) => {
  const type = (c.type || '').toLowerCase()
  const suffix = (c.id % 2 === 0) ? 'B.jpg' : 'A.jpg'
  if (type.includes('badminton') || type.includes('羽毛球')) return `/images/detail/badminton${suffix}`
  if (type.includes('basketball') || type.includes('篮球')) return `/images/detail/basketball${suffix}`
  if (type.includes('tennis') || type.includes('网球')) return `/images/detail/tennis${suffix}`
  return `/images/detail/comprehension${suffix}`
}
</script>
