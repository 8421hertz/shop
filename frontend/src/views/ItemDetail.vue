<template>
  <div class="item-detail-page" v-loading="loading">
    <div class="cyber-grid"></div>
    
    <div class="detail-container" v-if="item">
      <!-- 道具图片 -->
      <div class="item-gallery">
        <div class="main-image">
          <img :src="item.image || defaultImage" :alt="item.name" />
          <span class="tag-rarity" :class="getRarityClass(item.rarity)">
            {{ item.rarity || '普通' }}
          </span>
        </div>
      </div>
      
      <!-- 道具信息 -->
      <div class="item-info">
        <div class="info-header">
          <span class="game-name">{{ item.gameName }}</span>
          <span class="server-name">{{ item.serverName }}</span>
        </div>
        
        <h1 class="item-name">{{ item.name }}</h1>
        
        <div class="price-section">
          <div class="current-price">
            <span class="currency">¥</span>
            <span class="amount">{{ item.price?.toFixed(2) }}</span>
          </div>
          <div class="original-price" v-if="item.originalPrice > item.price">
            原价：¥{{ item.originalPrice?.toFixed(2) }}
          </div>
          <div class="discount" v-if="item.originalPrice > item.price">
            {{ Math.round((1 - item.price / item.originalPrice) * 100) }}% OFF
          </div>
        </div>
        
        <div class="meta-info">
          <div class="meta-item">
            <span class="label">库存</span>
            <span class="value" :class="{ 'low-stock': item.stock <= 5 }">
              {{ item.stock > 0 ? item.stock + ' 件' : '已售罄' }}
            </span>
          </div>
          <div class="meta-item">
            <span class="label">销量</span>
            <span class="value">{{ item.sales || 0 }} 件</span>
          </div>
        </div>
        
        <div class="quantity-section">
          <span class="label">购买数量</span>
          <el-input-number 
            v-model="quantity" 
            :min="1" 
            :max="item.stock"
            :disabled="item.stock <= 0"
          />
        </div>
        
        <div class="action-buttons">
          <el-button 
            type="primary" 
            size="large" 
            class="buy-btn"
            :disabled="item.stock <= 0"
            @click="handleBuyNow"
          >
            <el-icon><ShoppingCart /></el-icon>
            立即购买
          </el-button>
          <el-button 
            size="large" 
            class="cart-btn"
            :disabled="item.stock <= 0"
            @click="handleAddToCart"
          >
            加入购物车
          </el-button>
        </div>
        
        <div class="description-section">
          <h3>道具描述</h3>
          <p>{{ item.description || '暂无描述信息' }}</p>
        </div>
      </div>
    </div>
    
    <!-- 购买确认弹窗 -->
    <el-dialog v-model="showBuyDialog" title="确认购买" width="450px">
      <div class="buy-confirm">
        <div class="confirm-item">
          <img :src="item?.image || defaultImage" />
          <div class="confirm-info">
            <h4>{{ item?.name }}</h4>
            <p>单价：¥{{ item?.price?.toFixed(2) }}</p>
            <p>数量：{{ quantity }}</p>
          </div>
        </div>
        <div class="confirm-total">
          <span>总计：</span>
          <span class="total-price">¥{{ (item?.price * quantity).toFixed(2) }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showBuyDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmBuy" :loading="buyLoading">
          确认支付
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ShoppingCart } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import api from '@/api'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const item = ref(null)
const quantity = ref(1)
const showBuyDialog = ref(false)
const buyLoading = ref(false)

const defaultImage = 'https://picsum.photos/600/400?random=' + Math.random()

const fetchItem = async () => {
  loading.value = true
  try {
    const res = await api.getItemDetail(route.params.id)
    if (res.code === 200) {
      item.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取道具详情失败')
  } finally {
    loading.value = false
  }
}

const getRarityClass = (rarity) => {
  const rarityMap = {
    '传说': 'legendary',
    '典藏': 'legendary',
    '五星': 'epic',
    '史诗': 'epic',
    '至臻': 'epic',
    '稀有': 'rare',
    '限定': 'rare',
    '绝版': 'legendary'
  }
  return rarityMap[rarity] || 'common'
}

const handleBuyNow = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  showBuyDialog.value = true
}

const confirmBuy = async () => {
  buyLoading.value = true
  try {
    // 创建订单
    const orderRes = await api.createOrder({
      itemId: item.value.id,
      quantity: quantity.value
    })
    
    if (orderRes.code === 200) {
      // 直接支付
      const payRes = await api.payOrder(orderRes.data.id)
      if (payRes.code === 200) {
        ElMessage.success('购买成功！')
        showBuyDialog.value = false
        await userStore.fetchUserInfo()
        router.push('/orders')
      }
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '购买失败')
  } finally {
    buyLoading.value = false
  }
}

const handleAddToCart = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  
  try {
    await api.addToCart({
      itemId: item.value.id,
      quantity: quantity.value
    })
    ElMessage.success('已添加到购物车')
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

onMounted(() => {
  fetchItem()
})
</script>

<style lang="scss" scoped>
.item-detail-page {
  position: relative;
}

.detail-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 48px;
  padding: 20px 0;
}

.item-gallery {
  .main-image {
    position: relative;
    border-radius: 16px;
    overflow: hidden;
    background: var(--bg-card);
    border: 1px solid var(--border-color);
    
    img {
      width: 100%;
      height: 400px;
      object-fit: cover;
    }
    
    .tag-rarity {
      position: absolute;
      top: 16px;
      left: 16px;
    }
  }
}

.item-info {
  .info-header {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
    
    .game-name, .server-name {
      background: var(--bg-card);
      border: 1px solid var(--border-color);
      padding: 6px 16px;
      border-radius: 20px;
      font-size: 14px;
      color: var(--text-secondary);
    }
  }
  
  .item-name {
    font-size: 28px;
    font-weight: 600;
    color: var(--text-primary);
    margin-bottom: 24px;
  }
  
  .price-section {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 24px;
    padding: 20px;
    background: var(--bg-card);
    border-radius: 12px;
    
    .current-price {
      font-family: 'Orbitron', sans-serif;
      color: var(--accent-color);
      
      .currency {
        font-size: 20px;
      }
      
      .amount {
        font-size: 36px;
        font-weight: 700;
      }
    }
    
    .original-price {
      font-size: 14px;
      color: var(--text-muted);
      text-decoration: line-through;
    }
    
    .discount {
      background: var(--danger-color);
      color: #fff;
      padding: 4px 12px;
      border-radius: 4px;
      font-size: 14px;
      font-weight: 600;
    }
  }
  
  .meta-info {
    display: flex;
    gap: 32px;
    margin-bottom: 24px;
    
    .meta-item {
      .label {
        color: var(--text-muted);
        font-size: 14px;
        margin-right: 8px;
      }
      
      .value {
        color: var(--text-primary);
        font-weight: 500;
        
        &.low-stock {
          color: var(--warning-color);
        }
      }
    }
  }
  
  .quantity-section {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 32px;
    
    .label {
      color: var(--text-secondary);
    }
  }
  
  .action-buttons {
    display: flex;
    gap: 16px;
    margin-bottom: 32px;
    
    .buy-btn {
      flex: 2;
      height: 50px;
      font-size: 16px;
    }
    
    .cart-btn {
      flex: 1;
      height: 50px;
      background: var(--bg-card);
      border-color: var(--border-color);
      color: var(--text-primary);
      
      &:hover {
        border-color: var(--primary-color);
        color: var(--primary-color);
      }
    }
  }
  
  .description-section {
    background: var(--bg-card);
    border: 1px solid var(--border-color);
    border-radius: 12px;
    padding: 24px;
    
    h3 {
      font-size: 16px;
      color: var(--text-primary);
      margin-bottom: 12px;
    }
    
    p {
      color: var(--text-secondary);
      line-height: 1.8;
    }
  }
}

.buy-confirm {
  .confirm-item {
    display: flex;
    gap: 16px;
    padding: 16px;
    background: var(--bg-secondary);
    border-radius: 12px;
    margin-bottom: 16px;
    
    img {
      width: 100px;
      height: 80px;
      object-fit: cover;
      border-radius: 8px;
    }
    
    .confirm-info {
      h4 {
        font-size: 16px;
        margin-bottom: 8px;
      }
      
      p {
        font-size: 14px;
        color: var(--text-secondary);
      }
    }
  }
  
  .confirm-total {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 16px;
    border-top: 1px solid var(--border-color);
    
    .total-price {
      font-family: 'Orbitron', sans-serif;
      font-size: 24px;
      font-weight: 700;
      color: var(--accent-color);
    }
  }
}

@media (max-width: 768px) {
  .detail-container {
    grid-template-columns: 1fr;
  }
}
</style>

