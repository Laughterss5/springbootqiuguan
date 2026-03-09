<template>
  <div class="container" style="padding: 20px;">
    <div class="header" style="text-align:center; margin-bottom:40px">
      <h2 style="font-size:32px; margin-bottom:10px">赛事中心</h2>
      <p style="color:#666">激情赛事，等你来战</p>
    </div>
    
    <div v-loading="loading" class="comp-grid">
      <div v-for="c in list" :key="c.id" class="comp-card">
        <div class="c-cover">
          <img :src="c.cover || '/images/gymnasium/ComprehensiveSportsCenter.jpg'" />
          <div class="c-status" :class="c.status">{{ statusText(c.status) }}</div>
        </div>
        <div class="c-info">
          <h3>{{ c.title }}</h3>
          <div class="c-meta"><el-icon><Calendar /></el-icon> {{ formatDate(c.startTime) }}</div>
          <div class="c-meta"><el-icon><Location /></el-icon> {{ c.location }}</div>
          <p class="c-desc">{{ c.description }}</p>
          <el-button type="primary" class="enroll-btn" @click="enroll(c)">立即报名</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import http from '../services/http'
import { Calendar, Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const { data } = await http.get('/competitions')
    list.value = data.records || []
  } catch (e) {
  } finally {
    loading.value = false
  }
})

const formatDate = (d) => d ? d.replace('T', ' ').substring(0, 16) : ''
const statusText = (s) => s==='UPCOMING'?'报名中':(s==='ONGOING'?'进行中':'已结束')

const enroll = (c) => {
  ElMessage.success('报名成功！请准时参加')
}
</script>

<style scoped>
.comp-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 30px;
}
.comp-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
  transition: transform 0.3s;
}
.comp-card:hover { transform: translateY(-5px); }
.c-cover {
  height: 180px;
  position: relative;
}
.c-cover img { width: 100%; height: 100%; object-fit: cover; }
.c-status {
  position: absolute;
  top: 10px; right: 10px;
  padding: 4px 12px;
  border-radius: 20px;
  color: #fff;
  font-size: 12px;
  font-weight: bold;
}
.UPCOMING { background: #67C23A; }
.ONGOING { background: #E6A23C; }
.FINISHED { background: #909399; }
.c-info { padding: 20px; }
.c-info h3 { margin: 0 0 10px 0; font-size: 18px; }
.c-meta { display: flex; align-items: center; gap: 6px; color: #666; font-size: 13px; margin-bottom: 6px; }
.c-desc { font-size: 14px; color: #999; margin: 12px 0; line-height: 1.5; height: 42px; overflow: hidden; }
.enroll-btn { width: 100%; border-radius: 20px; }
</style>
