<template>
  <div class="grid" style="grid-template-columns: 1fr 2fr;">
    <div class="card" style="padding:16px">
      <div class="card-head"><b>场馆数量</b></div>
      <div style="font-size:32px; font-weight:700; margin-top:12px">{{ venueCount }}</div>
    </div>
    <div class="card" style="padding:16px">
      <div class="card-head"><b>最近7天订单金额</b></div>
      <svg :width="svgW" :height="svgH" style="margin-top:12px">
        <polyline :points="points" fill="none" stroke="#67C23A" stroke-width="2" />
        <g v-for="(d,i) in days" :key="i">
          <circle :cx="x(i)" :cy="y(amounts[i])" r="3" fill="#67C23A" />
        </g>
      </svg>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { venueCount as vc, last7daysOrders as l7 } from '../services/admin'
const venueCount = ref(0)
const days = ref([])
const amounts = ref([])
const svgW = 600
const svgH = 240
const maxY = ref(1)
const x = (i) => 30 + i * ((svgW-60)/6)
const y = (v) => svgH - 20 - (v/maxY.value) * (svgH-60)
const points = ref('')
onMounted(async () => {
  venueCount.value = (await vc()).data.count
  const m = (await l7()).data
  days.value = Object.keys(m)
  amounts.value = Object.values(m).map(v=>Number(v))
  maxY.value = Math.max(...amounts.value, 1)
  points.value = amounts.value.map((v,i)=> `${x(i)},${y(v)}`).join(' ')
})
</script>
