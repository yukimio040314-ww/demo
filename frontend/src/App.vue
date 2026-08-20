<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, ChatDotRound, Search, ShoppingCart, User } from '@element-plus/icons-vue'
import http from './api/http'

const route = useRoute()
const router = useRouter()
const search = ref(typeof route.query.q === 'string' ? route.query.q : '')
const token = ref(localStorage.getItem('mall_token'))
const aiOpen = ref(false)
const aiInput = ref('')
const aiMessages = ref([{ role: 'assistant', text: '你好，我是 AI 导购。告诉我你正在寻找什么吧。' }])
const isAuthPage = computed(() => route.path === '/login')

watch(() => route.path, () => { token.value = localStorage.getItem('mall_token') })
function submitSearch() { router.push({ path: '/', query: search.value ? { q: search.value } : {} }) }
function logout() { localStorage.removeItem('mall_token'); token.value = null; ElMessage.success('已退出登录'); router.push('/login') }
async function askAi() {
  const message = aiInput.value.trim()
  if (!message) return
  if (!token.value) { ElMessage.info('登录后即可使用 AI 导购'); router.push('/login'); return }
  aiMessages.value.push({ role: 'user', text: message }); aiInput.value = ''
  try {
    const response = await http.post('/ai/chat', { conversationId: 'web-default', message })
    aiMessages.value.push({ role: 'assistant', text: response.data?.data?.reply || '我正在整理推荐，请稍后再试。' })
  } catch (error: any) { aiMessages.value.push({ role: 'assistant', text: error.message || '暂时无法连接 AI 服务。' }) }
}
</script>

<template>
  <div v-if="isAuthPage" class="auth-page"><router-view /></div>
  <div v-else class="app-frame">
    <div class="announcement"><span>✦ AI Mall 夏日焕新季</span><span>精选好物 · 智能导购 · 售后无忧</span></div>
    <header class="site-header"><div class="page-shell header-inner">
      <router-link to="/" class="brand"><span class="brand-symbol">✦</span><span><b>AI</b> MALL<small>SMART SHOPPING</small></span></router-link>
      <nav class="main-nav"><router-link to="/">发现好物</router-link><a href="#benefits">服务保障</a><a href="#ai-guide">AI 导购</a></nav>
      <div class="header-actions"><div class="header-search"><el-icon><Search /></el-icon><input v-model="search" placeholder="搜索商品、品牌或灵感" @keyup.enter="submitSearch" /><button @click="submitSearch">搜索</button></div><el-button class="icon-button" circle @click="router.push('/cart')"><el-icon><ShoppingCart /></el-icon></el-button><el-dropdown v-if="token" trigger="click"><button class="account-button"><el-icon><User /></el-icon><span>我的账户</span></button><template #dropdown><el-dropdown-menu><el-dropdown-item @click="router.push('/profile')">个人中心</el-dropdown-item><el-dropdown-item divided @click="logout">退出登录</el-dropdown-item></el-dropdown-menu></template></el-dropdown><el-button v-else class="login-button" @click="router.push('/login')">登录 <el-icon><ArrowRight /></el-icon></el-button></div>
    </div></header>
    <main><router-view /></main>
    <footer class="site-footer"><div class="page-shell footer-inner"><div><div class="footer-brand">✦ AI MALL</div><p>让每一次选择，都更聪明一点。</p></div><div class="footer-links"><span>品质保障</span><span>极速配送</span><span>无忧售后</span><span>AI 专属导购</span></div><span class="copyright">© 2026 AI Mall</span></div></footer>
    <button class="ai-fab" @click="aiOpen = !aiOpen"><el-icon><ChatDotRound /></el-icon><span>AI 导购</span></button>
    <transition name="panel"><aside v-if="aiOpen" class="ai-panel"><div class="ai-panel-head"><div><b>AI 购物助手</b><small>随时为你推荐好物</small></div><button @click="aiOpen = false">×</button></div><div class="ai-messages"><div v-for="(message, index) in aiMessages" :key="index" :class="['ai-message', message.role]">{{ message.text }}</div></div><div class="ai-input"><input v-model="aiInput" placeholder="例如：推荐适合通勤的耳机" @keyup.enter="askAi" /><button @click="askAi">发送</button></div></aside></transition>
  </div>
</template>

<style scoped>
.app-frame { min-height: 100vh; color: var(--ink); }.announcement { display: flex; justify-content: center; gap: 34px; padding: 9px 16px; color: #dffcf2; background: #1c2041; font-size: 12px; letter-spacing: .04em; }.site-header { position: sticky; top: 0; z-index: 10; background: rgba(255,255,255,.92); border-bottom: 1px solid var(--line); backdrop-filter: blur(16px); }.header-inner { display: flex; align-items: center; gap: 28px; min-height: 78px; }.brand { display: flex; align-items: center; gap: 10px; min-width: 155px; color: var(--ink); font-size: 18px; letter-spacing: .04em; line-height: .85; }.brand b { color: var(--primary); }.brand small { display: block; margin-top: 7px; color: #9aa2b5; font-size: 7px; letter-spacing: .2em; }.brand-symbol { display: grid; place-items: center; width: 34px; height: 34px; color: #fff; background: var(--primary); border-radius: 11px; box-shadow: 0 8px 18px rgba(91,92,226,.28); }.main-nav { display: flex; gap: 22px; color: #737b8e; font-size: 14px; font-weight: 600; white-space: nowrap; }.main-nav a:first-child, .main-nav a:hover { color: var(--primary); }.header-actions { display: flex; align-items: center; gap: 9px; margin-left: auto; }.header-search { display: flex; align-items: center; width: min(315px, 25vw); height: 42px; padding-left: 12px; border: 1px solid var(--line); background: #f8f9fc; border-radius: 13px; }.header-search .el-icon { color: #98a1b5; }.header-search input { flex: 1; min-width: 0; padding: 0 8px; border: 0; outline: 0; color: var(--ink); background: transparent; font-size: 12px; }.header-search button { height: 34px; margin-right: 4px; padding: 0 12px; border: 0; color: #fff; background: var(--primary); border-radius: 9px; cursor: pointer; font-size: 12px; }.icon-button { color: #687087; border-color: var(--line); background: #fff; }.account-button { display: flex; align-items: center; gap: 6px; padding: 9px 11px; border: 0; color: #4c566d; background: transparent; cursor: pointer; font-size: 13px; font-weight: 600; }.login-button { padding: 11px 16px; color: #fff; background: var(--primary); border: 0; }.site-footer { margin-top: 70px; background: #1c2041; color: #d8dcef; }.footer-inner { display: flex; align-items: center; gap: 42px; min-height: 150px; }.footer-brand { color: #fff; font-weight: 800; letter-spacing: .1em; }.site-footer p { margin: 10px 0 0; color: #8e96b3; font-size: 12px; }.footer-links { display: flex; gap: 22px; margin-left: auto; color: #9ea6c4; font-size: 12px; }.copyright { color: #77809f; font-size: 11px; }.ai-fab { position: fixed; right: 28px; bottom: 28px; z-index: 20; display: flex; align-items: center; gap: 8px; padding: 13px 17px; border: 0; color: #fff; background: #2e3168; border-radius: 16px; box-shadow: 0 12px 28px rgba(28,32,65,.25); cursor: pointer; font-weight: 700; }.ai-fab:hover { transform: translateY(-2px); background: var(--primary); }.ai-panel { position: fixed; right: 28px; bottom: 85px; z-index: 19; display: flex; flex-direction: column; width: 345px; height: 450px; overflow: hidden; border: 1px solid #e4e7f2; background: #fff; border-radius: 20px; box-shadow: 0 24px 60px rgba(28,32,65,.2); }.ai-panel-head { display: flex; justify-content: space-between; padding: 18px; color: #fff; background: #2e3168; }.ai-panel-head b, .ai-panel-head small { display: block; }.ai-panel-head small { margin-top: 5px; color: #b8bee0; font-size: 11px; }.ai-panel-head button { color: #dbe0ff; background: transparent; border: 0; cursor: pointer; font-size: 22px; }.ai-messages { flex: 1; padding: 16px; overflow-y: auto; background: #f8f9fd; }.ai-message { width: fit-content; max-width: 85%; margin-bottom: 10px; padding: 10px 12px; color: #596176; background: #fff; border-radius: 12px 12px 12px 3px; font-size: 12px; line-height: 1.6; }.ai-message.user { margin-left: auto; color: #fff; background: var(--primary); border-radius: 12px 12px 3px 12px; }.ai-input { display: flex; gap: 8px; padding: 12px; border-top: 1px solid var(--line); }.ai-input input { flex: 1; min-width: 0; padding: 9px 10px; border: 1px solid var(--line); border-radius: 9px; outline: none; font-size: 12px; }.ai-input button { padding: 0 12px; border: 0; color: #fff; background: var(--primary); border-radius: 9px; cursor: pointer; font-size: 12px; }.panel-enter-active, .panel-leave-active { transition: .2s ease; }.panel-enter-from, .panel-leave-to { opacity: 0; transform: translateY(12px); }
@media (max-width: 940px) { .main-nav { display: none; }.header-search { width: min(300px, 42vw); }.account-button span { display: none; }.footer-links { display: none; } }@media (max-width: 600px) { .announcement span:last-child, .header-search button { display: none; }.header-inner { gap: 10px; min-height: 68px; }.header-search { width: 38vw; }.brand { min-width: auto; }.brand > span:last-child { display: none; }.footer-inner { display: block; padding: 28px 0; }.copyright { display: block; margin-top: 20px; }.ai-panel { right: 14px; bottom: 75px; width: calc(100% - 28px); }.ai-fab { right: 14px; bottom: 14px; } }
</style>
