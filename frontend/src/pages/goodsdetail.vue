<template>
  <div class="card" style="padding:24px; max-width: 800px; margin: 0 auto">
    <div style="margin-bottom:20px">
      <el-button @click="$router.back()" round>返回</el-button>
    </div>
    <div v-if="goods" style="display:flex; gap:32px">
      <div style="flex:1">
        <img :src="goods.cover" style="width:100%; border-radius:12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1)" />
      </div>
      <div style="flex:1">
        <h1 style="margin:0 0 16px 0">{{ goods.name }}</h1>
        <div style="color:#666; margin-bottom:16px">分类：{{ goods.category }}</div>
        <div style="font-size:24px; color:#f56c6c; font-weight:bold; margin-bottom:24px">¥{{ goods.price }}</div>
        
        <div style="margin-bottom:24px; line-height:1.6; color:#444; background:#f9f9f9; padding:16px; border-radius:8px">
          <div style="font-weight:bold; margin-bottom:8px">商品介绍：</div>
          {{ goods.description || '暂无详细介绍' }}
        </div>
        
        <div style="display:flex; gap:16px; align-items:center">
          <div style="color:#666">库存：{{ goods.stock }}</div>
          <el-button type="primary" size="large" @click="add" round>加入购物车</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../services/http'
import { addItem } from '../services/cart'

const route = useRoute()
const goods = ref(null)

onMounted(async () => {
  const { data } = await http.get(`/goods/${route.params.id}`)
  goods.value = data
})

const add = async () => {
  await addItem(goods.value.id, 1)
  ElMessage.success('已加入购物车')
}
</script>
