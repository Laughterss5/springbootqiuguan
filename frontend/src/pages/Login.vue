<template>
  <div class="login-container">
    <div style="position:absolute; top:40px; text-align:center; width:100%">
      <div style="font-size:36px; font-weight:800; color:#333; margin-bottom:12px; letter-spacing:2px">球馆预约管理系统</div>
      <div style="font-size:18px; color:#666; font-weight:500">让运动更简单，让管理更高效</div>
    </div>
    <div class="login-card">
      <!-- 左侧：广告/二维码区 -->
      <div class="card-left">
        <div class="brand-title">{{ isRegister ? '注册' : '登录' }}</div>
        <div style="color:#666; margin-top:8px; font-size:14px">阿里云APP/支付宝/钉钉</div>
        <div style="margin-top:24px; display:flex; justify-content:center">
          <div style="border:1px solid #ddd; padding:8px; border-radius:4px">
            <img :src="'/images/regin/erweioma.PNG'" style="width:140px; height:140px" />
          </div>
        </div>
        <div style="margin-top:auto">
          <div style="color:#999; font-size:12px; margin-bottom:8px">其他方式</div>
          <div style="display:flex; gap:12px; justify-content:center">
            <div class="icon-btn" style="background:#1677ff"><el-icon><Platform /></el-icon></div>
            <div class="icon-btn" style="background:#ff6a00"><el-icon><Goods /></el-icon></div>
            <div class="icon-btn" style="background:#e60012"><el-icon><Promotion /></el-icon></div>
          </div>
        </div>
      </div>

      <!-- 右侧：表单区 -->
      <div class="card-right">
        <template v-if="!isRegister">
          <div class="tabs-header">
            <div :class="['tab-item', loginType==='password'?'active':'']" @click="loginType='password'">用户登录</div>
            <div :class="['tab-item', loginType==='admin'?'active':'']" @click="loginType='admin'">管理员登录</div>
            <div style="flex:1"></div>
            <div style="font-size:14px; color:#1677ff; cursor:pointer" @click="toggleMode">前往注册 ></div>
          </div>

          <!-- 账密登录表单 (User or Admin) -->
          <div v-if="loginType==='password' || loginType==='admin'" style="margin-top:24px">
            <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent="onLogin" size="large">
              <el-form-item prop="username">
                <el-input v-model="form.username" :placeholder="loginType==='admin' ? '管理员账号' : '用户名'" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="form.password" type="password" placeholder="密码" show-password />
              </el-form-item>
              <el-form-item prop="captchaCode">
                <div style="display:flex; width:100%; gap:8px">
                  <el-input v-model="form.captchaCode" placeholder="验证码" style="flex:1" maxlength="4" />
                  <div class="captcha-box" @click="refreshCaptcha">
                    <img v-if="captchaSrc" :src="captchaSrc" style="width:100%; height:100%; object-fit:contain" />
                    <span v-else>{{ captchaText || '刷新' }}</span>
                  </div>
                </div>
              </el-form-item>
              <el-button type="primary" style="width:100%; margin-top:8px; font-weight:600" :loading="loading" @click="onLogin">
                {{ loginType==='admin' ? '管理员登录' : '立即登录' }}
              </el-button>
            </el-form>
            <div style="margin-top:16px; display:flex; justify-content:space-between; font-size:13px; color:#666">
              <div><span style="cursor:pointer" @click="toggleMode">忘记登录名</span> > <span style="cursor:pointer; margin-left:12px" @click="toggleMode">忘记密码</span> ></div>
            </div>
          </div>
        </template>

        <template v-else>
          <!-- 注册界面 -->
          <div class="tabs-header">
            <div style="font-size:20px; font-weight:bold; color:#333">账号注册</div>
            <div style="flex:1"></div>
            <div style="font-size:14px; color:#1677ff; cursor:pointer" @click="toggleMode">前往登录 ></div>
          </div>
          <el-form ref="regFormRef" :model="reg" :rules="regRules" style="margin-top:24px" size="large">
            <el-form-item prop="username">
              <el-input v-model="reg.username" placeholder="设置用户名" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="reg.password" type="password" placeholder="设置密码" show-password />
            </el-form-item>
            <el-form-item prop="captchaCode">
              <div style="display:flex; width:100%; gap:8px">
                <el-input v-model="reg.captchaCode" placeholder="验证码" style="flex:1" />
                <div class="captcha-box" @click="refreshCaptcha">
                  <img v-if="captchaSrc" :src="captchaSrc" style="width:100%; height:100%; object-fit:contain" />
                  <span v-else>{{ captchaText || '刷新' }}</span>
                </div>
              </div>
            </el-form-item>
            <div style="margin:8px 0; font-size:12px; color:#666; display:flex; align-items:center">
              <el-checkbox v-model="agree" style="margin-right:8px" /> 我已阅读并同意 用户协议、隐私政策
            </div>
            <el-button type="primary" style="width:100%; font-weight:600" :loading="loading" @click="onRegister">立即注册</el-button>
          </el-form>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import http from '../services/http'
import { login, register, captcha } from '../services/auth'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Platform, Goods, Promotion } from '@element-plus/icons-vue'

const router = useRouter()
const isRegister = ref(false)
const loginType = ref('password')
const agree = ref(false)

const formRef = ref()
const form = reactive({ username: 'client1', password: 'Passw0rd!', captchaCode: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const regFormRef = ref()
const reg = reactive({ username: '', password: '', captchaCode: '' })
const regRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const loading = ref(false)
const captchaPayload = reactive({ id:'', code:'' })
const captchaSrc = ref('')
const captchaText = ref('')

const toggleMode = () => {
  isRegister.value = !isRegister.value
  refreshCaptcha()
}

const refreshCaptcha = async () => {
  try {
    const { data } = await captcha()
    captchaPayload.id = data?.id
    captchaText.value = ''
    if (data?.image) {
      captchaSrc.value = 'data:image/png;base64,' + data.image
    } else if (data?.data) {
      captchaSrc.value = data.data
    } else if (data?.code) {
      captchaText.value = data.code
      captchaPayload.code = data.code
      captchaSrc.value = ''
    } else {
      captchaSrc.value = ''
    }
  } catch {
    captchaSrc.value = ''
    captchaText.value = 'Fail'
  }
}

onMounted(refreshCaptcha)

const onLogin = async () => {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      captchaPayload.code = form.captchaCode
      const { data } = await login(form.username, form.password, captchaPayload)
      if (!data || !data.token) throw new Error('登录失败')
      localStorage.setItem('token', data.token)
      
      // Check role
      let role = 'ROLE_USER'
      if (data.user && data.user.role) {
        role = data.user.role
      } else {
        const { data: me } = await http.get('/me')
        role = me.role || 'ROLE_USER'
      }
      
      if (loginType.value === 'admin' && role !== 'ROLE_ADMIN') {
        throw new Error('该账号不是管理员账号 (当前角色: ' + role + ')')
      }
      
      ElMessage.success('登录成功')
      if (role === 'ROLE_ADMIN') {
        router.push('/admin/dashboard')
      } else {
        router.push('/venues')
      }
    } catch (e) {
      ElMessage.error(e?.message || e?.response?.data?.message || '登录失败，请检查用户名密码')
      refreshCaptcha()
    } finally {
      loading.value = false
    }
  })
}

const onRegister = async () => {
  if (!agree.value) {
    ElMessage.warning('请先勾选用户协议')
    return
  }
  await regFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      captchaPayload.code = reg.captchaCode
      await register(reg.username, reg.password, captchaPayload)
      ElMessage.success('注册成功，请登录')
      isRegister.value = false
      refreshCaptcha()
    } catch (e) {
      ElMessage.error(e?.response?.data?.message || '注册失败')
      refreshCaptcha()
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  width: 100vw;
  background-image: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  width: 900px;
  height: 520px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.1);
  display: flex;
  overflow: hidden;
  backdrop-filter: blur(10px);
}

.card-left {
  width: 320px;
  background: #fff;
  padding: 40px;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #f0f0f0;
}

.card-right {
  flex: 1;
  padding: 40px;
  display: flex;
  flex-direction: column;
}

.brand-title {
  font-size: 32px;
  font-weight: 800;
  color: #000;
  letter-spacing: 1px;
}

.icon-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  cursor: pointer;
  transition: opacity 0.2s;
}
.icon-btn:hover { opacity: 0.8; }

.tabs-header {
  display: flex;
  align-items: center;
  border-bottom: 1px solid #eee;
  padding-bottom: 12px;
}

.tab-item {
  font-size: 16px;
  font-weight: bold;
  color: #666;
  margin-right: 24px;
  cursor: pointer;
  padding-bottom: 12px;
  margin-bottom: -13px;
  border-bottom: 3px solid transparent;
}

.tab-item.active {
  color: #000;
  border-bottom-color: #1677ff;
}

.captcha-box {
  width: 100px;
  height: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  font-size: 12px;
}

:deep(.el-input__wrapper) {
  box-shadow: none !important;
  border: 1px solid #dcdfe6;
  border-radius: 0;
  transition: all 0.3s;
}
:deep(.el-input__wrapper:hover), :deep(.el-input__wrapper.is-focus) {
  border-color: #409eff;
}
:deep(.el-button--primary) {
  background-color: #1677ff;
  border-color: #1677ff;
  border-radius: 0;
  height: 40px;
}
:deep(.el-button--primary:hover) {
  background-color: #4096ff;
  border-color: #4096ff;
}
</style>
