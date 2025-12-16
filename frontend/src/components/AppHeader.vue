<template>
  <header class="app-header">
    <div class="header-content">
      <!-- Logo -->
      <router-link to="/" class="logo">
        <span class="logo-icon">🎮</span>
        <span class="logo-text">GAME<span class="accent">MARKET</span></span>
      </router-link>

      <!-- 导航菜单 -->
      <nav class="nav-menu">
        <router-link to="/" class="nav-item">首页</router-link>
        <router-link to="/items" class="nav-item">道具商城</router-link>
        <router-link to="/publish" class="nav-item" v-if="userStore.isLoggedIn">发布道具</router-link>
        <router-link to="/my-items" class="nav-item" v-if="userStore.isLoggedIn">我的道具</router-link>
        <router-link to="/dashboard" class="nav-item" v-if="userStore.isLoggedIn">数据中心</router-link>
        <router-link to="/admin" class="nav-item admin-link" v-if="userStore.user?.role === 1">管理后台</router-link>
      </nav>

      <!-- 搜索框 -->
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索游戏道具..."
          :prefix-icon="Search"
          @keyup.enter="handleSearch"
        />
      </div>

      <!-- 用户区域 -->
      <div class="user-area">
        <template v-if="userStore.isLoggedIn">
          <!-- 消息图标 -->
          <router-link to="/messages" class="icon-btn">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
              <el-icon :size="22"><Bell /></el-icon>
            </el-badge>
          </router-link>
          
          <!-- 购物车图标 -->
          <router-link to="/cart" class="icon-btn">
            <el-badge :value="cartCount" :hidden="cartCount === 0">
              <el-icon :size="22"><ShoppingCart /></el-icon>
            </el-badge>
          </router-link>
          
          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="36" :src="userStore.user?.avatar || defaultAvatar">
                {{ userStore.user?.nickname?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userStore.user?.nickname }}</span>
              <span class="user-balance">¥{{ userStore.user?.balance?.toFixed(2) }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/orders')">
                  <el-icon><List /></el-icon> 我的订单
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/reviews')">
                  <el-icon><Star /></el-icon> 评价管理
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/messages')">
                  <el-icon><Bell /></el-icon> 消息通知
                  <el-badge v-if="unreadCount > 0" :value="unreadCount" class="dropdown-badge" />
                </el-dropdown-item>
                <el-dropdown-item divided @click="showRechargeDialog = true">
                  <el-icon><Wallet /></el-icon> 充值
                </el-dropdown-item>
                <el-dropdown-item @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        
        <template v-else>
          <router-link to="/login" class="btn-secondary">登录</router-link>
          <router-link to="/register" class="btn-primary">注册</router-link>
        </template>
      </div>
    </div>

    <!-- 充值弹窗 -->
    <el-dialog v-model="showRechargeDialog" title="账户充值" width="400px" append-to-body>
      <el-form>
        <el-form-item label="充值金额">
          <el-input-number 
            v-model="rechargeAmount" 
            :min="1" 
            :max="100000" 
            :step="100"
            style="width: 100%"
          />
        </el-form-item>
        <div class="quick-amount">
          <span 
            v-for="amount in [100, 500, 1000, 5000]" 
            :key="amount"
            class="amount-tag"
            @click="rechargeAmount = amount"
          >
            ¥{{ amount }}
          </span>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="showRechargeDialog = false">取消</el-button>
        <el-button type="primary" @click="handleRecharge" :loading="rechargeLoading">
          确认充值
        </el-button>
      </template>
    </el-dialog>
  </header>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Search, ShoppingCart, User, List, Wallet, SwitchButton, Bell, Star } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import api from '@/api'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const showRechargeDialog = ref(false)
const rechargeAmount = ref(100)
const rechargeLoading = ref(false)
const cartCount = ref(0)
const unreadCount = ref(0)

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/items', query: { keyword: searchKeyword.value } })
  }
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

const handleRecharge = async () => {
  if (rechargeAmount.value <= 0) {
    ElMessage.warning('请输入正确的充值金额')
    return
  }
  
  rechargeLoading.value = true
  try {
    await userStore.recharge(rechargeAmount.value)
    ElMessage.success('充值成功')
    showRechargeDialog.value = false
  } catch (error) {
    ElMessage.error(error.message || '充值失败')
  } finally {
    rechargeLoading.value = false
  }
}

// 获取购物车数量
const fetchCartCount = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res = await api.getCart()
    if (res.code === 200) {
      cartCount.value = res.data?.length || 0
    }
  } catch (error) {
    console.error('获取购物车失败', error)
  }
}

// 获取未读消息数量
const fetchUnreadCount = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res = await api.getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = res.data || 0
    }
  } catch (error) {
    console.error('获取未读消息失败', error)
  }
}

// 监听登录状态变化
watch(() => userStore.isLoggedIn, (isLoggedIn) => {
  if (isLoggedIn) {
    fetchCartCount()
    fetchUnreadCount()
  } else {
    cartCount.value = 0
    unreadCount.value = 0
  }
})

onMounted(() => {
  if (userStore.isLoggedIn) {
    fetchCartCount()
    fetchUnreadCount()
  }
})
</script>

<style lang="scss" scoped>
.app-header {
  background: rgba(10, 10, 26, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  height: 70px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  
  .logo-icon {
    font-size: 28px;
  }
  
  .logo-text {
    font-family: 'Orbitron', sans-serif;
    font-size: 22px;
    font-weight: 700;
    color: var(--text-primary);
    letter-spacing: 2px;
    
    .accent {
      background: var(--gradient-primary);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
}

.nav-menu {
  display: flex;
  gap: 20px;
  
  .nav-item {
    color: var(--text-secondary);
    font-weight: 500;
    padding: 8px 0;
    position: relative;
    transition: all 0.3s ease;
    font-size: 14px;
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 0;
      width: 0;
      height: 2px;
      background: var(--gradient-primary);
      transition: width 0.3s ease;
    }
    
    &:hover, &.router-link-active {
      color: var(--primary-color);
      
      &::after {
        width: 100%;
      }
    }
    
    &.admin-link {
      color: var(--warning-color);
      
      &:hover, &.router-link-active {
        color: var(--accent-color);
      }
    }
  }
}

.search-box {
  flex: 1;
  max-width: 250px;
  
  :deep(.el-input__wrapper) {
    border-radius: 25px;
    padding-left: 16px;
  }
}

.user-area {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .icon-btn {
    padding: 8px;
    color: var(--text-secondary);
    transition: all 0.3s ease;
    
    &:hover {
      color: var(--primary-color);
    }
  }
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    padding: 6px 12px;
    border-radius: 25px;
    transition: all 0.3s ease;
    
    &:hover {
      background: var(--bg-hover);
    }
    
    .user-name {
      color: var(--text-primary);
      font-weight: 500;
    }
    
    .user-balance {
      color: var(--accent-color);
      font-family: 'Orbitron', sans-serif;
      font-size: 14px;
    }
  }
}

.quick-amount {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  
  .amount-tag {
    padding: 8px 20px;
    background: var(--bg-secondary);
    border: 1px solid var(--border-color);
    border-radius: 20px;
    cursor: pointer;
    transition: all 0.3s ease;
    color: var(--text-secondary);
    
    &:hover {
      border-color: var(--primary-color);
      color: var(--primary-color);
    }
  }
}

.dropdown-badge {
  margin-left: 8px;
}
</style>
