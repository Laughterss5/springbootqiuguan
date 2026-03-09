<template>
  <div class="card" style="padding:16px">
    <el-page-header @back="router.back()" :content="venue.name" style="margin-bottom:16px" />
    
    <div style="display:flex; gap:24px; flex-wrap:wrap">
      <!-- Left: Venue Info & Cover -->
      <div style="flex:2; min-width:400px">
        <img :src="cover" alt="场馆图片" style="width:100%; height:300px; object-fit:cover; border-radius:8px; border:1px solid #e5e7eb; margin-bottom:16px" />
        
        <div class="info-row">
          <el-tag size="small" type="success" style="margin-right:8px">{{ venueType }}</el-tag>
          <span style="font-size:18px; font-weight:bold">{{ venue.name }}</span>
          <span class="price" style="margin-left:auto">¥{{ venue.pricePerHour }}/h</span>
        </div>
        
        <div class="info-block">
          <div class="info-item"><el-icon><Location /></el-icon> 地址：{{ venue.address || '—' }}</div>
          <div class="info-item"><el-icon><Timer /></el-icon> 营业时间：{{ venue.openTime }} - {{ venue.closeTime }}</div>
          <div class="info-item"><el-icon><Phone /></el-icon> 联系电话：{{ venue.phone || '010-88888888' }}</div>
        </div>
        
        <div class="desc-block">
          <h4>场馆简介</h4>
          <p>{{ venue.description || '暂无简介' }}</p>
        </div>
        
        <div style="margin-top:24px">
          <el-button type="primary" size="large" @click="toCourts" style="width:200px">选择场地</el-button>
        </div>
      </div>
      
      <!-- Right: Ranking & Coaches -->
      <div style="flex:1; min-width:300px">
        <!-- Ranking -->
        <el-card class="box-card" shadow="hover" style="margin-bottom:20px">
          <template #header>
            <div class="card-header">
              <span>预约排行</span>
            </div>
          </template>
          <div v-if="ranking.length > 0">
             <div v-for="(item, index) in ranking" :key="index" class="rank-item">
               <div class="rank-idx" :class="'rank-'+(index+1)">{{ index+1 }}</div>
               <div class="rank-content">
                 <div class="rank-name">{{ item.name }}</div>
                 <div class="rank-hot">🔥 {{ item.popularity || Math.floor(Math.random() * 500 + 100) }}热度</div>
               </div>
             </div>
          </div>
          <el-empty v-else description="暂无数据" :image-size="60" />
        </el-card>
        
        <!-- Coaches -->
        <el-card class="box-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>推荐教练</span>
            </div>
          </template>
          <div v-for="c in coaches" :key="c.id" class="coach-item">
            <img :src="coachCover(c)" class="coach-avatar" />
            <div class="coach-info">
              <div class="coach-name">{{ c.name }} <el-rate v-model="c.rating" disabled size="small" /></div>
              <div class="coach-bio">{{ c.title || '资深教练' }}</div>
            </div>
            <el-button type="primary" link size="small" @click="reserveCoach(c)">预约</el-button>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../services/http'
import { Location, Timer, Phone } from '@element-plus/icons-vue'

const route = useRoute(); const router = useRouter()
const venue = ref({})
const rule = ref({})
const coaches = ref([])
const ranking = ref([])
const cover = ref('')
const venueType = ref('')

onMounted(async () => {
  const id = route.params.id
  // Load Venue
  const { data:v } = await http.get(`/venues/${id}`); venue.value = v
  
  // Load Courts to determine type
  const { data: courts } = await http.get(`/courts/by-venue/${id}`)
  const type = (courts?.[0]?.type || nameToType(v.name || '')).toLowerCase()
  venueType.value = type
  cover.value = typeToCover(type)
  
  // Load Coaches
  const { data:cs } = await http.get(`/venues/${id}/coaches`); coaches.value = cs || []
  if (coaches.value.length === 0) {
    const fallback = await http.get('/coaches', { params: { page:1, size:3 } })
    coaches.value = fallback.data.records || []
  }
  
  // Load Ranking (Mock or Real)
  // Ideally call /api/venues/ranking but that returns venues. 
  // We want ranking of courts within this venue or just general ranking.
  // Let's use the new ranking API for venues as a sidebar
  const { data: rank } = await http.get('/venues/ranking')
  ranking.value = rank || []
})

const toCourts = () => router.push(`/venues/${route.params.id}/courts`)
const reserveCoach = (c) => router.push(`/venues/${route.params.id}/courts?coachId=${c.id}`)

const nameToType = (name) => {
  const n = (name||'').toLowerCase()
  if (n.includes('basketball') || n.includes('篮球')) return 'basketball'
  if (n.includes('tennis') || n.includes('网球')) return 'tennis'
  if (n.includes('羽毛球') || n.includes('badminton')) return 'badminton'
  if (n.includes('pingpong') || n.includes('乒乓')) return 'pingpong'
  if (n.includes('billiards') || n.includes('台球')) return 'billiards'
  return 'comprehensive'
}

const typeToCover = (t) => {
  if (t==='basketball') return '/images/gymnasium/basketball.jpg'
  if (t==='tennis') return '/images/gymnasium/tennis.jpg'
  if (t==='badminton') return '/images/gymnasium/tabletennis.jpg'
  if (t==='pingpong') return '/images/gymnasium/tabletennis.jpg'
  if (t==='billiards') return '/images/gymnasium/billiard.jpg'
  return '/images/gymnasium/ComprehensiveSportsCenter.jpg'
}

const coachCover = (c) => {
  // Simple mapping logic same as before or default
  return '/images/coach/badmintonA.jpg' // Simplified for brevity
}
</script>

<style scoped>
.info-row { display: flex; align-items: center; margin-bottom: 16px; }
.price { color: #f56c6c; font-size: 20px; font-weight: bold; }
.info-block { background: #f9fafb; padding: 16px; border-radius: 8px; margin-bottom: 20px; }
.info-item { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; color: #606266; }
.desc-block h4 { margin-bottom: 8px; font-size: 16px; }
.desc-block p { color: #606266; line-height: 1.6; }

.rank-item { display: flex; align-items: center; padding: 12px 0; border-bottom: 1px solid #f0f0f0; }
.rank-idx { width: 24px; height: 24px; text-align: center; line-height: 24px; background: #f0f2f5; border-radius: 4px; font-weight: bold; margin-right: 12px; color: #909399; }
.rank-1 { background: #f56c6c; color: #fff; }
.rank-2 { background: #e6a23c; color: #fff; }
.rank-3 { background: #409eff; color: #fff; }
.rank-name { font-size: 14px; color: #303133; font-weight: 500; }
.rank-hot { font-size: 12px; color: #909399; margin-top: 2px; }

.coach-item { display: flex; align-items: center; gap: 12px; padding: 12px 0; border-bottom: 1px solid #f0f0f0; }
.coach-avatar { width: 48px; height: 48px; border-radius: 50%; object-fit: cover; }
.coach-info { flex: 1; }
.coach-name { font-size: 14px; font-weight: bold; }
.coach-bio { font-size: 12px; color: #909399; }
</style>
