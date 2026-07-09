<template>
  <view class="page">
    <!-- 社团信息卡片 -->
    <view class="club-hero">
      <view class="club-avatar-large">{{ club.name ? club.name.charAt(0) : '?' }}</view>
      <text class="club-name">{{ club.name }}</text>
      <text class="club-desc">{{ club.description }}</text>
      <view class="club-meta">
        <text class="meta-item">👤 {{ club.leaderName }}</text>
      </view>
    </view>

    <!-- 已加入本社团 -->
    <view class="joined-badge" v-if="joinedThis">
      <text class="joined-icon">✅</text>
      <text class="joined-text">你已是该社团成员</text>
    </view>

    <!-- 已加入其他社团 -->
    <view class="joined-other" v-else-if="joinedOther">
      <text class="other-icon">⚠️</text>
      <text class="other-title">你已加入其他社团</text>
      <text class="other-desc">每人只能加入一个社团，请先退出当前社团再申请</text>
    </view>

    <!-- 未加入任何社团，可申请 -->
    <button class="apply-btn" :loading="loading" @click="apply" v-else>
      <text class="apply-icon">✋</text> 申请加入
    </button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getClubDetail, applyClub, myClub } from '@/api/index'

const club = ref({}), loading = ref(false)
const joinedThis = ref(false)
const joinedOther = ref(false)
const user = uni.getStorageSync('user') || {}

onLoad((opt) => {
  getClubDetail(opt.id).then(r => { club.value = r.data })
  if (user.id) {
    myClub(user.id).then(r => {
      if (r.data && r.data.id == opt.id) {
        joinedThis.value = true
      } else if (r.data && r.data.id != opt.id) {
        joinedOther.value = true
      }
    }).catch(() => {
      // myClub 返回失败 = 未加入任何社团
      joinedThis.value = false
      joinedOther.value = false
    })
  }
})

async function apply() {
  if (!user.id) { uni.showToast({ title: '请先登录', icon: 'none' }); return }
  loading.value = true
  try {
    await applyClub(user.id, club.value.id)
    uni.showToast({ title: '申请已提交', icon: 'success' })
    joinedThis.value = true
    joinedOther.value = false
  } catch (e) {} finally { loading.value = false }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }

.club-hero { background: #fff; border-radius: 24rpx; padding: 48rpx 32rpx; text-align: center; box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.06); }
.club-avatar-large { width: 120rpx; height: 120rpx; border-radius: 30rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; font-size: 56rpx; font-weight: 800; display: flex; align-items: center; justify-content: center; margin: 0 auto 24rpx; box-shadow: 0 8rpx 30rpx rgba(74,108,247,0.25); }
.club-name { font-size: 38rpx; font-weight: 800; color: #1a1a2e; display: block; }
.club-desc { font-size: 28rpx; color: #666; display: block; margin-top: 14rpx; line-height: 1.6; }
.club-meta { margin-top: 24rpx; display: flex; justify-content: center; }
.meta-item { font-size: 24rpx; color: #999; background: #f5f7fa; padding: 8rpx 24rpx; border-radius: 20rpx; }

/* 申请按钮 */
.apply-btn { margin-top: 32rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 50rpx; height: 96rpx; line-height: 96rpx; font-size: 32rpx; font-weight: 700; border: none; display: flex; align-items: center; justify-content: center; gap: 12rpx; box-shadow: 0 8rpx 30rpx rgba(74,108,247,0.3); }
.apply-icon { font-size: 36rpx; }

/* 已是本社成员 */
.joined-badge { margin-top: 32rpx; padding: 36rpx; background: linear-gradient(135deg, #e8f8ef, #d4edda); border-radius: 20rpx; text-align: center; border: 2rpx solid rgba(103,194,58,0.2); }
.joined-icon { font-size: 40rpx; display: block; }
.joined-text { font-size: 28rpx; color: #67C23A; font-weight: 700; display: block; margin-top: 8rpx; }

/* 已加入其他社团 */
.joined-other { margin-top: 32rpx; padding: 36rpx; background: linear-gradient(135deg, #fef5e7, #fdebd0); border-radius: 20rpx; text-align: center; border: 2rpx solid rgba(230,162,60,0.2); }
.other-icon { font-size: 40rpx; display: block; }
.other-title { font-size: 28rpx; color: #E6A23C; font-weight: 700; display: block; margin-top: 8rpx; }
.other-desc { font-size: 24rpx; color: #999; display: block; margin-top: 10rpx; line-height: 1.5; }
</style>
