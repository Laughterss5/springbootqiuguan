<template>
  <div class="mall-container">
    <!-- 顶部导航条 -->
    <div class="nav-bar">
      <div class="logo">
        <el-icon class="icon"><Goods /></el-icon>
        <span>器材商城</span>
      </div>
      <div class="search-bar">
        <el-input 
          v-model="q" 
          placeholder="搜索商品名称" 
          clearable 
          class="search-input"
          @keyup.enter.native="onFilter"
        >
          <template #append>
            <el-button type="danger" @click="onFilter" icon="Search">搜索</el-button>
          </template>
        </el-input>
      </div>
      <el-button type="danger" class="cart-btn" @click="toCart" plain>
        <el-icon><ShoppingCart /></el-icon>
        我的购物车
      </el-button>
    </div>

    <!-- 分类筛选区 -->
    <div class="filter-section">
      <div class="filter-row">
        <span class="label">分类：</span>
        <div class="tags">
          <span 
            :class="['tag', !categoryId ? 'active' : '']" 
            @click="selectCategory(undefined)"
          >全部</span>
          <span 
            v-for="c in categories" 
            :key="c.id" 
            :class="['tag', categoryId === c.id ? 'active' : '']" 
            @click="selectCategory(c.id)"
          >
            {{ c.name }}
          </span>
        </div>
      </div>
    </div>

    <!-- 商品列表 -->
    <div class="goods-grid">
      <div v-for="g in goods" :key="g.id" class="goods-item" @click="toDetail(g.id)">
        <div class="img-wrapper">
          <img :src="g.cover" :alt="g.name" />
        </div>
        <div class="info">
          <div class="price">
            <span class="symbol">¥</span>
            <span class="val">{{ g.price }}</span>
          </div>
          <div class="name" :title="g.name">
            <span class="tag-self">自营</span>
            {{ g.name }}
          </div>
          <div class="extra">
            <span class="comment">库存 {{ g.stock }}</span>
            <span class="shop">器材自营旗舰店</span>
          </div>
          <div class="actions" @click.stop>
            <el-button type="danger" size="small" plain @click="add(g.id)">
              <el-icon><ShoppingCart /></el-icon> 加入购物车
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar">
      <el-pagination 
        background 
        layout="prev, pager, next, jumper" 
        :current-page="page" 
        :page-size="size" 
        :total="total" 
        @current-change="onPage" 
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { Search, ShoppingCart, Goods } from '@element-plus/icons-vue'
import { addItem } from '../services/cart'
import http from '../services/http'

const goods = ref([])
const categories = ref([])
const page = ref(1)
const size = ref(20)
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
    const params = {
      page: page.value,
      size: size.value,
      q: q.value || undefined
    }
    // Only add categoryId if it has a value (not undefined/null)
    if (categoryId.value !== undefined && categoryId.value !== null) {
      params.categoryId = categoryId.value
    }
    
    const { data } = await http.get('/goods', { params })
    goods.value = data.records
    total.value = data.total ?? goods.value.length
  }

const selectCategory = (id) => {
  categoryId.value = id
  page.value = 1
  loadGoods()
}

onMounted(async () => { await loadCategories(); await loadGoods() })

const add = async (id) => { await addItem(id, 1); ElMessage.success('已加入购物车') }
const toDetail = (id) => { router.push(`/goods/${id}`) }
const toCart = () => router.push('/cart')
const onPage = (p) => { page.value = p; loadGoods() }
const onFilter = () => { page.value = 1; loadGoods() }
</script>

<style scoped>
.mall-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: #f4f4f4;
  min-height: 100vh;
}

/* 顶部导航 */
.nav-bar {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 20px;
  margin-bottom: 16px;
  border-radius: 8px;
}
.logo {
  font-size: 24px;
  font-weight: 800;
  color: #e4393c;
  display: flex;
  align-items: center;
  margin-right: 40px;
}
.logo .icon {
  font-size: 32px;
  margin-right: 8px;
}
.search-bar {
  flex: 1;
  max-width: 600px;
}
:deep(.search-input .el-input-group__append) {
  background-color: #e4393c;
  border-color: #e4393c;
  color: #fff;
  font-weight: bold;
}
:deep(.search-input .el-input-group__append:hover) {
  background-color: #c9191c;
}
.cart-btn {
  margin-left: auto;
  border-color: #e3e4e5;
  color: #e4393c;
}
.cart-btn:hover {
  background: #fdfdfd;
  border-color: #e4393c;
}

/* 筛选区 */
.filter-section {
  background: #fff;
  padding: 16px 20px;
  margin-bottom: 16px;
  border-radius: 8px;
}
.filter-row {
  display: flex;
  align-items: flex-start;
  font-size: 14px;
}
.filter-row .label {
  color: #999;
  width: 60px;
  padding-top: 4px;
}
.filter-row .tags {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.tag {
  cursor: pointer;
  padding: 4px 12px;
  color: #666;
  border-radius: 4px;
}
.tag:hover {
  color: #e4393c;
}
.tag.active {
  background: #e4393c;
  color: #fff;
}

/* 商品列表 Grid */
.goods-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
}
@media (max-width: 1200px) {
  .goods-grid { grid-template-columns: repeat(4, 1fr); }
}
@media (max-width: 900px) {
  .goods-grid { grid-template-columns: repeat(3, 1fr); }
}

.goods-item {
  background: #fff;
  border: 1px solid #fff;
  padding: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border-radius: 4px;
}
.goods-item:hover {
  border-color: #e9e9e9;
  box-shadow: 0 0 10px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

.img-wrapper {
  width: 100%;
  height: 200px;
  margin-bottom: 12px;
  overflow: hidden;
  border-radius: 4px;
}
.img-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info {
  display: flex;
  flex-direction: column;
}

.price {
  color: #e4393c;
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 8px;
}
.price .symbol {
  font-size: 14px;
  margin-right: 2px;
}

.name {
  height: 40px;
  line-height: 20px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  font-size: 13px;
  color: #333;
  margin-bottom: 6px;
}
.tag-self {
  background: #e4393c;
  color: #fff;
  font-size: 12px;
  padding: 0 4px;
  border-radius: 2px;
  margin-right: 4px;
  font-weight: normal;
  vertical-align: middle;
}

.extra {
  font-size: 12px;
  color: #a7a7a7;
  margin-bottom: 8px;
  display: flex;
  justify-content: space-between;
}
.shop {
  color: #999;
}

.actions {
  display: flex;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
}
.goods-item:hover .actions {
  opacity: 1;
}

.pagination-bar {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
