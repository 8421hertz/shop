<template>
  <div class="items-page">
    <div class="cyber-grid"></div>
    
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索道具名称..."
          :prefix-icon="Search"
          clearable
          style="width: 250px"
          @keyup.enter="fetchItems"
        />
        
        <el-select 
          v-model="filters.categoryId" 
          placeholder="选择分类" 
          clearable
          style="width: 150px"
          @change="fetchItems"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
        
        <el-select 
          v-model="filters.gameName" 
          placeholder="选择游戏" 
          clearable
          style="width: 150px"
          @change="fetchItems"
        >
          <el-option
            v-for="game in gameList"
            :key="game"
            :label="game"
            :value="game"
          />
        </el-select>
        
        <el-select 
          v-model="filters.rarity" 
          placeholder="稀有度" 
          clearable
          style="width: 120px"
          @change="fetchItems"
        >
          <el-option label="传说" value="传说" />
          <el-option label="典藏" value="典藏" />
          <el-option label="五星" value="五星" />
          <el-option label="史诗" value="史诗" />
          <el-option label="至臻" value="至臻" />
          <el-option label="稀有" value="稀有" />
          <el-option label="限定" value="限定" />
        </el-select>
      </div>
      
      <el-button @click="resetFilters">重置筛选</el-button>
    </div>
    
    <!-- 道具列表 -->
    <div class="items-grid" v-loading="loading">
      <ItemCard v-for="item in items" :key="item.id" :item="item" />
    </div>
    
    <!-- 空状态 -->
    <el-empty v-if="!loading && items.length === 0" description="暂无道具" />
    
    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 30, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="fetchItems"
        @current-change="fetchItems"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import ItemCard from '@/components/ItemCard.vue'
import api from '@/api'

const route = useRoute()

const loading = ref(false)
const items = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)

const filters = reactive({
  keyword: '',
  categoryId: null,
  gameName: '',
  rarity: ''
})

const gameList = ['王者荣耀', '原神', '英雄联盟', 'DNF', '魔兽世界']

const fetchItems = async () => {
  loading.value = true
  try {
    const res = await api.getItems({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...filters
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

const resetFilters = () => {
  filters.keyword = ''
  filters.categoryId = null
  filters.gameName = ''
  filters.rarity = ''
  pageNum.value = 1
  fetchItems()
}

// 监听路由query参数
watch(() => route.query, (query) => {
  if (query.keyword) filters.keyword = query.keyword
  if (query.categoryId) filters.categoryId = Number(query.categoryId)
  if (query.gameName) filters.gameName = query.gameName
  fetchItems()
}, { immediate: true })

onMounted(() => {
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.items-page {
  position: relative;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 16px 24px;
  margin-bottom: 24px;
  
  .filter-left {
    display: flex;
    gap: 16px;
  }
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  min-height: 400px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  padding: 20px 0;
}

:deep(.el-pagination) {
  --el-pagination-bg-color: var(--bg-card);
  --el-pagination-button-bg-color: var(--bg-secondary);
  --el-pagination-hover-color: var(--primary-color);
}
</style>

