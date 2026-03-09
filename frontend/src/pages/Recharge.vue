<template>
  <div class="recharge-container">
    <div class="recharge-header">
      <div style="font-size:18px; font-weight:bold; color:#fff">
        余额充值 <span style="font-size:14px; color:#ffd700; margin-left:8px">💎 余额 ¥{{ balance.toFixed(2) }}</span>
      </div>
      <el-icon color="#fff" style="cursor:pointer"><Close /></el-icon>
    </div>

    <div class="options-grid">
      <div 
        v-for="opt in options" 
        :key="opt.value" 
        :class="['option-card', selectedAmount === opt.value ? 'active' : '']"
        @click="selectAmount(opt.value)"
      >
        <div class="opt-label">{{ opt.label }}</div>
        <div class="opt-price">¥{{ opt.value }}</div>
      </div>
      <div 
        :class="['option-card', isCustom ? 'active' : '']"
        @click="selectCustom"
      >
        <div class="opt-label">自定义金额</div>
        <div class="opt-price" v-if="!isCustom">最高100万元</div>
        <el-input-number 
          v-else 
          v-model="customAmount" 
          :min="1" 
          :controls="false" 
          size="small" 
          style="width:90%; margin-top:4px" 
          placeholder="输入金额"
        />
      </div>
    </div>

    <div style="margin-top:24px; color:#fff; font-size:16px; font-weight:bold; margin-bottom:12px">扫码支付</div>
    <div class="pay-area">
      <div class="qr-box">
        <img :src="'/images/regin/erweioma.PNG'" style="width:100%; height:100%" />
      </div>
      <div class="pay-info">
        <div style="font-size:14px; color:#ccc; margin-bottom:8px">应付金额</div>
        <div style="font-size:32px; color:#ff4d4f; font-weight:bold; line-height:1">
          <span style="font-size:18px">¥</span>{{ finalAmount }}
        </div>
        <div style="margin-top:16px; display:flex; gap:8px; align-items:center">
          <!-- 模拟图标 -->
          <div style="width:16px; height:16px; background:#fff; border-radius:50%"></div>
          <div style="width:16px; height:16px; background:#07c160; border-radius:50%"></div>
          <div style="width:16px; height:16px; background:#1677ff; border-radius:50%"></div>
          <span style="font-size:12px; color:#666">使用抖音/微信/支付宝支付</span>
        </div>
        <div style="margin-top:8px; font-size:12px; color:#666">
          已阅读并同意 <span style="color:#409eff; cursor:pointer">《充值协议》</span>
        </div>
      </div>
    </div>

    <div style="margin-top:auto; display:flex; justify-content:space-between; align-items:center; padding-top:24px">
      <div style="color:#666; font-size:12px; cursor:pointer">使用国际卡支付</div>
      <el-button type="primary" size="large" @click="handleRecharge" :loading="loading" style="background:#333; border:none">
        确认支付
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import http from '../services/http'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'

const balance = ref(0)
const selectedAmount = ref(10)
const isCustom = ref(false)
const customAmount = ref(100)
const loading = ref(false)

const options = [
  { label: '10元', value: 10 },
  { label: '60元', value: 60 },
  { label: '300元', value: 300 },
  { label: '500元', value: 500 },
  { label: '980元', value: 980 },
  { label: '1980元', value: 1980 },
  { label: '2980元', value: 2980 },
]

const finalAmount = computed(() => {
  return isCustom.value ? (customAmount.value || 0) : selectedAmount.value
})

const selectAmount = (val) => {
  selectedAmount.value = val
  isCustom.value = false
}

const selectCustom = () => {
  isCustom.value = true
  selectedAmount.value = 0
}

const load = async () => { 
  try {
    const { data } = await http.get('/me/wallet')
    balance.value = Number(data.balance||0) 
  } catch {}
}

onMounted(load)

const handleRecharge = async () => {
  if (finalAmount.value <= 0) {
    ElMessage.warning('请输入有效金额')
    return
  }
  loading.value = true
  try {
    await http.post('/wallet/recharge', null, { params: { amount: finalAmount.value } })
    ElMessage.success('充值成功')
    await load()
    window.dispatchEvent(new CustomEvent('balance-updated'))
  } catch (e) {
    ElMessage.error('充值失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.recharge-container {
  background: #fff;
  padding: 24px;
  border-radius: 12px;
  max-width: 600px;
  margin: 20px auto;
  color: #333;
  min-height: 500px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.recharge-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.options-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 24px;
}

.option-card {
  background: #f5f7fa;
  border: 2px solid transparent;
  border-radius: 8px;
  padding: 12px 4px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 70px;
}

.option-card:hover {
  background: #eef1f6;
}

.option-card.active {
  background: #fff;
  border-color: #ff4d4f;
  position: relative;
  box-shadow: 0 2px 8px rgba(255, 77, 79, 0.1);
}

.opt-label {
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

.option-card.active .opt-label {
  color: #ff4d4f;
}

.opt-price {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.option-card.active .opt-price {
  color: #ff4d4f;
}

.pay-area {
  background: #f9fafb;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  gap: 20px;
  border: 1px solid #eee;
}

.qr-box {
  width: 120px;
  height: 120px;
  background: #fff;
  padding: 4px;
  border-radius: 4px;
  border: 1px solid #eee;
}

.pay-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

:deep(.el-input-number__decrease), :deep(.el-input-number__increase) {
  display: none;
}
:deep(.el-input__wrapper) {
  background-color: transparent !important;
  box-shadow: none !important;
  border-bottom: 1px solid #ccc;
  border-radius: 0;
  padding: 0;
}
:deep(.el-input__inner) {
  color: #333;
  text-align: center;
}
</style>
