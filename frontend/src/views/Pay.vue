<template>
  <div class="pay-page">
    <div class="cyber-grid"></div>
    
    <div class="pay-container" v-loading="loading">
      <h1 class="page-title">💳 订单支付</h1>
      
      <div class="order-info" v-if="order">
        <div class="order-item">
          <img :src="order.itemImage || defaultImage" class="item-image" />
          <div class="item-detail">
            <h3>{{ order.itemName }}</h3>
            <p>单价：¥{{ order.unitPrice?.toFixed(2) }} × {{ order.quantity }}</p>
          </div>
        </div>
        <div class="order-amount">
          <span class="label">应付金额</span>
          <span class="amount">¥{{ order.totalAmount?.toFixed(2) }}</span>
        </div>
      </div>
      
      <div class="pay-methods">
        <h3>选择支付方式</h3>
        
        <div class="method-list">
          <div 
            class="method-item"
            :class="{ active: payMethod === 'balance' }"
            @click="payMethod = 'balance'"
          >
            <span class="method-icon">💰</span>
            <div class="method-info">
              <span class="method-name">余额支付</span>
              <span class="method-desc">当前余额：¥{{ userStore.user?.balance?.toFixed(2) }}</span>
            </div>
            <el-icon v-if="payMethod === 'balance'" class="check-icon"><CircleCheck /></el-icon>
          </div>
          
          <div 
            class="method-item"
            :class="{ active: payMethod === 'alipay' }"
            @click="payMethod = 'alipay'"
          >
            <span class="method-icon">📱</span>
            <div class="method-info">
              <span class="method-name">支付宝支付</span>
              <span class="method-desc">推荐使用</span>
            </div>
            <el-icon v-if="payMethod === 'alipay'" class="check-icon"><CircleCheck /></el-icon>
          </div>
          
          <div 
            class="method-item"
            :class="{ active: payMethod === 'wechat' }"
            @click="payMethod = 'wechat'"
          >
            <span class="method-icon">💬</span>
            <div class="method-info">
              <span class="method-name">微信支付</span>
              <span class="method-desc">扫码支付</span>
            </div>
            <el-icon v-if="payMethod === 'wechat'" class="check-icon"><CircleCheck /></el-icon>
          </div>
        </div>
      </div>
      
      <div class="pay-action">
        <el-button 
          type="primary" 
          size="large" 
          class="pay-btn"
          @click="handlePay"
          :loading="paying"
        >
          确认支付 ¥{{ order?.totalAmount?.toFixed(2) }}
        </el-button>
      </div>
      
      <!-- 模拟支付弹窗 -->
      <el-dialog v-model="showMockDialog" title="模拟支付" width="400px" :close-on-click-modal="false">
        <div class="mock-pay-content">
          <div class="qr-placeholder">
            <span class="qr-icon">{{ payMethod === 'alipay' ? '📱' : '💬' }}</span>
            <p>模拟{{ payMethod === 'alipay' ? '支付宝' : '微信' }}支付</p>
          </div>
          <p class="mock-tip">支付流水号：{{ paymentNo }}</p>
          <p class="mock-tip">这是模拟支付，点击下方按钮模拟支付结果</p>
        </div>
        <template #footer>
          <el-button @click="mockPayResult(false)">模拟支付失败</el-button>
          <el-button type="primary" @click="mockPayResult(true)">模拟支付成功</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import api from '@/api'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const paying = ref(false)
const order = ref(null)
const payMethod = ref('balance')
const showMockDialog = ref(false)
const paymentNo = ref('')

const defaultImage = 'https://picsum.photos/100/80?random='

const fetchOrder = async () => {
  loading.value = true
  try {
    const res = await api.getOrderDetail(route.params.orderId)
    if (res.code === 200) {
      order.value = res.data
      
      if (order.value.status !== 0) {
        ElMessage.warning('订单状态不正确')
        router.push('/orders')
      }
    }
  } catch (error) {
    ElMessage.error('获取订单失败')
    router.push('/orders')
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  if (!order.value) return
  
  paying.value = true
  try {
    if (payMethod.value === 'balance') {
      // 余额支付
      if (userStore.user.balance < order.value.totalAmount) {
        ElMessage.error('余额不足，请先充值')
        paying.value = false
        return
      }
      
      await api.balancePay(order.value.id)
      await userStore.fetchUserInfo()
      ElMessage.success('支付成功')
      router.push('/orders')
    } else {
      // 第三方支付（模拟）
      const apiMethod = payMethod.value === 'alipay' ? api.createAlipay : api.createWechatPay
      const res = await apiMethod(order.value.id)
      
      if (res.code === 200) {
        paymentNo.value = res.data.paymentNo
        showMockDialog.value = true
      }
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '支付失败')
  } finally {
    paying.value = false
  }
}

const mockPayResult = async (success) => {
  try {
    await api.mockPaySuccess(paymentNo.value)
    showMockDialog.value = false
    
    if (success) {
      ElMessage.success('支付成功')
      router.push('/orders')
    } else {
      ElMessage.error('支付失败')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchOrder()
})
</script>

<style lang="scss" scoped>
.pay-page {
  position: relative;
  min-height: calc(100vh - 200px);
  display: flex;
  justify-content: center;
  padding: 40px 20px;
}

.pay-container {
  width: 100%;
  max-width: 600px;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  text-align: center;
  margin-bottom: 32px;
}

.order-info {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
}

.order-item {
  display: flex;
  gap: 16px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color);
  
  .item-image {
    width: 100px;
    height: 80px;
    object-fit: cover;
    border-radius: 8px;
  }
  
  .item-detail {
    flex: 1;
    
    h3 {
      font-size: 16px;
      color: var(--text-primary);
      margin-bottom: 8px;
    }
    
    p {
      font-size: 14px;
      color: var(--text-muted);
    }
  }
}

.order-amount {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20px;
  
  .label {
    font-size: 16px;
    color: var(--text-secondary);
  }
  
  .amount {
    font-family: 'Orbitron', sans-serif;
    font-size: 28px;
    font-weight: 700;
    color: var(--accent-color);
  }
}

.pay-methods {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  
  h3 {
    font-size: 16px;
    color: var(--text-primary);
    margin-bottom: 20px;
  }
}

.method-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.method-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border: 2px solid var(--border-color);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--primary-color);
  }
  
  &.active {
    border-color: var(--primary-color);
    background: rgba(0, 245, 255, 0.05);
  }
  
  .method-icon {
    font-size: 32px;
    width: 50px;
    height: 50px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: var(--bg-secondary);
    border-radius: 10px;
  }
  
  .method-info {
    flex: 1;
    
    .method-name {
      display: block;
      font-size: 16px;
      color: var(--text-primary);
      font-weight: 500;
      margin-bottom: 4px;
    }
    
    .method-desc {
      font-size: 13px;
      color: var(--text-muted);
    }
  }
  
  .check-icon {
    font-size: 24px;
    color: var(--primary-color);
  }
}

.pay-action {
  .pay-btn {
    width: 100%;
    height: 54px;
    font-size: 18px;
    font-family: 'Orbitron', sans-serif;
  }
}

.mock-pay-content {
  text-align: center;
  padding: 20px;
  
  .qr-placeholder {
    width: 200px;
    height: 200px;
    margin: 0 auto 20px;
    background: var(--bg-secondary);
    border-radius: 16px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    
    .qr-icon {
      font-size: 60px;
      margin-bottom: 10px;
    }
    
    p {
      color: var(--text-secondary);
    }
  }
  
  .mock-tip {
    font-size: 13px;
    color: var(--text-muted);
    margin-bottom: 8px;
  }
}
</style>

