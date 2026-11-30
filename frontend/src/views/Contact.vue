<template>
  <div>
    <div class="page-head">
      <div>
        <h2>{{ inRecycle ? '回收站' : '联系人' }}</h2>
        <p>{{ inRecycle ? '查看、恢复或彻底清除已删除的联系人' : '检索、整理与维护你的全部联系人关系' }}</p>
      </div>
      <div style="display: flex; align-items: center; gap: 10px">
        <el-button v-if="!inRecycle" @click="switchMode(true)" :icon="DeleteFilled">回收站</el-button>
        <el-button v-else @click="switchMode(false)" :icon="Back">返回通讯录</el-button>
        <template v-if="!inRecycle">
          <el-button @click="downloadTemplate">下载模板</el-button>
          <el-upload :show-file-list="false" accept=".csv" :http-request="doImport" style="display: inline-block">
            <el-button :icon="Upload">导入</el-button>
          </el-upload>
          <el-button :icon="Download" @click="doExport">导出</el-button>
          <el-button type="primary" :icon="Plus" @click="openForm()">新增联系人</el-button>
        </template>
        <el-button v-else type="danger" plain :disabled="!list.length" @click="clearRecycle">清空回收站</el-button>
      </div>
    </div>

    <div class="card">
      <div v-if="!inRecycle" class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索姓名、手机号、邮箱、公司或备注" :prefix-icon="Search" clearable style="width: 300px" @keyup.enter="search" @clear="search" />
        <el-select v-model="query.groupId" placeholder="全部分组" clearable style="width: 180px" @change="search">
          <el-option label="未分组" :value="0" />
          <el-option v-for="g in groups" :key="g.id" :label="g.name + (g.ownerName && isAdmin ? '（' + g.ownerName + '）' : '')" :value="g.id" />
        </el-select>
        <el-radio-group v-model="query.favorite" @change="search">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button :value="1">已收藏</el-radio-button>
          <el-radio-button :value="0">未收藏</el-radio-button>
        </el-radio-group>
        <div class="grow"></div>
        <template v-if="selection.length">
          <el-select v-model="moveGroupId" placeholder="移至分组" style="width: 170px" @change="batchMoveGroup">
            <el-option label="未分组" :value="0" />
            <el-option v-for="g in batchMoveGroups" :key="g.id" :label="g.name" :value="g.id" />
            <el-option v-if="hasMixedOwners" disabled label="所选跨用户，仅支持未分组" :value="-1" />
          </el-select>
          <el-button type="danger" plain @click="batchDelete">删除所选（{{ selection.length }}）</el-button>
        </template>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table :data="list" v-loading="loading" @selection-change="(v) => (selection = v)">
        <el-table-column v-if="!inRecycle" type="selection" width="44" />
        <el-table-column label="联系人" min-width="200">
          <template #default="{ row }">
            <div class="cell-user">
              <Avatar :name="row.name" />
              <div>
                <b>{{ row.name }} <el-icon v-if="row.favorite" color="#e6a23c"><StarFilled /></el-icon></b>
                <small>{{ row.company || '未填写公司' }}{{ row.position ? ' · ' + row.position : '' }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" min-width="200">
          <template #default="{ row }">
            <div>{{ row.phone }}</div>
            <small class="muted">{{ row.email }}</small>
          </template>
        </el-table-column>
        <el-table-column label="分组" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.groupName" type="info" effect="plain">{{ row.groupName }}</el-tag>
            <span v-else class="muted">未分组</span>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="所属用户" width="120" />
        <el-table-column v-if="!inRecycle" prop="birthday" label="生日" width="120" />
        <el-table-column v-else prop="deletedAt" label="删除时间" width="150" />
        <el-table-column label="操作" :width="inRecycle ? 160 : 140" align="right">
          <template #default="{ row }">
            <template v-if="!inRecycle">
              <el-button link :type="row.favorite ? 'warning' : 'info'" @click="toggleFav(row)"><el-icon><StarFilled v-if="row.favorite" /><Star v-else /></el-icon></el-button>
              <el-button link @click="openForm(row)"><el-icon><EditPen /></el-icon></el-button>
              <el-button link @click="remove(row)"><el-icon><Delete /></el-icon></el-button>
            </template>
            <template v-else>
              <el-button link type="primary" @click="restoreRow(row)">恢复</el-button>
              <el-button link type="danger" @click="permanentDeleteRow(row)">彻底删除</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @change="load" />
      </div>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑联系人' : '新增联系人'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" maxlength="50" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" placeholder="11位手机号" /></el-form-item>
        <el-form-item label="邮箱" prop="email"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="公司"><el-input v-model="form.company" maxlength="100" /></el-form-item>
        <el-form-item label="职位"><el-input v-model="form.position" maxlength="50" /></el-form-item>
        <el-form-item label="分组">
          <el-select v-model="form.groupId" clearable placeholder="未分组" style="width: 100%">
            <el-option v-for="g in formGroups" :key="g.id" :label="g.name" :value="g.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="生日"><el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" maxlength="255" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save(false)">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Upload, Download, Refresh, Star, StarFilled, EditPen, Delete, DeleteFilled, Back } from '@element-plus/icons-vue'
import http from '../api'
import { session } from '../store'
import Avatar from '../components/Avatar.vue'

const route = useRoute()
const isAdmin = computed(() => session.user.role === 'ADMIN')
const inRecycle = ref(false)
const query = reactive({ keyword: route.query.keyword || '', groupId: undefined, favorite: '' })
const page = ref(1)
const size = ref(10)
const total = ref(0)
const list = ref([])
const groups = ref([])
const loading = ref(false)
const selection = ref([])
const moveGroupId = ref(undefined)
const visible = ref(false)
const formRef = ref()
const blank = { id: null, userId: null, name: '', phone: '', email: '', company: '', position: '', groupId: null, birthday: null, remark: '' }
const form = reactive({ ...blank })
const formGroups = computed(() => {
  const ownerId = form.id ? form.userId : session.user.id
  return groups.value.filter((g) => g.userId === ownerId)
})
const selectionOwnerIds = computed(() => [...new Set(selection.value.map((r) => r.userId))])
const hasMixedOwners = computed(() => selectionOwnerIds.value.length > 1)
const batchMoveGroups = computed(() => {
  if (selectionOwnerIds.value.length !== 1) return []
  return groups.value.filter((g) => g.userId === selectionOwnerIds.value[0])
})
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

function params() {
  const p = {}
  if (query.keyword) p.keyword = query.keyword
  if (query.groupId !== undefined && query.groupId !== null && query.groupId !== '') p.groupId = query.groupId
  if (query.favorite !== '') p.favorite = query.favorite
  return p
}
async function load() {
  loading.value = true
  try {
    const r = inRecycle.value
      ? await http.get('/contacts/recycle', { params: { page: page.value, size: size.value } })
      : await http.get('/contacts', { params: { ...params(), page: page.value, size: size.value } })
    list.value = r.list
    total.value = r.total
  } finally {
    loading.value = false
  }
}
function switchMode(recycle) {
  inRecycle.value = recycle
  selection.value = []
  page.value = 1
  load()
}
function search() {
  page.value = 1
  load()
}
function reset() {
  query.keyword = ''
  query.groupId = undefined
  query.favorite = ''
  search()
}
function openForm(row) {
  Object.assign(form, blank, row ? { ...row } : {})
  visible.value = true
}
async function save(force = false) {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  const payload = { ...form, force }
  try {
    if (form.id) await http.put('/contacts/' + form.id, payload)
    else await http.post('/contacts', payload)
    ElMessage.success('已保存')
    visible.value = false
    load()
  } catch (err) {
    if (err && err.code === 409) {
      try {
        await ElMessageBox.confirm(err.msg || '存在同名同号联系人，是否继续保存？', '重复提醒', { type: 'warning' })
      } catch {
        return
      }
      await save(true)
    }
  }
}
async function toggleFav(row) {
  await http.put(`/contacts/${row.id}/favorite`)
  load()
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定将联系人「${row.name}」移入回收站吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await http.delete('/contacts/' + row.id)
  ElMessage.success('已移入回收站')
  load()
}
async function batchDelete() {
  try {
    await ElMessageBox.confirm(`确定将所选 ${selection.value.length} 位联系人移入回收站吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await http.post('/contacts/batch-delete', { ids: selection.value.map((r) => r.id) })
  ElMessage.success('已移入回收站')
  load()
}
async function batchMoveGroup(gid) {
  if (gid === undefined || gid === null || gid === -1) return
  try {
    await http.put('/contacts/batch-group', {
      ids: selection.value.map((r) => r.id),
      groupId: gid === 0 ? null : gid
    })
    ElMessage.success('已批量移动分组')
    load()
  } finally {
    moveGroupId.value = undefined
  }
}
async function restoreRow(row) {
  await http.put(`/contacts/${row.id}/restore`)
  ElMessage.success('已恢复联系人')
  load()
}
async function permanentDeleteRow(row) {
  try {
    await ElMessageBox.confirm(`确定彻底删除联系人「${row.name}」吗？此操作不可撤销！`, '警告', { type: 'warning' })
  } catch {
    return
  }
  await http.delete(`/contacts/${row.id}/permanent`)
  ElMessage.success('已彻底删除')
  load()
}
async function clearRecycle() {
  try {
    await ElMessageBox.confirm('确定清空回收站中所有联系人吗？此操作不可撤销！', '警告', { type: 'warning' })
  } catch {
    return
  }
  await http.delete('/contacts/recycle/clear')
  ElMessage.success('回收站已清空')
  load()
}
function downloadTemplate() {
  const csvText = '\uFEFF姓名,手机号,邮箱,公司,职位,分组,生日\n张三丰,13800138999,sanfeng@example.com,示例公司,工程师,同事,1995-06-15\n'
  const blob = new Blob([csvText], { type: 'text/csv;charset=utf-8;' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = 'contacts_template.csv'
  a.click()
  URL.revokeObjectURL(a.href)
}
async function doExport() {
  const blob = await http.get('/contacts/export', { params: params(), responseType: 'blob' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = 'contacts.csv'
  a.click()
  URL.revokeObjectURL(a.href)
}
async function doImport({ file }) {
  const fd = new FormData()
  fd.append('file', file)
  const r = await http.post('/contacts/import', fd)
  const skipText = r.skipped ? `，跳过重复 ${r.skipped} 条` : ''
  const summary = `成功 ${r.ok} 条，失败 ${r.fail} 条${skipText}`
  if (r.errors && r.errors.length) {
    const details = r.errors.slice(0, 15).join('\n') + (r.errors.length > 15 ? `\n...等共 ${r.errors.length} 条错误` : '')
    ElMessageBox.alert(`${summary}\n\n失败明细：\n${details}`, '导入结果', {
      confirmButtonText: '知道了',
      type: 'warning',
      customStyle: { whiteSpace: 'pre-line' }
    }).catch(() => {})
  } else {
    ElMessage.success(`导入完成：${summary}`)
  }
  groups.value = await http.get('/groups/all')
  load()
}

onMounted(async () => {
  groups.value = await http.get('/groups/all')
  load()
})
</script>

<style scoped>
.muted { color: var(--muted); font-size: 12px; }
</style>
