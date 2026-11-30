<template>
  <div class="layout">
    <aside class="side" :class="{ collapsed }">
      <div class="brand">
        <el-icon class="logo" :size="38"><Notebook /></el-icon>
        <div v-if="!collapsed"><b>通讯录管理</b><small>CONTACT SYSTEM</small></div>
      </div>
      <div v-if="!collapsed" class="group-title">工作区</div>
      <router-link v-for="m in menus" :key="m.path" :to="m.path" class="menu" active-class="active">
        <el-icon :size="18"><component :is="m.icon" /></el-icon>
        <span v-if="!collapsed">{{ m.title }}</span>
      </router-link>
      <div class="side-foot" v-if="!collapsed">
        <div class="menu" @click="toggleDark"><el-icon :size="18"><Moon /></el-icon><span>{{ dark ? '浅色模式' : '深色模式' }}</span></div>
        <small>© 2026 通讯录管理系统 v1.0</small>
      </div>
    </aside>

    <div class="main">
      <header class="top">
        <el-icon class="pointer" :size="20" @click="collapsed = !collapsed"><Fold /></el-icon>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>通讯录管理系统</el-breadcrumb-item>
          <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>
        <div class="spacer"></div>
        <el-input ref="searchRef" v-model="kw" placeholder="搜索联系人" :prefix-icon="Search" style="width: 260px" @keyup.enter="doSearch">
          <template #suffix><kbd>Ctrl K</kbd></template>
        </el-input>
        <el-icon class="pointer" :size="20" @click="toggleDark"><Sunny v-if="dark" /><Moon v-else /></el-icon>
        <el-dropdown @command="onCmd">
          <div class="me pointer">
            <Avatar :name="session.user && session.user.nickname" :size="32" />
            <span>{{ session.user && session.user.nickname }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人资料</el-dropdown-item>
              <el-dropdown-item command="pwd">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>
      <main class="content"><router-view :key="$route.fullPath" /></main>
    </div>

    <el-dialog v-model="profileVisible" title="个人资料" width="420px">
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="用户名"><el-input :model-value="session.user && session.user.username" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="profileForm.nickname" maxlength="50" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="profileForm.phone" placeholder="11位手机号（选填）" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="profileForm.email" placeholder="电子邮箱（选填）" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="profileVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form label-width="80px">
        <el-form-item label="原密码"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="pwd.newPassword" type="password" show-password placeholder="8-20位字符" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="changePwd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Odometer, User, Folder, UserFilled, Search, Moon, Sunny, Fold, Notebook } from '@element-plus/icons-vue'
import http from '../api'
import { session, setSession, clearSession } from '../store'
import Avatar from '../components/Avatar.vue'

const router = useRouter()
const collapsed = ref(false)
const dark = ref(localStorage.getItem('dark') === '1')
const kw = ref('')
const searchRef = ref()
const profileVisible = ref(false)
const profileForm = reactive({ nickname: '', phone: '', email: '' })
const pwdVisible = ref(false)
const pwd = ref({ oldPassword: '', newPassword: '' })
const isAdmin = computed(() => session.user && session.user.role === 'ADMIN')
const menus = computed(() => [
  { path: '/home', title: '工作台', icon: Odometer },
  { path: '/contact', title: '联系人', icon: User },
  { path: '/group', title: '分组管理', icon: Folder },
  ...(isAdmin.value ? [{ path: '/user', title: '用户管理', icon: UserFilled }] : [])
])

function applyDark() {
  document.documentElement.classList.toggle('dark', dark.value)
}
function toggleDark() {
  dark.value = !dark.value
  localStorage.setItem('dark', dark.value ? '1' : '0')
  applyDark()
}
function doSearch() {
  router.push({ path: '/contact', query: { keyword: kw.value } })
}
function onKey(e) {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
    e.preventDefault()
    searchRef.value && searchRef.value.focus()
  }
}
function logout() {
  clearSession()
  router.push('/login')
}
function onCmd(c) {
  if (c === 'profile') {
    Object.assign(profileForm, {
      nickname: (session.user && session.user.nickname) || '',
      phone: (session.user && session.user.phone) || '',
      email: (session.user && session.user.email) || ''
    })
    profileVisible.value = true
  } else if (c === 'pwd') {
    pwd.value = { oldPassword: '', newPassword: '' }
    pwdVisible.value = true
  } else {
    logout()
  }
}
async function saveProfile() {
  if (!profileForm.nickname.trim()) return ElMessage.warning('昵称不能为空')
  const updated = await http.put('/auth/me', profileForm)
  setSession(localStorage.getItem('token'), updated)
  ElMessage.success('个人资料已更新')
  profileVisible.value = false
}
async function changePwd() {
  if (!pwd.value.newPassword || pwd.value.newPassword.length < 8 || pwd.value.newPassword.length > 20) {
    return ElMessage.warning('新密码长度需为 8~20 位')
  }
  await http.put('/auth/password', pwd.value)
  ElMessage.success('密码已修改，请重新登录')
  pwdVisible.value = false
  logout()
}

onMounted(() => {
  applyDark()
  window.addEventListener('keydown', onKey)
})
onBeforeUnmount(() => window.removeEventListener('keydown', onKey))
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }
.side { width: 220px; background: var(--card); border-right: 1px solid var(--line); padding: 16px 12px; display: flex; flex-direction: column; gap: 4px; transition: width 0.2s; }
.side.collapsed { width: 64px; }
.brand { display: flex; align-items: center; gap: 10px; padding: 4px 6px 16px; }
.brand small { display: block; font-size: 10px; letter-spacing: 2px; color: var(--muted); }
.logo { color: var(--el-color-primary); flex-shrink: 0; }
.group-title { font-size: 12px; color: var(--muted); padding: 8px 10px; }
.menu { display: flex; align-items: center; gap: 10px; padding: 11px 12px; border-radius: 10px; color: var(--text); text-decoration: none; cursor: pointer; }
.menu:hover { background: var(--bg); }
.menu.active { background: var(--el-color-primary-light-9); color: var(--el-color-primary); font-weight: 600; }
.side-foot { margin-top: auto; display: flex; flex-direction: column; gap: 8px; }
.side-foot small { color: var(--muted); font-size: 11px; padding-left: 10px; }
.main { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.top { height: 64px; display: flex; align-items: center; gap: 16px; padding: 0 24px; background: var(--card); border-bottom: 1px solid var(--line); }
.spacer { flex: 1; }
.me { display: flex; align-items: center; gap: 8px; }
.content { padding: 24px; }
kbd { font-size: 11px; color: var(--muted); }
</style>
