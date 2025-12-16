<template>
  <div class="orders-page">
    <div class="cyber-grid"></div>
    
    <h1 class="page-title">📦 我的订单</h1>
    
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="我买到的" name="buy" />
      <el-tab-pane label="我卖出的" name="sell" />
    </el-tabs>
    
    <div class="status-filter">
      <el-radio-group v-model="statusFilter" @change="fetchOrders">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button :label="0">待付款</el-radio-button>
        <el-radio-button :label="1">已付款</el-radio-button>
        <el-radio-button :label="2">已发货</el-radio-button>
        <el-radio-button :label="3">已完成</el-radio-button>
        <el-radio-button :label="4">已取消</el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="orders-list" v-loading="loading">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <span class="order-time">{{ formatTime(order.createTime) }}</span>
          <el-tag :type="getStatusType(order.status)">
            {{ getStatusText(order.status) }}
          </el-tag>
        </div>
        
        <div class="order-content">
          <img :src="order.itemImage || defaultImage" class="item-image" />
          <div class="item-info">
            <h3>{{ order.itemName }}</h3>
            <p>单价：¥{{ order.unitPrice?.toFixed(2) }} × {{ order.quantity }}</p>
          </div>
          <div class="order-amount">
            <span class="label">订单金额</span>
            <span class="price">¥{{ order.totalAmount?.toFixed(2) }}</span>
          </div>
        </div>
        
        <div class="order-actions">
          <template v-if="activeTab === 'buy'">
            <el-button 
              v-if="order.status === 0" 
              type="primary" 
              @click="payOrder(order)"
            >
              去付款
            </el-button>
            <el-button 
              v-if="order.status === 0" 
              @click="cancelOrder(order)"
            >
              取消订单
            </el-button>
            <el-button 
              v-if="order.status === 2" 
              type="success" 
              @click="confirmOrder(order)"
            >
              确认收货
            </el-button>
            <el-button 
              v-if="order.status === 3 && !order.reviewed" 
              type="warning" 
              @click="openReviewDialog(order)"
            >
              评价
            </el-button>
            <el-tag v-if="order.status === 3 && order.reviewed" type="info" size="small">
              已评价
            </el-tag>
          </template>
          
          <template v-if="activeTab === 'sell'">
            <el-button 
              v-if="order.status === 1" 
              type="primary" 
              @click="deliverOrder(order)"
            >
              发货
            </el-button>
          </template>
        </div>
      </div>
      
      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />
    </div>
    
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="fetchOrders"
      />
    </div>
    
    <!-- 评价弹窗 -->
    <el-dialog 
      v-model="reviewDialogVisible" 
      title="发表评价" 
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="review-dialog-content">
        <div class="review-item-info" v-if="currentOrder">
          <img :src="currentOrder.itemImage || defaultImage" class="item-thumb" />
          <span>{{ currentOrder.itemName }}</span>
        </div>
        
        <el-form :model="reviewForm" label-width="80px">
          <el-form-item label="评分">
            <el-rate 
              v-model="reviewForm.rating" 
              :texts="['很差', '较差', '一般', '满意', '非常满意']"
              show-text
            />
          </el-form-item>
          
          <el-form-item label="评价内容">
            <el-input 
              v-model="reviewForm.content" 
              type="textarea" 
              :rows="4"
              placeholder="请分享您对这件商品的使用体验..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="上传图片">
            <el-upload
              v-model:file-list="reviewImages"
              :http-request="uploadReviewImage"
              list-type="picture-card"
              :limit="5"
              accept="image/*"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="submitting">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import api from '@/api'

const userStore = useUserStore()

const loading = ref(false)
const orders = ref([])
const activeTab = ref('buy')
const statusFilter = ref(null)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const defaultImage = 'https://picsum.photos/100/80?random='

// 评价相关
const reviewDialogVisible = ref(false)
const currentOrder = ref(null)
const submitting = ref(false)
const reviewImages = ref([])
const reviewForm = reactive({
  orderId: null,
  rating: 5,
  content: '',
  images: ''
})

const statusMap = {
  0: { text: '待付款', type: 'warning' },
  1: { text: '已付款', type: 'primary' },
  2: { text: '已发货', type: 'info' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'info' },
  5: { text: '退款中', type: 'warning' },
  6: { text: '已退款', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const apiMethod = activeTab.value === 'buy' ? api.getBuyerOrders : api.getSellerOrders
    const res = await apiMethod({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: statusFilter.value
    })
    
    if (res.code === 200) {
      const orderList = res.data.records || []
      // 检查已完成订单的评价状态
      for (const order of orderList) {
        if (order.status === 3 && activeTab.value === 'buy') {
          try {
            const reviewRes = await api.checkReviewed(order.id)
            order.reviewed = reviewRes.code === 200 && reviewRes.data === true
          } catch {
            order.reviewed = false
          }
        }
      }
      orders.value = orderList
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取订单失败', error)
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  pageNum.value = 1
  statusFilter.value = null
  fetchOrders()
}

const payOrder = async (order) => {
  await ElMessageBox.confirm(
    `确认支付 ¥${order.totalAmount?.toFixed(2)} 吗？`,
    '确认支付',
    { type: 'info' }
  )
  
  try {
    await api.payOrder(order.id)
    ElMessage.success('支付成功')
    await userStore.fetchUserInfo()
    fetchOrders()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '支付失败')
  }
}

const cancelOrder = async (order) => {
  await ElMessageBox.confirm('确认取消订单吗？', '提示', { type: 'warning' })
  
  try {
    await api.cancelOrder(order.id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    ElMessage.error('取消失败')
  }
}

const confirmOrder = async (order) => {
  await ElMessageBox.confirm('确认收到货物了吗？', '确认收货', { type: 'info' })
  
  try {
    await api.confirmOrder(order.id)
    ElMessage.success('已确认收货')
    fetchOrders()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deliverOrder = async (order) => {
  await ElMessageBox.confirm('确认已发货吗？', '发货确认', { type: 'info' })
  
  try {
    await api.deliverOrder(order.id)
    ElMessage.success('发货成功')
    fetchOrders()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 打开评价弹窗
const openReviewDialog = (order) => {
  currentOrder.value = order
  reviewForm.orderId = order.id
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewForm.images = ''
  reviewImages.value = []
  reviewDialogVisible.value = true
}

// 上传评价图片
const uploadReviewImage = async (options) => {
  try {
    const res = await api.uploadFile(options.file)
    if (res.code === 200) {
      // 将上传成功的URL存入
      const fileItem = reviewImages.value.find(f => f.raw === options.file)
      if (fileItem) {
        fileItem.url = res.data
      }
    }
  } catch (error) {
    ElMessage.error('图片上传失败')
  }
}

// 提交评价
const submitReview = async () => {
  if (reviewForm.rating < 1) {
    ElMessage.warning('请选择评分')
    return
  }
  
  submitting.value = true
  try {
    // 收集图片URL
    const imageUrls = reviewImages.value
      .filter(f => f.url)
      .map(f => f.url)
    
    await api.createReview({
      orderId: reviewForm.orderId,
      rating: reviewForm.rating,
      content: reviewForm.content,
      images: imageUrls.length > 0 ? JSON.stringify(imageUrls) : null
    })
    
    ElMessage.success('评价成功')
    reviewDialogVisible.value = false
    
    // 更新订单的评价状态
    const order = orders.value.find(o => o.id === reviewForm.orderId)
    if (order) {
      order.reviewed = true
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '评价失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style lang="scss" scoped>
.orders-page {
  position: relative;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  margin-bottom: 24px;
}

.status-filter {
  margin: 20px 0;
}

.orders-list {
  min-height: 400px;
}

.order-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  
  &:hover {
    border-color: var(--primary-color);
  }
}

.order-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
  
  .order-no {
    font-size: 14px;
    color: var(--text-secondary);
  }
  
  .order-time {
    flex: 1;
    font-size: 14px;
    color: var(--text-muted);
  }
}

.order-content {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  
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
    
    p {
      font-size: 14px;
      color: var(--text-muted);
    }
  }
  
  .order-amount {
    text-align: right;
    
    .label {
      display: block;
      font-size: 12px;
      color: var(--text-muted);
      margin-bottom: 4px;
    }
    
    .price {
      font-family: 'Orbitron', sans-serif;
      font-size: 20px;
      color: var(--accent-color);
    }
  }
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 12px 20px;
  border-top: 1px solid var(--border-color);
  background: var(--bg-secondary);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

// 评价弹窗样式
.review-dialog-content {
  .review-item-info {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    background: var(--bg-secondary);
    border-radius: 8px;
    margin-bottom: 20px;
    
    .item-thumb {
      width: 60px;
      height: 45px;
      object-fit: cover;
      border-radius: 6px;
    }
    
    span {
      font-size: 14px;
      color: var(--text-primary);
    }
  }
}

:deep(.el-upload--picture-card) {
  width: 80px;
  height: 80px;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 80px;
  height: 80px;
}
</style>

