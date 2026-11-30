<template>
  <div>
    <div class="page-head">
      <div>
        <h2>分组管理</h2>
        <p>用分组整理不同类型的联系人</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openForm()">新增分组</el-button>
    </div>

    <div class="card">
      <div class="toolbar">
        <div class="stat"><span>分组总数</span><b>{{ stats.groupTotal }}</b></div>
        <div class="stat"><span>联系人总数</span><b>{{ stats.contactTotal }}</b></div>
        <div class="stat"><span>重点联系人</span><b>{{ stats.favoriteTotal }}</b></div>
        <div class="grow"></div>
        <el-input v-model="keyword" placeholder="搜索分组名称" :prefix-icon="Search" clearable style="width: 260px" @input="load" />
      </div>

      <el-table :data="list" v-loading="loading">
        <el-table-column label="分组" min-width="180">
          <template #default="{ row }"><el-icon><Folder /></el-icon> <b>{{ row.name }}</b></template>
        </el-table-column>
        <el-table-column label="联系人" width="120"><template #default="{ row }">{{ row.contactCount }} 位</template></el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column prop="ownerName" label="所属用户" width="140" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="140" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑分组' : '新增分组'" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" maxlength="20" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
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
import { Plus, Search, Folder } from '@element-plus/icons-vue'
import http from '../api'

const list = ref([])
const stats = reactive({ groupTotal: 0, contactTotal: 0, favoriteTotal: 0 })
const keyword = ref('')
const loading = ref(false)
const visible = ref(false)
const form = reactive({ id: null, name: '', sortOrder: 1 })

async function load() {
  loading.value = true
  try {
    const r = await http.get('/groups', { params: { keyword: keyword.value || undefined } })
    list.value = r.list
    Object.assign(stats, r)
  } finally {
    loading.value = false
  }
}
function openForm(row) {
  Object.assign(form, { id: null, name: '', sortOrder: 1 }, row ? { id: row.id, name: row.name, sortOrder: row.sortOrder } : {})
  visible.value = true
}
async function save() {
  if (form.id) await http.put('/groups/' + form.id, form)
  else await http.post('/groups', form)
  ElMessage.success('已保存')
  visible.value = false
  load()
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`删除分组「${row.name}」后，其中的联系人将变为未分组，确定吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await http.delete('/groups/' + row.id)
  ElMessage.success('已删除')
  load()
}
onMounted(load)
</script>

<style scoped>
.stat { display: flex; flex-direction: column; margin-right: 24px; }
.stat span { color: var(--muted); font-size: 12px; }
.stat b { font-size: 24px; }
</style>
