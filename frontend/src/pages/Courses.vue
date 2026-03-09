<template>
  <div class="container" style="padding:20px">
    <div class="header" style="text-align:center; margin-bottom:30px">
      <h2 style="font-size:28px; margin-bottom:8px">在线课程</h2>
      <p style="color:#666">名师指导，随时随地开启专业训练</p>
    </div>
    
    <div v-loading="loading" class="course-grid">
      <div v-for="c in list" :key="c.id" class="course-card">
        <div class="c-cover" @click="play(c)">
          <img :src="c.cover || '/images/gymnasium/basketball.jpg'" />
          <div class="play-overlay">
            <el-icon size="48" color="#fff"><VideoPlay /></el-icon>
          </div>
        </div>
        <div class="c-info">
          <div class="c-title" :title="c.title">{{ c.title }}</div>
          <div class="c-coach">教练：{{ c.coachName }}</div>
          <div class="c-desc" :title="c.desc">{{ c.desc }}</div>
          <div class="c-bottom">
             <span class="price" v-if="c.price > 0">¥{{ c.price }}</span>
             <span class="price free" v-else>免费</span>
             <el-button size="small" type="primary" plain @click="play(c)">立即学习</el-button>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="playerVisible" :title="currentCourse?.title" width="800px" destroy-on-close center append-to-body>
      <div class="video-container" v-if="playerVisible">
         <video controls autoplay style="width:100%; max-height:500px; background:#000; border-radius:4px" :src="currentCourse?.videoUrl || '/video/course1.mp4'">
           您的浏览器不支持视频播放。
         </video>
         <div style="margin-top:12px; color:#666; font-size:14px">
           {{ currentCourse?.desc }}
         </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import http from '../services/http'
import { VideoPlay } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)
const playerVisible = ref(false)
const currentCourse = ref(null)

onMounted(async () => {
  loading.value = true
  try {
    const { data } = await http.get('/courses')
    list.value = data.records || []
  } catch (e) {
  } finally {
    loading.value = false
  }
})

const play = (c) => {
  if (!c.videoUrl) {
    // Fallback if no video url
    c.videoUrl = '/video/course1.mp4' 
  }
  currentCourse.value = c
  playerVisible.value = true
}
</script>

<style scoped>
.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}
.course-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  transition: transform 0.2s;
}
.course-card:hover { transform: translateY(-4px); box-shadow: 0 8px 16px rgba(0,0,0,0.1); }
.c-cover {
  height: 160px;
  position: relative;
  cursor: pointer;
}
.c-cover img { width: 100%; height: 100%; object-fit: cover; }
.play-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}
.c-cover:hover .play-overlay { opacity: 1; }
.c-info { padding: 16px; }
.c-title { font-size: 16px; font-weight: bold; margin-bottom: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.c-coach { font-size: 13px; color: #666; margin-bottom: 8px; }
.c-desc { font-size: 13px; color: #999; height: 36px; overflow: hidden; line-height: 18px; margin-bottom: 12px; }
.c-bottom { display: flex; justify-content: space-between; align-items: center; }
.price { color: #f56c6c; font-weight: bold; font-size: 16px; }
.price.free { color: #67c23a; }
</style>
