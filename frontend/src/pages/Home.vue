<template>
  <div class="home-container">
    <!-- Hero Banner (Aurora Style) -->
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="animate-up">智慧场馆 · 一键锁定</h1>
        <p class="animate-up delay-1">INTELLIGENT VENUE RESERVATION SYSTEM</p>
        
        <!-- Voice Search Box -->
        <div class="search-box animate-up delay-2">
          <input 
            v-model="searchText" 
            type="text" 
            placeholder="试试语音搜索：“明天下午三点羽毛球”" 
            @keyup.enter="performSearch"
          />
          <div class="voice-btn" @click="startVoice" :class="{ 'listening': isListening }">
            <el-icon v-if="!isListening"><Microphone /></el-icon>
            <div v-else class="wave-anim">
              <span></span><span></span><span></span>
            </div>
          </div>
          <div class="search-btn" @click="performSearch">
            <el-icon><Search /></el-icon>
          </div>
        </div>
        
        <!-- Quick Tags -->
        <div class="quick-tags animate-up delay-3">
          <span @click="fillSearch('今晚篮球')">🔥 今晚篮球</span>
          <span @click="fillSearch('周末网球')">🎾 周末网球</span>
          <span @click="fillSearch('游泳馆')">🏊 游泳馆</span>
        </div>
      </div>
    </div>

    <!-- Category Nav (Circle Icons) -->
    <div class="category-section">
      <div class="cat-item" @click="toCategory('badminton')">
        <div class="cat-icon bg-pink"><el-icon><Trophy /></el-icon></div>
        <span>羽毛球</span>
      </div>
      <div class="cat-item" @click="toCategory('basketball')">
        <div class="cat-icon bg-orange"><el-icon><Basketball /></el-icon></div>
        <span>篮球</span>
      </div>
      <div class="cat-item" @click="toCategory('tennis')">
        <div class="cat-icon bg-green"><el-icon><Baseball /></el-icon></div>
        <span>网球</span>
      </div>
      <div class="cat-item" @click="toCategory('pingpong')">
        <div class="cat-icon bg-blue"><el-icon><Trophy /></el-icon></div>
        <span>乒乓球</span>
      </div>
      <div class="cat-item" @click="toCategory('billiards')">
        <div class="cat-icon bg-purple"><el-icon><Monitor /></el-icon></div> <!-- Using Monitor as placeholder for Billiards/Table -->
        <span>台球</span>
      </div>
      <div class="cat-item" @click="toCategory('football')">
        <div class="cat-icon bg-purple"><el-icon><Football /></el-icon></div>
        <span>足球</span>
      </div>
      <div class="cat-item" @click="toCoaches">
        <div class="cat-icon bg-cyan"><el-icon><User /></el-icon></div>
        <span>找教练</span>
      </div>
      <div class="cat-item" @click="toVenues">
        <div class="cat-icon bg-yellow"><el-icon><Search /></el-icon></div>
        <span>全部场馆</span>
      </div>
    </div>

    <!-- 解决痛点 (Value Prop) -->
    <div class="section-container">
      <div class="section-header">
        <div class="title-line"></div>
        <h2>核心功能 · 解决痛点</h2>
        <p>为您提供极致的运动体验，告别传统预约烦恼</p>
      </div>
      <div class="features-grid">
        <div class="feature-card">
          <div class="f-icon"><el-icon><Timer /></el-icon></div>
          <div class="f-text">
            <h3>实时空闲可视化</h3>
            <p>拒绝电话排队，场地状态一目了然</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="f-icon"><el-icon><Lock /></el-icon></div>
          <div class="f-text">
            <h3>智能防冲突锁</h3>
            <p>毫秒级并发控制，100%杜绝重单</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="f-icon"><el-icon><Bell /></el-icon></div>
          <div class="f-text">
            <h3>到时自动提醒</h3>
            <p>运动前智能推送，不再错过场次</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 精品推荐 (Venues) -->
    <div class="section-container bg-gray">
      <div class="section-header-left">
        <div class="left-decor"></div>
        <h2>精品场馆推荐</h2>
        <div class="more-link" @click="toVenues">更多 ></div>
      </div>
      <div class="venue-grid">
        <div v-for="v in venues" :key="v.id" class="venue-card" @click="toDetail(v.id)">
          <div class="v-img">
            <img :src="cover(v)" />
            <div class="v-tag">{{ v.pricePerHour }}元/h</div>
          </div>
          <div class="v-info">
            <h3>{{ v.name }}</h3>
            <div class="v-row"><el-icon><Location /></el-icon> {{ v.address }}</div>
            <div class="v-row"><el-icon><Clock /></el-icon> {{ v.openTime }}-{{ v.closeTime }}</div>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listVenues } from '../services/venues'
import { Search, Microphone, Trophy, Basketball, Baseball, Ship, Football, User, Timer, Lock, Bell, Location, Clock, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const searchText = ref('')
const isListening = ref(false)
const venues = ref([])

onMounted(async () => {
  const { data } = await listVenues({ page:1, size:4 }) // Top 4 venues
  venues.value = data.records || []
})

const startVoice = () => {
  if (isListening.value) return
  isListening.value = true
  const originalPlaceholder = document.querySelector('.search-box input').placeholder
  document.querySelector('.search-box input').placeholder = '正在聆听...'
  searchText.value = ''
  
  // Mock voice recognition
  setTimeout(() => {
    searchText.value = '羽毛球'
    isListening.value = false
    document.querySelector('.search-box input').placeholder = originalPlaceholder
    ElMessage.success('语音识别成功')
    setTimeout(performSearch, 500)
  }, 1500)
}

const fillSearch = (txt) => {
  searchText.value = txt.replace('🔥 ', '').replace('🎾 ', '').replace('🏊 ', '')
  performSearch()
}

const performSearch = () => {
  if (!searchText.value) return
  router.push({ path: '/venues', query: { q: searchText.value } })
}

const toCategory = (type) => router.push({ path: '/venues', query: { type } }) // Venue page needs to handle type param logic if added
const toVenues = () => router.push('/venues')
const toCoaches = () => router.push('/coaches')
const toDetail = (id) => router.push(`/venues/${id}`)

const cover = (v) => {
  const n = (v.name || '').toLowerCase()
  if (n.includes('badminton') || n.includes('羽毛球')) return '/images/gymnasium/tabletennis.jpg' // Using existing images
  if (n.includes('basketball') || n.includes('篮球')) return '/images/gymnasium/basketball.jpg'
  if (n.includes('tennis') || n.includes('网球')) return '/images/gymnasium/tennis.jpg'
  return '/images/gymnasium/ComprehensiveSportsCenter.jpg'
}
</script>

<style scoped>
.home-container {
  margin: -20px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

/* Hero Section */
.hero-section {
  height: 500px;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
  background-image: url('https://images.unsplash.com/photo-1534438327276-14e5300c3a48?q=80&w=1920&auto=format'); /* Aurora or dark sports bg */
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: #fff;
}
.hero-section::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(15, 23, 42, 0.6); /* Dark overlay */
}
.hero-content {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 800px;
  padding: 0 20px;
}
.hero-content h1 {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 8px;
  letter-spacing: 2px;
  text-shadow: 0 4px 8px rgba(0,0,0,0.3);
}
.hero-content p {
  font-size: 14px;
  letter-spacing: 4px;
  opacity: 0.8;
  margin-bottom: 40px;
  font-weight: 300;
}

/* Search Box */
.search-box {
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 50px;
  padding: 8px;
  display: flex;
  align-items: center;
  box-shadow: 0 8px 32px rgba(0,0,0,0.2);
  transition: all 0.3s;
}
.search-box:hover, .search-box:focus-within {
  background: rgba(255, 255, 255, 0.25);
  box-shadow: 0 12px 40px rgba(0,0,0,0.3);
}
.search-box input {
  flex: 1;
  background: transparent;
  border: none;
  color: #fff;
  font-size: 18px;
  padding: 0 20px;
  outline: none;
}
.search-box input::placeholder {
  color: rgba(255, 255, 255, 0.7);
}
.voice-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(255,255,255,0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  margin-right: 8px;
  transition: all 0.3s;
}
.voice-btn:hover {
  background: rgba(255,255,255,0.4);
}
.search-btn {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 20px;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
  transition: transform 0.2s;
}
.search-btn:hover {
  transform: scale(1.05);
}

/* Voice Animation */
.listening {
  background: #F56C6C;
  animation: pulse 1.5s infinite;
}
.wave-anim {
  display: flex;
  gap: 3px;
  align-items: center;
  height: 20px;
}
.wave-anim span {
  width: 3px;
  background: #fff;
  animation: wave 0.5s infinite ease-in-out;
}
.wave-anim span:nth-child(1) { animation-delay: 0s; height: 10px; }
.wave-anim span:nth-child(2) { animation-delay: 0.1s; height: 15px; }
.wave-anim span:nth-child(3) { animation-delay: 0.2s; height: 10px; }
@keyframes wave { 0%, 100% { height: 6px; } 50% { height: 18px; } }
@keyframes pulse { 0% { box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.4); } 70% { box-shadow: 0 0 0 10px rgba(245, 108, 108, 0); } 100% { box-shadow: 0 0 0 0 rgba(245, 108, 108, 0); } }

.quick-tags {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  gap: 12px;
}
.quick-tags span {
  background: rgba(0,0,0,0.3);
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  cursor: pointer;
  transition: background 0.2s;
  border: 1px solid rgba(255,255,255,0.1);
}
.quick-tags span:hover {
  background: rgba(255,255,255,0.2);
}

/* Category Section */
.category-section {
  display: flex;
  justify-content: center;
  gap: 40px;
  padding: 40px 0;
  background: #fff;
}
.cat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: transform 0.2s;
}
.cat-item:hover { transform: translateY(-5px); }
.cat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
  margin-bottom: 8px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}
.cat-item span { font-size: 14px; color: #606266; font-weight: 500; }
.bg-pink { background: linear-gradient(135deg, #ff9a9e, #fad0c4); }
.bg-orange { background: linear-gradient(135deg, #ffecd2, #fcb69f); color: #e65100; }
.bg-green { background: linear-gradient(135deg, #a18cd1, #fbc2eb); color: #fff; }
.bg-blue { background: linear-gradient(135deg, #89f7fe, #66a6ff); }
.bg-purple { background: linear-gradient(135deg, #cfd9df, #e2ebf0); color: #333; }
.bg-cyan { background: linear-gradient(135deg, #00c6fb, #005bea); }
.bg-yellow { background: linear-gradient(135deg, #f093fb, #f5576c); }

/* Features */
.section-container {
  padding: 40px 20px;
  max-width: 1200px;
  margin: 0 auto;
}
.section-header { text-align: center; margin-bottom: 30px; }
.section-header h2 { font-size: 28px; color: #303133; margin-bottom: 8px; }
.section-header p { color: #909399; }
.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}
.feature-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  border: 1px solid #f0f0f0;
}
.f-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: #f0f9eb;
  color: #67C23A;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}
.f-text h3 { font-size: 18px; margin-bottom: 6px; color: #303133; }
.f-text p { font-size: 13px; color: #909399; margin: 0; }

/* Venues Grid */
.bg-gray { background: #f9fafb; max-width: 100%; padding-top: 40px; padding-bottom: 60px; }
.section-header-left {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
  padding: 0 20px;
}
.left-decor { width: 4px; height: 24px; background: #409EFF; margin-right: 12px; border-radius: 2px; }
.section-header-left h2 { font-size: 24px; color: #303133; margin: 0; }
.more-link { margin-left: auto; color: #909399; cursor: pointer; font-size: 14px; }

.venue-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}
.venue-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}
.venue-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}
.v-img {
  height: 160px;
  background: #e5e7eb;
  position: relative;
}
.v-img img { width: 100%; height: 100%; object-fit: cover; }
.v-tag {
  position: absolute;
  bottom: 10px; right: 10px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}
.v-info { padding: 16px; }
.v-info h3 { font-size: 16px; font-weight: 600; color: #303133; margin-bottom: 8px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.v-row { display: flex; align-items: center; gap: 6px; font-size: 12px; color: #909399; margin-bottom: 4px; }

/* Animations */
.animate-up { animation: fadeInUp 0.8s ease-out forwards; opacity: 0; transform: translateY(20px); }
.delay-1 { animation-delay: 0.2s; }
.delay-2 { animation-delay: 0.4s; }
.delay-3 { animation-delay: 0.6s; }
@keyframes fadeInUp { to { opacity: 1; transform: translateY(0); } }

@media (max-width: 768px) {
  .features-grid { grid-template-columns: 1fr; }
  .venue-grid { grid-template-columns: 1fr 1fr; }
  .category-section { flex-wrap: wrap; gap: 20px; }
  .cat-item { width: 20%; }
}
</style>
