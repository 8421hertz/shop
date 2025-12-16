<template>
  <div class="admin-page">
    <div class="cyber-grid"></div>
    
    <h1 class="page-title">🛡️ 管理后台</h1>
    
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 数据概览 -->
      <el-tab-pane label="数据概览" name="overview">
        <div class="overview-stats" v-loading="statsLoading">
          <div class="stat-card">
            <span class="stat-icon">👥</span>
            <div class="stat-info">
              <span class="stat-value">{{ overview.totalUsers || 0 }}</span>
              <span class="stat-label">总用户数</span>
            </div>
          </div>
          <div class="stat-card">
            <span class="stat-icon">🎁</span>
            <div class="stat-info">
              <span class="stat-value">{{ overview.totalItems || 0 }}</span>
              <span class="stat-label">道具总数</span>
            </div>
          </div>
          <div class="stat-card">
            <span class="stat-icon">📦</span>
            <div class="stat-info">
              <span class="stat-value">{{ overview.totalOrders || 0 }}</span>
              <span class="stat-label">订单总数</span>
            </div>
          </div>
          <div class="stat-card">
            <span class="stat-icon">💰</span>
            <div class="stat-info">
              <span class="stat-value">¥{{ (overview.totalAmount || 0).toFixed(2) }}</span>
              <span class="stat-label">总交易额</span>
            </div>
          </div>
          <div class="stat-card highlight">
            <span class="stat-icon">📅</span>
            <div class="stat-info">
              <span class="stat-value">{{ overview.todayUsers || 0 }}</span>
              <span class="stat-label">今日新增用户</span>
            </div>
          </div>
          <div class="stat-card highlight">
            <span class="stat-icon">📝</span>
            <div class="stat-info">
              <span class="stat-value">{{ overview.todayOrders || 0 }}</span>
              <span class="stat-label">今日新增订单</span>
            </div>
          </div>
        </div>
      </el-tab-pane>
      
      <!-- 用户管理 -->
      <el-tab-pane label="用户管理" name="users">
        <div class="filter-bar">
          <el-input v-model="userKeyword" placeholder="搜索用户名/昵称" style="width: 200px" clearable />
          <el-button type="primary" @click="fetchUsers">搜索</el-button>
        </div>
        
        <el-table :data="users" v-loading="usersLoading" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="nickname" label="昵称" width="120" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="balance" label="余额" width="100">
            <template #default="{ row }">
              ¥{{ row.balance?.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button 
                v-if="row.status === 1" 
                type="danger" 
                size="small"
                @click="disableUser(row)"
              >
                禁用
              </el-button>
              <el-button 
                v-else
                type="success" 
                size="small"
                @click="enableUser(row)"
              >
                启用
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <el-pagination
          v-model:current-page="userPage"
          :page-size="10"
          :total="userTotal"
          layout="total, prev, pager, next"
          @current-change="fetchUsers"
          style="margin-top: 20px; justify-content: center;"
        />
      </el-tab-pane>
      
      <!-- 道具管理 -->
      <el-tab-pane label="道具管理" name="items">
        <div class="filter-bar">
          <el-input v-model="itemKeyword" placeholder="搜索道具名称" style="width: 200px" clearable />
          <el-button type="primary" @click="fetchAdminItems">搜索</el-button>
        </div>
        
        <el-table :data="adminItems" v-loading="itemsLoading" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="道具名称" />
          <el-table-column prop="gameName" label="游戏" width="100" />
          <el-table-column prop="price" label="价格" width="100">
            <template #default="{ row }">
              ¥{{ row.price?.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '在售' : '下架' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button 
                v-if="row.status === 1"
                size="small"
                @click="offShelfItem(row)"
              >
                下架
              </el-button>
              <el-button 
                type="danger" 
                size="small"
                @click="deleteItem(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <el-pagination
          v-model:current-page="itemPage"
          :page-size="10"
          :total="itemTotal"
          layout="total, prev, pager, next"
          @current-change="fetchAdminItems"
          style="margin-top: 20px; justify-content: center;"
        />
      </el-tab-pane>
      
      <!-- 分类管理 -->
      <el-tab-pane label="分类管理" name="categories">
        <el-button type="primary" @click="showCategoryDialog = true" style="margin-bottom: 20px">
          添加分类
        </el-button>
        
        <el-table :data="categories" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="icon" label="图标" width="80" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" @click="editCategory(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deleteCategory(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 分类编辑弹窗 -->
        <el-dialog v-model="showCategoryDialog" :title="categoryForm.id ? '编辑分类' : '添加分类'" width="400px">
          <el-form :model="categoryForm" label-width="80px">
            <el-form-item label="名称">
              <el-input v-model="categoryForm.name" />
            </el-form-item>
            <el-form-item label="图标">
              <el-input v-model="categoryForm.icon" placeholder="输入emoji图标" />
            </el-form-item>
            <el-form-item label="排序">
              <el-input-number v-model="categoryForm.sort" :min="0" />
            </el-form-item>
            <el-form-item label="状态">
              <el-switch v-model="categoryForm.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="showCategoryDialog = false">取消</el-button>
            <el-button type="primary" @click="saveCategory">保存</el-button>
          </template>
        </el-dialog>
      </el-tab-pane>
      
      <!-- 系统公告 -->
      <el-tab-pane label="系统公告" name="broadcast">
        <el-form :model="broadcastForm" label-width="80px" style="max-width: 500px">
          <el-form-item label="标题">
            <el-input v-model="broadcastForm.title" placeholder="公告标题" />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="broadcastForm.content" type="textarea" :rows="4" placeholder="公告内容" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="sendBroadcast" :loading="broadcastLoading">
              发送公告
            </el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const activeTab = ref('overview')

// 概览数据
const statsLoading = ref(false)
const overview = ref({})

// 用户管理
const usersLoading = ref(false)
const users = ref([])
const userKeyword = ref('')
const userPage = ref(1)
const userTotal = ref(0)

// 道具管理
const itemsLoading = ref(false)
const adminItems = ref([])
const itemKeyword = ref('')
const itemPage = ref(1)
const itemTotal = ref(0)

// 分类管理
const categories = ref([])
const showCategoryDialog = ref(false)
const categoryForm = reactive({
  id: null,
  name: '',
  icon: '',
  sort: 0,
  status: 1
})

// 系统公告
const broadcastLoading = ref(false)
const broadcastForm = reactive({
  title: '',
  content: ''
})

const fetchOverview = async () => {
  statsLoading.value = true
  try {
    const res = await api.getPlatformOverview()
    if (res.code === 200) {
      overview.value = res.data || {}
    }
  } catch (error) {
    console.error(error)
  } finally {
    statsLoading.value = false
  }
}

const fetchUsers = async () => {
  usersLoading.value = true
  try {
    const res = await api.adminGetUsers({
      pageNum: userPage.value,
      pageSize: 10,
      keyword: userKeyword.value
    })
    if (res.code === 200) {
      users.value = res.data.records || []
      userTotal.value = res.data.total || 0
    }
  } catch (error) {
    console.error(error)
  } finally {
    usersLoading.value = false
  }
}

const disableUser = async (user) => {
  await ElMessageBox.confirm('确定要禁用该用户吗？', '提示', { type: 'warning' })
  try {
    await api.adminDisableUser(user.id)
    user.status = 0
    ElMessage.success('用户已禁用')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const enableUser = async (user) => {
  try {
    await api.adminEnableUser(user.id)
    user.status = 1
    ElMessage.success('用户已启用')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const fetchAdminItems = async () => {
  itemsLoading.value = true
  try {
    const res = await api.adminGetItems({
      pageNum: itemPage.value,
      pageSize: 10,
      keyword: itemKeyword.value
    })
    if (res.code === 200) {
      adminItems.value = res.data.records || []
      itemTotal.value = res.data.total || 0
    }
  } catch (error) {
    console.error(error)
  } finally {
    itemsLoading.value = false
  }
}

const offShelfItem = async (item) => {
  await ElMessageBox.confirm('确定要下架该道具吗？', '提示', { type: 'warning' })
  try {
    await api.adminOffShelfItem(item.id)
    item.status = 0
    ElMessage.success('道具已下架')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteItem = async (item) => {
  await ElMessageBox.confirm('确定要删除该道具吗？此操作不可恢复！', '警告', { type: 'error' })
  try {
    await api.adminDeleteItem(item.id)
    fetchAdminItems()
    ElMessage.success('道具已删除')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const fetchCategories = async () => {
  try {
    const res = await api.getCategories()
    if (res.code === 200) {
      categories.value = res.data || []
    }
  } catch (error) {
    console.error(error)
  }
}

const editCategory = (cat) => {
  Object.assign(categoryForm, cat)
  showCategoryDialog.value = true
}

const saveCategory = async () => {
  try {
    if (categoryForm.id) {
      await api.adminUpdateCategory(categoryForm.id, categoryForm)
    } else {
      await api.adminAddCategory(categoryForm)
    }
    showCategoryDialog.value = false
    fetchCategories()
    ElMessage.success('保存成功')
    
    // 重置表单
    categoryForm.id = null
    categoryForm.name = ''
    categoryForm.icon = ''
    categoryForm.sort = 0
    categoryForm.status = 1
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteCategory = async (cat) => {
  await ElMessageBox.confirm('确定要删除该分类吗？', '提示', { type: 'warning' })
  try {
    await api.adminDeleteCategory(cat.id)
    fetchCategories()
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const sendBroadcast = async () => {
  if (!broadcastForm.title || !broadcastForm.content) {
    ElMessage.warning('请填写公告标题和内容')
    return
  }
  
  await ElMessageBox.confirm('确定要向所有用户发送此公告吗？', '确认发送', { type: 'info' })
  
  broadcastLoading.value = true
  try {
    await api.adminBroadcast(broadcastForm.title, broadcastForm.content)
    ElMessage.success('公告发送成功')
    broadcastForm.title = ''
    broadcastForm.content = ''
  } catch (error) {
    ElMessage.error('发送失败')
  } finally {
    broadcastLoading.value = false
  }
}

onMounted(() => {
  fetchOverview()
  fetchUsers()
  fetchAdminItems()
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.admin-page {
  position: relative;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  margin-bottom: 24px;
}

.overview-stats {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.stat-card {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  
  &.highlight {
    background: linear-gradient(135deg, rgba(0, 245, 255, 0.1) 0%, var(--bg-secondary) 100%);
    border-color: var(--primary-color);
  }
  
  .stat-icon {
    font-size: 32px;
  }
  
  .stat-info {
    .stat-value {
      display: block;
      font-family: 'Orbitron', sans-serif;
      font-size: 24px;
      font-weight: 700;
      color: var(--primary-color);
    }
    
    .stat-label {
      font-size: 13px;
      color: var(--text-muted);
    }
  }
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

:deep(.el-tabs--border-card) {
  background: var(--bg-card);
  border-color: var(--border-color);
  
  .el-tabs__header {
    background: var(--bg-secondary);
    border-color: var(--border-color);
  }
  
  .el-tabs__item {
    color: var(--text-secondary);
    
    &.is-active {
      color: var(--primary-color);
      background: var(--bg-card);
    }
  }
}

:deep(.el-table) {
  background: transparent;
  
  th.el-table__cell {
    background: var(--bg-secondary);
  }
  
  tr {
    background: var(--bg-card);
  }
}
</style>

