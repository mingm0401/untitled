<template>
  <view class="page">
    <view class="header">
      <text class="header-title">成员管理</text>
      <text class="header-sub">审核入社申请，管理已有成员</text>
    </view>

    <view v-if="!list.length" class="empty">
      <text class="empty-icon">👥</text>
      <text class="empty-text">暂无成员记录</text>
    </view>

    <view class="member-card" v-for="m in list" :key="m.id">
      <view class="mc-top">
        <view class="mc-avatar">{{ (m.userName||'?').charAt(0) }}</view>
        <view class="mc-info">
          <text class="mc-name">{{ m.userName }}</text>
          <text class="mc-club">申请加入：{{ m.clubName }}</text>
        </view>
        <view class="mc-status" :class="'st'+m.status">
          {{ ['待审核','已通过','已拒绝'][m.status] }}
        </view>
      </view>

      <!-- 待审核：通过/拒绝 -->
      <view class="mc-actions" v-if="m.status===0">
        <button class="btn-approve" @click="audit(m.id,1)">✅ 通过</button>
        <button class="btn-reject" @click="audit(m.id,2)">❌ 拒绝</button>
      </view>

      <!-- 已通过：可移除 -->
      <view class="mc-actions" v-if="m.status===1">
        <button class="btn-remove" @click="remove(m)">🗑️ 移出社团</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMemberList, auditMember, removeMember, myClub } from '@/api/index'
const list = ref([])

onShow(async () => {
  await loadData()
})

async function loadData() {
  const user = uni.getStorageSync('user')
  try {
    const r = await myClub(user.id)
    const members = await getMemberList(r.data.id)
    list.value = members.data
  } catch (e) {
    list.value = []
  }
}

async function audit(id, status) {
  await auditMember(id, status)
  uni.showToast({ title: status===1?'已通过':'已拒绝', icon: status===1?'success':'none' })
  await loadData()
}

async function remove(m) {
  uni.showModal({
    title: '移出社团',
    content: `确定要将 ${m.userName} 移出社团吗？`,
    success: async (res) => {
      if (res.confirm) {
        await removeMember(m.id)
        uni.showToast({ title: '已移除', icon: 'success' })
        await loadData()
      }
    }
  })
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }
.header { padding: 12rpx 0 24rpx; }
.header-title { font-size: 34rpx; font-weight: 800; color: #1a1a2e; display: block; }
.header-sub { font-size: 24rpx; color: #999; margin-top: 6rpx; display: block; }

.member-card { background: #fff; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.04); }
.mc-top { display: flex; align-items: center; gap: 16rpx; }
.mc-avatar { width: 72rpx; height: 72rpx; border-radius: 20rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; font-size: 32rpx; font-weight: 700; display: flex; align-items: center; justify-content: center; }
.mc-info { flex: 1; }
.mc-name { font-size: 28rpx; font-weight: 700; color: #1a1a2e; display: block; }
.mc-club { font-size: 22rpx; color: #999; margin-top: 4rpx; display: block; }
.mc-status { font-size: 22rpx; padding: 6rpx 16rpx; border-radius: 20rpx; font-weight: 600; }
.mc-status.st0 { background: #fef5e7; color: #E6A23C; }
.mc-status.st1 { background: #e8f8ef; color: #67C23A; }
.mc-status.st2 { background: #fff0f0; color: #F56C6C; }

.mc-actions { display: flex; gap: 16rpx; margin-top: 20rpx; padding-top: 20rpx; border-top: 1rpx solid #f0f0f0; }
.btn-approve { flex: 1; background: linear-gradient(135deg, #67C23A, #5DAF30); color: #fff; border-radius: 14rpx; height: 68rpx; line-height: 68rpx; font-size: 26rpx; font-weight: 600; border: none; }
.btn-reject { flex: 1; background: #f5f5f5; color: #999; border-radius: 14rpx; height: 68rpx; line-height: 68rpx; font-size: 26rpx; font-weight: 600; border: none; }
.btn-remove { flex: 1; background: linear-gradient(135deg, #F56C6C, #e74c3c); color: #fff; border-radius: 14rpx; height: 68rpx; line-height: 68rpx; font-size: 26rpx; font-weight: 600; border: none; }

.empty { text-align: center; padding: 100rpx 0; }
.empty-icon { font-size: 72rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; display: block; margin-top: 16rpx; }
</style>
