<template>
  <div>
    <div class="page-head">
      <div>
        <h2>用户管理</h2>
        <p>管理员与普通用户的账号管理</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openForm()">新增用户</el-button>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索用户名、昵称或手机号" :prefix-icon="Search" clearable style="width: 300px" @input="load" />
        <el-select v-model="role" placeholder="全部角色" clearable style="width: 140px" @change="load">
          <el-option label="管理员" value="ADMIN" />
          <el-option label="普通用户" value="USER" />
        </el-select>
        <div class="grow"></div>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table :data="list" v-loading="loading">
        <el-table-column label="用户" min-width="200">
          <template #default="{ row }">
            <div class="cell-user">
              <Avatar :name="row.nickname" />
              <div>
                <b>{{ row.nickname }}</b>
                <small>@{{ row.username }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" min-width="180">
          <template #default="{ row }">
            <div>{{ row.phone || '未填写' }}</div>
            <small class="muted">{{ row.email || '未填写' }}</small>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.role === 'ADMIN'" type="danger">管理员</el-tag>
            <el-tag v-else>普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="toggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="140" />
        <el-table-column label="操作" width="200" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑用户' : '新增用户'" width="460px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="form.username" :disabled="!!form.id" placeholder="3-20位字母/数字/下划线" /></el-form-item>
        <el-form-item v-if="!form.id" label="密码"><el-input v-model="form.password" type="password" show-password placeholder="8-20位密码" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" placeholder="11位手机号（选填）" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="form.role">
            <el-radio value="USER">普通用户</el-radio>
            <el-radio value="ADMIN">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import http from '../api'
import Avatar from '../components/Avatar.vue'

const list = ref([])
const keyword = ref('')
const role = ref('')
const loading = ref(false)
const visible = ref(false)
const form = reactive({ id: null, username: '', password: '', nickname: '', phone: '', email: '', role: 'USER' })

async function load() {
  loading.value = true
  try {
    list.value = await http.get('/users', { params: { keyword: keyword.value || undefined, role: role.value || undefined } })
  } finally {
    loading.value = false
  }
}
function reset() {
  keyword.value = ''
  role.value = ''
  load()
}
function openForm(row) {
  Object.assign(form, { id: null, username: '', password: '', nickname: '', phone: '', email: '', role: 'USER' }, row ? { id: row.id, username: row.username, nickname: row.nickname, phone: row.phone, email: row.email, role: row.role } : {})
  visible.value = true
}
async function save() {
  if (form.id) await http.put('/users/' + form.id, form)
  else await http.post('/users', form)
  ElMessage.success('已保存')
  visible.value = false
  load()
}
async function toggleStatus(row) {
  const old = row.status
  try {
    await http.put(`/users/${row.id}/status`, { status: row.status })
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch (e) {
    row.status = old
  }
}
async function resetPwd(row) {
  try {
    await ElMessageBox.confirm(`确定重置用户「${row.nickname}」的密码为 12345678 吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await http.put(`/users/${row.id}/reset-password`)
  ElMessage.success('密码已重置为 12345678')
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`删除用户「${row.nickname}」后，该用户的所有联系人和分组也将被删除，确定吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await http.delete('/users/' + row.id)
  ElMessage.success('已删除')
  load()
}
onMounted(load)
</script>

<style scoped>
.muted { color: var(--muted); font-size: 12px; }
</style>
