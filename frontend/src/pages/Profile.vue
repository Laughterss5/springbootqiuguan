<template>
  <div class="profile-container">
    <div class="profile-layout">
      <!-- 左侧：个人简况与头像 -->
      <div class="profile-sidebar card">
        <div style="text-align:center; padding: 30px 20px;">
          <div class="avatar-wrapper">
            <img :src="avatarSrc || '/images/default-avatar.png'" class="avatar-img" />
            <div class="avatar-overlay" @click="triggerUpload">
              <el-icon><Camera /></el-icon>
              <span style="font-size:12px; margin-top:4px">更换头像</span>
            </div>
            <input type="file" ref="fileInput" accept="image/*" style="display:none" @change="handleFileChange" />
          </div>
          <div style="font-size:20px; font-weight:700; margin-top:16px; color:#303133">{{ form.username }}</div>
          <div style="color:#909399; font-size:14px; margin-top:4px">普通会员</div>
        </div>
      </div>

      <!-- 右侧：详细设置 -->
      <div class="profile-content card">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane label="基本资料" name="info">
            <div style="padding: 20px 0; max-width: 500px;">
              <el-form :model="form" label-width="100px" label-position="left" size="large">
                <el-form-item label="用户名">
                  <el-input v-model="form.username" />
                </el-form-item>
                <el-form-item label="手机号码">
                  <el-input v-model="form.phone" placeholder="请输入手机号码" />
                </el-form-item>
                <el-form-item label="电子邮箱">
                  <el-input v-model="form.email" placeholder="请输入电子邮箱" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="saveInfo" :loading="saving">保存更改</el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="安全设置" name="security">
             <div style="padding: 20px 0; max-width: 500px;">
              <el-alert title="为了您的账户安全，建议定期更换密码" type="info" show-icon :closable="false" style="margin-bottom:24px" />
              <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px" label-position="left" size="large">
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="savePwd" :loading="pwdSaving">修改密码</el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="我的赛程" name="competitions">
             <div style="padding: 20px 0; max-width: 600px">
                <el-timeline>
                   <el-timeline-item timestamp="2025-05-01 09:00" placement="top" type="primary" size="large">
                     <el-card shadow="hover">
                       <h4 style="margin:0 0 8px 0; font-size:16px">2025春季羽毛球公开赛</h4>
                       <p style="color:#666; margin:4px 0">地点：奥体中心羽毛球馆</p>
                       <div style="margin-top:8px"><el-tag size="small">已报名</el-tag> <el-tag size="small" type="warning" style="margin-left:8px">待签到</el-tag></div>
                     </el-card>
                   </el-timeline-item>
                   <el-timeline-item timestamp="2025-06-10 14:00" placement="top" size="large">
                     <el-card shadow="hover">
                       <h4 style="margin:0 0 8px 0; font-size:16px">3V3篮球挑战赛</h4>
                       <p style="color:#666; margin:4px 0">地点：朝阳公园篮球中心</p>
                       <div style="margin-top:8px"><el-tag size="small" type="info">未开始</el-tag></div>
                     </el-card>
                   </el-timeline-item>
                </el-timeline>
                <el-empty description="暂无更多赛程" :image-size="100" />
             </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import http from '../services/http'
import { getMe, updateMe } from '../services/me'
import { ElMessage } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'

const activeTab = ref('info')
const form = ref({ username: '', phone: '', email: '' })
const saving = ref(false)
const avatarSrc = ref('')
const fileInput = ref(null)

// Password
const pwdFormRef = ref()
const pwdSaving = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) callback(new Error('两次输入密码不一致'))
  else callback()
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

onMounted(async () => {
  try {
    const { data } = await getMe()
    form.value = { username: data.username, phone: data.phone, email: data.email }
    loadAvatar()
  } catch (e) {}
})

const loadAvatar = async () => {
  try {
    const { data } = await http.get('/me/avatar')
    if (data && data.avatarBase64) {
      avatarSrc.value = 'data:image/png;base64,' + data.avatarBase64
      // Notify App.vue to update avatar
      localStorage.setItem('avatarBase64', data.avatarBase64)
      window.dispatchEvent(new CustomEvent('avatar-updated', { detail: avatarSrc.value }))
    }
  } catch {}
}

const saveInfo = async () => {
  saving.value = true
  try {
    await updateMe({ phone: form.value.phone, email: form.value.email })
    ElMessage.success('个人资料已更新')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const savePwd = async () => {
  await pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    pwdSaving.value = true
    try {
      await http.post('/me/password', { oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
      ElMessage.success('密码修改成功')
      pwdForm.oldPassword = ''
      pwdForm.newPassword = ''
      pwdForm.confirmPassword = ''
    } catch (e) {
      ElMessage.error(e?.response?.data?.message || '密码修改失败')
    } finally {
      pwdSaving.value = false
    }
  })
}

const triggerUpload = () => fileInput.value.click()

const handleFileChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 2MB')
    return
  }
  const reader = new FileReader()
  reader.onload = async (e) => {
    const base64 = e.target.result.split(',')[1] // remove prefix
    try {
      await http.post('/me/avatar', { avatar: base64 })
      avatarSrc.value = e.target.result
      ElMessage.success('头像已更新')
      // Notify App.vue
      localStorage.setItem('avatarBase64', base64)
      window.dispatchEvent(new CustomEvent('avatar-updated', { detail: avatarSrc.value }))
    } catch (e) {
      ElMessage.error('头像上传失败')
    }
  }
  reader.readAsDataURL(file)
}
</script>

<style scoped>
.profile-container {
  max-width: 1000px;
  margin: 0 auto;
}
.profile-layout {
  display: flex;
  gap: 20px;
}
.profile-sidebar {
  width: 280px;
  flex-shrink: 0;
}
.profile-content {
  flex: 1;
  padding: 20px 40px;
  min-height: 500px;
}
.avatar-wrapper {
  width: 120px;
  height: 120px;
  margin: 0 auto;
  border-radius: 50%;
  position: relative;
  overflow: hidden;
  border: 4px solid #f0f2f5;
  cursor: pointer;
}
.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.avatar-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
}
.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}
:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #f0f0f0;
}
:deep(.el-tabs__item) {
  font-size: 16px;
  height: 50px;
}
</style>
