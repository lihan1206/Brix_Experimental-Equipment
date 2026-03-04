<template>
  <el-container class="h-screen overflow-hidden">
    <el-aside width="260px" class="bg-indigo-900 shadow-xl transition-all duration-300">
      <div class="p-6 flex items-center space-x-3 text-white border-b border-indigo-800/50">
        <div class="h-10 w-10 bg-indigo-500 rounded-xl flex items-center justify-center shadow-lg shadow-indigo-500/20">
          <app-icon class="h-6 w-6 text-white" />
        </div>
        <span class="text-xl font-bold tracking-tight">实验设备管理系统</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="border-r-0 bg-transparent mt-4"
        text-color="#a5b4fc"
        active-text-color="#ffffff"
        router
      >
        <el-menu-item index="/">
          <el-icon><DataBoard /></el-icon>
          <span>控制面板</span>
        </el-menu-item>
        
        <el-menu-item index="/equipment">
          <el-icon><Monitor /></el-icon>
          <span>固定资产管理</span>
        </el-menu-item>
        
        <el-menu-item index="/borrow">
          <el-icon><Switch /></el-icon>
          <span>借还管理</span>
        </el-menu-item>
        
        <el-menu-item index="/repair">
          <el-icon><Tools /></el-icon>
          <span>维修报废</span>
        </el-menu-item>
        
        <el-menu-item index="/consumables">
          <el-icon><Box /></el-icon>
          <span>易耗品管理</span>
        </el-menu-item>
        
        <el-menu-item index="/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <span>统计查询</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container class="bg-gray-50 flex flex-col">
      <el-header height="64px" class="bg-white border-b flex items-center justify-between px-8 shadow-sm z-10">
        <div class="flex items-center space-x-2 text-gray-500">
          <span class="text-sm font-medium">{{ currentTitle }}</span>
        </div>
        <div class="flex items-center space-x-4">
          <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
          <span class="text-sm font-semibold text-gray-700">{{ username }}</span>
          <el-button link type="danger" @click="handleLogout">
            <el-icon class="mr-1"><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </el-header>
      
      <el-main class="p-8 overflow-y-auto custom-scrollbar">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  DataBoard, 
  Monitor, 
  Switch, 
  Tools, 
  Box,
  DataAnalysis,
  SwitchButton,
  House as AppIcon 
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const username = ref('管理员')

onMounted(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (user.username) {
    username.value = user.username
  }
})

const handleLogout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => {
  const titles = {
    '/': '控制面板',
    '/equipment': '固定资产管理',
    '/borrow': '设备借还登记',
    '/repair': '设备维修与报废',
    '/consumables': '低值易耗品管理',
    '/statistics': '设备统计查询'
  }
  return titles[route.path] || '页面'
})
</script>

<style scoped>
.el-menu-item {
  height: 56px;
  line-height: 56px;
  margin: 4px 12px;
  border-radius: 12px;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.05) !important;
  transform: translateX(4px);
}

.el-menu-item.is-active {
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%) !important;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.2);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #e2e8f0;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #cbd5e1;
}
</style>
