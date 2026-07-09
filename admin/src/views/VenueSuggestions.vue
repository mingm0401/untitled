<template>
  <div class="page-card">
    <div class="card-header">
      <h3 class="card-title">场地建议</h3>
    </div>
    <el-table :data="list" v-loading="loading" class="glass-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="userName" label="用户" width="100" />
      <el-table-column prop="venueName" label="场地" width="120" />
      <el-table-column prop="content" label="建议内容" min-width="300" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" width="170" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getVenueSuggestionList } from '@/api/all'
const list = ref([]), loading = ref(false)
onMounted(async () => { loading.value=true; try { list.value=(await getVenueSuggestionList()).data } finally { loading.value=false } })
</script>

<style scoped>
.page-card {
  background: rgba(255,255,255,0.08);
  backdrop-filter: blur(16px);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(255,255,255,0.08);
  box-shadow: 0 4px 24px rgba(0,0,0,0.2);
}
.card-header { display:flex; justify-content:space-between; align-items:center; margin-bottom:20px; }
.card-title { margin:0; font-size:18px; font-weight:700; color:#e8e8e8; }
.glass-table { --el-table-bg-color:transparent; --el-table-tr-bg-color:transparent; --el-table-header-bg-color:rgba(255,255,255,0.06); --el-table-border-color:rgba(255,255,255,0.08); --el-table-text-color:#d0d0d0; --el-table-header-text-color:#c0c0c0; --el-table-row-hover-bg-color:rgba(255,255,255,0.05); }
</style>
