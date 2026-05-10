<template>
  <div class="seller-list">
    <h3>选择卖家</h3>
    <el-table :data="sellers" style="width: 100%" v-loading="loading">
      <el-table-column label="卖家" width="180">
        <template #default="scope">
          <div class="seller-info">
            <el-avatar :size="36" :src="scope.row.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20placeholder&image_size=square'">
              {{ scope.row.nickname?.charAt(0) || 'S' }}
            </el-avatar>
            <div class="seller-details">
              <div class="seller-name">{{ scope.row.nickname }}</div>
              <div class="seller-rating">
                <el-rate v-model="scope.row.rating" disabled :max="5" />
              </div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="price" label="价格" width="120">
        <template #default="scope">
          <span class="price">¥{{ scope.row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column label="操作" width="220">
        <template #default="scope">
          <el-button type="primary" size="small" @click="buyFromSeller(scope.row)">
            购买
          </el-button>
          <el-button size="small" @click="handleAddToCart(scope.row)">
            加入购物车
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 当没有卖家数据时显示提示 -->
    <el-empty v-if="!loading && sellers.length === 0" description="暂无卖家" />
  </div>
</template>

<script setup>
import { ref, onMounted, defineProps, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addToCart as addToCartApi } from '../api/cart'
import { getUserById } from '../api/user'

const props = defineProps({
  card: {
    type: Object,
    default: null
  }
})

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const sellers = ref([])

onMounted(() => {
  loadSellers()
})

// 监听card变化
watch(() => props.card, () => {
  loadSellers()
}, { deep: true })

const loadSellers = async () => {
  loading.value = true
  sellers.value = []
  
  try {
    if (props.card && props.card.userId) {
      // 从后端获取卖家信息
      const response = await getUserById(props.card.userId)
      console.log('=== SellerList - getUserById response ===')
      console.log(response)
      
      if (response && response.id) {
        // 创建卖家数据
        const seller = {
          id: response.id,
          userId: response.id,
          nickname: response.nickname || response.username,
          avatar: response.avatar || `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(response.nickname || response.username) + '%20avatar'}&image_size=square`,
          price: props.card.price,
          stock: props.card.stock,
          rating: 4.5 + Math.random() * 0.5 // 随机评分
        }
        sellers.value = [seller]
      }
    }
  } catch (error) {
    console.error('获取卖家信息失败', error)
  } finally {
    loading.value = false
  }
}

const buyFromSeller = (seller) => {
  // 检查是否登录
  const isLoggedIn = localStorage.getItem('isLoggedIn') === 'true'
  if (!isLoggedIn) {
    ElMessage.error('请先登录')
    router.push('/login')
    return
  }
  
  // 构建卡牌信息（从props获取）
  let cardInfo = props.card
  if (!cardInfo) {
    ElMessage.error('卡牌信息缺失')
    return
  }
  
  // 使用卖家价格覆盖卡牌价格
  cardInfo = { ...cardInfo, price: seller.price }
  
  // 跳转到订单确认页面
  const cardParam = encodeURIComponent(JSON.stringify(cardInfo))
  const sellerParam = encodeURIComponent(JSON.stringify(seller))
  router.push(`/order/confirm?card=${cardParam}&seller=${sellerParam}`)
}

const handleAddToCart = async (seller) => {
  console.log('===== handleAddToCart =====')
  
  // 检查是否登录
  const isLoggedIn = localStorage.getItem('isLoggedIn') === 'true'
  console.log('isLoggedIn:', isLoggedIn)
  
  if (!isLoggedIn) {
    ElMessage.error('请先登录')
    router.push('/login')
    return
  }
  
  const userInfo = localStorage.getItem('user')
  console.log('userInfo:', userInfo ? 'exists' : 'null')
  
  if (!userInfo) {
    ElMessage.error('用户信息异常')
    return
  }
  
  const user = JSON.parse(userInfo)
  console.log('user.id:', user.id)
  
  // 获取卡牌ID
  let cardId = props.card?.id
  console.log('props.card?.id:', props.card?.id)
  
  if (!cardId) {
    cardId = parseInt(route.params.id) || 1
    console.log('route.params.id:', route.params.id, '-> cardId:', cardId)
  }
  
  console.log('Final cardId:', cardId)
  
  try {
    const response = await addToCartApi({
      userId: user.id,
      cardId: cardId,
      quantity: 1
    })
    
    console.log('Response:', response)
    
    if (response.success) {
      ElMessage.success('添加购物车成功')
    } else {
      ElMessage.error(response.message || '添加购物车失败')
    }
  } catch (error) {
    console.error('添加购物车失败', error)
    ElMessage.error('添加购物车失败: ' + (error.message || '未知错误'))
  }
}
</script>

<style scoped>
.seller-list {
  margin-top: 20px;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.seller-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.seller-name {
  font-weight: bold;
}

.seller-rating {
  display: flex;
  align-items: center;
}

.price {
  font-weight: bold;
  color: #e74c3c;
  font-size: 16px;
}
</style>
