<template>
  <view class="page">
    <!-- 头部 -->
    <view class="header">
      <text class="title">创建账号</text>
      <text class="sub">注册后即可加入社团，参与活动</text>
    </view>

    <!-- 表单 -->
    <view class="form-card">
      <view class="input-group">
        <text class="input-icon">👤</text>
        <input class="inp" v-model="form.username" placeholder="请输入用户名" placeholder-style="color:#bbb;" />
      </view>
      <view class="input-group">
        <text class="input-icon">✏️</text>
        <input class="inp" v-model="form.nickname" placeholder="请输入昵称（选填）" placeholder-style="color:#bbb;" />
      </view>
      <view class="input-group">
        <text class="input-icon">🔒</text>
        <input class="inp" v-model="form.password" type="password" placeholder="请输入密码" placeholder-style="color:#bbb;" />
      </view>
      <view class="input-group">
        <text class="input-icon">🔒</text>
        <input class="inp" v-model="rePassword" type="password" placeholder="请确认密码" placeholder-style="color:#bbb;" />
      </view>

      <button class="submit-btn" :loading="loading" @click="doRegister">注 册</button>

      <view class="link-row">
        <text>已有账号？</text>
        <text class="link" @click="goLogin">立即登录 →</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { register } from '@/api/index'

const form = reactive({ username: '', nickname: '', password: '' })
const rePassword = ref('')
const loading = ref(false)

async function doRegister() {
  if (!form.username) { uni.showToast({ title: '请输入用户名', icon: 'none' }); return }
  if (!form.password) { uni.showToast({ title: '请输入密码', icon: 'none' }); return }
  if (form.password.length < 6) { uni.showToast({ title: '密码至少6位', icon: 'none' }); return }
  if (form.password !== rePassword.value) { uni.showToast({ title: '两次密码不一致', icon: 'none' }); return }

  loading.value = true
  try {
    const r = await register({
      username: form.username,
      password: form.password,
      nickname: form.nickname || form.username
    })
    // 注册成功，自动登录
    uni.setStorageSync('user', r.data.user)
    uni.setStorageSync('token', r.data.token)
    uni.setStorageSync('role', 'user')
    uni.showToast({ title: '注册成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/index/index' })
    }, 1000)
  } catch (e) {} finally { loading.value = false }
}

function goLogin() { uni.navigateBack() }
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; }

.header { padding: 60rpx 40rpx 40rpx; text-align: center; background: linear-gradient(160deg, #5B8DEF 0%, #4A6CF7 40%, #6C5CE7 100%); }
.title { font-size: 44rpx; font-weight: 800; color: #fff; letter-spacing: 2rpx; }
.sub { font-size: 26rpx; color: rgba(255,255,255,0.75); margin-top: 12rpx; display: block; }

.form-card { margin: 30rpx; background: #fff; border-radius: 24rpx; padding: 44rpx 30rpx; box-shadow: 0 4px 24px rgba(0,0,0,0.08); }

.input-group { display: flex; align-items: center; background: #f5f7fa; border-radius: 14rpx; padding: 0 20rpx; margin-bottom: 20rpx; border: 2rpx solid transparent; transition: border-color 0.3s; }
.input-group:focus-within { border-color: #5B8DEF; background: #fff; }
.input-icon { font-size: 32rpx; margin-right: 12rpx; }
.inp { flex: 1; height: 88rpx; font-size: 28rpx; }

.submit-btn { margin-top: 12rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 45rpx; height: 92rpx; line-height: 92rpx; font-size: 32rpx; font-weight: 700; border: none; box-shadow: 0 6px 20px rgba(74,108,247,0.3); }

.link-row { text-align: center; margin-top: 32rpx; font-size: 26rpx; color: #999; }
.link { color: #5B8DEF; font-weight: 600; }
</style>
