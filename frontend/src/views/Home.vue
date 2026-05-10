<template>
  <div class="home-container">
    <div class="header">
      <div class="header-left">
        <h1>登录管理系统</h1>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <div class="user-info">
            <el-avatar :size="40" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              {{ userStore.userInfo.realName?.charAt(0) || 'U' }}
            </el-avatar>
            <span class="username">{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item disabled>
                <div class="user-detail">
                  <p><strong>用户名:</strong> {{ userStore.userInfo.username }}</p>
                  <p><strong>邮箱:</strong> {{ userStore.userInfo.email }}</p>
                </div>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <div class="content">
      <div class="welcome-card">
        <div class="welcome-icon">
          <el-icon :size="80"><SuccessFilled /></el-icon>
        </div>
        <h2>欢迎登录!</h2>
        <p class="welcome-text">您已成功登录系统</p>
        
        <div class="info-grid">
          <div class="info-item">
            <div class="info-label">用户ID</div>
            <div class="info-value">{{ userStore.userInfo.userId }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">用户名</div>
            <div class="info-value">{{ userStore.userInfo.username }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">真实姓名</div>
            <div class="info-value">{{ userStore.userInfo.realName }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">邮箱</div>
            <div class="info-value">{{ userStore.userInfo.email }}</div>
          </div>
        </div>

        <div class="features">
          <h3>系统特性</h3>
          <ul>
            <li><el-icon><Check /></el-icon> 国密SM2/SM4加密传输</li>
            <li><el-icon><Check /></el-icon> 图形验证码验证</li>
            <li><el-icon><Check /></el-icon> JWT Token认证</li>
            <li><el-icon><Check /></el-icon> 完全Docker容器化部署</li>
          </ul>
        </div>

        <div class="login-logs">
          <h3><el-icon><Monitor /></el-icon> 最近登录历史</h3>
          <div v-if="loginLogs.length > 0" class="logs-table">
            <div class="logs-header">
              <span class="log-time">登录时间</span>
              <span class="log-ip">IP地址</span>
              <span class="log-device">设备信息</span>
            </div>
            <div v-for="log in loginLogs" :key="log.id" class="log-item">
              <span class="log-time">{{ formatLoginTime(log.loginTime) }}</span>
              <span class="log-ip">{{ log.ipAddress || '-' }}</span>
              <span class="log-device" :title="log.deviceInfo">{{ log.deviceInfo ? (log.deviceInfo.length > 50 ? log.deviceInfo.substring(0, 50) + '...' : log.deviceInfo) : '-' }}</span>
            </div>
          </div>
          <div v-else class="no-logs">
            <p>暂无登录记录</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, SwitchButton, SuccessFilled, Check, Monitor } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()

const loginLogs = ref([])

const formatLoginTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const fetchLoginLogs = async () => {
  try {
    const res = await request.get('/user/login-logs')
    loginLogs.value = res.data || []
  } catch (error) {
    console.error('获取登录日志失败:', error)
  }
}

onMounted(() => {
  fetchLoginLogs()
})

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })

      await request.post('/auth/logout')
      userStore.clearAuth()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch (error) {
      if (error !== 'cancel') {
        console.error('退出登录失败:', error)
      }
    }
  }
}
</script>

<style scoped>
.home-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.header {
  height: 70px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
}

.header-left h1 {
  font-size: 22px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s;
}

.user-info:hover {
  background: #f5f7fa;
}

.username {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.user-detail {
  padding: 8px;
  min-width: 200px;
}

.user-detail p {
  margin: 6px 0;
  font-size: 14px;
  color: #666;
}

.content {
  padding: 40px;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.welcome-card {
  width: 100%;
  max-width: 800px;
  background: #fff;
  border-radius: 20px;
  padding: 60px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.welcome-icon {
  color: #67c23a;
  margin-bottom: 20px;
}

.welcome-card h2 {
  font-size: 32px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.welcome-text {
  font-size: 16px;
  color: #999;
  margin-bottom: 40px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  margin-bottom: 40px;
}

.info-item {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  padding: 20px;
  border-radius: 12px;
  text-align: left;
}

.info-label {
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.features {
  margin-top: 40px;
  padding-top: 40px;
  border-top: 1px solid #eee;
}

.features h3 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
}

.features ul {
  list-style: none;
  padding: 0;
  text-align: left;
  max-width: 400px;
  margin: 0 auto;
}

.features li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  font-size: 15px;
  color: #666;
}

.features li .el-icon {
  color: #67c23a;
  font-size: 18px;
}

.login-logs {
  margin-top: 40px;
  padding-top: 40px;
  border-top: 1px solid #eee;
}

.login-logs h3 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-logs h3 .el-icon {
  color: #667eea;
}

.logs-table {
  background: #f5f7fa;
  border-radius: 12px;
  overflow: hidden;
}

.logs-header {
  display: grid;
  grid-template-columns: 180px 150px 1fr;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 16px 20px;
  font-weight: 600;
  font-size: 14px;
  color: #fff;
}

.log-item {
  display: grid;
  grid-template-columns: 180px 150px 1fr;
  padding: 14px 20px;
  border-bottom: 1px solid #e8ecf1;
  font-size: 13px;
  color: #666;
  transition: background 0.2s;
}

.log-item:last-child {
  border-bottom: none;
}

.log-item:hover {
  background: #eef2f7;
}

.log-time {
  color: #333;
  font-weight: 500;
}

.log-ip {
  font-family: 'Courier New', monospace;
}

.log-device {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.no-logs {
  padding: 40px;
  text-align: center;
  color: #999;
  background: #f5f7fa;
  border-radius: 12px;
}

.no-logs p {
  margin: 0;
  font-size: 14px;
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .welcome-card {
    padding: 40px 24px;
  }
  
  .content {
    padding: 20px;
  }
  
  .logs-header,
  .log-item {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  
  .log-device {
    max-width: 100%;
  }
}
</style>
