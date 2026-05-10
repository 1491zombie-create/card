<template>
  <div class="payment-success">
    <el-card class="success-card">
      <div class="success-content">
        <!-- 成功图标 -->
        <div class="success-icon">
          <svg viewBox="0 0 100 100" class="check-icon">
            <circle cx="50" cy="50" r="45" fill="none" stroke="#67c23a" stroke-width="6"/>
            <path d="M30 55 L45 70 L75 35" fill="none" stroke="#67c23a" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        
        <!-- 成功提示 -->
        <h2 class="success-title">支付成功</h2>
        <p class="success-desc">感谢您的购买，订单已成功支付</p>
        
        <!-- 订单信息 -->
        <div class="order-info">
          <div class="info-row">
            <span class="label">订单编号</span>
            <span class="value">{{ orderId }}</span>
          </div>
          <div class="info-row">
            <span class="label">交易单号</span>
            <span class="value">{{ transactionId }}</span>
          </div>
          <div class="info-row">
            <span class="label">支付金额</span>
            <span class="value amount">¥{{ amount }}</span>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button @click="viewOrder">查看订单详情</el-button>
          <el-button type="primary" @click="goHome">返回首页</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const orderId = ref('')
const transactionId = ref('')
const amount = ref('')

onMounted(() => {
  // 从路由参数获取支付信息
  orderId.value = route.query.orderId || ''
  transactionId.value = route.query.transactionId || ''
  amount.value = route.query.amount || ''
})

const viewOrder = () => {
  router.push(`/order/${orderId.value}`)
}

const goHome = () => {
  router.push('/')
}
</script>

<style scoped>
.payment-success {
  padding: 40px 20px;
  min-height: 80vh;
  display: flex;
  align-items: center;
  justify-content: center;
}

.success-card {
  max-width: 500px;
  width: 100%;
  text-align: center;
  padding: 40px;
}

.success-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.success-icon {
  margin-bottom: 20px;
}

.check-icon {
  width: 120px;
  height: 120px;
  animation: scaleIn 0.5s ease-out;
}

@keyframes scaleIn {
  from {
    transform: scale(0);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

.success-title {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

.success-desc {
  font-size: 14px;
  color: #606266;
  margin-bottom: 30px;
}

.order-info {
  width: 100%;
  background: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #e4e7ed;
}

.info-row:last-child {
  border-bottom: none;
}

.info-row .label {
  font-size: 14px;
  color: #606266;
}

.info-row .value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.info-row .value.amount {
  color: #e74c3c;
  font-size: 18px;
  font-weight: bold;
}

.action-buttons {
  display: flex;
  gap: 15px;
}

.action-buttons button {
  padding: 10px 30px;
}
</style>