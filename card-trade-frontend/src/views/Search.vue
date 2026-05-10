<template>
  <div class="search-results">
    <el-card class="search-card">
      <template #header>
        <div class="search-header">
          <h2>搜索卡牌</h2>
          <el-button size="small" @click="goBack">返回首页</el-button>
        </div>
      </template>
      <div class="search-filters">
        <el-input
          v-model="keyword"
          placeholder="搜索卡牌名称..."
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
        <el-select v-model="selectedCategory" placeholder="选择分类" clearable class="category-select">
          <el-option label="全部" value="" />
          <el-option label="游戏王" value="yugioh" />
          <el-option label="宝可梦" value="pokemon" />
          <el-option label="NBA" value="nba" />
          <el-option label="漫威" value="marvel" />
          <el-option label="DC" value="dc" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
    </el-card>

    <el-card class="results-card">
      <template #header>
        <div class="results-header">
          <span>找到 {{ searchResults.length }} 个结果</span>
        </div>
      </template>
      <div class="search-content">
        <div class="card-list" v-if="searchResults.length > 0">
          <el-card v-for="card in searchResults" :key="card.id" class="card-item">
            <template #header>
              <div class="card-header">
                <span>{{ card.name }}</span>
                <el-tag size="small">{{ getCategoryName(card.category) }}</el-tag>
              </div>
            </template>
            <div class="card-body">
              <img :src="card.image || '/images/default-card.jpg'" :alt="card.name" class="card-image" />
              <p class="card-price">¥{{ card.price }}</p>
              <p class="card-stock">库存: {{ card.stock }}</p>
              <el-button type="primary" size="small" @click="goToCardDetail(card.id)">
                查看详情
              </el-button>
            </div>
          </el-card>
        </div>
        <el-empty v-else description="未找到相关卡牌" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { searchCards } from '../api/card'
import { parseCardImage } from '../utils/image.js'

const route = useRoute()
const router = useRouter()
const keyword = ref('')
const selectedCategory = ref('')
const searchResults = ref([])

const categoryMap = {
  'yugioh': '游戏王',
  'pokemon': '宝可梦',
  'nba': 'NBA',
  'marvel': '漫威',
  'dc': 'DC'
}

const getCategoryName = (category) => {
  return categoryMap[category] || category || '未知分类'
}

const handleSearch = async () => {
  if (!keyword.value.trim() && !selectedCategory.value) {
    ElMessage.warning('请输入搜索关键词或选择分类')
    return
  }

  try {
    const response = await searchCards(keyword.value, selectedCategory.value, 1, 100)
    if (response.success && response.data && response.data.records) {
      // 按名称去重，取最低价
      const cardMap = {}
      response.data.records.forEach(card => {
        // 使用统一的图片工具处理图片
        const imageUrl = parseCardImage(card.images, card.name)
        
        const price = card.price && card.price > 0 ? card.price : null
        
        // 如果该商品名称尚未存在，或者当前价格更低，则更新
        if (!cardMap[card.name] || (price && (!cardMap[card.name].price || cardMap[card.name].price > price))) {
          cardMap[card.name] = {
            id: card.id,
            name: card.name,
            category: card.category,
            price: price,
            stock: card.stock,
            image: imageUrl
          }
        }
      })
      
      searchResults.value = Object.values(cardMap)
    } else {
      searchResults.value = []
    }
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败')
    searchResults.value = []
  }
}

const goToCardDetail = (id) => {
  router.push(`/card/${id}`)
}

const goBack = () => {
  router.push('/')
}

onMounted(() => {
  keyword.value = route.query.keyword || ''
  selectedCategory.value = route.query.category || ''
  // 如果有关键词或分类参数，自动执行搜索
  if (keyword.value || selectedCategory.value) {
    handleSearch()
  }
})
</script>

<style scoped>
.search-results {
  padding: 20px;
  padding-top: 80px;
  max-width: 1200px;
  margin: 0 auto;
}

.search-card {
  margin-bottom: 20px;
}

.search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-filters {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.search-input {
  width: 300px;
}

.category-select {
  width: 150px;
}

.results-card {
  margin-bottom: 20px;
}

.results-header {
  font-size: 14px;
  color: #666;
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.card-stock {
  font-size: 14px;
  color: #666;
  margin: 5px 0;
}

.card-body {
  display: flex;
  flex-direction: column;
  align-items: center;
}
</style>
