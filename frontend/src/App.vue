<template>
  <el-config-provider>
    <el-container style="min-height:100vh">
      <el-aside v-if="!isLogin" width="220px">
        <div class="container" style="padding:12px">
          <!-- Logo / Brand -->
          <div class="brand" style="margin:12px 0 24px 12px; display:flex; align-items:center; gap:10px">
            <div style="font-size: 18px; font-weight: 800; color: #1677ff; letter-spacing: -0.5px;">YTT SPORTS</div>
          </div>
          
          <!-- User Info -->
          <div v-if="username" style="margin-bottom: 24px; padding: 0 12px; display: flex; align-items: center; gap: 12px;">
            <div v-if="avatarSrc" style="width:40px; height:40px; border-radius:50%; overflow:hidden; border: 1px solid #f0f0f0; flex-shrink: 0;">
              <img :src="avatarSrc" style="width:100%; height:100%; object-fit:cover" />
            </div>
            <div v-else style="width:40px; height:40px; border-radius:50%; background:#f5f7fa; color:#909399; display:flex; align-items:center; justify-content:center; font-weight:600; flex-shrink: 0;">
              {{ username ? username[0].toUpperCase() : '' }}
            </div>
            <div style="display: flex; flex-direction: column; overflow: hidden;">
              <span style="font-size: 14px; font-weight: 600; color: #303133; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">{{ username }}</span>
              <span style="font-size: 12px; color: #909399;">{{ isAdmin ? '管理员' : '普通会员' }}</span>
            </div>
          </div>

          <el-menu :default-active="active" @select="onSelect" router style="border-right: none; --el-menu-item-height: 44px; --el-menu-hover-bg-color: #f5f7fa;" text-color="#606266" active-text-color="#1677ff">
            
            <!-- 普通用户菜单 -->
            <template v-if="!isAdmin">
              <el-menu-item index="/home"><el-icon><House /></el-icon> 首页</el-menu-item>
              <el-menu-item index="/venues"><el-icon><OfficeBuilding /></el-icon> 场馆浏览</el-menu-item>
              <el-menu-item index="/competitions"><el-icon><Trophy /></el-icon> 赛事中心</el-menu-item>
              <el-menu-item index="/courses"><el-icon><VideoPlay /></el-icon> 在线课程</el-menu-item>
              <el-menu-item index="/coaches"><el-icon><User /></el-icon> 找教练</el-menu-item>
              <el-menu-item index="/orders"><el-icon><Tickets /></el-icon> 我的预约</el-menu-item>
              <el-menu-item index="/goods"><el-icon><ShoppingCart /></el-icon> 器材商城</el-menu-item>
              <el-menu-item index="/my-orders"><el-icon><List /></el-icon> 我的订单</el-menu-item>
              <el-menu-item index="/recharge"><el-icon><Wallet /></el-icon> 充值</el-menu-item>
              <el-menu-item index="/profile"><el-icon><User /></el-icon> 个人中心</el-menu-item>
            </template>

            <!-- 管理员菜单 -->
            <template v-if="isAdmin">
              <div style="padding: 8px 12px; font-size: 12px; color: #909399; margin-top: 8px;">管理后台</div>
              <el-menu-item index="/admin/dashboard"><el-icon><DataAnalysis /></el-icon> 后台统计</el-menu-item>
              <el-menu-item index="/admin/users"><el-icon><User /></el-icon> 用户管理</el-menu-item>
              <el-menu-item index="/admin/venues"><el-icon><OfficeBuilding /></el-icon> 场地管理</el-menu-item>
              <el-menu-item index="/admin/coaches"><el-icon><User /></el-icon> 教练管理</el-menu-item>
              <el-menu-item index="/admin/courses"><el-icon><Collection /></el-icon> 课程管理</el-menu-item>
              <el-menu-item index="/admin/reservations"><el-icon><Tickets /></el-icon> 预约管理</el-menu-item>
              <el-menu-item index="/admin/orders"><el-icon><ShoppingCart /></el-icon> 发货管理</el-menu-item>
              <el-menu-item index="/admin/goods"><el-icon><ShoppingCart /></el-icon> 商品管理</el-menu-item>
              
              <div style="padding: 8px 12px; font-size: 12px; color: #909399; margin-top: 16px;">前台演示</div>
              <el-menu-item index="/home"><el-icon><House /></el-icon> 首页</el-menu-item>
              <el-menu-item index="/venues"><el-icon><OfficeBuilding /></el-icon> 场馆浏览</el-menu-item>
              <el-menu-item index="/coaches"><el-icon><User /></el-icon> 找教练</el-menu-item>
              <el-menu-item index="/goods"><el-icon><ShoppingCart /></el-icon> 器材商城</el-menu-item>
              <el-menu-item index="/orders"><el-icon><Tickets /></el-icon> 我的预约</el-menu-item>
              <el-menu-item index="/my-orders"><el-icon><List /></el-icon> 我的订单</el-menu-item>
            </template>

          </el-menu>
        </div>
      </el-aside>
      <el-container>
        <el-header v-if="!isLogin" height="64px" style="background:#ffffff; border-bottom:1px solid #f0f0f0;">
          <div class="container hero" style="padding: 0 20px; height: 100%; display: flex; align-items: center;">
            <div style="font-weight:600; font-size: 16px; color: #303133;">{{ isAdmin ? '管理控制台' : '欢迎使用球馆预约系统' }}</div>
            <div class="nav" style="display:flex; align-items:center; gap:12px; margin-left: auto;">
              <UserBar />
            </div>
          </div>
        </el-header>
        <el-main style="background-color: #f5f7fa; padding: 20px;">
          <div class="container" style="max-width: 1200px; margin: 0 auto;">
            <transition name="fade"><router-view /></transition>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </el-config-provider>
</template>
<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from './services/http'
import UserBar from './components/UserBar.vue'
import { Tickets, Wallet, ShoppingCart, OfficeBuilding, DataAnalysis, User, Collection, List, House } from '@element-plus/icons-vue'
const route = useRoute()
const router = useRouter()
const active = ref(route.path)
watch(() => route.path, v => active.value = v)
const onSelect = (i) => router.push(i)
const logout = () => { localStorage.removeItem('token'); router.push('/login') }
const isLogin = ref(route.path.startsWith('/login'))
watch(() => route.path, v => { isLogin.value = v.startsWith('/login') })
const role = ref('ROLE_USER')
const isAdmin = ref(false)
const username = ref('')
const avatarSrc = ref('')
const loadUser = async () => {
  try {
    const token = localStorage.getItem('token')
    if (!token) return
    const { data } = await http.get('/me')
    role.value = data?.role || 'ROLE_USER'
    isAdmin.value = role.value === 'ROLE_ADMIN'
    username.value = data?.username || ''
    try { const a = await http.get('/me/avatar'); if (a?.data?.avatarBase64) avatarSrc.value = 'data:image/png;base64,' + a.data.avatarBase64 } catch {}
  } catch {}
}
onMounted(loadUser)
watch(() => route.path, async (p) => { if (!p.startsWith('/login')) await loadUser() })
</script>
