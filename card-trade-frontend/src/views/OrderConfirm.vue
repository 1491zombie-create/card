<template>
  <div class="order-confirm">
    <el-card class="confirm-card">
      <template #header>
        <div class="confirm-header">
          <h2>确认订单</h2>
        </div>
      </template>
      
      <div class="confirm-body">
        <!-- 买家信息 -->
        <div class="section">
          <h3>买家信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>昵称：</label>
              <span>{{ currentUser?.nickname }}</span>
            </div>
            <div class="info-item">
              <label>手机号：</label>
              <span>{{ currentUser?.phone || '未填写' }}</span>
            </div>
            <div class="info-item">
              <label>邮箱：</label>
              <span>{{ currentUser?.email || '未填写' }}</span>
            </div>
          </div>
        </div>

        <!-- 卡牌信息 -->
        <div class="section">
          <h3>卡牌信息</h3>
          <div class="card-info">
            <img :src="card?.images?.[0]" :alt="card?.name" class="card-img" />
            <div class="card-detail">
              <h4>{{ card?.name }}</h4>
              <p>分类：{{ card?.category }}</p>
              <p>库存：{{ card?.stock }} 张</p>
            </div>
          </div>
        </div>

        <!-- 卖家信息 -->
        <div class="section">
          <h3>卖家信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>卖家昵称：</label>
              <span>{{ seller?.nickname }}</span>
            </div>
          </div>
        </div>

        <!-- 支付方式 -->
        <div class="section">
          <h3>支付方式</h3>
          <div class="payment-methods">
            <el-radio-group v-model="paymentMethod" class="payment-group">
              <el-radio label="alipay" class="payment-option">
                <div class="payment-icon alipay"></div>
                <span>支付宝</span>
              </el-radio>
              <el-radio label="wechat" class="payment-option">
                <div class="payment-icon wechat"></div>
                <span>微信支付</span>
              </el-radio>
            </el-radio-group>
          </div>
        </div>

        <!-- 订单金额 -->
        <div class="section">
          <h3>订单金额</h3>
          <div class="amount-info">
            <div class="amount-item">
              <span>单价：</span>
              <span class="price">¥{{ card?.price }}</span>
            </div>
            <div class="amount-item">
              <span>数量：</span>
              <span>{{ quantity }}</span>
            </div>
            <div class="amount-item total">
              <span>合计：</span>
              <span class="total-price">¥{{ totalAmount }}</span>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button @click="goBack">返回</el-button>
          <el-button type="primary" @click="submitOrderAndPay">提交订单并支付</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElLoading } from 'element-plus'
import { createOrder } from '../api/order'
import { pay } from '../api/payment'

const route = useRoute()
const router = useRouter()

const card = ref(null)
const seller = ref(null)
const quantity = ref(1)
const currentUser = ref(null)
const paymentMethod = ref('alipay')

const totalAmount = computed(() => {
  return (card.value?.price || 0) * quantity.value
})

onMounted(() => {
  // 获取当前用户
  const userInfo = localStorage.getItem('user')
  if (userInfo) {
    currentUser.value = JSON.parse(userInfo)
  }
  
  // 获取卡牌信息（从路由参数或store）
  const cardData = route.query.card
  if (cardData) {
    try {
      card.value = JSON.parse(decodeURIComponent(cardData))
    } catch (e) {
      console.error('解析卡牌数据失败', e)
    }
  }
  
  // 获取卖家信息
  const sellerData = route.query.seller
  if (sellerData) {
    try {
      seller.value = JSON.parse(decodeURIComponent(sellerData))
    } catch (e) {
      console.error('解析卖家数据失败', e)
    }
  }
  
  if (!card.value) {
    ElMessage.error('未选择卡牌')
    router.push('/')
  }
})

const goBack = () => {
  router.back()
}

const submitOrderAndPay = async () => {
  if (!currentUser.value) {
    ElMessage.error('请先登录')
    router.push('/login')
    return
  }
  
  const loading = ElLoading.service({ text: '提交订单中...' })
  
  try {
    // 1. 创建订单
    const orderData = {
      userId: currentUser.value.id,
      buyerId: currentUser.value.id,
      sellerId: seller.value?.userId || 1,
      cardId: card.value.id,
      totalAmount: totalAmount.value
    }
    
    const orderResponse = await createOrder(orderData)
    if (!orderResponse.success) {
      ElMessage.error(orderResponse.message || '订单创建失败')
      loading.close()
      return
    }
    
    const orderId = orderResponse.data.id
    ElMessage.success('订单创建成功')
    
    // 2. 发起支付
    loading.text = '支付中...'
    
    const payResponse = await pay({
      orderId: orderId,
      paymentMethod: paymentMethod.value
    })
    
    if (payResponse.success) {
      loading.close()
      ElMessage.success('支付成功')
      // 跳转到支付成功页面
      router.push({
        path: '/payment-success',
        query: {
          orderId: orderId,
          transactionId: payResponse.transactionId,
          amount: totalAmount.value
        }
      })
    } else {
      ElMessage.error(payResponse.message || '支付失败')
      loading.close()
      router.push('/order')
    }
  } catch (error) {
    console.error('支付失败', error)
    ElMessage.error('支付失败')
    loading.close()
  }
}
</script>

<style scoped>
.order-confirm {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.confirm-card {
  margin-bottom: 20px;
}

.confirm-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.confirm-body {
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

.payment-methods {
  padding: 10px;
}

.payment-group {
  display: flex;
  gap: 30px;
}

.payment-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.payment-option:hover {
  border-color: #409eff;
}

.payment-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.payment-icon.alipay {
  background: linear-gradient(135deg, #1677ff 0%, #0958d9 100%);
  color: white;
}

.payment-icon.wechat {
  background: linear-gradient(135deg, #07c160 0%, #06ad56 100%);
  color: white;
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

.amount-item .price {
  color: #606266;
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

@media (max-width: 768px) {
  .card-info {
    flex-direction: column;
  }
  
  .card-img {
    width: 100%;
    max-width: 200px;
  }
  
  .payment-group {
    flex-direction: column;
  }
}
</style>