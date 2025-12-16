<template>
  <div class="reviews-page">
    <div class="cyber-grid"></div>
    
    <h1 class="page-title">⭐ 评价管理</h1>
    
    <el-tabs v-model="activeTab" @tab-change="fetchReviews">
      <el-tab-pane label="我发出的评价" name="my" />
      <el-tab-pane label="我收到的评价" name="received" />
    </el-tabs>
    
    <div class="reviews-list" v-loading="loading">
      <div v-for="review in reviews" :key="review.id" class="review-card">
        <div class="review-header">
          <div class="rating">
            <el-rate v-model="review.rating" disabled />
            <span class="rating-text">{{ review.rating }}分</span>
          </div>
          <span class="review-time">{{ formatTime(review.createTime) }}</span>
        </div>
        
        <div class="review-content">
          <p>{{ review.content || '用户未填写评价内容' }}</p>
          
          <div class="review-images" v-if="review.images">
            <el-image
              v-for="(img, index) in parseImages(review.images)"
              :key="index"
              :src="img"
              :preview-src-list="parseImages(review.images)"
              fit="cover"
              class="review-image"
            />
          </div>
        </div>
        
        <div class="review-reply" v-if="review.reply">
          <div class="reply-label">卖家回复：</div>
          <p>{{ review.reply }}</p>
        </div>
        
        <div class="review-actions" v-if="activeTab === 'received' && !review.reply">
          <el-input
            v-model="replyContent[review.id]"
            placeholder="输入回复内容..."
            size="small"
          />
          <el-button 
            type="primary" 
            size="small"
            @click="submitReply(review)"
            :disabled="!replyContent[review.id]"
          >
            回复
          </el-button>
        </div>
      </div>
      
      <el-empty v-if="!loading && reviews.length === 0" description="暂无评价" />
    </div>
    
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="fetchReviews"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '@/api'

const loading = ref(false)
const reviews = ref([])
const activeTab = ref('my')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const replyContent = reactive({})

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

const parseImages = (imagesStr) => {
  if (!imagesStr) return []
  try {
    return JSON.parse(imagesStr)
  } catch {
    return []
  }
}

const fetchReviews = async () => {
  loading.value = true
  try {
    const apiMethod = activeTab.value === 'my' ? api.getMyReviews : api.getReceivedReviews
    const res = await apiMethod({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    if (res.code === 200) {
      reviews.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取评价失败', error)
  } finally {
    loading.value = false
  }
}

const submitReply = async (review) => {
  const reply = replyContent[review.id]
  if (!reply) return
  
  try {
    await api.replyReview(review.id, reply)
    review.reply = reply
    delete replyContent[review.id]
    ElMessage.success('回复成功')
  } catch (error) {
    ElMessage.error('回复失败')
  }
}

onMounted(() => {
  fetchReviews()
})
</script>

<style lang="scss" scoped>
.reviews-page {
  position: relative;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  margin-bottom: 24px;
}

.reviews-list {
  min-height: 400px;
}

.review-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  
  .rating {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .rating-text {
      font-family: 'Orbitron', sans-serif;
      font-size: 18px;
      color: var(--accent-color);
    }
  }
  
  .review-time {
    font-size: 13px;
    color: var(--text-muted);
  }
}

.review-content {
  p {
    color: var(--text-secondary);
    line-height: 1.8;
    margin-bottom: 12px;
  }
}

.review-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  
  .review-image {
    width: 80px;
    height: 80px;
    border-radius: 8px;
    cursor: pointer;
  }
}

.review-reply {
  background: var(--bg-secondary);
  border-radius: 8px;
  padding: 16px;
  margin-top: 16px;
  
  .reply-label {
    font-size: 13px;
    color: var(--primary-color);
    margin-bottom: 8px;
  }
  
  p {
    color: var(--text-secondary);
    font-size: 14px;
  }
}

.review-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  
  .el-input {
    flex: 1;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>

