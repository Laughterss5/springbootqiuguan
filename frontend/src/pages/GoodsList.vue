<template>
  <div class="card" style="padding:16px">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px">
      <div style="font-size:24px; font-weight:bold">体育器材商城</div>
      <el-button type="primary" size="large" @click="toCart">
        <el-icon style="margin-right:6px"><ShoppingCart /></el-icon>
        我的购物车
      </el-button>
    </div>
    <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
      <el-select v-model="categoryId" placeholder="选择分类" clearable style="width:180px" @change="onFilter">
        <el-option :label="'全部分类'" :value="undefined" />
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-input v-model="q" placeholder="搜索商品名称" clearable style="width:220px" @keyup.enter.native="onFilter" />
      <el-button type="primary" @click="onFilter" round>搜索</el-button>
    </div>
    <div class="grid">
      <el-card v-for="g in goods" :key="g.id" class="card" shadow="hover">
        <img :src="g.cover" style="width:100%; height:150px; object-fit:cover; border-radius:8px" />
        <div style="margin-top:8px; font-weight:600">{{ g.name }}</div>
        <div style="color:#a1a1aa; font-size: 12px">{{ g.category }}</div>
        <div style="color:#a1a1aa">库存：{{ g.stock }}</div>
        <div style="margin-top:8px; display:flex; justify-content:space-between; align-items:center">
          <span class="price">¥{{ g.price }}</span>
          <div>
            <el-button type="primary" size="small" @click="add(g.id)" round>加入购物车</el-button>
            <el-button size="small" @click="toDetail(g.id)" round>详情</el-button>
          </div>
        </div>
      </el-card>
    </div>
    <div style="display:flex; justify-content:space-between; align-items:center; margin-top:12px">
      <el-button type="success" @click="toCart" round>查看购物车</el-button>
      <el-pagination background layout="prev, pager, next, sizes, total" :current-page="page" :page-size="size" :total="total" :page-sizes="[8,12,16,24]" @current-change="onPage" @size-change="onSize" />
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { addItem } from '../services/cart'
import http from '../services/http'
const goods = ref([])
const categories = ref([])
const page = ref(1)
const size = ref(12)
const total = ref(0)
const q = ref('')
const categoryId = ref()
const router = useRouter()
const loadCategories = async () => {
  try {
    const { data } = await http.get('/goods/categories')
    categories.value = data
  } catch (e) {
    categories.value = []
  }
}
const loadGoods = async () => {
  const { data } = await http.get('/goods', { params:{ page: page.value, size: size.value, q: q.value || undefined, categoryId: categoryId.value }})
  goods.value = data.records
  total.value = data.total ?? goods.value.length
}
onMounted(async () => { await loadCategories(); await loadGoods() })
const add = async (id) => { await addItem(id, 1); ElMessage.success('已加入购物车') }
const toDetail = (id) => { router.push(`/goods/${id}`) }
const toCart = () => router.push('/cart')
const onPage = (p) => { page.value = p; loadGoods() }
const onSize = (s) => { size.value = s; page.value = 1; loadGoods() }
const onFilter = () => { page.value = 1; loadGoods() }
</script>
