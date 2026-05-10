<template>
  <div class="message">
    <el-card class="message-card">
      <template #header>
        <div class="message-header">
          <h2>消息中心</h2>
          <el-button type="primary" size="small" @click="markAllAsRead">全部已读</el-button>
        </div>
      </template>
      <div class="message-content">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="全部消息" name="all">
            <el-list>
              <el-list-item v-for="msg in allMessages" :key="msg.id" :class="{ 'unread': msg.status === 0 }">
                <template #prefix>
                  <el-avatar :size="40" :src="msg.senderAvatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20placeholder&image_size=square'">
                    {{ msg.senderName?.charAt(0) || 'S' }}
                  </el-avatar>
                </template>
                <div class="message-item">
                  <div class="message-header-info">
                    <span class="sender-name">{{ msg.senderName || '系统' }}</span>
                    <span class="message-time">{{ msg.createTime }}</span>
                    <el-tag v-if="msg.type === 'system'" size="small" type="info">系统</el-tag>
                    <el-tag v-else-if="msg.type === 'trade'" size="small" type="warning">交易</el-tag>
                    <el-tag v-else-if="msg.type === 'chat'" size="small" type="success">聊天</el-tag>
                  </div>
                  <div class="message-content-text">{{ msg.content }}</div>
                  <div class="message-actions">
                    <el-button v-if="msg.status === 0" size="small" @click="markAsRead(msg.id)">标记已读</el-button>
                    <el-button size="small" @click="replyMessage(msg.id)">回复</el-button>
                  </div>
                </div>
              </el-list-item>
            </el-list>
          </el-tab-pane>
          <el-tab-pane label="未读消息" name="unread">
            <el-list>
              <el-list-item v-for="msg in unreadMessages" :key="msg.id" class="unread">
                <template #prefix>
                  <el-avatar :size="40" :src="msg.senderAvatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20placeholder&image_size=square'">
                    {{ msg.senderName?.charAt(0) || 'S' }}
                  </el-avatar>
                </template>
                <div class="message-item">
                  <div class="message-header-info">
                    <span class="sender-name">{{ msg.senderName || '系统' }}</span>
                    <span class="message-time">{{ msg.createTime }}</span>
                    <el-tag v-if="msg.type === 'system'" size="small" type="info">系统</el-tag>
                    <el-tag v-else-if="msg.type === 'trade'" size="small" type="warning">交易</el-tag>
                    <el-tag v-else-if="msg.type === 'chat'" size="small" type="success">聊天</el-tag>
                  </div>
                  <div class="message-content-text">{{ msg.content }}</div>
                  <div class="message-actions">
                    <el-button size="small" @click="markAsRead(msg.id)">标记已读</el-button>
                    <el-button size="small" @click="replyMessage(msg.id)">回复</el-button>
                  </div>
                </div>
              </el-list-item>
            </el-list>
          </el-tab-pane>
          <el-tab-pane label="系统消息" name="system">
            <el-list>
              <el-list-item v-for="msg in systemMessages" :key="msg.id" :class="{ 'unread': msg.status === 0 }">
                <template #prefix>
                  <el-avatar :size="40" src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=system%20icon&image_size=square">
                    系
                  </el-avatar>
                </template>
                <div class="message-item">
                  <div class="message-header-info">
                    <span class="sender-name">系统</span>
                    <span class="message-time">{{ msg.createTime }}</span>
                    <el-tag size="small" type="info">系统</el-tag>
                  </div>
                  <div class="message-content-text">{{ msg.content }}</div>
                  <div class="message-actions">
                    <el-button v-if="msg.status === 0" size="small" @click="markAsRead(msg.id)">标记已读</el-button>
                  </div>
                </div>
              </el-list-item>
            </el-list>
          </el-tab-pane>
          <el-tab-pane label="交易消息" name="trade">
            <el-list>
              <el-list-item v-for="msg in tradeMessages" :key="msg.id" :class="{ 'unread': msg.status === 0 }">
                <template #prefix>
                  <el-avatar :size="40" src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=trade%20icon&image_size=square">
                    交
                  </el-avatar>
                </template>
                <div class="message-item">
                  <div class="message-header-info">
                    <span class="sender-name">{{ msg.senderName || '系统' }}</span>
                    <span class="message-time">{{ msg.createTime }}</span>
                    <el-tag size="small" type="warning">交易</el-tag>
                  </div>
                  <div class="message-content-text">{{ msg.content }}</div>
                  <div class="message-actions">
                    <el-button v-if="msg.status === 0" size="small" @click="markAsRead(msg.id)">标记已读</el-button>
                    <el-button size="small" @click="viewOrder(msg.orderId)">查看订单</el-button>
                  </div>
                </div>
              </el-list-item>
            </el-list>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const activeTab = ref('all')
const allMessages = ref([])

onMounted(() => {
  // 模拟消息数据
  allMessages.value = [
    {
      id: 1,
      senderId: null,
      senderName: null,
      senderAvatar: null,
      content: '欢迎使用 C2C 卡牌交易平台！',
      type: 'system',
      status: 0,
      createTime: '2026-04-16 08:00:00'
    },
    {
      id: 2,
      senderId: 2,
      senderName: '张三',
      senderAvatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%201&image_size=square',
      content: '您的订单 #101 已支付成功，卖家正在准备发货。',
      type: 'trade',
      status: 0,
      createTime: '2026-04-16 09:30:00',
      orderId: 101
    },
    {
      id: 3,
      senderId: 3,
      senderName: '李四',
      senderAvatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%202&image_size=square',
      content: '您好，我对您发布的游戏王卡牌很感兴趣，请问可以优惠吗？',
      type: 'chat',
      status: 1,
      createTime: '2026-04-16 10:15:00'
    },
    {
      id: 4,
      senderId: null,
      senderName: null,
      senderAvatar: null,
      content: '系统将于 2026-04-18 进行维护，届时平台将暂时无法访问，请提前做好准备。',
      type: 'system',
      status: 0,
      createTime: '2026-04-16 11:00:00'
    },
    {
      id: 5,
      senderId: 2,
      senderName: '张三',
      senderAvatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%201&image_size=square',
      content: '您的订单 #101 已发货，物流单号：SF1234567890',
      type: 'trade',
      status: 1,
      createTime: '2026-04-16 14:00:00',
      orderId: 101
    }
  ]
})

// 未读消息
const unreadMessages = computed(() => {
  return allMessages.value.filter(msg => msg.status === 0)
})

// 系统消息
const systemMessages = computed(() => {
  return allMessages.value.filter(msg => msg.type === 'system')
})

// 交易消息
const tradeMessages = computed(() => {
  return allMessages.value.filter(msg => msg.type === 'trade')
})

// 标记已读
const markAsRead = (id) => {
  // 标记已读逻辑
  ElMessage.success('消息已标记为已读')
  const message = allMessages.value.find(msg => msg.id === id)
  if (message) {
    message.status = 1
  }
}

// 全部已读
const markAllAsRead = () => {
  // 全部已读逻辑
  ElMessage.success('所有消息已标记为已读')
  allMessages.value.forEach(msg => {
    msg.status = 1
  })
}

// 回复消息
const replyMessage = (id) => {
  // 回复消息逻辑
  ElMessage.info('回复功能开发中')
}

// 查看订单
const viewOrder = (orderId) => {
  // 查看订单逻辑
  router.push('/order')
}
</script>

<style scoped>
.message {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.message-card {
  margin-bottom: 20px;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.message-content {
  padding: 20px;
}

.message-item {
  flex: 1;
  text-align: left;
  padding-left: 15px;
}

.message-header-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 5px;
}

.sender-name {
  font-weight: bold;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-content-text {
  margin: 10px 0;
  line-height: 1.5;
}

.message-actions {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.unread {
  background-color: #f5f7fa;
}
</style>
