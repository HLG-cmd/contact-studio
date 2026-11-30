<template>
  <div v-if="d">
    <div class="page-head">
      <div>
        <h2>{{ greet }}，{{ session.user.nickname }}</h2>
        <p>{{ dateText }} · 管理你的联系人</p>
      </div>
      <div>
        <el-button @click="router.push('/group')">管理分组</el-button>
        <el-button type="primary" @click="router.push('/contact')">+ 新增联系人</el-button>
      </div>
    </div>

    <div class="stats">
      <div class="card stat first"><span>联系人总数</span><b>{{ d.contactTotal }}</b><small>本月新增 {{ d.monthNew }} 位</small></div>
      <div class="card stat"><span>分组数量</span><b>{{ d.groupTotal }}</b><small>用分组整理不同关系</small></div>
      <div class="card stat"><span>重点联系人</span><b>{{ d.favoriteTotal }}</b><small>占全部联系人 {{ d.favoritePercent }}%</small></div>
      <div class="card stat"><span>系统用户</span><b>{{ d.userTotal }}</b><small>包含管理员与普通用户</small></div>
    </div>

    <div class="row">
      <div class="card" style="flex: 3">
        <h3>分组分布</h3>
        <p class="muted">当前账号联系人在各组中的占比</p>
        <div class="donut-wrap">
          <div class="donut" :style="{ background: donut }"><div class="hole"><b>{{ d.contactTotal }}</b><small>联系人</small></div></div>
          <ul class="legend">
            <li v-for="(g, i) in d.distribution" :key="g.name">
              <i :style="{ background: colors[i % colors.length] }"></i><span>{{ g.name }}</span><b>{{ g.total }}</b>
            </li>
          </ul>
        </div>
      </div>
      <div class="card" style="flex: 2">
        <h3>近期生日</h3>
        <p class="muted">未来 30 天内过生日的联系人</p>
        <el-empty v-if="!d.birthdays.length" description="暂无" :image-size="60" />
        <div v-for="b in d.birthdays" :key="b.name + b.birthday" class="bd">
          <Avatar :name="b.name" />
          <div class="grow"><b>{{ b.name }}</b><small>{{ b.groupName || '未分组' }} · {{ b.birthday }}</small></div>
          <el-tag effect="plain" round>{{ b.daysLeft === 0 ? '今天' : b.daysLeft + ' 天后' }}</el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'
import { session } from '../store'
import Avatar from '../components/Avatar.vue'

const router = useRouter()
const d = ref(null)
const colors = ['#1f7a5a', '#8a9a9a', '#d4a94f', '#4f7ea8', '#8b6b99', '#b86f6f', '#6f9c76', '#9aa05a']

onMounted(async () => {
  d.value = await http.get('/dashboard')
})

const greet = computed(() => {
  const h = new Date().getHours()
  return h < 6 ? '夜深了' : h < 12 ? '上午好' : h < 18 ? '下午好' : '晚上好'
})
const dateText = computed(() => {
  const n = new Date()
  return `${n.getFullYear()}年${n.getMonth() + 1}月${n.getDate()}日 · 星期${'日一二三四五六'[n.getDay()]}`
})
const donut = computed(() => {
  if (!d.value || !d.value.contactTotal) return '#e5e9e7'
  let acc = 0
  const parts = d.value.distribution.map((g, i) => {
    const s = acc
    acc += (g.total / d.value.contactTotal) * 100
    return `${colors[i % colors.length]} ${s}% ${acc}%`
  })
  return `conic-gradient(${parts.join(',')})`
})
</script>

<style scoped>
.stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 16px; }
.stat { display: flex; flex-direction: column; gap: 8px; }
.stat span { color: var(--muted); font-size: 13px; }
.stat b { font-size: 34px; }
.stat small { color: var(--muted); font-size: 12px; }
.stat.first { background: var(--el-color-primary-light-9); border: 1px solid var(--el-color-primary-light-7); }
.row { display: flex; gap: 16px; }
.row h3 { margin: 0; }
.muted { color: var(--muted); font-size: 13px; margin: 4px 0 16px; }
.donut-wrap { display: flex; align-items: center; gap: 40px; }
.donut { width: 200px; height: 200px; border-radius: 50%; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.hole { width: 130px; height: 130px; border-radius: 50%; background: var(--card); display: flex; flex-direction: column; align-items: center; justify-content: center; }
.hole small { color: var(--muted); font-size: 12px; }
.legend { list-style: none; padding: 0; margin: 0; flex: 1; max-height: 220px; overflow: auto; }
.legend li { display: flex; align-items: center; gap: 8px; padding: 5px 0; }
.legend i { width: 8px; height: 8px; border-radius: 50%; }
.legend span { flex: 1; }
.bd { display: flex; align-items: center; gap: 12px; padding: 8px 0; }
.bd .grow { flex: 1; }
.bd small { display: block; color: var(--muted); font-size: 12px; }
</style>
