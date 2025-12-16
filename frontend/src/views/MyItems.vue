<template>
  <div class="my-items-page">
    <div class="cyber-grid"></div>
    
    <div class="page-header">
      <h1 class="page-title">🎁 我的道具</h1>
      <router-link to="/publish">
        <el-button type="primary" :icon="Plus">发布新道具</el-button>
      </router-link>
    </div>
    
    <div class="status-filter">
      <el-radio-group v-model="statusFilter" @change="fetchItems">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button :label="1">在售</el-radio-button>
        <el-radio-button :label="0">已下架</el-radio-button>
        <el-radio-button :label="2">已售完</el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="items-list" v-loading="loading">
      <div v-for="item in items" :key="item.id" class="item-row">
        <img :src="item.image || defaultImage" class="item-image" />
        
        <div class="item-info">
          <h3>{{ item.name }}</h3>
          <p>{{ item.gameName }} | {{ item.serverName }} | {{ item.rarity }}</p>
        </div>
        
        <div class="item-price">
          ¥{{ item.price?.toFixed(2) }}
        </div>
        
        <div class="item-stock">
          库存：{{ item.stock }}
        </div>
        
        <div class="item-sales">
          销量：{{ item.sales || 0 }}
        </div>
        
        <el-tag :type="getStatusType(item.status)">
          {{ getStatusText(item.status) }}
        </el-tag>
        
        <div class="item-actions">
          <el-button 
            size="small" 
            type="primary"
            @click="editItem(item)"
          >
            编辑
          </el-button>
          <el-button 
            v-if="item.status === 1" 
            size="small" 
            @click="offShelf(item)"
          >
            下架
          </el-button>
          <el-button 
            v-if="item.status === 0" 
            size="small" 
            type="success"
            @click="onShelf(item)"
          >
            上架
          </el-button>
          <el-button 
            size="small" 
            type="danger"
            @click="deleteItem(item)"
          >
            删除
          </el-button>
        </div>
      </div>
      
      <el-empty v-if="!loading && items.length === 0" description="暂无道具">
        <router-link to="/publish">
          <el-button type="primary">发布道具</el-button>
        </router-link>
      </el-empty>
    </div>
    
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="fetchItems"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const router = useRouter()

const loading = ref(false)
const items = ref([])
const statusFilter = ref(null)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const defaultImage = 'https://picsum.photos/100/80?random='

const statusMap = {
  0: { text: '已下架', type: 'info' },
  1: { text: '在售', type: 'success' },
  2: { text: '已售完', type: 'warning' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const fetchItems = async () => {
  loading.value = true
  try {
    const res = await api.getMyItems({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: statusFilter.value
    })
    
    if (res.code === 200) {
      items.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取道具失败', error)
  } finally {
    loading.value = false
  }
}

// 编辑道具
const editItem = (item) => {
  router.push(`/edit/${item.id}`)
}

const offShelf = async (item) => {
  await ElMessageBox.confirm('确认下架该道具吗？', '提示', { type: 'warning' })
  
  try {
    await api.offShelf(item.id)
    ElMessage.success('已下架')
    fetchItems()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const onShelf = async (item) => {
  try {
    await api.onShelf(item.id)
    ElMessage.success('已上架')
    fetchItems()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const deleteItem = async (item) => {
  await ElMessageBox.confirm('确认删除该道具吗？删除后不可恢复！', '警告', { 
    type: 'error',
    confirmButtonText: '确认删除',
    confirmButtonClass: 'el-button--danger'
  })
  
  try {
    await api.deleteItem(item.id)
    ElMessage.success('已删除')
    fetchItems()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  fetchItems()
})
</script>

<style lang="scss" scoped>
.my-items-page {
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

.status-filter {
  margin-bottom: 20px;
}

.items-list {
  min-height: 400px;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  margin-bottom: 12px;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--primary-color);
  }
  
  .item-image {
    width: 80px;
    height: 60px;
    object-fit: cover;
    border-radius: 8px;
  }
  
  .item-info {
    flex: 1;
    
    h3 {
      font-size: 16px;
      color: var(--text-primary);
      margin-bottom: 6px;
    }
    
    p {
      font-size: 13px;
      color: var(--text-muted);
    }
  }
  
  .item-price {
    width: 100px;
    font-family: 'Orbitron', sans-serif;
    font-size: 18px;
    color: var(--accent-color);
    text-align: center;
  }
  
  .item-stock, .item-sales {
    width: 80px;
    font-size: 14px;
    color: var(--text-secondary);
    text-align: center;
  }
  
  .item-actions {
    display: flex;
    gap: 8px;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>

