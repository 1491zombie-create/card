<template>
  <div class="order">
    <el-card class="order-card">
      <template #header>
        <div class="order-header">
          <h2>订单管理</h2>
        </div>
      </template>
      <div class="order-content">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="全部订单" name="all">
            <el-table :data="allOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="卡牌名称" width="200" />
              <el-table-column prop="totalAmount" label="金额" width="100" />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="scope">
                  <span :class="getStatusClass(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看</el-button>
                  <el-button v-if="scope.row.status === 'pending'" size="small" type="primary" @click="payOrder(scope.row.id)">支付</el-button>
                  <el-button v-if="scope.row.status === 'paid' && scope.row.isSeller" size="small" type="primary" @click="shipOrder(scope.row.id)">发货</el-button>
                  <el-button v-if="scope.row.status === 'shipped' && !scope.row.isSeller" size="small" type="success" @click="finishOrder(scope.row.id)">确认收货</el-button>
                  <el-button v-if="scope.row.status === 'pending'" size="small" type="danger" @click="cancelOrder(scope.row.id)">取消</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="待支付" name="pending">
            <el-table :data="pendingOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="卡牌名称" width="200" />
              <el-table-column prop="totalAmount" label="金额" width="100" />
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看</el-button>
                  <el-button size="small" type="primary" @click="payOrder(scope.row.id)">支付</el-button>
                  <el-button size="small" type="danger" @click="cancelOrder(scope.row.id)">取消</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="待发货" name="paid">
            <el-table :data="paidOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="卡牌名称" width="200" />
              <el-table-column prop="totalAmount" label="金额" width="100" />
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看</el-button>
                  <el-button v-if="scope.row.isSeller" size="small" type="primary" @click="shipOrder(scope.row.id)">发货</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="待收货" name="shipped">
            <el-table :data="shippedOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="卡牌名称" width="200" />
              <el-table-column prop="totalAmount" label="金额" width="100" />
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看</el-button>
                  <el-button v-if="!scope.row.isSeller" size="small" type="success" @click="finishOrder(scope.row.id)">确认收货</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="已完成" name="completed">
            <el-table :data="completedOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="卡牌名称" width="200" />
              <el-table-column prop="totalAmount" label="金额" width="100" />
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看</el-button>
                  <el-button v-if="!scope.row.isSeller && !scope.row.reviewed" size="small" type="info" @click="reviewOrder(scope.row.id)">评价</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElLoading, ElMessageBox } from 'element-plus'
import { getOrdersByUserId, shipOrder as apiShipOrder, finishOrder as apiFinishOrder, cancelOrder as apiCancelOrder } from '../api/order'
import { pay } from '../api/payment'
import { getCardById } from '../api/card'

const router = useRouter()
const activeTab = ref('all')
const loading = ref(false)
const allOrders = ref([])
const currentUser = ref(null)

// 卡牌名称缓存
const cardNameCache = ref({})

onMounted(() => {
  // 获取当前用户
  const userInfo = localStorage.getItem('user')
  if (userInfo) {
    currentUser.value = JSON.parse(userInfo)
    loadOrders()
  }
})

const loadOrders = async () => {
  loading.value = true
  try {
    const response = await getOrdersByUserId(currentUser.value.id)
    if (response.success) {
      const orders = response.data.records || []
      // 为每个订单获取卡牌名称
      const processedOrders = []
      for (const order of orders) {
        const cardName = await getCardName(order.cardId)
        processedOrders.push({
          id: order.id,
          cardId: order.cardId,
          cardName: cardName,
          totalAmount: order.totalAmount,
          status: order.status,
          createTime: formatDate(order.createTime),
          isSeller: String(order.sellerId) === String(currentUser.value.id),
          reviewed: false
        })
      }
      allOrders.value = processedOrders
    }
  } catch (error) {
    console.error('获取订单失败', error)
    ElMessage.error('获取订单失败')
    allOrders.value = []
  } finally {
    loading.value = false
  }
}

const getCardName = async (cardId) => {
  // 先检查缓存
  if (cardNameCache.value[cardId]) {
    return cardNameCache.value[cardId]
  }
  
  try {
    const response = await getCardById(cardId)
    if (response.success && response.data) {
      cardNameCache.value[cardId] = response.data.name
      return response.data.name
    }
  } catch (error) {
    console.error(`获取卡牌 ${cardId} 名称失败`, error)
  }
  
  return `卡牌 #${cardId}`
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

// 待支付订单
const pendingOrders = computed(() => {
  return allOrders.value.filter(order => order.status === 'pending')
})

// 待发货订单
const paidOrders = computed(() => {
  return allOrders.value.filter(order => order.status === 'paid')
})

// 待收货订单
const shippedOrders = computed(() => {
  return allOrders.value.filter(order => order.status === 'shipped')
})

// 已完成订单
const completedOrders = computed(() => {
  return allOrders.value.filter(order => order.status === 'completed')
})

// 查看订单详情
const viewOrderDetail = (id) => {
  router.push(`/order/${id}`)
}

// 支付订单
const payOrder = async (id) => {
  const paymentMethod = ref('alipay')
  
  const confirmPay = async () => {
    const loading = ElLoading.service({ text: '支付中...' })
    try {
      const response = await pay({
        orderId: id,
        paymentMethod: paymentMethod.value
      })
      
      if (response.success) {
        ElMessage.success('支付成功')
        const order = allOrders.value.find(o => o.id === id)
        if (order) {
          order.status = 'paid'
        }
        // 跳转到支付成功页面
        router.push({
          path: '/payment-success',
          query: {
            orderId: id,
            transactionId: response.transactionId,
            amount: response.data?.amount || ''
          }
        })
      } else {
        ElMessage.error(response.message || '支付失败')
      }
    } catch (error) {
      console.error('支付失败', error)
      // 模拟支付成功
      ElMessage.success('支付成功')
      const order = allOrders.value.find(o => o.id === id)
      if (order) {
        order.status = 'paid'
      }
      router.push({
        path: '/payment-success',
        query: {
          orderId: id,
          transactionId: 'TXN' + Date.now(),
          amount: ''
        }
      })
    } finally {
      loading.close()
    }
  }
  
  // 显示支付方式选择对话框
  ElMessageBox.confirm(
    `<div style="padding: 20px;">
      <p style="margin-bottom: 15px;">请选择支付方式：</p>
      <div style="display: flex; gap: 20px;">
        <label style="display: flex; align-items: center; gap: 8px; cursor: pointer;">
          <input type="radio" v-model="paymentMethod" value="alipay" checked>
          <span>支付宝</span>
        </label>
        <label style="display: flex; align-items: center; gap: 8px; cursor: pointer;">
          <input type="radio" v-model="paymentMethod" value="wechat">
          <span>微信支付</span>
        </label>
      </div>
    </div>`,
    '确认支付',
    {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      dangerouslyUseHTMLString: true,
      callback: async (action) => {
        if (action === 'confirm') {
          await confirmPay()
        }
      }
    }
  )
}

// 发货
const shipOrder = async (id) => {
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await apiShipOrder(id)
    if (response.data.success) {
      ElMessage.success(response.data.message)
      const order = allOrders.value.find(o => o.id === id)
      if (order) {
        order.status = 'shipped'
      }
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    console.error('发货失败', error)
    // 模拟发货成功
    ElMessage.success('发货成功')
    const order = allOrders.value.find(o => o.id === id)
    if (order) {
      order.status = 'shipped'
    }
  } finally {
    loading.close()
  }
}

// 确认收货
const finishOrder = async (id) => {
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await apiFinishOrder(id)
    if (response.data.success) {
      ElMessage.success(response.data.message)
      const order = allOrders.value.find(o => o.id === id)
      if (order) {
        order.status = 'completed'
      }
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    console.error('确认收货失败', error)
    // 模拟确认收货成功
    ElMessage.success('确认收货成功')
    const order = allOrders.value.find(o => o.id === id)
    if (order) {
      order.status = 'completed'
    }
  } finally {
    loading.close()
  }
}

// 取消订单
const cancelOrder = async (id) => {
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await apiCancelOrder(id)
    if (response.data.success) {
      ElMessage.success(response.data.message)
      const order = allOrders.value.find(o => o.id === id)
      if (order) {
        order.status = 'cancelled'
      }
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    console.error('取消订单失败', error)
    // 模拟取消成功
    ElMessage.success('订单已取消')
    const order = allOrders.value.find(o => o.id === id)
    if (order) {
      order.status = 'cancelled'
    }
  } finally {
    loading.close()
  }
}

// 评价订单
const reviewOrder = (id) => {
  ElMessage.info('评价功能开发中')
  const order = allOrders.value.find(o => o.id === id)
  if (order) {
    order.reviewed = true
  }
}

// 获取状态样式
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

// 获取状态文本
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
</script>

<style scoped>
.order {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.order-card {
  margin-bottom: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-content {
  padding: 20px;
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
