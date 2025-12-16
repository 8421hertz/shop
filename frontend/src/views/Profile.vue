<template>
  <div class="profile-page">
    <div class="cyber-grid"></div>
    
    <h1 class="page-title">👤 个人中心</h1>
    
    <div class="profile-container">
      <div class="profile-sidebar">
        <div class="user-card">
          <el-avatar :size="80" :src="userStore.user?.avatar || defaultAvatar">
            {{ userStore.user?.nickname?.charAt(0) }}
          </el-avatar>
          <h2>{{ userStore.user?.nickname }}</h2>
          <p>@{{ userStore.user?.username }}</p>
          <div class="balance-info">
            <span class="label">账户余额</span>
            <span class="amount">¥{{ userStore.user?.balance?.toFixed(2) }}</span>
          </div>
        </div>
        
        <div class="quick-links">
          <router-link to="/orders" class="link-item">
            <el-icon><List /></el-icon>
            我的订单
          </router-link>
          <router-link to="/my-items" class="link-item">
            <el-icon><Goods /></el-icon>
            我的道具
          </router-link>
          <router-link to="/cart" class="link-item">
            <el-icon><ShoppingCart /></el-icon>
            购物车
          </router-link>
        </div>
      </div>
      
      <div class="profile-main">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="info">
            <el-form 
              ref="infoFormRef" 
              :model="infoForm" 
              label-width="100px"
              class="profile-form"
            >
              <el-form-item label="用户名">
                <el-input v-model="infoForm.username" disabled />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="infoForm.nickname" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="infoForm.email" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="infoForm.phone" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateInfo" :loading="infoLoading">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
          
          <el-tab-pane label="修改密码" name="password">
            <el-form 
              ref="pwdFormRef" 
              :model="pwdForm" 
              :rules="pwdRules"
              label-width="100px"
              class="profile-form"
            >
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="pwdForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="pwdForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="changePassword" :loading="pwdLoading">
                  修改密码
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { List, Goods, ShoppingCart } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import api from '@/api'

const userStore = useUserStore()
const activeTab = ref('info')
const infoFormRef = ref()
const pwdFormRef = ref()
const infoLoading = ref(false)
const pwdLoading = ref(false)

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const infoForm = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const initForm = () => {
  if (userStore.user) {
    infoForm.username = userStore.user.username || ''
    infoForm.nickname = userStore.user.nickname || ''
    infoForm.email = userStore.user.email || ''
    infoForm.phone = userStore.user.phone || ''
  }
}

const updateInfo = async () => {
  infoLoading.value = true
  try {
    await api.updateUserInfo({
      nickname: infoForm.nickname,
      email: infoForm.email,
      phone: infoForm.phone
    })
    await userStore.fetchUserInfo()
    ElMessage.success('信息更新成功')
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    infoLoading.value = false
  }
}

const changePassword = async () => {
  if (!pwdFormRef.value) return
  
  await pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    pwdLoading.value = true
    try {
      await api.changePassword(pwdForm.oldPassword, pwdForm.newPassword)
      ElMessage.success('密码修改成功')
      pwdForm.oldPassword = ''
      pwdForm.newPassword = ''
      pwdForm.confirmPassword = ''
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '修改失败')
    } finally {
      pwdLoading.value = false
    }
  })
}

onMounted(() => {
  initForm()
})
</script>

<style lang="scss" scoped>
.profile-page {
  position: relative;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  margin-bottom: 24px;
}

.profile-container {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 24px;
}

.profile-sidebar {
  .user-card {
    background: var(--gradient-card);
    border: 1px solid var(--border-color);
    border-radius: 16px;
    padding: 32px;
    text-align: center;
    margin-bottom: 20px;
    
    h2 {
      margin-top: 16px;
      font-size: 20px;
      color: var(--text-primary);
    }
    
    p {
      color: var(--text-muted);
      font-size: 14px;
      margin-bottom: 20px;
    }
    
    .balance-info {
      background: var(--bg-secondary);
      padding: 16px;
      border-radius: 12px;
      
      .label {
        display: block;
        font-size: 12px;
        color: var(--text-muted);
        margin-bottom: 8px;
      }
      
      .amount {
        font-family: 'Orbitron', sans-serif;
        font-size: 28px;
        color: var(--accent-color);
      }
    }
  }
  
  .quick-links {
    background: var(--bg-card);
    border: 1px solid var(--border-color);
    border-radius: 12px;
    
    .link-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 16px 20px;
      color: var(--text-secondary);
      border-bottom: 1px solid var(--border-color);
      transition: all 0.3s ease;
      
      &:last-child {
        border-bottom: none;
      }
      
      &:hover {
        background: var(--bg-hover);
        color: var(--primary-color);
      }
    }
  }
}

.profile-main {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 24px;
}

.profile-form {
  max-width: 500px;
  padding-top: 20px;
}
</style>

