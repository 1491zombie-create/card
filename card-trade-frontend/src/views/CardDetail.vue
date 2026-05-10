<template>
  <div class="card-detail">
    <el-card v-if="card" class="card-container">
      <template #header>
        <div class="card-header">
          <h2>{{ card.name }}</h2>
          <span class="card-price">{{ getDisplayPrice() }}</span>
        </div>
      </template>
      <div class="card-body">
        <div class="card-image">
          <img v-if="card.images && card.images.length > 0" :src="card.images[0]" alt="{{ card.name }}" />
          <img v-else :src="getDefaultImage(card.name)" alt="{{ card.name }}" />
        </div>
        <div class="card-info">
          <div class="info-item">
            <label>分类：</label>
            <span>{{ getCategoryText(card.category) }}</span>
          </div>
          <div class="info-item">
            <label>库存：</label>
            <span>{{ selectedSeller?.stock || card.stock || '暂无库存' }}</span>
          </div>
          <div class="info-item">
            <label>状态：</label>
            <span :class="{ 'status-available': card.status === 1, 'status-unavailable': card.status === 0 }">
              {{ card.status === 1 ? '在售' : '下架' }}
            </span>
          </div>
          <div class="info-item">
            <label>描述：</label>
            <p>{{ card.description }}</p>
          </div>
          <div class="no-seller-tip" v-if="sellersWithUser.length === 0">
            <el-empty description="暂无卖家出售此商品" />
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- 卖家列表 - 只显示有卖家的商品 -->
    <el-card v-if="sellersWithUser.length > 0" class="seller-list-card">
      <template #header>
        <div class="seller-list-header">
          <h3>选择卖家 ({{ sellersWithUser.length }}个卖家)</h3>
        </div>
      </template>
      <div class="seller-list">
        <div 
          v-for="seller in sellersWithUser" 
          :key="seller.id"
          class="seller-item"
        >
          <div class="seller-image">
            <img v-if="seller.images && seller.images.length > 0" :src="seller.images[0]" :alt="card.name" />
            <img v-else :src="getDefaultImage(card.name)" :alt="card.name" />
          </div>
          <div class="seller-info">
            <div class="seller-price">¥{{ seller.price }}</div>
            <div class="seller-user">卖家：{{ seller.userName || ('用户' + seller.userId) }}</div>
            <div class="seller-stock">库存：{{ seller.stock }}</div>
          </div>
          <div class="seller-action">
            <el-button type="primary" size="small" @click="goToSeller(seller.userId)">
              查看详情
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
    
    <el-empty v-if="!card" description="加载中..." />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCardById, getCardsByName, getUserById } from '../api/card'
import { getDefaultImage, parseCardImage } from '../utils/image.js'

const route = useRoute()
const router = useRouter()
const card = ref(null)
const sellers = ref([])

// 只显示有卖家的商品列表
const sellersWithUser = computed(() => {
  return sellers.value.filter(s => s.userId !== null && s.price > 0)
})

// 获取显示价格（价格为0或null时显示"暂无售价"）
const getDisplayPrice = () => {
  // 显示最低价
  const prices = sellersWithUser.value.filter(s => s.price > 0).map(s => s.price)
  if (prices.length > 0) {
    return '¥' + Math.min(...prices)
  }
  return '暂无售价'
}

onMounted(() => {
  const id = route.params.id
  if (id) {
    loadCard(id)
  }
})

const loadCard = async (id) => {
  try {
    const response = await getCardById(id)
    const data = response.data
    
    // 将 images JSON 字符串解析为数组
    if (data.images && typeof data.images === 'string') {
      try {
        data.images = JSON.parse(data.images)
      } catch (e) {
        console.warn('解析 images 失败', e)
        data.images = []
      }
    }
    
    card.value = data
    
    // 获取所有同名商品（所有卖家）
    await loadSellers(data.name)
  } catch (error) {
    console.error('获取卡牌详情失败', error)
    ElMessage.error('获取卡牌详情失败')
    router.push('/')
  }
}

const loadSellers = async (name) => {
  try {
    const response = await getCardsByName(name)
    const data = response.data
    
    // 为每个卖家获取用户名
    const sellersWithUser = await Promise.all(data.map(async (sellerCard) => {
      // 解析 images
      if (sellerCard.images && typeof sellerCard.images === 'string') {
        try {
          sellerCard.images = JSON.parse(sellerCard.images)
        } catch (e) {
          sellerCard.images = []
        }
      }
      
      // 获取用户昵称
      if (sellerCard.userId) {
        try {
          const userResponse = await getUserById(sellerCard.userId)
          // 优先显示昵称，若无昵称则显示用户名
          sellerCard.userName = userResponse.nickname || userResponse.username
        } catch (e) {
          sellerCard.userName = null
        }
      }
      
      return sellerCard
    }))
    
    sellers.value = sellersWithUser
  } catch (error) {
    console.error('获取卖家列表失败', error)
  }
}

const getCategoryText = (category) => {
  const categoryMap = {
    '游戏卡牌': '游戏卡牌',
    '动漫卡牌': '动漫卡牌',
    '体育卡牌': '体育卡牌',
    '影视卡牌': '影视卡牌',
    yugioh: '游戏王',
    pokemon: '宝可梦',
    nba: 'NBA',
    marvel: '漫威',
    dc: 'DC'
  }
  return categoryMap[category] || category
}

const goToSeller = (sellerId) => {
  router.push(`/seller/${sellerId}`)
}
</script>

<style scoped>
.card-detail {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-container {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-price {
  font-size: 24px;
  font-weight: bold;
  color: #e74c3c;
}

.card-body {
  display: flex;
  gap: 30px;
  margin-top: 20px;
}

.card-image {
  flex: 1;
  max-width: 400px;
}

.card-image img {
  width: 100%;
  height: auto;
  border-radius: 8px;
}

.card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.info-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.info-item label {
  font-weight: bold;
  margin-bottom: 5px;
}

.status-available {
  color: #27ae60;
  font-weight: bold;
}

.status-unavailable {
  color: #e74c3c;
  font-weight: bold;
}

.action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

/* 卖家列表样式 */
.seller-list-card {
  margin-top: 20px;
}

.seller-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.seller-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.seller-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.seller-item:hover {
  border-color: #409eff;
}

.seller-image {
  width: 80px;
  height: 80px;
  margin-right: 15px;
}

.seller-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
}

.seller-info {
  flex: 1;
}

.seller-price {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
  margin-bottom: 5px;
}

.seller-user {
  font-size: 14px;
  color: #666;
  margin-bottom: 3px;
}

.seller-stock {
  font-size: 14px;
  color: #999;
}

.seller-action {
  margin-left: 15px;
}

@media (max-width: 768px) {
  .card-body {
    flex-direction: column;
  }
  
  .card-image {
    max-width: 100%;
  }
  
  .seller-item {
    flex-direction: column;
    text-align: center;
  }
  
  .seller-image {
    margin-right: 0;
    margin-bottom: 10px;
  }
  
  .seller-select {
    margin-left: 0;
    margin-top: 10px;
  }
}
</style>
