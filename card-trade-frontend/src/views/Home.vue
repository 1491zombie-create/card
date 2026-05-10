<template>
  <div class="home">
    <h1>C2C 卡牌交易平台</h1>
    <div class="search-bar">
      <el-select v-model="selectedCategory" placeholder="选择分类" class="category-select">
        <el-option label="全部" value="" />
        <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.key" />
      </el-select>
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
    <div class="categories">
      <h2>分类导航</h2>
      <div class="category-list">
        <el-button v-for="category in categories" :key="category.id" type="primary" plain @click="goToCategory(category.key)">
          {{ category.name }}
        </el-button>
      </div>
    </div>
    <div class="hot-cards">
      <h2>热门卡牌</h2>
      <div class="card-list">
        <el-card v-for="card in hotCards" :key="card.id" class="card-item">
          <template #header>
            <div class="card-header">
              <span>{{ card.name }}</span>
            </div>
          </template>
          <div class="card-body">
            <img :src="card.image" alt="{{ card.name }}" class="card-image" />
            <div class="price-info">
              <p class="card-price">{{ card.lowestPrice ? '¥' + card.lowestPrice : '暂无售价' }}</p>
              <p class="price-label">最低价</p>
            </div>
            <el-button type="primary" size="small" @click="goToCardDetail(card.id)">
              查看详情
            </el-button>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getCards } from '../api/card'
import { parseCardImage } from '../utils/image.js'

const router = useRouter()
const searchKeyword = ref('')
const selectedCategory = ref('')
const hotCards = ref([])

// 分类数据
const categories = ref([
  { id: 1, name: '游戏王', key: 'yugioh' },
  { id: 2, name: '宝可梦', key: 'pokemon' },
  { id: 3, name: 'NBA', key: 'nba' },
  { id: 4, name: '漫威', key: 'marvel' },
  { id: 5, name: 'DC', key: 'dc' }
])

// 卡牌品种到英文prompt的映射
const cardPromptMap = {
  // 游戏王
  '游戏王 - 青眼白龙': 'Yu-Gi-Oh Blue-Eyes White Dragon card illustration',
  '游戏王 - 黑魔导': 'Yu-Gi-Oh Dark Magician card illustration',
  '游戏王 - 真红眼黑龙': 'Yu-Gi-Oh Red-Eyes Black Dragon card illustration',
  '游戏王 - 三幻神-欧贝利斯克巨神兵': 'Yu-Gi-Oh Obelisk the Tormentor card illustration',
  '游戏王 - 三幻神-奥西里斯天空龙': 'Yu-Gi-Oh Slifer the Sky Dragon card illustration',
  '游戏王 - 三幻神-太阳神翼神龙': 'Yu-Gi-Oh The Winged Dragon of Ra card illustration',
  // 宝可梦
  '宝可梦 - 皮卡丘': 'Pokemon Pikachu card illustration',
  '宝可梦 - 喷火龙': 'Pokemon Charizard card illustration',
  '宝可梦 - 水箭龟': 'Pokemon Blastoise card illustration',
  '宝可梦 - 妙蛙花': 'Pokemon Venusaur card illustration',
  '宝可梦 - 超梦': 'Pokemon Mewtwo card illustration',
  '宝可梦 - 梦幻': 'Pokemon Mew card illustration',
  // NBA
  'NBA - 勒布朗·詹姆斯': 'NBA LeBron James trading card',
  'NBA - 凯文·杜兰特': 'NBA Kevin Durant trading card',
  'NBA - 斯蒂芬·库里': 'NBA Stephen Curry trading card',
  'NBA - 詹姆斯·哈登': 'NBA James Harden trading card',
  'NBA - 扬尼斯·阿德托昆博': 'NBA Giannis Antetokounmpo trading card',
  'NBA - 尼古拉·约基奇': 'NBA Nikola Jokic trading card',
  // 漫威
  '漫威 - 钢铁侠': 'Marvel Iron Man trading card',
  '漫威 - 蜘蛛侠': 'Marvel Spider-Man trading card',
  '漫威 - 美国队长': 'Marvel Captain America trading card',
  '漫威 - 雷神托尔': 'Marvel Thor trading card',
  '漫威 - 绿巨人': 'Marvel Hulk trading card',
  '漫威 - 黑寡妇': 'Marvel Black Widow trading card',
  // DC
  'DC - 蝙蝠侠': 'DC Batman trading card',
  'DC - 超人': 'DC Superman trading card',
  'DC - 神奇女侠': 'DC Wonder Woman trading card',
  'DC - 闪电侠': 'DC Flash trading card',
  'DC - 绿灯侠': 'DC Green Lantern trading card',
  'DC - 海王': 'DC Aquaman trading card'
}

onMounted(() => {
  loadHotCards()
})

const loadHotCards = async () => {
  try {
    const response = await getCards(1, 100) // 获取更多数据用于去重
    if (response.success && response.data && response.data.records) {
      // 按商品名称去重，保留最低价的商品
      const cardMap = {}
      response.data.records.forEach(card => {
        // 解析 images JSON 字符串
        let images = []
        if (card.images && typeof card.images === 'string') {
          try {
            images = JSON.parse(card.images)
          } catch (e) {
            console.warn('解析 images 失败', e)
          }
        }
        
        // 获取图片URL或生成默认图片（使用统一的图片工具）
        let imageUrl = parseCardImage(card.images, card.name)
        
        const price = card.price && card.price > 0 ? card.price : null
        
        // 如果该商品名称尚未存在，或者当前价格更低，则更新
        if (!cardMap[card.name] || (price && cardMap[card.name].lowestPrice > price)) {
          cardMap[card.name] = {
            id: card.id,
            name: card.name,
            lowestPrice: price,
            image: imageUrl
          }
        }
      })
      
      // 将map转为数组
      hotCards.value = Object.values(cardMap)
    }
  } catch (error) {
    console.error('获取热门卡牌失败', error)
    ElMessage.error('获取热门卡牌失败')
  }
}

// 搜索处理
const handleSearch = () => {
  const keyword = searchKeyword.value.trim()
  const category = selectedCategory.value
  
  if (!keyword && !category) {
    ElMessage.warning('请输入搜索关键词或选择分类')
    return
  }
  
  let query = []
  if (keyword) {
    query.push(`keyword=${encodeURIComponent(keyword)}`)
  }
  if (category) {
    query.push(`category=${encodeURIComponent(category)}`)
  }
  
  router.push(`/search?${query.join('&')}`)
}

// 跳转到卡牌详情页
const goToCardDetail = (id) => {
  router.push(`/card/${id}`)
}

// 跳转到分类页面
const goToCategory = (category) => {
  router.push(`/category/${category}`)
}
</script>

<style scoped>
.home {
  padding: 20px;
}

.search-bar {
  margin: 20px 0;
  max-width: 700px;
  display: flex;
  gap: 10px;
  align-items: center;
}

.category-select {
  width: 120px;
}

.search-input {
  flex: 1;
}

.categories {
  margin-bottom: 30px;
}

.category-list {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 10px;
}

.hot-cards {
  margin-top: 30px;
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

.price-info {
  text-align: center;
  margin: 10px 0;
}

.card-price {
  font-size: 18px;
  font-weight: bold;
  color: #e74c3c;
  margin: 0;
}

.price-label {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.card-body {
  display: flex;
  flex-direction: column;
  align-items: center;
}
</style>
