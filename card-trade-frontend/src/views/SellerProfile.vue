<template>
  <div class="seller-profile">
    <!-- 卖家信息卡片 -->
    <el-card class="seller-info-card" shadow="hover">
      <div class="seller-header">
        <div class="avatar-wrapper">
          <img 
            :src="sellerInfo.avatar || defaultAvatar" 
            :alt="sellerInfo.nickname" 
            class="avatar"
          />
        </div>
        <div class="seller-details">
          <h2 class="seller-name">{{ sellerInfo.nickname || '未知卖家' }}</h2>
          <p class="seller-id">用户ID: {{ sellerId }}</p>
          <p class="shop-description" v-if="sellerInfo.shopDescription">
            {{ sellerInfo.shopDescription }}
          </p>
          <p class="shop-description placeholder" v-else>
            暂无店铺简介
          </p>
        </div>
      </div>
    </el-card>

    <!-- 分类筛选标签 -->
    <el-card class="filter-card" shadow="hover">
      <div class="category-filter">
        <el-button 
          v-for="cat in categories" 
          :key="cat.key"
          :class="['filter-btn', { active: activeCategory === cat.key }]"
          @click="activeCategory = cat.key"
        >
          {{ cat.label }}
        </el-button>
      </div>
    </el-card>

    <!-- 卖家商品列表 -->
    <el-card class="cards-card" shadow="hover">
      <template #header>
        <span class="cards-title">店铺商品</span>
        <span class="cards-count">共 {{ totalCards }} 件商品</span>
      </template>
      
      <div v-if="sellerCards.length > 0" class="cards-grid">
        <div v-for="card in sellerCards" :key="card.id" class="card-item">
          <div class="card-image-wrapper">
            <img :src="getCardImage(card)" :alt="card.name" class="card-image" />
          </div>
          <div class="card-info">
            <h3 class="card-name">{{ card.name }}</h3>
            <p class="card-category">{{ getCategoryLabel(card.category) }}</p>
            <div class="card-price">¥{{ card.price }}</div>
            <div class="card-stock">库存: {{ card.stock }}</div>
          </div>
          <div class="card-actions">
            <el-button 
              type="primary" 
              size="small" 
              @click="addToSelected(card)"
              :disabled="card.stock <= 0"
            >
              {{ card.stock > 0 ? '加入购物车' : '暂时缺货' }}
            </el-button>
          </div>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <el-empty description="该卖家暂无上架商品" />
      </div>
    </el-card>

    <!-- 底部操作栏 -->
    <div v-if="selectedItems.length > 0" class="checkout-bar">
      <div class="selected-info">
        <span>已选商品: {{ selectedItems.length }}件</span>
        <span class="total-price">合计: ¥{{ totalPrice }}</span>
      </div>
      <el-button type="primary" size="large" @click="checkout">
        去结算
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserById } from '../api/user'
import { getCardsBySellerId } from '../api/card'
import { addCartItem } from '../api/cart'

const route = useRoute()
const router = useRouter()
const sellerId = ref(null)
const sellerInfo = ref({})
const sellerCards = ref([])
const activeCategory = ref('all')
const selectedItems = ref([])
const loading = ref(false)
const totalCards = ref(0)

const defaultAvatar = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=avatar%20portrait&image_size=square'

const categories = [
  { key: 'all', label: '全部' },
  { key: 'yugioh', label: '游戏王' },
  { key: 'pokemon', label: '宝可梦' },
  { key: 'nba', label: 'NBA' },
  { key: 'marvel', label: '漫威' },
  { key: 'dc', label: 'DC' }
]

const categoryMap = {
  'yugioh': '游戏王',
  'pokemon': '宝可梦',
  'nba': 'NBA',
  'marvel': '漫威',
  'dc': 'DC'
}

const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => sum + item.price, 0)
})

const getCategoryLabel = (category) => {
  return categoryMap[category] || '其他'
}

const getCardImage = (card) => {
  if (card.images && typeof card.images === 'string') {
    try {
      const images = JSON.parse(card.images)
      if (images && images.length > 0) {
        return images[0]
      }
    } catch (e) {
      console.warn('解析图片失败', e)
    }
  }
  return `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(card.name)}&image_size=square`
}

const loadSellerInfo = async () => {
  try {
    const response = await getUserById(sellerId.value)
    if (response) {
      sellerInfo.value = response
    } else {
      ElMessage.error('卖家信息不存在')
    }
  } catch (error) {
    console.error('获取卖家信息失败', error)
    ElMessage.error('获取卖家信息失败')
  }
}

const loadSellerCards = async () => {
  loading.value = true
  try {
    const category = activeCategory.value === 'all' ? '' : activeCategory.value
    const response = await getCardsBySellerId(sellerId.value, category, 1, 100)
    if (response.success && response.data) {
      sellerCards.value = response.data.records || []
      totalCards.value = response.data.total || 0
    }
  } catch (error) {
    console.error('获取卖家商品失败', error)
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const addToSelected = (card) => {
  const exists = selectedItems.value.find(item => item.id === card.id)
  if (exists) {
    ElMessage.warning('该商品已在购物车列表中')
    return
  }
  selectedItems.value.push({ ...card, quantity: 1 })
  ElMessage.success('已添加到购物车列表')
}

const checkout = async () => {
  const userInfo = localStorage.getItem('user')
  if (!userInfo) {
    ElMessage.warning('请先登录')
    return
  }
  
  const user = JSON.parse(userInfo)
  
  for (const item of selectedItems.value) {
    try {
      await addCartItem({
        userId: user.id,
        cardId: item.id,
        quantity: item.quantity
      })
    } catch (error) {
      console.error('添加购物车失败', error)
      ElMessage.error('添加购物车失败')
      return
    }
  }
  
  ElMessage.success('全部商品已加入购物车')
  selectedItems.value = []
  
  // 跳转到购物车页面
  window.location.href = '/#/cart'
}

onMounted(() => {
  // 从路由参数获取sellerId
  const id = route.params.sellerId
  if (!id) {
    ElMessage.error('无效的卖家ID')
    router.push('/')
    return
  }
  sellerId.value = Number(id)
  loadSellerInfo()
  loadSellerCards()
  
  // 监听分类变化
  activeCategory.value = route.query.category || 'all'
})

// 监听分类变化
watch(activeCategory, () => {
  loadSellerCards()
})
</script>

<style scoped>
.seller-profile {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.seller-info-card {
  margin-bottom: 20px;
}

.seller-header {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.avatar-wrapper {
  flex-shrink: 0;
}

.avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #e0e0e0;
}

.seller-details {
  flex: 1;
}

.seller-name {
  font-size: 24px;
  font-weight: bold;
  margin: 0 0 8px 0;
}

.seller-id {
  font-size: 14px;
  color: #999;
  margin: 0 0 12px 0;
}

.shop-description {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0;
}

.shop-description.placeholder {
  color: #ccc;
}

.filter-card {
  margin-bottom: 20px;
}

.category-filter {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-btn {
  padding: 8px 20px;
  border-radius: 20px;
  border: 1px solid #ddd;
  background: #fff;
  transition: all 0.3s;
}

.filter-btn:hover {
  border-color: #409eff;
  color: #409eff;
}

.filter-btn.active {
  background: #409eff;
  color: #fff;
  border-color: #409eff;
}

.cards-card {
  margin-bottom: 20px;
}

.cards-title {
  font-size: 18px;
  font-weight: bold;
}

.cards-count {
  font-size: 14px;
  color: #999;
  margin-left: 10px;
}

.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.card-item {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  transition: box-shadow 0.3s;
}

.card-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-image-wrapper {
  width: 100%;
  height: 200px;
  overflow: hidden;
  background: #f5f5f5;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-info {
  padding: 15px;
}

.card-name {
  font-size: 16px;
  font-weight: bold;
  margin: 0 0 8px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-category {
  font-size: 12px;
  color: #999;
  margin: 0 0 8px 0;
}

.card-price {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
  margin: 0 0 8px 0;
}

.card-stock {
  font-size: 12px;
  color: #666;
  margin: 0;
}

.card-actions {
  padding: 0 15px 15px;
}

.empty-state {
  padding: 40px;
}

.checkout-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.selected-info {
  font-size: 14px;
}

.selected-info span {
  margin-right: 20px;
}

.total-price {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}
</style>