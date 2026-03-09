<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>购物车</b></div>
    <el-table :data="itemsView" stripe>
      <el-table-column label="图片" width="100">
        <template #default="{ row }">
          <img :src="row.cover" style="width:60px; height:60px; object-fit:cover; border-radius:4px" />
        </template>
      </el-table-column>
      <el-table-column prop="goodsId" label="商品ID" width="120" />
      <el-table-column prop="name" label="商品" />
      <el-table-column prop="price" label="单价" width="120" />
      <el-table-column prop="quantity" label="数量" width="120" />
      <el-table-column label="小计" width="120">
        <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
      </el-table-column>
    </el-table>
    <div style="margin-top:12px; display:flex; justify-content:space-between; align-items:center">
      <div>合计：<b>¥{{ total.toFixed(2) }}</b></div>
      <div>
        <el-button @click="clear" round>清空</el-button>
        <el-button type="primary" @click="checkout" round>生成订单</el-button>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listCart, clearCart } from '../services/cart'
import { createOrder, payOrder } from '../services/orders'
import http from '../services/http'
const items = ref([])
const total = ref(0)
const itemsView = ref([])
const load = async () => {
  items.value = (await listCart()).data
  const goodsMap = {}
  const list = (await http.get('/goods', { params:{ page:1, size:100 }})).data.records
  list.forEach(g=>goodsMap[g.id]={ name:g.name, price:Number(g.price||0), cover:g.cover })
  itemsView.value = items.value.map(i=>({ 
    goodsId:i.goodsId, 
    quantity:i.quantity, 
    name:(goodsMap[i.goodsId]?.name)||'', 
    price:(goodsMap[i.goodsId]?.price)||0,
    cover:(goodsMap[i.goodsId]?.cover)||'' 
  }))
  total.value = itemsView.value.reduce((s,i)=> s + i.price*i.quantity, 0)
}
onMounted(load)
const clear = async () => { await clearCart(); ElMessage.success('已清空'); await load() }
const checkout = async () => { 
  try {
    const { data:o } = await createOrder(); 
    ElMessage.success('订单已生成'); 
    await payOrder(o.id); 
    ElMessage.success('已支付'); 
    window.dispatchEvent(new CustomEvent('balance-updated'))
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}
</script>
