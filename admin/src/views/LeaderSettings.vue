<template>
  <div class="page-card">
    <el-tabs v-model="activeTab" type="border-card" class="glass-tabs">
      <!-- 申请审核 -->
      <el-tab-pane label="申请审核" name="applications">
        <el-table :data="apps" v-loading="appLoading" class="glass-table" empty-text="暂无申请">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="userName" label="申请人" width="120" />
          <el-table-column prop="clubName" label="申请社团" width="160" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{row}">
              <el-tag :type="row.status===1?'success':row.status===2?'danger':'warning'" size="small">
                {{ ['待审核','已通过','已拒绝'][row.status] }}
              </el-tag>
            </template>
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
      </el-tab-pane>

      <!-- 手动设置 -->
      <el-tab-pane label="设置负责人" name="set">
        <div class="set-section">
          <h4 style="color:#d0d0d0;margin:0 0 16px;">为无负责人的社团设置负责人</h4>
          <el-table :data="noLeaderClubs" v-loading="nlLoading" class="glass-table" empty-text="所有社团都已有负责人">
            <el-table-column prop="id" label="社团ID" width="80" />
            <el-table-column prop="name" label="社团名称" width="160" />
            <el-table-column prop="description" label="简介" min-width="200" show-overflow-tooltip />
            <el-table-column label="操作" width="200">
              <template #default="{row}">
                <el-button size="small" type="primary" @click="openSetDialog(row)">设置负责人</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 移除负责人 -->
      <el-tab-pane label="移除负责人" name="remove">
        <div class="set-section">
          <h4 style="color:#d0d0d0;margin:0 0 16px;">移除社团的现任负责人</h4>
          <el-table :data="allClubs" v-loading="acLoading" class="glass-table" empty-text="暂无社团">
            <el-table-column prop="id" label="社团ID" width="80" />
            <el-table-column prop="name" label="社团名称" width="160" />
            <el-table-column prop="leaderName" label="负责人" width="120">
              <template #default="{row}">
                <el-tag v-if="row.leaderName" type="warning" size="small">{{ row.leaderName }}</el-tag>
                <el-tag v-else type="info" size="small">无</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140">
              <template #default="{row}">
                <el-button v-if="row.leaderId" size="small" type="danger" @click="removeLeader(row)">移除负责人</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 设置负责人弹窗 -->
    <el-dialog v-model="setShow" title="设置社团负责人" width="450">
      <el-form label-width="80px">
        <el-form-item label="社团">{{ setClub?.name }}</el-form-item>
        <el-form-item label="选择用户">
          <el-select v-model="selectedUser" filterable placeholder="搜索用户" style="width:100%">
            <el-option v-for="u in userList" :key="u.id" :label="`${u.name||u.username} (${u.id})`" :value="u.id"
              :disabled="u.role==='club_leader'" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="setShow=false">取消</el-button>
        <el-button type="primary" @click="doSetLeader" :disabled="!selectedUser">确认设置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getLeaderApplications, auditLeaderApplication,
  getNoLeaderClubs, getClubList,
  setClubLeader, removeClubLeader,
  getUserList
} from '@/api/all'

const activeTab = ref('applications')

// 申请审核
const apps = ref([]), appLoading = ref(false)
async function loadApps() { appLoading.value = true; try { apps.value = (await getLeaderApplications()).data } finally { appLoading.value = false } }
async function audit(id, status) {
  await auditLeaderApplication(id, status)
  ElMessage.success(status === 1 ? '已通过' : '已拒绝')
  loadApps(); loadNoLeader(); loadAllClubs()
}

// 设置负责人
const noLeaderClubs = ref([]), nlLoading = ref(false)
async function loadNoLeader() { nlLoading.value = true; try { noLeaderClubs.value = (await getNoLeaderClubs()).data } finally { nlLoading.value = false } }

const setShow = ref(false), setClub = ref(null), selectedUser = ref(null), userList = ref([])
async function openSetDialog(club) {
  setClub.value = club
  selectedUser.value = null
  userList.value = (await getUserList()).data.filter(u => u.status === 1)
  setShow.value = true
}
async function doSetLeader() {
  await setClubLeader(setClub.value.id, selectedUser.value)
  ElMessage.success('设置成功')
  setShow.value = false
  loadNoLeader(); loadAllClubs(); loadApps()
}

// 移除负责人
const allClubs = ref([]), acLoading = ref(false)
async function loadAllClubs() { acLoading.value = true; try { allClubs.value = (await getClubList()).data } finally { acLoading.value = false } }
async function removeLeader(club) {
  await ElMessageBox.confirm(`确定移除 ${club.leaderName} 的负责人身份？`, '警告', { type: 'warning' })
  await removeClubLeader(club.id)
  ElMessage.success('已移除')
  loadAllClubs(); loadNoLeader(); loadApps()
}

onMounted(() => { loadApps(); loadNoLeader(); loadAllClubs() })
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
.glass-tabs {
  --el-bg-color: transparent;
  --el-fill-color-blank: transparent;
}
.glass-table {
  --el-table-bg-color:transparent; --el-table-tr-bg-color:transparent;
  --el-table-header-bg-color:rgba(255,255,255,0.06); --el-table-border-color:rgba(255,255,255,0.08);
  --el-table-text-color:#d0d0d0; --el-table-header-text-color:#c0c0c0;
  --el-table-row-hover-bg-color:rgba(255,255,255,0.05);
}
.set-section { margin-top: 8px; }
</style>
