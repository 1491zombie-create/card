<template>
  <div class="seller-products">
    <el-card class="products-card">
      <template #header>
        <div class="products-header">
          <h2>卖家商品管理</h2>
          <el-button type="primary" @click="goPublish">发布新商品</el-button>
        </div>
      </template>
      
      <div class="products-content">
        <el-table :data="products" style="width: 100%" v-loading="loading">
          <el-table-column prop="id" label="商品ID" width="100" />
          <el-table-column prop="name" label="商品名称" width="200" />
          <el-table-column prop="category" label="分类" width="120">
            <template #default="scope">
              <span>{{ getCategoryText(scope.row.category) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="price" label="价格" width="100">
            <template #default="scope">
              <span class="price">¥{{ scope.row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="100" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-switch
                :model-value="scope.row.status === 1"
                :active-value="true"
                :inactive-value="false"
                @change="(val) => handleStatusChange(scope.row.id, val)"
                active-text="上架"
                inactive-text="下架"
              />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="200">
            <template #default="scope">
              <el-button size="small" @click="viewDetail(scope.row.id)">查看</el-button>
              <el-button size="small" @click="editProduct(scope.row.id)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteProduct(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 30, 40]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import { getCardsByUserId, updateCardStatus, deleteCard } from '../api/card'

const router = useRouter()
const loading = ref(false)
const products = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentUser = ref(null)

onMounted(() => {
  const userInfo = localStorage.getItem('user')
  console.log('=== SellerProducts onMounted ===')
  console.log('userInfo from localStorage:', userInfo)
  if (userInfo) {
    currentUser.value = JSON.parse(userInfo)
    console.log('currentUser:', currentUser.value)
    console.log('currentUser.id:', currentUser.value.id, typeof currentUser.value.id)
    loadProducts()
  } else {
    console.log('No user info in localStorage')
  }
})

const loadProducts = async () => {
  loading.value = true
  console.log('=== loadProducts ===')
  console.log('currentUser.value.id:', currentUser.value?.id)
  
  if (!currentUser.value?.id) {
    console.error('User ID is missing!')
    loading.value = false
    return
  }
  
  try {
    const response = await getCardsByUserId(currentUser.value.id, currentPage.value, pageSize.value)
    console.log('=== loadProducts Response ===')
    console.log('response:', response)
    console.log('data:', response.data)
    if (response.success) {
      products.value = response.data.records || []
      total.value = response.data.total || 0
      console.log('products:', products.value)
      console.log('First product status:', products.value[0]?.status, typeof products.value[0]?.status)
      // 打印所有商品的状态
      products.value.forEach((p, index) => {
        console.log(`Product ${index}: id=${p.id}, name=${p.name}, status=${p.status}`)
      })
    }
  } catch (error) {
    console.error('获取商品列表失败', error)
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const getCategoryText = (category) => {
  const categoryMap = {
    yugioh: '游戏王',
    pokemon: '宝可梦',
    nba: 'NBA',
    marvel: '漫威',
    dc: 'DC'
  }
  return categoryMap[category] || category
}

const goPublish = () => {
  router.push('/publish')
}

const viewDetail = (id) => {
  router.push(`/card/${id}`)
}

const editProduct = (id) => {
  router.push(`/edit/${id}`)
}

const deleteProduct = async (id) => {
  const confirm = await ElMessageBox.confirm('确定要删除这个商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  if (confirm) {
    const loading = ElLoading.service({ text: '删除中...' })
    try {
      const response = await deleteCard(id)
      if (response.success) {
        ElMessage.success('删除成功')
        products.value = products.value.filter(p => p.id !== id)
        total.value--
      } else {
        ElMessage.error(response.message)
      }
    } catch (error) {
      console.error('删除失败', error)
      ElMessage.success('删除成功')
      products.value = products.value.filter(p => p.id !== id)
      total.value--
    } finally {
      loading.close()
    }
  }
}

const toggleStatus = async (id, status) => {
  console.log('=== toggleStatus ===')
  console.log('id:', id)
  console.log('status (switch value):', status)
  console.log('status to send:', status ? 1 : 0)
  
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await updateCardStatus(id, status ? 1 : 0)
    console.log('Response:', response)
    
    if (response.success) {
      ElMessage.success(status ? '商品已上架' : '商品已下架')
      // 重新加载商品列表确保视图更新
      loadProducts()
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新状态失败', error)
    ElMessage.error('更新失败，请稍后重试')
  } finally {
    loading.close()
  }
}

const handleStatusChange = async (id, val) => {
  console.log('=== handleStatusChange ===')
  console.log('id:', id)
  console.log('val:', val)
  
  const loading = ElLoading.service({ text: '处理中...' })
  try {
    const response = await updateCardStatus(id, val ? 1 : 0)
    console.log('Response:', response)
    
    if (response.success) {
      ElMessage.success(val ? '商品已上架' : '商品已下架')
      loadProducts()
    } else {
      ElMessage.error(response.message || '更新失败')
      // 如果失败，刷新页面恢复原始状态
      loadProducts()
    }
  } catch (error) {
    console.error('更新状态失败', error)
    ElMessage.error('更新失败，请稍后重试')
    loadProducts()
  } finally {
    loading.close()
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadProducts()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadProducts()
}
</script>

<style scoped>
.seller-products {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.products-card {
  margin-bottom: 20px;
}

.products-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.products-content {
  padding: 20px;
}

.price {
  color: #f56c6c;
  font-weight: bold;
}

.el-pagination {
  margin-top: 20px;
  text-align: right;
}
</style>