<template>
  <div class="card" style="padding:16px; margin-bottom:12px">
    <div class="card-head" style="margin-bottom:12px"><b>筛选</b></div>
    <div style="display:flex; gap:12px; flex-wrap:wrap">
      <el-input v-model="q" placeholder="按名称/地址搜索" clearable style="width:260px" />
      <el-select v-model="type" placeholder="项目类型" clearable style="width:160px">
        <el-option label="全部" value="" />
        <el-option label="Badminton" value="badminton" />
        <el-option label="Basketball" value="basketball" />
        <el-option label="Tennis" value="tennis" />
      </el-select>
      <div style="display:flex; align-items:center; gap:8px">
        <span>最高价格</span>
        <el-slider v-model="price" :min="50" :max="200" :step="10" style="width:200px" />
        <el-button type="primary" @click="apply" round>应用</el-button>
        <el-button @click="reset" round>重置</el-button>
      </div>
    </div>
  </div>
  <div class="grid">
    <el-card v-for="v in filtered" :key="v.id" class="card" shadow="hover">
      <template #header>
        <div class="card-head"><b>{{ v.name }}</b><span class="price">¥{{ v.pricePerHour }}/h</span></div>
      </template>
      <img :src="cover(v)" alt="场馆图片" style="width:100%; height:150px; object-fit:cover; border-radius:8px; border:1px solid #e5e7eb; margin-bottom:8px" />
      <div style="color:#a1a1aa">地址：{{ v.address || '—' }}</div>
      <div style="margin-top:8px; display:flex; gap:8px; align-items:center">
        <el-icon><Timer /></el-icon> {{ v.openTime }} - {{ v.closeTime }}
      </div>
      <div style="margin-top:16px; display:flex; gap:12px; align-items:center">
        <el-button type="primary" @click="toDetail(v.id)" style="flex:1">查看详情</el-button>
        <el-button type="primary" plain @click="toCourts(v.id)" style="flex:1">选择场地</el-button>
      </div>
      <div style="margin-top:12px; text-align:center">
        <el-link type="info" :underline="false" @click="toReviews(v.id)" style="font-size:12px">查看用户评价 ></el-link>
      </div>
    </el-card>
  </div>
  <el-card class="card" style="margin-top:16px">
    <template #header><div class="card-head"><b>推荐教练</b></div></template>
    <div class="grid">
      <el-card v-for="c in coaches" :key="c.id" class="card" shadow="hover">
        <template #header><div class="card-head"><b>{{ c.name }}</b><span style="color:#a1a1aa">评分：{{ c.rating||0 }}</span></div></template>
        <div style="color:#6b7280">{{ c.bio||'—' }}</div>
        <div style="margin-top:8px"><el-button size="small" @click="toCoach(c.id)" round>预约教练</el-button></div>
      </el-card>
    </div>
  </el-card>
  <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="(p:number)=>{page.value=p; load()}" style="margin-top:16px" />
</template>
<script setup>
import { ref, onMounted, computed } from 'vue'
import { listVenues } from '../services/venues'
import { useRouter, useRoute } from 'vue-router'
import http from '../services/http'
const venues = ref([])
const coaches = ref([])
const route = useRoute()
const filtered = computed(() => venues.value.filter(v => {
  const matchQ = q.value ? (v.name?.toLowerCase().includes(q.value.toLowerCase()) || v.address?.toLowerCase().includes(q.value.toLowerCase())) : true
  const matchType = type.value ? nameToType(v.name) === type.value : true
  const matchPrice = v.pricePerHour ? Number(v.pricePerHour) <= price.value : true
  return matchQ && matchType && matchPrice
}))
const router = useRouter()
const page = ref(1)
const size = ref(9)
const total = ref(0)
const load = async () => {
  // Sync from route if empty
  if (!q.value && route.query.q) q.value = route.query.q
  if (!type.value && route.query.type) type.value = route.query.type

  const params = { page: page.value, size: size.value, q: q.value, maxPrice: price.value }
  const { data } = await listVenues(params)
  venues.value = data.records
  total.value = data.total
  const cs = await http.get('/coaches', { params: { page:1, size:6 } })
  coaches.value = cs.data.records || []
}
onMounted(load)
// Watch route changes to reload
import { watch } from 'vue'
watch(() => route.query, () => {
  q.value = route.query.q || ''
  type.value = route.query.type || ''
  load()
})

const toDetail = (id) => router.push(`/venues/${id}`)
const toCourts = (id) => router.push(`/venues/${id}/courts`)
const toReviews = (id) => router.push(`/venues/${id}/reviews`)
const toCoach = (id) => router.push(`/api/coaches/${id}`)
const q = ref('')
const type = ref('')
const price = ref(200)
const apply = () => { page.value = 1; load() }
const reset = () => { q.value=''; type.value=''; price.value=200; router.push({query:{}}) }
const nameToType = (name) => {
  const n = (name||'').toLowerCase()
  if (n.includes('badminton') || n.includes('羽毛球')) return 'badminton'
  if (n.includes('basketball') || n.includes('篮球')) return 'basketball'
  if (n.includes('tennis') || n.includes('网球')) return 'tennis'
  if (n.includes('swim') || n.includes('游泳')) return 'swim'
  if (n.includes('football') || n.includes('soccer') || n.includes('足球')) return 'football'
  if (n.includes('pingpong') || n.includes('table tennis') || n.includes('乒乓')) return 'pingpong'
  if (n.includes('billiards') || n.includes('pool') || n.includes('台球')) return 'billiards'
  return ''
}
const cover = (v) => {
  const n = (v.name || '').toLowerCase()
  if (n.includes('社区') || n.includes('community')) return '/images/gymnasium/CommunityFitness.jpg'
  if (n.includes('综合') || n.includes('comprehensive')) return '/images/gymnasium/ComprehensiveSportsCenter.jpg'
  
  const t = nameToType(v.name)
  if (t==='basketball') return '/images/gymnasium/basketball.jpg'
  if (t==='tennis') return '/images/gymnasium/tennis.jpg'
  if (t==='badminton') return '/images/gymnasium/tabletennis.jpg' // Assuming this is correct based on previous context
  if (t==='swim') return '/images/gymnasium/swimming.jpg'
  if (t==='football') return '/images/gymnasium/football.jpg'
  if (t==='pingpong') return '/images/gymnasium/tabletennis.jpg'
  if (t==='billiards') return '/images/gymnasium/billiard.jpg'
  return '/images/gymnasium/ComprehensiveSportsCenter.jpg'
}
</script>
