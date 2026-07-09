<template>
  <view class="page">
    <view class="form-card">
      <!-- 用户名（只读） -->
      <view class="field readonly">
        <text class="field-label">用户名</text>
        <text class="field-val">{{ user.username }}</text>
      </view>

      <!-- 昵称 -->
      <view class="field">
        <text class="field-label">昵称</text>
        <input class="field-inp" v-model="form.nickname" placeholder="请输入昵称" placeholder-style="color:#bbb;" />
      </view>

      <!-- 姓名 -->
      <view class="field">
        <text class="field-label">姓名</text>
        <input class="field-inp" v-model="form.name" placeholder="请输入姓名" placeholder-style="color:#bbb;" />
      </view>

      <!-- 手机号 -->
      <view class="field">
        <text class="field-label">手机号</text>
        <input class="field-inp" v-model="form.phone" type="number" maxlength="11" placeholder="请输入手机号" placeholder-style="color:#bbb;" />
      </view>

      <button class="save-btn" :loading="loading" @click="save">💾 保存修改</button>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { updateUser } from '@/api/index'

const user = ref({})
const form = reactive({ nickname: '', name: '', phone: '' })
const loading = ref(false)

onShow(() => {
  const u = uni.getStorageSync('user')
  if (u) {
    user.value = u
    form.nickname = u.nickname || ''
    form.name = u.name || ''
    form.phone = u.phone || ''
  }
})

async function save() {
  loading.value = true
  try {
    await updateUser(user.value.id, {
      nickname: form.nickname,
      name: form.name,
      phone: form.phone
    })
    Object.assign(user.value, { nickname: form.nickname, name: form.name, phone: form.phone })
    uni.setStorageSync('user', user.value)
    uni.showToast({ title: '修改成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 1000)
  } catch (e) {} finally { loading.value = false }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }
.form-card { background: #fff; border-radius: 24rpx; padding: 32rpx; box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.05); }

.field { padding: 24rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.field:last-of-type { border-bottom: none; }
.field-label { font-size: 24rpx; color: #999; font-weight: 600; display: block; margin-bottom: 12rpx; text-transform: uppercase; letter-spacing: 1rpx; }
.field-val { font-size: 30rpx; color: #bbb; line-height: 44rpx; }
.field-inp { font-size: 30rpx; width: 100%; height: 64rpx; line-height: 64rpx; color: #1a1a2e; }

.save-btn { margin-top: 40rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 50rpx; height: 92rpx; line-height: 92rpx; font-size: 30rpx; font-weight: 700; border: none; box-shadow: 0 6rpx 24rpx rgba(74,108,247,0.3); }
</style>
