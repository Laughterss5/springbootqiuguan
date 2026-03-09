<template>
  <div class="container">
    <div class="header">
      <h2>找教练</h2>
      <div style="color:#666">专业的教练团队，为您提供个性化指导</div>
    </div>

    <div class="grid">
      <el-card v-for="c in coaches" :key="c.id" class="card" shadow="hover">
        <template #header>
          <div class="card-head">
            <div style="display:flex; align-items:center; gap:12px">
              <img :src="coachCover(c)" alt="教练头像" style="width:60px; height:60px; object-fit:cover; border-radius:8px; border:1px solid #e5e7eb" />
              <div>
                <div style="font-size:16px; font-weight:bold">{{ c.name }}</div>
                <div style="color:#ff9900; font-size:13px; margin-top:4px">
                  <el-icon><StarFilled /></el-icon> {{ c.rating||5.0 }}
                </div>
              </div>
            </div>
          </div>
        </template>
        <div style="color:#6b7280; font-size:14px; min-height:40px; margin-bottom:12px">
          {{ c.bio || '暂无简介' }}
        </div>
        <div style="text-align:right">
          <el-button type="primary" round @click="openReserve(c)">预约教练</el-button>
        </div>
      </el-card>
    </div>

    <el-pagination 
      background 
      layout="prev, pager, next" 
      :total="total" 
      :page-size="size" 
      @current-change="onPageChange"
      style="margin-top:24px; justify-content:center"
    />

    <el-dialog v-model="showDialog" title="选择预约场馆" width="500px">
      <div v-if="loadingVenues" style="text-align:center; padding:20px"><el-spinner /></div>
      <div v-else-if="coachVenues.length === 0" style="text-align:center; color:#999; padding:20px">
        该教练暂无关联场馆，请联系管理员
      </div>
      <div v-else class="venue-list">
        <div 
          v-for="v in coachVenues" 
          :key="v.id" 
          class="venue-item"
          @click="selectVenue(v)"
        >
          <div style="font-weight:bold">{{ v.name }}</div>
          <div style="font-size:12px; color:#666">{{ v.address }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import http from '../services/http'
import { StarFilled } from '@element-plus/icons-vue'

const router = useRouter()
const coaches = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(12)

const showDialog = ref(false)
const loadingVenues = ref(false)
const coachVenues = ref([])
const selectedCoach = ref(null)

const load = async () => {
  try {
    const { data } = await http.get('/coaches', { params: { page: page.value, size: size.value } })
    coaches.value = data.records
    total.value = data.total
  } catch (e) {}
}

const onPageChange = (p) => {
  page.value = p
  load()
}

onMounted(load)

const openReserve = async (c) => {
  selectedCoach.value = c
  showDialog.value = true
  loadingVenues.value = true
  coachVenues.value = []
  try {
    const { data } = await http.get(`/coaches/${c.id}/venues`)
    coachVenues.value = data
    // If only one venue, maybe auto-redirect? 
    // Let's keep it manual for clarity unless requested.
  } catch (e) {
    // Fallback: if api fails (e.g. backend not restarted), maybe fetch all venues?
    // For now assume backend works.
  } finally {
    loadingVenues.value = false
  }
}

const selectVenue = (v) => {
  router.push(`/venues/${v.id}/courts?coachId=${selectedCoach.value.id}`)
}

const coachCover = (c) => {
  if (c.avatar) return c.avatar
  
  const text = (c.name + (c.bio || '')).toLowerCase()
  const idxA = (c.id||0) % 2 === 0

  if (text.includes('李教练') || text.includes('羽毛球') || text.includes('badminton')) 
    return idxA ? '/images/coach/badmintonA.jpg' : '/images/coach/badminton2.jpg'
  
  if (text.includes('王教练') || text.includes('篮球') || text.includes('basketball')) 
    return idxA ? '/images/coach/basketballA.jpg' : '/images/coach/basketballB.jpg'
  
  if (text.includes('张教练') || text.includes('网球') || text.includes('tennis')) 
    return idxA ? '/images/coach/tennisA.jpg' : '/images/coach/tennisB.jpg'

  if (text.includes('赵教练') || text.includes('社区') || text.includes('community')) 
    return idxA ? '/images/coach/communityA.jpg' : '/images/coach/communityB.jpg'

  if (text.includes('刘教练') || text.includes('综合') || text.includes('comprehensive')) 
    return idxA ? '/images/coach/ComprehensiveA.jpg' : '/images/coach/ComprehensiveB.jpg'

  if (text.includes('football') || text.includes('足球')) 
    return idxA ? '/images/coach/football.jpg' : '/images/coach/football2.jpg'

  return idxA ? '/images/coach/ComprehensiveA.jpg' : '/images/coach/ComprehensiveB.jpg'
}
</script>

<style scoped>
.container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}
.header {
  margin-bottom: 24px;
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}
.venue-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.venue-item {
  padding: 12px;
  border: 1px solid #eee;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.venue-item:hover {
  background: #f5f7fa;
  border-color: #409eff;
}
</style>
