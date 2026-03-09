<template>
  <div class="card" style="padding:16px">
    <div class="card-head"><b>场馆评价</b></div>
    <div style="margin:12px 0; display:flex; gap:12px; align-items:center">
      <span>评分</span>
      <el-rate v-model="rating" />
      <el-input v-model="comment" type="textarea" :rows="2" placeholder="写下你的评价" style="max-width:420px" />
      <el-button type="primary" @click="submit" round>提交评价</el-button>
    </div>
    <el-table :data="items" stripe>
      <el-table-column prop="userId" label="用户" width="120" />
      <el-table-column prop="rating" label="评分" width="120" />
      <el-table-column prop="comment" label="内容" />
    </el-table>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { listByVenue, createReview } from '../services/reviews'
import { ElMessage } from 'element-plus'
const route = useRoute()
const venueId = Number(route.params.id)
const items = ref([])
const rating = ref(5)
const comment = ref('')
const load = async () => { const { data } = await listByVenue(venueId); items.value = data }
onMounted(load)
const submit = async () => {
  await createReview({ venueId, rating: rating.value, comment: comment.value })
  ElMessage.success('评价已提交')
  comment.value=''; rating.value=5
  await load()
}
</script>
