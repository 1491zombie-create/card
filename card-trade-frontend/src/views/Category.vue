<template>
  <div class="category">
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索卡牌名称..."
        class="search-input"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button :icon="Search" @click="handleSearch" />
        </template>
      </el-input>
    </div>
    <el-card class="category-card">
      <template #header>
        <div class="category-header">
          <h2>{{ categoryName }}分类</h2>
        </div>
      </template>
      <div class="category-content">
        <div class="card-list" v-if="filteredCards.length > 0">
          <el-card v-for="card in filteredCards" :key="card.id" class="card-item">
            <template #header>
              <div class="card-header">
                <span>{{ card.name }}</span>
              </div>
            </template>
            <div class="card-body">
              <img :src="card.image" alt="{{ card.name }}" class="card-image" />
              <p class="card-price">{{ card.price && card.price > 0 ? '¥' + card.price : '暂无售价' }}</p>
              <el-button type="primary" size="small" @click="goToCardDetail(card.id)">
                查看详情
              </el-button>
            </div>
          </el-card>
        </div>
        <el-empty v-else description="该分类暂无卡牌" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getCards } from '../api/card'
import { parseCardImage } from '../utils/image.js'

const route = useRoute()
const router = useRouter()
const searchKeyword = ref('')

// 分类映射
const categoryMap = {
  'yugioh': { name: '游戏王', cards: [] },
  'pokemon': { name: '宝可梦', cards: [] },
  'nba': { name: 'NBA', cards: [] },
  'marvel': { name: '漫威', cards: [] },
  'dc': { name: 'DC', cards: [] }
}

// 获取当前分类
const category = computed(() => route.params.category || 'yugioh')

// 分类名称
const categoryName = computed(() => categoryMap[category.value]?.name || '游戏')

// 分类卡牌
const categoryCards = ref([])

// 过滤后的卡牌列表
const filteredCards = computed(() => {
  if (!searchKeyword.value.trim()) {
    return categoryCards.value
  }
  const keyword = searchKeyword.value.toLowerCase()
  return categoryCards.value.filter(card => 
    card.name.toLowerCase().includes(keyword)
  )
})

// 加载分类数据
const loadCategoryData = async () => {
  try {
    const response = await getCards(1, 100)
    if (response.success && response.data && response.data.records) {
      // 按名称去重，取最低价
      const cardMap = {}
      response.data.records.forEach(card => {
        // 只显示当前分类的卡牌
        if (card.category !== category.value) return
        
        // 使用统一的图片工具处理图片
        const imageUrl = parseCardImage(card.images, card.name)
        
        const price = card.price && card.price > 0 ? card.price : null
        
        // 如果该商品名称尚未存在，或者当前价格更低，则更新
        if (!cardMap[card.name] || (price && (!cardMap[card.name].lowestPrice || cardMap[card.name].lowestPrice > price))) {
          cardMap[card.name] = {
            id: card.id,
            name: card.name,
            price: price,
            image: imageUrl
          }
        }
      })
      
      categoryCards.value = Object.values(cardMap)
    }
  } catch (error) {
    console.error('获取分类卡牌失败', error)
  }
}

// 搜索处理
const handleSearch = () => {
  // 搜索功能通过 computed 自动过滤
}

onMounted(() => {
  loadCategoryData()
})

// 监听路由参数变化
watch(
  () => route.params.category,
  () => {
    loadCategoryData()
  }
)

// 跳转到卡牌详情页
const goToCardDetail = (id) => {
  router.push(`/card/${id}`)
}
</script>

<style scoped>
.category {
  padding: 20px;
  padding-top: 80px; /* 为固定导航栏留出空间 */
  max-width: 1200px;
  margin: 0 auto;
}

.search-bar {
  margin-bottom: 20px;
}

.search-input {
  width: 400px;
}

.category-card {
  margin-bottom: 20px;
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.card-item {
  transition: transform 0.3s;
}

.card-item:hover {
  transform: translateY(-5px);
}

.card-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  margin-bottom: 10px;
}

.card-price {
  font-size: 18px;
  font-weight: bold;
  color: #e74c3c;
  margin: 10px 0;
}

.card-body {
  display: flex;
  flex-direction: column;
  align-items: center;
}
</style>
