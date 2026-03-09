<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>我的订单</b></div>
    <el-table :data="orders" stripe @expand-change="onExpand">
      <el-table-column type="expand">
        <template #default="{ row }">
          <div style="padding:8px 16px">
            <div style="margin-bottom:8px; color:#94a3b8">订单明细</div>
            <el-table :data="row.items || []" size="small">
              <el-table-column label="商品">
                <template #default="{ row: it }">{{ it.goodsName || it.name }}</template>
              </el-table-column>
              <el-table-column prop="price" label="单价" width="120" />
              <el-table-column prop="quantity" label="数量" width="100" />
              <el-table-column label="小计" width="120">
                <template #default="{ row: it }">¥{{ (it.price * it.quantity).toFixed(2) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="id" label="订单ID" width="120" />
      <el-table-column prop="amount" label="金额" width="120" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status==='PAID'?'success':'warning'">
            {{ row.status === 'PAID' ? '已支付' : '待支付' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 'CREATED'" type="primary" size="small" @click="pay(row)" round>点击付钱</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="onPage" style="margin-top:12px" />
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { myOrders, payOrder } from '../services/orders'
import http from '../services/http'
const orders = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const load = async () => { const { data } = await myOrders({ page: page.value, size: size.value }); orders.value = data.records; total.value = data.total }
onMounted(load)
const onPage = (p) => { page.value = p; load() }
const loadItems = async (order) => {
  if (order.items) return
  const { data } = await http.get(`/orders/${order.id}/items`)
  order.items = data
}
const onExpand = (row, expanded) => { if (expanded) loadItems(row) }
const pay = async (row) => {
  try {
    await ElMessageBox.confirm(`确认支付 ¥${row.amount} 吗？`, '支付确认', { confirmButtonText: '支付', cancelButtonText: '取消', type: 'warning' })
    await payOrder(row.id)
    ElMessage.success('支付成功')
    load()
  } catch (e) {
    if (e !== 'cancel') {
      const msg = e.response?.data?.message || '支付失败，余额可能不足'
      ElMessage.error(msg)
    }
  }
}
</script>
