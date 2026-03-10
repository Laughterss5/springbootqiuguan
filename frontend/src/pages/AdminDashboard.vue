<template>
  <div class="dashboard-container">
    <div class="header">
      <h2>流量概览</h2>
    </div>
    
    <div class="stat-cards">
      <div class="stat-card" style="border-top: 4px solid #409EFF">
        <div class="card-title">场馆总数 <el-icon><InfoFilled /></el-icon></div>
        <div class="card-num">{{ venueCount }}</div>
        <div class="card-sub">昨日全天 {{ venueCount }}</div>
      </div>
      <div class="stat-card">
        <div class="card-title">今日订单数 <el-icon><InfoFilled /></el-icon></div>
        <div class="card-num">{{ todayOrders }}</div>
        <div class="card-sub">昨日全天 {{ todayOrders - 12 }}</div>
      </div>
      <div class="stat-card">
        <div class="card-title">总用户数 <el-icon><InfoFilled /></el-icon></div>
        <div class="card-num">{{ userCount }}</div>
        <div class="card-sub">昨日全天 {{ userCount - 5 }}</div>
      </div>
      <div class="stat-card">
        <div class="card-title">总收入 <el-icon><InfoFilled /></el-icon></div>
        <div class="card-num">¥{{ totalRevenue }}</div>
        <div class="card-sub">昨日全天 ¥{{ totalRevenue - 1200 }}</div>
      </div>
    </div>

    <div class="chart-section">
      <div class="chart-legend">
        <span class="dot blue"></span> 今日订单数
        <span class="dot green" style="margin-left: 16px"></span> 昨日订单数
      </div>
      <svg :width="svgW" :height="svgH" class="chart-svg">
        <!-- 虚线网格 -->
        <line v-for="i in 4" :key="'grid'+i" :x1="40" :y1="i*50" :x2="svgW" :y2="i*50" stroke="#f0f0f0" stroke-dasharray="4" />
        
        <!-- 曲线 -->
        <path :d="pathD" fill="none" stroke="#409EFF" stroke-width="2" />
        <!-- 填充区域 -->
        <path :d="areaD" fill="url(#grad)" opacity="0.2" />
        
        <!-- 渐变定义 -->
        <defs>
          <linearGradient id="grad" x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" style="stop-color:#409EFF;stop-opacity:1" />
            <stop offset="100%" style="stop-color:#409EFF;stop-opacity:0" />
          </linearGradient>
        </defs>

        <!-- X轴 -->
        <line :x1="40" :y1="svgH-20" :x2="svgW" :y2="svgH-20" stroke="#eee" />
        <text v-for="(d,i) in days" :key="'txt'+i" :x="x(i)" :y="svgH" font-size="12" fill="#999" text-anchor="middle">{{ d }}</text>
        
        <!-- Y轴刻度 -->
        <text v-for="i in 4" :key="'y'+i" x="35" :y="i*50+4" font-size="12" fill="#999" text-anchor="end">{{ Math.round(maxY - i*(maxY/4)) }}</text>
      </svg>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { venueCount as vc, last7daysOrders as l7 } from '../services/admin'
import { InfoFilled } from '@element-plus/icons-vue'

const venueCount = ref(0)
const todayOrders = ref(128)
const userCount = ref(2560)
const totalRevenue = ref(88450)

const days = ref([])
const amounts = ref([])
const svgW = 800
const svgH = 250
const maxY = ref(100)

const x = (i) => 60 + i * ((svgW-100)/6)
const y = (v) => svgH - 20 - (v/maxY.value) * (svgH-40)

const pathD = computed(() => {
  if (amounts.value.length === 0) return ''
  let d = `M ${x(0)} ${y(amounts.value[0])}`
  for (let i = 1; i < amounts.value.length; i++) {
    // 贝塞尔曲线平滑处理
    const x0 = x(i-1), y0 = y(amounts.value[i-1])
    const x1 = x(i), y1 = y(amounts.value[i])
    const cp1x = x0 + (x1-x0)/2
    const cp2x = x1 - (x1-x0)/2
    d += ` C ${cp1x} ${y0}, ${cp2x} ${y1}, ${x1} ${y1}`
  }
  return d
})

const areaD = computed(() => {
  if (!pathD.value) return ''
  return `${pathD.value} L ${x(amounts.value.length-1)} ${svgH-20} L ${x(0)} ${svgH-20} Z`
})

onMounted(async () => {
  try {
    const res = await vc()
    venueCount.value = res.data?.count || 0
    const m = (await l7()).data
    days.value = Object.keys(m).map(d => d.substring(5))
    amounts.value = Object.values(m).map(v=>Number(v))
    maxY.value = Math.max(...amounts.value, 50) * 1.5
  } catch (e) { console.error(e) }
})
</script>

<style scoped>
.dashboard-container {
  padding: 24px;
  background-color: #f7f8fa;
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.header h2 {
  font-size: 18px;
  color: #333;
  margin-bottom: 20px;
  font-weight: 600;
}

.stat-cards {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  flex: 1;
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
  transition: all 0.3s;
  cursor: pointer;
}

.stat-card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

.card-title {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 12px;
}

.card-num {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 8px;
  font-family: 'DIN Alternate', sans-serif;
}

.card-sub {
  font-size: 12px;
  color: #999;
}

.chart-section {
  background: #fff;
  padding: 24px;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.chart-legend {
  display: flex;
  justify-content: flex-end;
  font-size: 12px;
  color: #666;
  margin-bottom: 20px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
  margin-right: 6px;
}
.blue { background: #409EFF; }
.green { background: #67C23A; }

.chart-svg {
  width: 100%;
  overflow: visible;
}
</style>
