<template>
  <el-menu
    :default-active="activeIndex"
    class="el-menu-demo"
    mode="horizontal"
    router
    @select="handleSelect"
  >
    <el-menu-item index="/" class="logo-item">
      <h1 class="logo">C2C卡牌交易平台</h1>
    </el-menu-item>
    <el-menu-item index="/">首页</el-menu-item>
    <el-menu-item index="/category/yugioh">游戏王</el-menu-item>
    <el-menu-item index="/category/pokemon">宝可梦</el-menu-item>
    <el-menu-item index="/category/nba">NBA</el-menu-item>
    <el-menu-item index="/category/marvel">漫威</el-menu-item>
    <el-menu-item index="/category/dc">DC</el-menu-item>
    <el-menu-item index="/search">搜索</el-menu-item>
    
    <!-- 购物车按钮 -->
    <el-menu-item index="/cart" class="cart-item" v-if="isLoggedIn">
      <i class="el-icon-shopping-cart"></i>
      <span>购物车</span>
      <el-badge v-if="cartCount > 0" :value="cartCount" class="cart-badge" />
    </el-menu-item>
    
    <el-sub-menu index="user" class="user-menu">
      <template #title>
        <div class="user-info" v-if="isLoggedIn">
          <el-avatar :size="32" :src="user?.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20placeholder&image_size=square'">
            {{ user?.nickname?.charAt(0) || 'U' }}
          </el-avatar>
          <span class="user-name">{{ user?.nickname || '用户' }}</span>
        </div>
        <span v-else>登录/注册</span>
      </template>
      <el-menu-item index="/login" v-if="!isLoggedIn">登录</el-menu-item>
      <el-menu-item index="/register" v-if="!isLoggedIn">注册</el-menu-item>
      <el-menu-item index="/user" v-if="isLoggedIn">个人中心</el-menu-item>
      <el-menu-item index="/order" v-if="isLoggedIn">我的订单</el-menu-item>
      <el-menu-item index="/seller/orders" v-if="isLoggedIn && user?.role === 'seller'">卖家订单</el-menu-item>
      <el-menu-item index="/seller/products" v-if="isLoggedIn && user?.role === 'seller'">商品管理</el-menu-item>
      <el-menu-item index="/message" v-if="isLoggedIn">消息</el-menu-item>
      <el-menu-item index="/admin" v-if="isLoggedIn && user?.role === 'admin'">管理员面板</el-menu-item>
      <el-menu-item index="/publish" v-if="isLoggedIn">发布卡牌</el-menu-item>
      <el-menu-item index="/logout" v-if="isLoggedIn" @click="handleLogout">退出登录</el-menu-item>
    </el-sub-menu>
  </el-menu>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCartList } from '../api/cart'

const route = useRoute()
const router = useRouter()

const activeIndex = ref('/')
const user = ref(null)
const isLoggedIn = ref(localStorage.getItem('isLoggedIn') === 'true')
const cartCount = ref(0)

onMounted(() => {
  updateActiveIndex()
  loadUserInfo()
  // 监听localStorage变化
  window.addEventListener('storage', handleStorageChange)
  // 监听路由变化
  watch(() => route.path, () => {
    updateActiveIndex()
    loadUserInfo()
  })
})

const updateActiveIndex = () => {
  activeIndex.value = route.path
}

const loadUserInfo = () => {
  isLoggedIn.value = localStorage.getItem('isLoggedIn') === 'true'
  if (isLoggedIn.value) {
    const userInfo = localStorage.getItem('user')
    if (userInfo) {
      user.value = JSON.parse(userInfo)
      loadCartCount()
    }
  } else {
    user.value = null
    cartCount.value = 0
  }
}

const loadCartCount = async () => {
  if (!user.value) return
  try {
    const response = await getCartList(user.value.id)
    if (response.success) {
      const items = response.data || []
      cartCount.value = items.reduce((sum, item) => sum + item.quantity, 0)
    }
  } catch (error) {
    console.error('获取购物车数量失败', error)
    cartCount.value = 0
  }
}

const handleStorageChange = (event) => {
  if (event.key === 'isLoggedIn' || event.key === 'user') {
    loadUserInfo()
  }
}

const handleSelect = (key) => {
  activeIndex.value = key
}

const handleLogout = () => {
  // 清除本地存储
  localStorage.removeItem('user')
  localStorage.removeItem('isLoggedIn')
  loadUserInfo()
  ElMessage.success('退出登录成功')
  router.push('/')
}
</script>

<style scoped>
.el-menu-demo {
  background-color: #1890ff;
}

.el-menu-item {
  color: white !important;
}

.el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.1) !important;
}

.el-menu-item.is-active {
  background-color: rgba(255, 255, 255, 0.2) !important;
}

/* 子菜单样式 */
.el-sub-menu__title {
  color: #000000 !important;
  display: flex !important;
  align-items: center !important;
  padding: 0 10px !important;
  width: auto !important;
  min-width: 100px !important;
  overflow: visible !important;
  text-overflow: clip !important;
  white-space: nowrap !important;
  height: 48px !important;
  background-color: #ffffff !important;
}

.el-sub-menu__title:hover {
  background-color: #f5f7fa !important;
}

/* 下拉子菜单样式 */
.el-menu--popup {
  background-color: #ffffff !important;
  border: 1px solid #e4e7ed !important;
  border-radius: 4px !important;
}

.el-menu--popup .el-menu-item {
  color: #303133 !important;
}

.el-menu--popup .el-menu-item:hover {
  background-color: #ecf5ff !important;
  color: #409eff !important;
}

.logo-item {
  width: 200px;
}

.logo {
  font-size: 20px;
  font-weight: bold;
  margin: 0;
  color: white;
}

.user-menu {
  float: right;
}

.user-info {
  display: flex !important;
  align-items: center !important;
  gap: 10px !important;
  cursor: pointer !important;
  padding: 0 10px !important;
  height: 100% !important;
  width: auto !important;
  min-width: 100px !important;
}

.user-name {
  color: #000000 !important;
  font-size: 14px !important;
  font-weight: 500 !important;
  line-height: 48px !important;
  display: inline-block !important;
  white-space: nowrap !important;
  overflow: visible !important;
  text-overflow: clip !important;
  margin: 0 !important;
  padding: 0 !important;
}

/* 购物车样式 */
.cart-item {
  position: relative;
}

.cart-badge {
  position: absolute;
  top: 5px;
  right: 10px;
  background-color: #f56c6c !important;
}

@media (max-width: 768px) {
  .logo {
    font-size: 16px;
  }
  
  .logo-item {
    width: 150px;
  }
  
  .el-menu-item {
    font-size: 12px;
  }
}
</style>
