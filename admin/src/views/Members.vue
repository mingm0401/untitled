<template>
  <div class="page-card">
    <div class="card-header">
      <h3 class="card-title">成员审核</h3>
    </div>
    <el-table :data="list" v-loading="loading" class="glass-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="userName" label="申请人" width="100" />
      <el-table-column prop="clubName" label="申请社团" width="120" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.status===1?'success':row.status===2?'danger':'warning'" size="small">{{ ['待审核','已通过','已拒绝'][row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="170" />
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <template v-if="row.status===0">
            <el-button size="small" link type="success" @click="audit(row.id,1)">通过</el-button>
            <el-button size="small" link type="danger" @click="audit(row.id,2)">拒绝</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMemberList, auditMember } from '@/api/all'
import { ElMessage } from 'element-plus'
const list = ref([]), loading = ref(false)
onMounted(load)
async function load() { loading.value=true; try { list.value=(await getMemberList()).data } finally { loading.value=false } }
async function audit(id, status) { await auditMember(id, status); ElMessage.success(status===1?'已通过':'已拒绝'); load() }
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
