// 卡牌品种到英文prompt的映射（用于生成图片）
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

/**
 * 获取商品默认图片 URL
 * @param {string} name - 商品名称
 * @returns {string} 图片 URL
 */
export const getDefaultImage = (name) => {
  const prompt = cardPromptMap[name] || name
  // 添加时间戳参数强制刷新缓存
  return `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(prompt)}&image_size=square&t=${Date.now()}`
}

/**
 * 获取用户头像默认图片 URL
 * @param {string} name - 用户名称
 * @returns {string} 头像图片 URL
 */
export const getDefaultAvatar = (name = 'user') => {
  return `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(name)}&image_size=square&t=${Date.now()}`
}

/**
 * 解析商品图片列表
 * @param {string|Array} images - 图片数据（JSON 字符串或数组）
 * @param {string} cardName - 商品名称（用于生成默认图片）
 * @returns {string} 图片 URL
 */
export const parseCardImage = (images, cardName) => {
  // 解析 images JSON 字符串
  let imageList = []
  if (images && typeof images === 'string') {
    try {
      imageList = JSON.parse(images)
    } catch (e) {
      console.warn('解析 images 失败', e)
      imageList = []
    }
  } else if (Array.isArray(images)) {
    imageList = images
  }

  // 如果有上传的图片，使用第一张；否则使用默认图片
  if (imageList && imageList.length > 0) {
    // 添加时间戳参数强制刷新缓存
    return imageList[0] + `&t=${Date.now()}`
  }

  return getDefaultImage(cardName)
}

export default {
  getDefaultImage,
  getDefaultAvatar,
  parseCardImage
}
