<template>
  <div class="home-page">
    <div class="cyber-grid"></div>
    
    <!-- Hero Section -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">
          <span class="line1">GAME</span>
          <span class="line2">MARKET</span>
        </h1>
        <p class="hero-desc">专业的游戏道具交易平台，安全交易，极速发货</p>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-value">10,000+</span>
            <span class="stat-label">在售道具</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">50,000+</span>
            <span class="stat-label">注册用户</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">100,000+</span>
            <span class="stat-label">成交订单</span>
          </div>
        </div>
        <div class="hero-actions">
          <router-link to="/items" class="btn-primary">开始交易</router-link>
          <router-link to="/register" class="btn-secondary">免费注册</router-link>
        </div>
      </div>
      <div class="hero-visual">
        <div class="floating-cards">
          <div class="float-card card1">🎮</div>
          <div class="float-card card2">⚔️</div>
          <div class="float-card card3">🏆</div>
          <div class="float-card card4">💎</div>
        </div>
      </div>
    </section>

    <!-- 热门游戏分类 -->
    <section class="section">
      <h2 class="section-title">
        <span class="icon">🎯</span>
        热门游戏
      </h2>
      <div class="category-grid">
        <div 
          v-for="category in categories" 
          :key="category.id" 
          class="category-card"
          @click="goToCategory(category)"
        >
          <span class="category-icon">{{ category.icon }}</span>
          <span class="category-name">{{ category.name }}</span>
        </div>
      </div>
    </section>

    <!-- 热门道具 -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">
          <span class="icon">🔥</span>
          热门道具
        </h2>
        <router-link to="/items" class="view-all">
          查看全部 <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="items-grid" v-loading="loading">
        <ItemCard v-for="item in hotItems" :key="item.id" :item="item" />
      </div>
    </section>

    <!-- 平台特色 -->
    <section class="section features-section">
      <h2 class="section-title">
        <span class="icon">✨</span>
        为什么选择我们
      </h2>
      <div class="features-grid">
        <div class="feature-card">
          <div class="feature-icon">🔒</div>
          <h3>安全保障</h3>
          <p>资金托管，交易全程保障，支持担保交易</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">⚡</div>
          <h3>极速发货</h3>
          <p>专业客服24小时在线，秒级响应发货</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">💰</div>
          <h3>价格透明</h3>
          <p>无任何隐藏费用，买卖双方公平交易</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🎯</div>
          <h3>海量道具</h3>
          <p>覆盖主流游戏，道具种类丰富齐全</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import ItemCard from '@/components/ItemCard.vue'
import api from '@/api'

const router = useRouter()
const loading = ref(false)
const hotItems = ref([])
const categories = ref([])

const fetchHotItems = async () => {
  loading.value = true
  try {
    const res = await api.getHotItems(8)
    if (res.code === 200) {
      hotItems.value = res.data || []
    }
  } catch (error) {
    console.error('获取热门道具失败', error)
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await api.getCategories()
    if (res.code === 200) {
      categories.value = res.data || []
    }
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

const goToCategory = (category) => {
  router.push({ path: '/items', query: { categoryId: category.id } })
}

onMounted(() => {
  fetchHotItems()
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.home-page {
  position: relative;
}

.hero-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 500px;
  padding: 40px 0;
}

.hero-content {
  flex: 1;
}

.hero-title {
  font-family: 'Orbitron', sans-serif;
  line-height: 1.1;
  
  .line1 {
    display: block;
    font-size: 80px;
    font-weight: 700;
    color: var(--text-primary);
  }
  
  .line2 {
    display: block;
    font-size: 80px;
    font-weight: 700;
    background: var(--gradient-primary);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.hero-desc {
  font-size: 20px;
  color: var(--text-secondary);
  margin: 24px 0;
}

.hero-stats {
  display: flex;
  gap: 40px;
  margin: 40px 0;
  
  .stat-item {
    text-align: center;
    
    .stat-value {
      display: block;
      font-family: 'Orbitron', sans-serif;
      font-size: 32px;
      font-weight: 700;
      color: var(--primary-color);
    }
    
    .stat-label {
      font-size: 14px;
      color: var(--text-muted);
    }
  }
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-visual {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
}

.floating-cards {
  position: relative;
  width: 300px;
  height: 300px;
  
  .float-card {
    position: absolute;
    width: 80px;
    height: 80px;
    background: var(--gradient-card);
    border: 2px solid var(--border-color);
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 36px;
    animation: float 3s ease-in-out infinite;
    
    &.card1 {
      top: 20px;
      left: 50px;
      animation-delay: 0s;
    }
    
    &.card2 {
      top: 80px;
      right: 30px;
      animation-delay: 0.5s;
    }
    
    &.card3 {
      bottom: 60px;
      left: 80px;
      animation-delay: 1s;
    }
    
    &.card4 {
      bottom: 20px;
      right: 60px;
      animation-delay: 1.5s;
    }
  }
}

.section {
  margin: 60px 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 12px;
  
  .icon {
    font-size: 32px;
  }
}

.view-all {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--primary-color);
  font-weight: 500;
  
  &:hover {
    text-decoration: underline;
  }
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
}

.category-card {
  background: var(--gradient-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--primary-color);
    box-shadow: var(--glow-primary);
    transform: translateY(-4px);
  }
  
  .category-icon {
    display: block;
    font-size: 40px;
    margin-bottom: 12px;
  }
  
  .category-name {
    color: var(--text-primary);
    font-weight: 500;
  }
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.feature-card {
  background: var(--gradient-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 32px;
  text-align: center;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--primary-color);
    box-shadow: var(--glow-primary);
  }
  
  .feature-icon {
    font-size: 48px;
    margin-bottom: 16px;
  }
  
  h3 {
    font-size: 18px;
    color: var(--text-primary);
    margin-bottom: 12px;
  }
  
  p {
    font-size: 14px;
    color: var(--text-secondary);
    line-height: 1.6;
  }
}

@media (max-width: 768px) {
  .hero-title .line1,
  .hero-title .line2 {
    font-size: 48px;
  }
  
  .hero-visual {
    display: none;
  }
  
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

