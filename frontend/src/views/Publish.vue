<template>
  <div class="publish-page">
    <div class="cyber-grid"></div>
    
    <h1 class="page-title">{{ isEditMode ? '✏️ 编辑道具' : '📝 发布道具' }}</h1>
    
    <div class="publish-container">
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules"
        label-width="120px"
        class="publish-form"
      >
        <el-form-item label="道具名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入道具名称" />
        </el-form-item>
        
        <el-form-item label="所属游戏" prop="gameName">
          <el-select v-model="form.gameName" placeholder="请选择游戏" style="width: 100%">
            <el-option label="王者荣耀" value="王者荣耀" />
            <el-option label="原神" value="原神" />
            <el-option label="英雄联盟" value="英雄联盟" />
            <el-option label="DNF" value="DNF" />
            <el-option label="魔兽世界" value="魔兽世界" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="道具分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option 
              v-for="cat in categories" 
              :key="cat.id" 
              :label="cat.name" 
              :value="cat.id" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="服务器/区服">
          <el-input v-model="form.serverName" placeholder="如：微信区、官服、艾欧尼亚" />
        </el-form-item>
        
        <el-form-item label="稀有度">
          <el-select v-model="form.rarity" placeholder="请选择稀有度" style="width: 100%">
            <el-option label="传说" value="传说" />
            <el-option label="典藏" value="典藏" />
            <el-option label="五星" value="五星" />
            <el-option label="史诗" value="史诗" />
            <el-option label="至臻" value="至臻" />
            <el-option label="稀有" value="稀有" />
            <el-option label="限定" value="限定" />
            <el-option label="绝版" value="绝版" />
            <el-option label="普通" value="普通" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="售价" prop="price">
          <el-input-number 
            v-model="form.price" 
            :min="0.01" 
            :precision="2"
            :step="10"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="原价">
          <el-input-number 
            v-model="form.originalPrice" 
            :min="0" 
            :precision="2"
            :step="10"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="库存" prop="stock">
          <el-input-number 
            v-model="form.stock" 
            :min="1" 
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="道具图片">
          <div class="image-upload-container">
            <el-upload
              class="image-uploader"
              :show-file-list="false"
              :http-request="handleUpload"
              :before-upload="beforeUpload"
              accept="image/jpg,image/jpeg,image/png,image/gif,image/webp"
            >
              <div v-if="form.image" class="uploaded-image">
                <img :src="form.image" alt="道具图片" />
                <div class="image-mask">
                  <span>点击更换</span>
                </div>
              </div>
              <div v-else class="upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <span>点击上传图片</span>
                <span class="upload-tip">支持 jpg/png/gif/webp，最大 10MB</span>
              </div>
            </el-upload>
            <el-button 
              v-if="form.image" 
              type="danger" 
              text 
              size="small" 
              @click="form.image = ''"
              class="remove-btn"
            >
              移除图片
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="道具描述">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="4"
            placeholder="请详细描述道具信息、使用方法等"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">
            {{ isEditMode ? '保存修改' : '发布道具' }}
          </el-button>
          <el-button size="large" @click="resetForm" v-if="!isEditMode">重置</el-button>
          <el-button size="large" @click="goBack" v-if="isEditMode">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import api from '@/api'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const categories = ref([])

// 判断是否是编辑模式
const isEditMode = computed(() => !!route.params.id)
const itemId = computed(() => route.params.id ? Number(route.params.id) : null)

const form = reactive({
  id: null,
  name: '',
  gameName: '',
  categoryId: null,
  serverName: '',
  rarity: '',
  price: null,
  originalPrice: null,
  stock: 1,
  image: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入道具名称', trigger: 'blur' }],
  gameName: [{ required: true, message: '请选择所属游戏', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const uploading = ref(false)

// 上传前校验
const beforeUpload = (file) => {
  const isImage = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件（jpg/png/gif/webp）')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
    return false
  }
  return true
}

// 自定义上传
const handleUpload = async (options) => {
  uploading.value = true
  try {
    const res = await api.uploadFile(options.file)
    if (res.code === 200) {
      form.image = res.data
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    ElMessage.error('图片上传失败，请重试')
  } finally {
    uploading.value = false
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

// 获取道具详情（编辑模式）
const fetchItemDetail = async () => {
  if (!itemId.value) return
  
  loading.value = true
  try {
    const res = await api.getItemDetail(itemId.value)
    if (res.code === 200 && res.data) {
      const item = res.data
      form.id = item.id
      form.name = item.name
      form.gameName = item.gameName
      form.categoryId = item.categoryId
      form.serverName = item.serverName
      form.rarity = item.rarity
      form.price = item.price
      form.originalPrice = item.originalPrice
      form.stock = item.stock
      form.image = item.image
      form.description = item.description
    }
  } catch (error) {
    ElMessage.error('获取道具信息失败')
    router.push('/my-items')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      if (isEditMode.value) {
        // 编辑模式：调用更新接口
        await api.updateItem(form)
        ElMessage.success('修改成功')
      } else {
        // 发布模式：调用发布接口
        await api.publishItem(form)
        ElMessage.success('发布成功')
      }
      router.push('/my-items')
    } catch (error) {
      ElMessage.error(error.response?.data?.message || (isEditMode.value ? '修改失败' : '发布失败'))
    } finally {
      loading.value = false
    }
  })
}

const resetForm = () => {
  formRef.value?.resetFields()
}

const goBack = () => {
  router.push('/my-items')
}

onMounted(() => {
  fetchCategories()
  if (isEditMode.value) {
    fetchItemDetail()
  }
})
</script>

<style lang="scss" scoped>
.publish-page {
  position: relative;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
  margin-bottom: 24px;
}

.publish-container {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 40px;
  max-width: 700px;
}

.publish-form {
  .el-form-item {
    margin-bottom: 24px;
  }
}

.image-upload-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.image-uploader {
  :deep(.el-upload) {
    border: 2px dashed var(--border-color);
    border-radius: 12px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: all 0.3s ease;
    
    &:hover {
      border-color: var(--primary-color);
      background: rgba(0, 255, 136, 0.05);
    }
  }
}

.upload-placeholder {
  width: 240px;
  height: 180px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #888;
  
  .upload-icon {
    font-size: 36px;
    color: var(--primary-color);
  }
  
  .upload-tip {
    font-size: 12px;
    color: #666;
  }
}

.uploaded-image {
  width: 240px;
  height: 180px;
  position: relative;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 10px;
  }
  
  .image-mask {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.6);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.3s ease;
    border-radius: 10px;
    
    span {
      color: #fff;
      font-size: 14px;
    }
  }
  
  &:hover .image-mask {
    opacity: 1;
  }
}

.remove-btn {
  width: fit-content;
}
</style>

