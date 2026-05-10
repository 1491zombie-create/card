<template>
  <div class="publish-card">
    <el-card class="publish-card-container">
      <template #header>
        <div class="publish-header">
          <h2>{{ isEdit ? '编辑卡牌' : '发布卡牌' }}</h2>
        </div>
      </template>
      <el-form :model="cardForm" label-width="100px" class="publish-form">
        <!-- 二级菜单选择：先选择分类，再选择具体卡牌品种 -->
        <el-form-item label="分类">
          <el-select v-model="selectedCategory" placeholder="请选择分类" @change="handleCategoryChange">
            <el-option label="游戏王" value="yugioh" />
            <el-option label="宝可梦" value="pokemon" />
            <el-option label="NBA" value="nba" />
            <el-option label="漫威" value="marvel" />
            <el-option label="DC" value="dc" />
          </el-select>
        </el-form-item>
        <el-form-item label="卡牌品种">
          <el-select v-model="cardForm.cardTypeId" placeholder="请选择卡牌品种" style="width: 100%">
            <el-option
              v-for="type in filteredCardTypes"
              :key="type.id"
              :label="type.name"
              :value="type.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="cardForm.price" :min="0" :step="0.01" placeholder="请输入价格" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="cardForm.stock" :min="1" :step="1" placeholder="请输入库存" />
        </el-form-item>
        <el-form-item label="描述" v-if="isAdmin">
          <el-input
            v-model="cardForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入卡牌描述"
          />
        </el-form-item>
        <el-form-item label="图片">
          <div class="image-preview">
            <img 
              v-if="cardForm.images && cardForm.images.length > 0" 
              :src="cardForm.images[0]" 
              alt="预览图" 
              class="preview-image"
            />
            <div v-else class="default-preview">
              <el-icon class="preview-icon"><Picture /></el-icon>
              <p>自动生成预览图</p>
            </div>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm">
            {{ isEdit ? '保存修改' : '发布' }}
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { publishCard, updateCard } from '../api/card'
import { getDefaultImage } from '../utils/image.js'

const route = useRoute()
const router = useRouter()

const isEdit = ref(!!route.params.id)
const cardTypes = ref([])
const loading = ref(false)

// 从本地存储获取用户信息
const currentUser = ref(JSON.parse(localStorage.getItem('user') || 'null'))

const isAdmin = computed(() => currentUser.value && currentUser.value.role === 'admin')

const cardForm = reactive({
  cardTypeId: '',
  name: '',
  category: '',
  price: 0,
  stock: 1,
  description: '',
  images: []
})

const selectedCategory = ref('')

// 根据选中的分类过滤卡牌品种
const filteredCardTypes = computed(() => {
  if (!selectedCategory.value) {
    return cardTypes.value
  }
  return cardTypes.value.filter(type => type.category === selectedCategory.value)
})

const handleCategoryChange = () => {
  // 切换分类时重置卡牌品种选择
  cardForm.cardTypeId = ''
  cardForm.images = []
}

// 监听卡牌品种选择，自动生成预览图
watch(() => cardForm.cardTypeId, (newId) => {
  if (newId) {
    const selectedType = cardTypes.value.find(type => type.id === newId)
    if (selectedType) {
      // 使用统一的图片工具生成预览图
      const previewUrl = getDefaultImage(selectedType.name)
      cardForm.images = [previewUrl]
    }
  } else {
    cardForm.images = []
  }
})

onMounted(() => {
  loadCardTypes()
  if (isEdit.value) {
    loadCardData()
  }
})

const loadCardTypes = () => {
  loading.value = true
  // 模拟加载卡牌类型数据
  setTimeout(() => {
    cardTypes.value = [
      // 游戏王 (6种)
      { id: 1, name: '游戏王 - 青眼白龙', category: 'yugioh' },
      { id: 2, name: '游戏王 - 黑魔导', category: 'yugioh' },
      { id: 3, name: '游戏王 - 真红眼黑龙', category: 'yugioh' },
      { id: 4, name: '游戏王 - 三幻神-欧贝利斯克巨神兵', category: 'yugioh' },
      { id: 5, name: '游戏王 - 三幻神-奥西里斯天空龙', category: 'yugioh' },
      { id: 6, name: '游戏王 - 三幻神-太阳神翼神龙', category: 'yugioh' },
      // 宝可梦 (6种)
      { id: 7, name: '宝可梦 - 皮卡丘', category: 'pokemon' },
      { id: 8, name: '宝可梦 - 喷火龙', category: 'pokemon' },
      { id: 9, name: '宝可梦 - 水箭龟', category: 'pokemon' },
      { id: 10, name: '宝可梦 - 妙蛙花', category: 'pokemon' },
      { id: 11, name: '宝可梦 - 超梦', category: 'pokemon' },
      { id: 12, name: '宝可梦 - 梦幻', category: 'pokemon' },
      // NBA (6种)
      { id: 13, name: 'NBA - 勒布朗·詹姆斯', category: 'nba' },
      { id: 14, name: 'NBA - 凯文·杜兰特', category: 'nba' },
      { id: 15, name: 'NBA - 斯蒂芬·库里', category: 'nba' },
      { id: 16, name: 'NBA - 詹姆斯·哈登', category: 'nba' },
      { id: 17, name: 'NBA - 扬尼斯·阿德托昆博', category: 'nba' },
      { id: 18, name: 'NBA - 尼古拉·约基奇', category: 'nba' },
      // 漫威 (6种)
      { id: 19, name: '漫威 - 钢铁侠', category: 'marvel' },
      { id: 20, name: '漫威 - 蜘蛛侠', category: 'marvel' },
      { id: 21, name: '漫威 - 美国队长', category: 'marvel' },
      { id: 22, name: '漫威 - 雷神托尔', category: 'marvel' },
      { id: 23, name: '漫威 - 绿巨人', category: 'marvel' },
      { id: 24, name: '漫威 - 黑寡妇', category: 'marvel' },
      // DC (6种)
      { id: 25, name: 'DC - 蝙蝠侠', category: 'dc' },
      { id: 26, name: 'DC - 超人', category: 'dc' },
      { id: 27, name: 'DC - 神奇女侠', category: 'dc' },
      { id: 28, name: 'DC - 闪电侠', category: 'dc' },
      { id: 29, name: 'DC - 绿灯侠', category: 'dc' },
      { id: 30, name: 'DC - 海王', category: 'dc' }
    ]
    loading.value = false
  }, 500)
}

const loadCardData = () => {
  // 模拟加载数据
  ElMessage.info('加载卡牌数据...')
  // 实际项目中应该调用 API 获取数据
}

const submitForm = async () => {
  // 表单验证
  if (!selectedCategory.value) {
    ElMessage.error('请选择分类')
    return
  }
  if (!cardForm.cardTypeId) {
    ElMessage.error('请选择卡牌品种')
    return
  }
  if (cardForm.price <= 0 || cardForm.stock <= 0) {
    ElMessage.error('请填写正确的价格和库存')
    return
  }

  // 获取当前登录用户信息
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (!user || !user.id) {
    ElMessage.error('请先登录')
    router.push('/login')
    return
  }

  try {
    // 构建提交数据
    const selectedType = cardTypes.value.find(type => type.id === cardForm.cardTypeId)
    
    const cardData = {
      userId: user.id,
      name: selectedType ? selectedType.name : cardForm.name,
      category: selectedCategory.value,
      price: cardForm.price,
      stock: cardForm.stock,
      description: cardForm.description || `${selectedType ? selectedType.name : '卡牌'} - 暂无描述`,
      images: cardForm.images
    }

    if (isEdit.value) {
      // 编辑卡牌
      await updateCard(route.params.id, cardData)
      ElMessage.success('修改成功')
    } else {
      // 发布卡牌
      await publishCard(cardData)
      ElMessage.success('发布成功')
    }
    router.push('/seller/products')
  } catch (error) {
    ElMessage.error('操作失败')
    console.error(error)
  }
}

const resetForm = () => {
  selectedCategory.value = ''
  cardForm.cardTypeId = ''
  cardForm.name = ''
  cardForm.category = ''
  cardForm.price = 0
  cardForm.stock = 1
  cardForm.description = ''
  cardForm.images = []
}
</script>

<style scoped>
.publish-card {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.publish-card-container {
  margin-bottom: 20px;
}

.publish-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.publish-form {
  margin-top: 20px;
}

.image-preview {
  margin-top: 10px;
}

.preview-image {
  width: 200px;
  height: 200px;
  object-fit: cover;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.default-preview {
  width: 200px;
  height: 200px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #fafafa;
}

.preview-icon {
  font-size: 48px;
  color: #909399;
  margin-bottom: 10px;
}

.default-preview p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}
</style>
