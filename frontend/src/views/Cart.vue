<template>
  <div class="cart-page">
    <div class="cyber-grid"></div>
    
    <h1 class="page-title">🛒 我的购物车</h1>
    
    <div class="cart-container" v-loading="loading">
      <template v-if="cartItems.length > 0">
        <div class="cart-list">
          <div 
            v-for="item in cartItems" 
            :key="item.id" 
            class="cart-item"
          >
            <el-checkbox v-model="item.selected" @change="updateSelected(item)" />
            
            <img :src="itemsMap[item.itemId]?.image || defaultImage" class="item-image" />
            
            <div class="item-info">
              <h3>{{ itemsMap[item.itemId]?.name || '商品已下架' }}</h3>
              <p class="item-meta">
                {{ itemsMap[item.itemId]?.gameName }} | {{ itemsMap[item.itemId]?.serverName }}
              </p>
            </div>
            
            <div class="item-price">
              ¥{{ itemsMap[item.itemId]?.price?.toFixed(2) || '0.00' }}
            </div>
            
            <el-input-number 
              v-model="item.quantity" 
              :min="1"
              :max="itemsMap[item.itemId]?.stock || 99"
              size="small"
              @change="updateQuantity(item)"
            />
            
            <div class="item-subtotal">
              ¥{{ ((itemsMap[item.itemId]?.price || 0) * item.quantity).toFixed(2) }}
            </div>
            
            <el-button 
              type="danger" 
              :icon="Delete" 
              circle 
              @click="removeItem(item.id)"
            />
          </div>
        </div>
        
        <div class="cart-footer">
          <div class="footer-left">
            <el-checkbox 
              :model-value="isAllSelected" 
              @change="toggleSelectAll"
            >
              全选
            </el-checkbox>
            <el-button link type="danger" @click="clearCart">清空购物车</el-button>
          </div>
          
          <div class="footer-right">
            <span class="selected-count">
              已选 <strong>{{ selectedCount }}</strong> 件商品
            </span>
            <span class="total-price">
              合计：<strong>¥{{ totalPrice.toFixed(2) }}</strong>
            </span>
            <el-button 
              type="primary" 
              size="large"
              :disabled="selectedCount === 0"
              @click="checkout"
            >
              结算
            </el-button>
          </div>
        </div>
      </template>
      
      <el-empty v-else description="购物车空空如也~">
        <router-link to="/items">
          <el-button type="primary">去逛逛</el-button>
        </router-link>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const router = useRouter()
const loading = ref(false)
const cartItems = ref([])
const itemsMap = ref({})

const defaultImage = 'https://picsum.photos/100/80?random='

const isAllSelected = computed(() => {
  return cartItems.value.length > 0 && cartItems.value.every(item => item.selected)
})

const selectedCount = computed(() => {
  return cartItems.value.filter(item => item.selected).length
})

const totalPrice = computed(() => {
  return cartItems.value
    .filter(item => item.selected)
    .reduce((sum, item) => {
      const price = itemsMap.value[item.itemId]?.price || 0
      return sum + price * item.quantity
    }, 0)
})

const fetchCart = async () => {
  loading.value = true
  try {
    const res = await api.getCart()
    if (res.code === 200) {
      cartItems.value = res.data || []
      
      // 获取每个商品的详情
      for (const item of cartItems.value) {
        try {
          const detailRes = await api.getItemDetail(item.itemId)
          if (detailRes.code === 200) {
            itemsMap.value[item.itemId] = detailRes.data
          }
        } catch (e) {
          console.error('获取商品详情失败', e)
        }
      }
    }
  } catch (error) {
    console.error('获取购物车失败', error)
  } finally {
    loading.value = false
  }
}

const updateQuantity = async (item) => {
  try {
    await api.updateCartQuantity(item.id, item.quantity)
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const updateSelected = async (item) => {
  // 本地更新即可
}

const toggleSelectAll = (selected) => {
  cartItems.value.forEach(item => {
    item.selected = selected
  })
}

const removeItem = async (id) => {
  try {
    await api.removeFromCart(id)
    cartItems.value = cartItems.value.filter(item => item.id !== id)
    ElMessage.success('已移除')
  } catch (error) {
    ElMessage.error('移除失败')
  }
}

const clearCart = async () => {
  await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  try {
    await api.clearCart()
    cartItems.value = []
    ElMessage.success('购物车已清空')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const checkout = () => {
  ElMessage.info('请在商品详情页直接购买')
  const selectedItem = cartItems.value.find(item => item.selected)
  if (selectedItem) {
    router.push(`/item/${selectedItem.itemId}`)
  }
}

onMounted(() => {
  fetchCart()
})
</script>

<style lang="scss" scoped>
.cart-page {
  position: relative;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  margin-bottom: 24px;
}

.cart-container {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 24px;
  min-height: 400px;
}

.cart-list {
  .cart-item {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 20px 0;
    border-bottom: 1px solid var(--border-color);
    
    &:last-child {
      border-bottom: none;
    }
    
    .item-image {
      width: 100px;
      height: 80px;
      object-fit: cover;
      border-radius: 8px;
    }
    
    .item-info {
      flex: 1;
      
      h3 {
        font-size: 16px;
        color: var(--text-primary);
        margin-bottom: 8px;
      }
      
      .item-meta {
        font-size: 13px;
        color: var(--text-muted);
      }
    }
    
    .item-price {
      width: 100px;
      text-align: center;
      color: var(--text-secondary);
    }
    
    .item-subtotal {
      width: 120px;
      text-align: right;
      font-family: 'Orbitron', sans-serif;
      font-size: 18px;
      color: var(--accent-color);
    }
  }
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 24px;
  margin-top: 24px;
  border-top: 1px solid var(--border-color);
  
  .footer-left {
    display: flex;
    align-items: center;
    gap: 24px;
  }
  
  .footer-right {
    display: flex;
    align-items: center;
    gap: 24px;
    
    .selected-count {
      color: var(--text-secondary);
      
      strong {
        color: var(--primary-color);
      }
    }
    
    .total-price {
      font-size: 18px;
      
      strong {
        font-family: 'Orbitron', sans-serif;
        font-size: 24px;
        color: var(--accent-color);
      }
    }
  }
}
</style>

