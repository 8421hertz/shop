<template>
  <div class="messages-page">
    <div class="cyber-grid"></div>
    
    <div class="page-header">
      <h1 class="page-title">📬 消息通知</h1>
      <el-button @click="markAllRead" :disabled="unreadCount === 0">
        全部已读
      </el-button>
    </div>
    
    <el-tabs v-model="activeType" @tab-change="fetchMessages">
      <el-tab-pane label="全部消息" :name="null" />
      <el-tab-pane label="系统通知" :name="1" />
      <el-tab-pane label="订单消息" :name="2" />
      <el-tab-pane label="交易消息" :name="3" />
      <el-tab-pane label="评价消息" :name="4" />
    </el-tabs>
    
    <div class="messages-list" v-loading="loading">
      <div 
        v-for="msg in messages" 
        :key="msg.id" 
        class="message-item"
        :class="{ unread: msg.isRead === 0 }"
        @click="readMessage(msg)"
      >
        <div class="message-icon">
          {{ getTypeIcon(msg.type) }}
        </div>
        <div class="message-content">
          <h3>{{ msg.title }}</h3>
          <p>{{ msg.content }}</p>
          <span class="message-time">{{ formatTime(msg.createTime) }}</span>
        </div>
        <el-tag v-if="msg.isRead === 0" type="danger" size="small">未读</el-tag>
      </div>
      
      <el-empty v-if="!loading && messages.length === 0" description="暂无消息" />
    </div>
    
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="fetchMessages"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '@/api'

const loading = ref(false)
const messages = ref([])
const activeType = ref(null)
const pageNum = ref(1)
const pageSize = ref(20)
const total = ref(0)
const unreadCount = ref(0)

const typeIcons = {
  1: '🔔',
  2: '📦',
  3: '💰',
  4: '⭐'
}

const getTypeIcon = (type) => typeIcons[type] || '📩'

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

const fetchMessages = async () => {
  loading.value = true
  try {
    const res = await api.getMessages({
      type: activeType.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    if (res.code === 200) {
      messages.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取消息失败', error)
  } finally {
    loading.value = false
  }
}

const fetchUnreadCount = async () => {
  try {
    const res = await api.getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = res.data || 0
    }
  } catch (error) {
    console.error(error)
  }
}

const readMessage = async (msg) => {
  if (msg.isRead === 1) return
  
  try {
    await api.markAsRead(msg.id)
    msg.isRead = 1
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  } catch (error) {
    console.error(error)
  }
}

const markAllRead = async () => {
  try {
    await api.markAllAsRead()
    messages.value.forEach(msg => msg.isRead = 1)
    unreadCount.value = 0
    ElMessage.success('全部标记为已读')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchMessages()
  fetchUnreadCount()
})
</script>

<style lang="scss" scoped>
.messages-page {
  position: relative;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
}

.messages-list {
  min-height: 400px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--primary-color);
  }
  
  &.unread {
    background: linear-gradient(145deg, rgba(0, 245, 255, 0.05) 0%, var(--bg-card) 100%);
    border-left: 3px solid var(--primary-color);
  }
  
  .message-icon {
    font-size: 32px;
    width: 50px;
    height: 50px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: var(--bg-secondary);
    border-radius: 12px;
  }
  
  .message-content {
    flex: 1;
    
    h3 {
      font-size: 16px;
      color: var(--text-primary);
      margin-bottom: 8px;
    }
    
    p {
      font-size: 14px;
      color: var(--text-secondary);
      line-height: 1.6;
      margin-bottom: 8px;
    }
    
    .message-time {
      font-size: 12px;
      color: var(--text-muted);
    }
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>

