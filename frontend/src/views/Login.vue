<template>
  <div class="wrap">
    <div class="box card">
      <h2>通讯录管理系统</h2>
      <p class="sub">CONTACT MANAGEMENT SYSTEM</p>
      <el-form :model="form" @submit.prevent="submit">
        <el-form-item>
          <el-input v-model="form.username" :placeholder="isReg ? '用户名（3-20位字母/数字/下划线）' : '用户名或手机号'" size="large" />
        </el-form-item>
        <el-form-item v-if="isReg">
          <el-input v-model="form.nickname" placeholder="姓名/昵称（选填）" size="large" />
        </el-form-item>
        <el-form-item v-if="isReg">
          <el-input v-model="form.phone" placeholder="手机号（选填，11位）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" show-password :placeholder="isReg ? '密码（8-20位）' : '密码'" size="large" @keyup.enter="submit" />
        </el-form-item>
        <el-form-item v-if="isReg">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="确认密码（8-20位）" size="large" @keyup.enter="submit" />
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">{{ isReg ? '注册' : '登录' }}</el-button>
      </el-form>
      <div class="switch" @click="toggleMode">{{ isReg ? '已有账号？去登录' : '没有账号？注册' }}</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import { setSession } from '../store'

const router = useRouter()
const isReg = ref(false)
const loading = ref(false)
const form = reactive({ username: '', password: '', confirmPassword: '', nickname: '', phone: '' })

function toggleMode() {
  isReg.value = !isReg.value
  form.password = ''
  form.confirmPassword = ''
}

async function submit() {
  if (!form.username || !form.password) return ElMessage.warning('请输入用户名和密码')
  if (isReg.value) {
    if (!/^[A-Za-z0-9_]{3,20}$/.test(form.username.trim())) {
      return ElMessage.warning('用户名需为 3~20 位字母、数字或下划线')
    }
    if (form.password.length < 8 || form.password.length > 20) {
      return ElMessage.warning('密码长度需为 8~20 位')
    }
    if (form.password !== form.confirmPassword) {
      return ElMessage.warning('两次输入的密码不一致')
    }
    if (form.phone && !/^1[3-9]\d{9}$/.test(form.phone.trim())) {
      return ElMessage.warning('手机号格式不正确')
    }
  }
  loading.value = true
  try {
    if (isReg.value) {
      await http.post('/auth/register', form)
      ElMessage.success('注册成功，请登录')
      isReg.value = false
      form.password = ''
      form.confirmPassword = ''
    } else {
      const r = await http.post('/auth/login', { username: form.username, password: form.password })
      setSession(r.token, r.user)
      router.push('/home')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; }
.box { width: 380px; padding: 36px 32px; text-align: center; }
h2 { margin: 0 0 4px; }
.sub { margin: 0 0 24px; color: var(--muted); font-size: 12px; letter-spacing: 1px; }
.switch { margin-top: 16px; color: var(--el-color-primary); cursor: pointer; font-size: 13px; }
</style>
