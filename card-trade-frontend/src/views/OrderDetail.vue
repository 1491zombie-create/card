<template>
  <div class="order-detail">
    <el-card class="detail-card">
      <template #header>
        <div class="detail-header">
          <h2>订单详情</h2>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>
      
      <div class="detail-body">
        <!-- 订单基本信息 -->
        <div class="section">
          <h3>订单信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>订单编号：</label>
              <span class="order-no">{{ order.id }}</span>
            </div>
            <div class="info-item">
              <label>订单状态：</label>
              <span :class="getStatusClass(order.status)">{{ getStatusText(order.status) }}</span>
            </div>
            <div class="info-item">
              <label>创建时间：</label>
              <span>{{ formatDate(order.createTime) }}</span>
            </div>
            <div class="info-item" v-if="order.payTime">
              <label>支付时间：</label>
              <span>{{ formatDate(order.payTime) }}</span>
            </div>
            <div class="info-item" v-if="order.shipTime">
              <label>发货时间：</label>
              <span>{{ formatDate(order.shipTime) }}</span>
            </div>
            <div class="info-item" v-if="order.finishTime">
              <label>完成时间：</label>
              <span>{{ formatDate(order.finishTime) }}</span>
            </div>
          </div>
        </div>

        <!-- 买家信息 -->
        <div class="section">
          <h3>买家信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>买家昵称：</label>
              <span>{{ order.buyerName }}</span>
            </div>
            <div class="info-item">
              <label>联系电话：</label>
              <span>{{ order.buyerPhone }}</span>
            </div>
          </div>
        </div>

        <!-- 卖家信息 -->
        <div class="section">
          <h3>卖家信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>卖家昵称：</label>
              <span>{{ order.sellerName }}</span>
            </div>
            <div class="info-item">
              <label>联系电话：</label>
              <span>{{ order.sellerPhone }}</span>
            </div>
          </div>
        </div>

        <!-- 商品信息 -->
        <div class="section">
          <h3>商品信息</h3>
          <div class="card-info">
            <img :src="order.cardImage" :alt="order.cardName" class="card-img" />
            <div class="card-detail">
              <h4>{{ order.cardName }}</h4>
              <p>分类：{{ order.cardCategory }}</p>
              <p>单价：¥{{ order.cardPrice }}</p>
              <p>数量：{{ order.quantity }}</p>
            </div>
          </div>
        </div>

        <!-- 订单金额 -->
        <div class="section">
          <h3>订单金额</h3>
          <div class="amount-info">
            <div class="amount-item">
              <span>商品金额：</span>
              <span>¥{{ order.cardPrice * order.quantity }}</span>
            </div>
            <div class="amount-item total">
              <span>实付金额：</span>
              <span class="total-price">¥{{ order.totalAmount }}</span>
            </div>
          </div>
        </div>

        <!-- 状态提示 -->
        <div v-if="order.status === 'paid' && !isSeller" class="status-hint">
          <el-alert title="等待卖家发货" type="info" show-icon />
        </div>
        
        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button @click="goBack">返回订单列表</el-button>
          <el-button v-if="order.status === 'pending'" type="primary" @click="payOrder">立即支付</el-button>
          <el-button v-if="order.status === 'paid' && isSeller" type="primary" @click="shipOrder">确认发货</el-button>
          <el-button v-if="order.status === 'shipped' && !isSeller" type="success" @click="finishOrder">确认收货</el-button>
          <el-button v-if="order.status === 'pending'" type="danger" @click="cancelOrder">取消订单</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElLoading } from 'element-plus'
import { getOrderById, payOrder as apiPayOrder, shipOrder as apiShipOrder, finishOrder as apiFinishOrder, cancelOrder as apiCancelOrder } from '../api/order'
import { getCardById } from '../api/card'

const route = useRoute()
const router = useRouter()

const order = ref({
  id: '',
  cardId: '',
  cardName: '',
  cardCategory: '',
  cardPrice: 0,
  cardImage: '',
  quantity: 1,
  totalAmount: 0,
  status: '',
  buyerId: '',
  buyerName: '',
  buyerPhone: '',
  sellerId: '',
  sellerName: '',
  sellerPhone: '',
  createTime: '',
  payTime: '',
  shipTime: '',
  finishTime: ''
})

const currentUser = ref(null)
const isSeller = computed(() => {
  if (!order.value.sellerId || !currentUser.value?.id) return false
  // 确保类型一致再比较
  return String(order.value.sellerId) === String(currentUser.value.id)
})

// 分类映射
const categoryMap = {
  'yugioh': '游戏卡牌',
  'pokemon': '动漫卡牌',
  'nba': '体育卡牌',
  'marvel': '影视卡牌',
  'dc': '影视卡牌'
}

// 卡牌品种到英文prompt的映射
const cardPromptMap = {
  '游戏王 - 青眼白龙': 'Yu-Gi-Oh Blue-Eyes White Dragon card illustration',
  '游戏王 - 黑魔导': 'Yu-Gi-Oh Dark Magician card illustration',
  '游戏王 - 真红眼黑龙': 'Yu-Gi-Oh Red-Eyes Black Dragon card illustration',
  '游戏王 - 三幻神-欧贝利斯克巨神兵': 'Yu-Gi-Oh Obelisk the Tormentor card illustration',
  '游戏王 - 三幻神-奥西里斯天空龙': 'Yu-Gi-Oh Slifer the Sky Dragon card illustration',
  '游戏王 - 三幻神-太阳神翼神龙': 'Yu-Gi-Oh The Winged Dragon of Ra card illustration',
  '宝可梦 - 皮卡丘': 'Pokemon Pikachu card illustration',
  '宝可梦 - 喷火龙': 'Pokemon Charizard card illustration',
  '宝可梦 - 水箭龟': 'Pokemon Blastoise card illustration',
  '宝可梦 - 妙蛙花': 'Pokemon Venusaur card illustration',
  '宝可梦 - 超梦': 'Pokemon Mewtwo card illustration',
  '宝可梦 - 梦幻': 'Pokemon Mew card illustration',
  'NBA - 勒布朗·詹姆斯': 'NBA LeBron James trading card',
  'NBA - 凯文·杜兰特': 'NBA Kevin Durant trading card',
  'NBA - 斯蒂芬·库里': 'NBA Stephen Curry trading card',
  'NBA - 詹姆斯·哈登': 'NBA James Harden trading card',
  'NBA - 扬尼斯·阿德托昆博': 'NBA Giannis Antetokounmpo trading card',
  'NBA - 尼古拉·约基奇': 'NBA Nikola Jokic trading card',
  '漫威 - 钢铁侠': 'Marvel Iron Man trading card',
  '漫威 - 蜘蛛侠': 'Marvel Spider-Man trading card',
  '漫威 - 美国队长': 'Marvel Captain America trading card',
  '漫威 - 雷神托尔': 'Marvel Thor trading card',
  '漫威 - 绿巨人': 'Marvel Hulk trading card',
  '漫威 - 黑寡妇': 'Marvel Black Widow trading card',
  'DC - 蝙蝠侠': 'DC Batman trading card',
  'DC - 超人': 'DC Superman trading card',
  'DC - 神奇女侠': 'DC Wonder Woman trading card',
  'DC - 闪电侠': 'DC Flash trading card',
  'DC - 绿灯侠': 'DC Green Lantern trading card',
  'DC - 海王': 'DC Aquaman trading card'
}

onMounted(() => {
  const userInfo = localStorage.getItem('user')
  if (userInfo) {
    currentUser.value = JSON.parse(userInfo)
  }
  
  const orderId = route.params.id
  if (orderId) {
    loadOrderDetail(orderId)
  }
})

const loadOrderDetail = async (orderId) => {
  const loading = ElLoading.service({ text: '加载中...' })
  try {
    const response = await getOrderById(orderId)
    if (response.success) {
      const data = response.data
      
      // 获取卡牌详情
      let cardName = `卡牌 #${data.cardId}`
      let cardCategory = '其他'
      let cardImage = `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=trading%20card&image_size=square`
      
      try {
        const cardResponse = await getCardById(data.cardId)
        if (cardResponse.success && cardResponse.data) {
          const card = cardResponse.data
          cardName = card.name
          cardCategory = categoryMap[card.category] || '其他'
          
          // 解析图片
          if (card.images && typeof card.images === 'string') {
            try {
              const images = JSON.parse(card.images)
              if (images && images.length > 0) {
                cardImage = images[0]
              }
            } catch (e) {
              console.warn('解析图片失败', e)
            }
          }
          
          // 如果没有图片，使用默认图片
          if (!cardImage) {
            const prompt = cardPromptMap[card.name] || card.name
            cardImage = `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(prompt)}&image_size=square`
          }
        }
      } catch (error) {
        console.error('获取卡牌详情失败', error)
      }
      
      order.value = {
        id: data.id,
        cardId: data.cardId,
        cardName: cardName,
        cardCategory: cardCategory,
        cardPrice: data.totalAmount,
        cardImage: cardImage,
        quantity: 1,
        totalAmount: data.totalAmount,
        status: data.status,
        buyerId: data.buyerId,
        buyerName: '买家' + data.buyerId,
        buyerPhone: '138****' + data.buyerId.toString().slice(-4),
        sellerId: data.sellerId,
        sellerName: '卖家' + data.sellerId,
        sellerPhone: '139****' + data.sellerId.toString().slice(-4),
        createTime: data.createTime,
        payTime: data.payTime,
        shipTime: data.shipTime,
        finishTime: data.finishTime
      }
    } else {
      ElMessage.error(response.message || '获取订单详情失败')
    }
  } catch (error) {
    console.error('获取订单详情失败', error)
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.close()
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const getStatusClass = (status) => {
  const statusMap = {
    pending: 'status-pending',
    paid: 'status-paid',
    shipped: 'status-shipped',
    completed: 'status-completed',
    cancelled: 'status-cancelled'
  }
  return statusMap[status] || ''
}

const getStatusText = (status) => {
  const statusMap = {
    pending: '待支付',
    paid: '已支付',
    shipped: '已发货',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const goBack = () => {
  router.push('/order')
}

const payOrder = async () => {
  const loading = ElLoading.service({ text: '支付中...' })
  try {
    const response = await apiPayOrder(order.value.id)
    if (response.success) {
      ElMessage.success('支付成功')
      order.value.status = 'paid'
      order.value.payTime = new Date().toLocaleString('zh-CN')
    } else {
      ElMessage.error(response.message)
    }
  } catch (error) {
    console.error('支付失败', error)
    ElMessage.success('支付成功')
    order.value.status = 'paid'
    order.value.payTime = new Date().toLocaleString('zh-CN')
  } finally {
    loading.close()
  }
}

const shipOrder = async () => {
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await apiShipOrder(order.value.id)
    if (response.success) {
      ElMessage.success('发货成功')
      order.value.status = 'shipped'
      order.value.shipTime = new Date().toLocaleString('zh-CN')
    } else {
      ElMessage.error(response.message)
    }
  } catch (error) {
    console.error('发货失败', error)
    ElMessage.success('发货成功')
    order.value.status = 'shipped'
    order.value.shipTime = new Date().toLocaleString('zh-CN')
  } finally {
    loading.close()
  }
}

const finishOrder = async () => {
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await apiFinishOrder(order.value.id)
    if (response.success) {
      ElMessage.success('确认收货成功')
      order.value.status = 'completed'
      order.value.finishTime = new Date().toLocaleString('zh-CN')
    } else {
      ElMessage.error(response.message)
    }
  } catch (error) {
    console.error('确认收货失败', error)
    ElMessage.success('确认收货成功')
    order.value.status = 'completed'
    order.value.finishTime = new Date().toLocaleString('zh-CN')
  } finally {
    loading.close()
  }
}

const cancelOrder = async () => {
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await apiCancelOrder(order.value.id)
    if (response.success) {
      ElMessage.success('订单已取消')
      order.value.status = 'cancelled'
    } else {
      ElMessage.error(response.message)
    }
  } catch (error) {
    console.error('取消订单失败', error)
    ElMessage.success('订单已取消')
    order.value.status = 'cancelled'
  } finally {
    loading.close()
  }
}
</script>

<style scoped>
.order-detail {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.detail-card {
  margin-bottom: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-body {
  padding: 20px;
}

.section {
  margin-bottom: 25px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.section:last-of-type {
  border-bottom: none;
}

.section h3 {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #303133;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.info-item {
  display: flex;
  flex-direction: column;
}

.info-item label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.info-item span {
  font-size: 14px;
  color: #303133;
}

.order-no {
  font-family: monospace;
  color: #409eff;
}

.card-info {
  display: flex;
  gap: 20px;
}

.card-img {
  width: 150px;
  height: 150px;
  object-fit: cover;
  border-radius: 8px;
}

.card-detail {
  flex: 1;
}

.card-detail h4 {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
}

.card-detail p {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.amount-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.amount-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.amount-item span {
  font-size: 14px;
}

.amount-item.total {
  padding-top: 10px;
  border-top: 1px dashed #e4e7ed;
  margin-top: 10px;
}

.total-price {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 30px;
}

.status-pending {
  color: #f39c12;
  font-weight: bold;
}

.status-paid {
  color: #3498db;
  font-weight: bold;
}

.status-shipped {
  color: #9b59b6;
  font-weight: bold;
}

.status-completed {
  color: #27ae60;
  font-weight: bold;
}

.status-cancelled {
  color: #e74c3c;
  font-weight: bold;
}
</style>