<template>
  <div class="user-center">
    <el-card class="user-card">
      <template #header>
        <div class="user-header">
          <h2>个人中心</h2>
        </div>
      </template>
      <div class="profile-content">
        <el-avatar :size="80" :src="user?.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20placeholder&image_size=square'">
          {{ user?.nickname?.charAt(0) || 'U' }}
        </el-avatar>
        <h3>{{ user?.nickname || '未登录' }}</h3>
        <p class="user-id">用户ID: {{ user?.id || '' }}</p>
        <p>{{ user?.username || '' }}</p>
        <p>{{ user?.phone || '' }}</p>
        <p>{{ user?.email || '' }}</p>
        <div class="shop-section">
          <label>店铺简介：</label>
          <p>{{ user?.shopDescription || '暂无店铺简介' }}</p>
        </div>
        <el-button type="primary" @click="editProfile">编辑资料</el-button>
      </div>
      
      <!-- 编辑资料弹窗 -->
      <el-dialog
        v-model="editDialogVisible"
        title="编辑个人资料"
        width="500px"
      >
        <el-form :model="editForm" label-width="80px">
          <el-form-item label="昵称">
            <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="editForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="editForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="头像">
            <el-upload
              class="avatar-uploader"
              :action="'#'"
              :on-preview="handleAvatarPreview"
              :on-remove="handleAvatarRemove"
              :on-change="handleAvatarChange"
              :auto-upload="false"
            >
              <img v-if="editForm.avatar" :src="editForm.avatar" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item label="店铺简介">
            <div class="shop-desc-wrapper">
              <textarea 
                v-model="editForm.shopDescription" 
                placeholder="请输入店铺简介（最多200字）"
                maxlength="200"
                rows="3"
                class="shop-textarea"
              />
            </div>
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="editDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="saveProfile">保存</el-button>
          </span>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { updateUser } from '../api/user'

const user = ref(null)
const editDialogVisible = ref(false)
const editForm = ref({
  nickname: '',
  phone: '',
  email: '',
  avatar: '',
  shopDescription: ''
})

onMounted(() => {
  // 从本地存储获取用户信息
  const userInfo = localStorage.getItem('user')
  if (userInfo) {
    user.value = JSON.parse(userInfo)
  } else {
    user.value = { id: 1, nickname: '测试用户', username: 'test', phone: '13800138000', email: 'test@example.com' }
  }
})

const editProfile = () => {
  // 打开编辑弹窗并填充表单
  if (user.value) {
    editForm.value = {
      nickname: user.value.nickname || '',
      phone: user.value.phone || '',
      email: user.value.email || '',
      avatar: user.value.avatar || '',
      shopDescription: user.value.shopDescription || ''
    }
    editDialogVisible.value = true
  }
}

const saveProfile = async () => {
  // 保存资料逻辑
  if (user.value) {
    // 更新用户信息
    user.value = {
      ...user.value,
      nickname: editForm.value.nickname,
      phone: editForm.value.phone,
      email: editForm.value.email,
      avatar: editForm.value.avatar,
      shopDescription: editForm.value.shopDescription
    }
    
    // 保存到本地存储
    localStorage.setItem('user', JSON.stringify(user.value))
    
    // 同步到后端
    try {
      await updateUser(user.value.id, {
        nickname: editForm.value.nickname,
        phone: editForm.value.phone,
        email: editForm.value.email,
        avatar: editForm.value.avatar,
        shopDescription: editForm.value.shopDescription
      })
    } catch (error) {
      console.error('更新用户信息失败', error)
    }
    
    ElMessage.success('资料更新成功')
    editDialogVisible.value = false
  }
}

const handleAvatarPreview = (file) => {
  // 预览头像
  console.log('预览头像:', file)
}

const handleAvatarRemove = (file) => {
  // 移除头像
  editForm.value.avatar = ''
}

const handleAvatarChange = (file) => {
  // 处理头像上传
  if (file.raw) {
    // 生成临时预览URL
    const reader = new FileReader()
    reader.onload = (e) => {
      editForm.value.avatar = e.target.result
    }
    reader.readAsDataURL(file.raw)
  }
}
</script>

<style scoped>
.user-center {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.user-card {
  margin-bottom: 20px;
}

.user-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  padding: 20px;
}

.published-content,
.purchased-content,
.sold-content {
  padding: 20px;
}

.published-content .el-button {
  margin-bottom: 20px;
}

.status-available {
  color: #27ae60;
  font-weight: bold;
}

.status-unavailable {
  color: #e74c3c;
  font-weight: bold;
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

/* 头像上传样式 */
.avatar-uploader {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 店铺简介样式 */
.shop-desc-wrapper {
  width: 100%;
  min-height: 100px;
}

.shop-textarea {
  width: 100%;
  min-height: 80px;
  padding: 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  resize: vertical;
  box-sizing: border-box;
}

.shop-textarea:focus {
  outline: none;
  border-color: #409EFF;
}

.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #409EFF;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-uploader-icon:hover {
  border-color: #409EFF;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
