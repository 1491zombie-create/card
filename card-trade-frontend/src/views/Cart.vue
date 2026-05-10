<template>
  <div class="cart-container">
    <div class="cart-header">
      <h2>我的购物车</h2>
      <span v-if="cartItems.length > 0" class="clear-btn" @click="handleClearCart">清空购物车</span>
    </div>

    <div v-if="loading" class="loading">
      <div class="loading-spinner"></div>
      <span>加载中...</span>
    </div>

    <div v-else-if="cartItems.length === 0" class="empty-cart">
      <el-empty description="购物车是空的" />
      <el-button type="primary" @click="goShopping">去购物</el-button>
    </div>

    <div v-else class="cart-content">
      <div class="cart-list">
        <div v-for="item in cartItems" :key="item.id" class="cart-item">
          <img :src="getCardImage(item.cardId)" :alt="getCardName(item.cardId)" class="card-image" />
          <div class="card-info">
            <h3>{{ getCardName(item.cardId) }}</h3>
            <p class="price">¥{{ item.price }}</p>
          </div>
          <div class="quantity-control">
            <el-button size="small" @click="updateQuantity(item.id, item.quantity - 1)">-</el-button>
            <span class="quantity">{{ item.quantity }}</span>
            <el-button size="small" @click="updateQuantity(item.id, item.quantity + 1)">+</el-button>
          </div>
          <div class="item-total">
            <p>小计</p>
            <p class="total-price">¥{{ (item.price * item.quantity).toFixed(2) }}</p>
          </div>
          <el-button size="small" type="danger" @click="deleteItem(item.id)">删除</el-button>
        </div>
      </div>

      <div class="cart-footer">
        <div class="total-info">
          <span>共 {{ totalCount }} 件商品</span>
          <span class="total-amount">合计：¥{{ totalAmount.toFixed(2) }}</span>
        </div>
        <el-button type="primary" size="large" @click="handleCheckout">去结算</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElLoading } from 'element-plus'
import { getCartList, updateCartItem, deleteCartItem, clearCart } from '../api/cart'
import { checkout as apiCheckout } from '../api/order'
import { getCardById } from '../api/card'
import { getDefaultImage } from '../utils/image.js'

const router = useRouter()
const cartItems = ref([])
const loading = ref(false)
const currentUser = ref(null)

// 卡牌信息缓存
const cardInfoCache = ref({})

onMounted(() => {
  const userInfo = localStorage.getItem('user')
  if (userInfo) {
    currentUser.value = JSON.parse(userInfo)
    loadCart()
  }
})

const loadCart = async () => {
  loading.value = true
  try {
    const response = await getCartList(currentUser.value.id)
    if (response.success) {
      cartItems.value = response.data || []
      // 为每个购物车项获取卡牌详情
      await loadCardDetails()
    }
  } catch (error) {
    console.error('获取购物车失败', error)
    ElMessage.error('获取购物车失败')
  } finally {
    loading.value = false
  }
}

const loadCardDetails = async () => {
  for (const item of cartItems.value) {
    if (!cardInfoCache.value[item.cardId]) {
      try {
        const response = await getCardById(item.cardId)
        if (response.success && response.data) {
          const card = response.data
          // 使用统一的图片工具处理图片
          let imageUrl = ''
          if (card.images && typeof card.images === 'string') {
            try {
              const images = JSON.parse(card.images)
              imageUrl = images && images.length > 0 ? images[0] : ''
            } catch (e) {
              imageUrl = ''
            }
          }
          if (!imageUrl) {
            imageUrl = getDefaultImage(card.name)
          }
          cardInfoCache.value[item.cardId] = {
            name: card.name,
            image: imageUrl
          }
        }
      } catch (error) {
        console.error(`获取卡牌 ${item.cardId} 详情失败`, error)
        cardInfoCache.value[item.cardId] = {
          name: `卡牌 #${item.cardId}`,
          image: getDefaultImage(`卡牌 #${item.cardId}`)
        }
      }
    }
  }
}

const getCardName = (cardId) => {
  return cardInfoCache.value[cardId]?.name || `卡牌 #${cardId}`
}

const getCardImage = (cardId) => {
  return cardInfoCache.value[cardId]?.image || getDefaultImage(`卡牌 #${cardId}`)
}

const totalCount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
})

const totalAmount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
})

const updateQuantity = async (id, quantity) => {
  if (quantity < 1) {
    deleteItem(id)
    return
  }
  try {
    const response = await updateCartItem(id, quantity)
    if (response.success) {
      const item = cartItems.value.find(i => i.id === id)
      if (item) {
        item.quantity = quantity
      }
    } else {
      ElMessage.error(response.message)
    }
  } catch (error) {
    console.error('更新数量失败', error)
    const item = cartItems.value.find(i => i.id === id)
    if (item) {
      item.quantity = quantity
    }
  }
}

const deleteItem = async (id) => {
  const loading = ElLoading.service({ text: '删除中...' })
  try {
    const response = await deleteCartItem(id)
    if (response.success) {
      cartItems.value = cartItems.value.filter(item => item.id !== id)
      ElMessage.success('删除成功')
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    console.error('删除失败详细信息:', error)
    ElMessage.error('删除失败，请稍后重试')
  } finally {
    loading.close()
  }
}

const handleClearCart = async () => {
  const loading = ElLoading.service({ text: '清空购物车中...' })
  try {
    const response = await clearCart(currentUser.value.id)
    if (response.success) {
      cartItems.value = []
      ElMessage.success('清空成功')
    } else {
      ElMessage.error(response.message || '清空失败')
    }
  } catch (error) {
    console.error('清空购物车失败', error)
    ElMessage.error('清空失败，请稍后重试')
  } finally {
    loading.close()
  }
}

const goShopping = () => {
  router.push('/')
}

const handleCheckout = async () => {
        if (!currentUser.value) {
            ElMessage.error('请先登录')
            router.push('/login')
            return
        }
        
        const loading = ElLoading.service({ text: '结算中...' })
        
        try {
            const response = await apiCheckout({ userId: currentUser.value.id })
            if (response.success) {
                ElMessage.success('结算成功，正在跳转到订单页面')
                cartItems.value = []
                loading.close()
                router.push('/order')
            } else {
                ElMessage.error(response.message || '结算失败')
                loading.close()
            }
        } catch (error) {
            console.error('结算失败', error)
            ElMessage.error('结算失败，请稍后重试')
            loading.close()
        }
    }
</script>

<style scoped>
.cart-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.cart-header h2 {
  font-size: 24px;
  color: #333;
}

.clear-btn {
  color: #666;
  cursor: pointer;
  font-size: 14px;
}

.clear-btn:hover {
  color: #f56c6c;
}

.loading {
  text-align: center;
  padding: 50px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #409eff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-cart {
  text-align: center;
  padding: 50px;
}

.cart-content {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.cart-list {
  border-bottom: 1px solid #eee;
  padding-bottom: 20px;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f5f5f5;
}

.cart-item:last-child {
  border-bottom: none;
}

.card-image {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  object-fit: cover;
}

.card-info {
  flex: 1;
  margin-left: 20px;
}

.card-info h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.quantity-control {
  display: flex;
  align-items: center;
  margin: 0 20px;
}

.quantity-control button {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quantity {
  min-width: 40px;
  text-align: center;
  font-size: 16px;
}

.item-total {
  text-align: right;
  margin: 0 20px;
}

.item-total p {
  margin: 0;
}

.total-price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20px;
}

.total-info {
  font-size: 16px;
}

.total-amount {
  margin-left: 30px;
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
}

.cart-footer button {
  width: 150px;
  height: 45px;
  font-size: 16px;
}
</style>