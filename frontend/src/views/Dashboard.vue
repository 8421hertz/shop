<template>
  <div class="dashboard-page">
    <div class="cyber-grid"></div>
    
    <h1 class="page-title">📊 数据中心</h1>
    
    <!-- 卖家数据概览 -->
    <div class="stats-grid" v-loading="loading">
      <div class="stat-card">
        <div class="stat-icon">🎁</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.itemCount || 0 }}</span>
          <span class="stat-label">道具数量</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon">📈</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.onSaleCount || 0 }}</span>
          <span class="stat-label">在售道具</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon">🛒</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalSales || 0 }}</span>
          <span class="stat-label">总销量</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon">💰</div>
        <div class="stat-info">
          <span class="stat-value">¥{{ (stats.totalAmount || 0).toFixed(2) }}</span>
          <span class="stat-label">总销售额</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon">📦</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.orderCount || 0 }}</span>
          <span class="stat-label">完成订单</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon">⭐</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.avgRating || '5.0' }}</span>
          <span class="stat-label">平均评分</span>
        </div>
      </div>
      
      <div class="stat-card highlight">
        <div class="stat-icon">⏰</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pendingOrders || 0 }}</span>
          <span class="stat-label">待处理订单</span>
        </div>
      </div>
    </div>
    
    <!-- 销售趋势图 -->
    <div class="chart-section">
      <div class="section-header">
        <h2>📈 销售趋势（最近7天）</h2>
      </div>
      <div class="chart-container">
        <div class="trend-bars">
          <div 
            v-for="(day, index) in salesTrend" 
            :key="index"
            class="trend-item"
          >
            <div 
              class="trend-bar" 
              :style="{ height: getBarHeight(day.amount) + '%' }"
            >
              <span class="bar-value">¥{{ day.amount }}</span>
            </div>
            <span class="trend-date">{{ day.date }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 热门道具 -->
    <div class="section">
      <div class="section-header">
        <h2>🔥 热门道具排行</h2>
      </div>
      <div class="ranking-list">
        <div 
          v-for="(item, index) in hotItems" 
          :key="item.id"
          class="ranking-item"
        >
          <span class="rank" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
          <span class="item-name">{{ item.name }}</span>
          <span class="item-game">{{ item.gameName }}</span>
          <span class="item-sales">销量: {{ item.sales }}</span>
          <span class="item-price">¥{{ item.price }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '@/api'

const loading = ref(false)
const stats = ref({})
const salesTrend = ref([])
const hotItems = ref([])

const maxAmount = computed(() => {
  if (salesTrend.value.length === 0) return 1
  return Math.max(...salesTrend.value.map(d => d.amount), 1)
})

const getBarHeight = (amount) => {
  return Math.max((amount / maxAmount.value) * 100, 5)
}

const fetchStats = async () => {
  loading.value = true
  try {
    const res = await api.getSellerStats()
    if (res.code === 200) {
      stats.value = res.data || {}
    }
  } catch (error) {
    console.error('获取统计数据失败', error)
  } finally {
    loading.value = false
  }
}

const fetchSalesTrend = async () => {
  try {
    const res = await api.getSalesTrend(7)
    if (res.code === 200) {
      salesTrend.value = res.data || []
    }
  } catch (error) {
    console.error(error)
  }
}

const fetchHotItems = async () => {
  try {
    const res = await api.getHotItemsRanking(10)
    if (res.code === 200) {
      hotItems.value = res.data || []
    }
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchStats()
  fetchSalesTrend()
  fetchHotItems()
})
</script>

<style lang="scss" scoped>
.dashboard-page {
  position: relative;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  margin-bottom: 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.stat-card {
  background: var(--gradient-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--primary-color);
    box-shadow: var(--glow-primary);
  }
  
  &.highlight {
    background: linear-gradient(135deg, rgba(255, 149, 0, 0.1) 0%, var(--bg-card) 100%);
    border-color: var(--warning-color);
  }
  
  .stat-icon {
    font-size: 36px;
    width: 60px;
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: var(--bg-secondary);
    border-radius: 12px;
  }
  
  .stat-info {
    display: flex;
    flex-direction: column;
    
    .stat-value {
      font-family: 'Orbitron', sans-serif;
      font-size: 24px;
      font-weight: 700;
      color: var(--primary-color);
    }
    
    .stat-label {
      font-size: 13px;
      color: var(--text-muted);
      margin-top: 4px;
    }
  }
}

.chart-section, .section {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
}

.section-header {
  margin-bottom: 20px;
  
  h2 {
    font-size: 18px;
    color: var(--text-primary);
  }
}

.chart-container {
  height: 250px;
  padding: 20px 0;
}

.trend-bars {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 100%;
  
  .trend-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 10px;
    flex: 1;
  }
  
  .trend-bar {
    width: 40px;
    background: var(--gradient-primary);
    border-radius: 8px 8px 0 0;
    min-height: 20px;
    position: relative;
    display: flex;
    justify-content: center;
    
    .bar-value {
      position: absolute;
      top: -25px;
      font-size: 12px;
      color: var(--text-secondary);
      white-space: nowrap;
    }
  }
  
  .trend-date {
    font-size: 12px;
    color: var(--text-muted);
  }
}

.ranking-list {
  .ranking-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 12px 0;
    border-bottom: 1px solid var(--border-color);
    
    &:last-child {
      border-bottom: none;
    }
    
    .rank {
      width: 30px;
      height: 30px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: var(--bg-secondary);
      border-radius: 8px;
      font-family: 'Orbitron', sans-serif;
      font-weight: 700;
      
      &.rank-1 { background: linear-gradient(135deg, #ffd700, #ff9500); color: #fff; }
      &.rank-2 { background: linear-gradient(135deg, #c0c0c0, #808080); color: #fff; }
      &.rank-3 { background: linear-gradient(135deg, #cd7f32, #8b4513); color: #fff; }
    }
    
    .item-name {
      flex: 1;
      color: var(--text-primary);
      font-weight: 500;
    }
    
    .item-game {
      color: var(--text-muted);
      font-size: 13px;
      width: 100px;
    }
    
    .item-sales {
      color: var(--text-secondary);
      font-size: 13px;
      width: 80px;
    }
    
    .item-price {
      font-family: 'Orbitron', sans-serif;
      color: var(--accent-color);
      width: 80px;
      text-align: right;
    }
  }
}
</style>

