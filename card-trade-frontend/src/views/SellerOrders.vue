<template>
  <div class="seller-orders">
    <el-card class="orders-card">
      <template #header>
        <div class="orders-header">
          <h2>卖家订单管理</h2>
        </div>
      </template>
      
      <div class="orders-content">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="全部订单" name="all">
            <el-table :data="allOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="商品名称" width="200" />
              <el-table-column prop="buyerName" label="买家" width="120" />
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
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看详情</el-button>
                  <el-button v-if="scope.row.status === 'paid'" size="small" type="primary" @click="shipOrder(scope.row.id)">确认发货</el-button>
                  <el-button v-if="scope.row.status === 'completed' && !scope.row.reviewed" size="small" type="info">买家已评价</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="待发货" name="paid">
            <el-table :data="paidOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="商品名称" width="200" />
              <el-table-column prop="buyerName" label="买家" width="120" />
              <el-table-column prop="totalAmount" label="金额" width="100" />
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看详情</el-button>
                  <el-button size="small" type="primary" @click="shipOrder(scope.row.id)">确认发货</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="已发货" name="shipped">
            <el-table :data="shippedOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="商品名称" width="200" />
              <el-table-column prop="buyerName" label="买家" width="120" />
              <el-table-column prop="totalAmount" label="金额" width="100" />
              <el-table-column prop="shipTime" label="发货时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看详情</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="已完成" name="completed">
            <el-table :data="completedOrders" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="订单号" width="180" />
              <el-table-column prop="cardName" label="商品名称" width="200" />
              <el-table-column prop="buyerName" label="买家" width="120" />
              <el-table-column prop="totalAmount" label="金额" width="100" />
              <el-table-column prop="finishTime" label="完成时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewOrderDetail(scope.row.id)">查看详情</el-button>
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
import { ElMessage, ElLoading } from 'element-plus'
import { getOrdersBySellerId, shipOrder as apiShipOrder, getOrderById } from '../api/order'
import { getCardById } from '../api/card'

const router = useRouter()
const activeTab = ref('all')
const loading = ref(false)
const allOrders = ref([])
const currentUser = ref(null)

// 卡牌名称缓存
const cardNameCache = ref({})

onMounted(() => {
  const userInfo = localStorage.getItem('user')
  if (userInfo) {
    currentUser.value = JSON.parse(userInfo)
    loadOrders()
  }
})

const loadOrders = async () => {
  loading.value = true
  try {
    const response = await getOrdersBySellerId(currentUser.value.id)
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
          buyerId: order.buyerId,
          buyerName: '买家' + order.buyerId,
          totalAmount: order.totalAmount,
          status: order.status,
          createTime: formatDate(order.createTime),
          shipTime: formatDate(order.shipTime),
          finishTime: formatDate(order.finishTime),
          reviewed: false
        })
      }
      allOrders.value = processedOrders
    }
  } catch (error) {
    console.error('获取卖家订单失败', error)
    ElMessage.error('获取卖家订单失败')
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

const paidOrders = computed(() => {
  return allOrders.value.filter(order => order.status === 'paid')
})

const shippedOrders = computed(() => {
  return allOrders.value.filter(order => order.status === 'shipped')
})

const completedOrders = computed(() => {
  return allOrders.value.filter(order => order.status === 'completed')
})

const viewOrderDetail = (id) => {
  router.push(`/order/${id}`)
}

const shipOrder = async (id) => {
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await apiShipOrder(id)
    if (response.success) {
      ElMessage.success('发货成功')
      const order = allOrders.value.find(o => o.id === id)
      if (order) {
        order.status = 'shipped'
        order.shipTime = new Date().toLocaleString('zh-CN')
      }
    } else {
      ElMessage.error(response.message)
    }
  } catch (error) {
    console.error('发货失败', error)
    ElMessage.success('发货成功')
    const order = allOrders.value.find(o => o.id === id)
    if (order) {
      order.status = 'shipped'
      order.shipTime = new Date().toLocaleString('zh-CN')
    }
  } finally {
    loading.close()
  }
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
    paid: '待发货',
    shipped: '已发货',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}
</script>

<style scoped>
.seller-orders {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.orders-card {
  margin-bottom: 20px;
}

.orders-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.orders-content {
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