<template>
  <div class="admin-panel">
    <h1>管理员面板</h1>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="卡牌品种管理" name="card-types">
        <div class="card-types-management">
          <el-button type="primary" @click="showAddCardTypeDialog">添加卡牌品种</el-button>
          <el-table :data="cardTypes" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="名称" width="200" />
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column prop="description" label="描述" />
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button size="small" @click="editCardType(scope.row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteCardType(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
      <el-tab-pane label="用户管理" name="users">
        <div class="users-management">
          <el-table :data="users" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="nickname" label="昵称" width="120" />
            <el-table-column prop="role" label="角色" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <span :class="{ 'status-active': scope.row.status === 1, 'status-inactive': scope.row.status === 0 }">
                  {{ scope.row.status === 1 ? '活跃' : '禁用' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button size="small" @click="toggleUserStatus(scope.row)">
                  {{ scope.row.status === 1 ? '禁用' : '启用' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加/编辑卡牌品种对话框 -->
    <el-dialog
      v-model="cardTypeDialogVisible"
      :title="isEditingCardType ? '编辑卡牌品种' : '添加卡牌品种'"
    >
      <el-form :model="cardTypeForm" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="cardTypeForm.name" placeholder="请输入卡牌品种名称" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="cardTypeForm.category" placeholder="请选择分类">
            <el-option label="游戏卡牌" value="game" />
            <el-option label="体育卡牌" value="sports" />
            <el-option label="动漫卡牌" value="anime" />
            <el-option label="收藏卡牌" value="collectible" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="cardTypeForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入卡牌品种描述"
          />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            class="upload-demo"
            :action="'#'"
            :on-change="handleCardTypeImageChange"
            :auto-upload="false"
          >
            <el-button type="primary">选择图片</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cardTypeDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveCardType">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('card-types')
const loading = ref(false)
const cardTypes = ref([])
const users = ref([])
const cardTypeDialogVisible = ref(false)
const isEditingCardType = ref(false)

const cardTypeForm = ref({
  id: '',
  name: '',
  category: '',
  description: '',
  image: ''
})

onMounted(() => {
  loadCardTypes()
  loadUsers()
})

const loadCardTypes = () => {
  loading.value = true
  // 模拟加载卡牌类型数据
  setTimeout(() => {
    cardTypes.value = [
      { id: 1, name: '游戏王 - 青眼白龙', category: '游戏卡牌', description: '稀有卡牌，收藏价值高' },
      { id: 2, name: '宝可梦 - 皮卡丘', category: '游戏卡牌', description: '可爱的皮卡丘卡牌' },
      { id: 3, name: 'NBA - 勒布朗·詹姆斯', category: '体育卡牌', description: 'NBA球星卡' },
      { id: 4, name: '漫威 - 钢铁侠', category: '动漫卡牌', description: '漫威超级英雄卡牌' },
      { id: 5, name: '游戏王 - 黑魔导', category: '游戏卡牌', description: '经典魔法卡' }
    ]
    loading.value = false
  }, 500)
}

const loadUsers = () => {
  loading.value = true
  // 模拟加载用户数据
  setTimeout(() => {
    users.value = [
      { id: 1, username: 'admin', nickname: '管理员', role: 'admin', status: 1 },
      { id: 2, username: 'user1', nickname: '用户1', role: 'user', status: 1 },
      { id: 3, username: 'user2', nickname: '用户2', role: 'user', status: 1 }
    ]
    loading.value = false
  }, 500)
}

const showAddCardTypeDialog = () => {
  isEditingCardType.value = false
  cardTypeForm.value = {
    id: '',
    name: '',
    category: '',
    description: '',
    image: ''
  }
  cardTypeDialogVisible.value = true
}

const editCardType = (cardType) => {
  isEditingCardType.value = true
  cardTypeForm.value = { ...cardType }
  cardTypeDialogVisible.value = true
}

const saveCardType = () => {
  if (!cardTypeForm.value.name || !cardTypeForm.value.category) {
    ElMessage.error('请填写完整信息')
    return
  }

  if (isEditingCardType.value) {
    // 编辑卡牌品种
    const index = cardTypes.value.findIndex(item => item.id === cardTypeForm.value.id)
    if (index !== -1) {
      cardTypes.value[index] = { ...cardTypeForm.value }
      ElMessage.success('编辑成功')
    }
  } else {
    // 添加卡牌品种
    const newCardType = {
      id: cardTypes.value.length + 1,
      ...cardTypeForm.value
    }
    cardTypes.value.push(newCardType)
    ElMessage.success('添加成功')
  }

  cardTypeDialogVisible.value = false
}

const deleteCardType = (id) => {
  cardTypes.value = cardTypes.value.filter(item => item.id !== id)
  ElMessage.success('删除成功')
}

const toggleUserStatus = (user) => {
  user.status = user.status === 1 ? 0 : 1
  ElMessage.success(user.status === 1 ? '启用成功' : '禁用成功')
}

const handleCardTypeImageChange = (file) => {
  // 模拟图片上传
  if (file.status === 'ready') {
    const mockUrl = `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(cardTypeForm.value.name || 'trading card')}&image_size=square`
    cardTypeForm.value.image = mockUrl
  }
}
</script>

<style scoped>
.admin-panel {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-types-management,
.users-management {
  margin-top: 20px;
}

.card-types-management .el-button {
  margin-bottom: 20px;
}

.status-active {
  color: #27ae60;
  font-weight: bold;
}

.status-inactive {
  color: #e74c3c;
  font-weight: bold;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
