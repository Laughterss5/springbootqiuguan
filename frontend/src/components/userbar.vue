<template>
  <div style="display:flex; align-items:center; gap:10px">
    <div style="display:flex; align-items:center; color:#666; font-size:13px; margin-right:8px">
      余额：<span :style="{color: balance < 100 ? '#f56c6c' : '#67c23a', fontWeight:'bold'}">¥{{ balance.toFixed(2) }}</span>
    </div>
    <el-dropdown>
      <span class="el-dropdown-link" style="display:flex; align-items:center; gap:8px">
        <img v-if="avatarSrc" :src="avatarSrc" alt="头像" style="width:32px; height:32px; border-radius:50%; object-fit:cover; border:1px solid #e5e7eb" />
        <div v-else style="width:32px; height:32px; border-radius:50%; background:#e5e7eb; color:#374151; display:flex; align-items:center; justify-content:center; font-weight:600">{{ initials }}</div>
        <span style="color:#9ca3af; font-size:12px">{{ username }}</span>
        <el-icon><arrow-down /></el-icon>
      </span>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item @click="toProfile">个人中心</el-dropdown-item>
          <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import http from '../services/http'
const router = useRouter()
const username = ref('')
const initials = ref('')
const avatarSrc = ref('')
const balance = ref(0)
const load = async () => {
  try {
    const { data } = await http.get('/me')
    username.value = data?.username || ''
    initials.value = username.value ? username.value[0].toUpperCase() : ''
    try { const w = await http.get('/me/wallet'); balance.value = w.data.balance } catch {}
    try { const a = await http.get('/me/avatar'); if (a?.data?.avatarBase64) avatarSrc.value = 'data:image/png;base64,' + a.data.avatarBase64 } catch {}
    try { const local = localStorage.getItem('avatarBase64'); if (local && !avatarSrc.value) avatarSrc.value = 'data:image/png;base64,' + local } catch {}
  } catch {}
}
onMounted(() => { 
  load(); 
  window.addEventListener('avatar-updated', (e) => { avatarSrc.value = e.detail })
  window.addEventListener('balance-updated', () => { 
    http.get('/me/wallet').then(res => balance.value = res.data.balance).catch(()=>{}) 
  })
})
const toProfile = () => router.push('/profile')
const logout = () => { localStorage.removeItem('token'); router.push('/login') }
</script>
