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

        <div class="login-history">
          <h3><el-icon><Clock /></el-icon> 最近登录记录</h3>
          <div class="history-list">
            <div v-for="(log, index) in loginLogs" :key="log.id" class="history-item">
              <div class="history-index">{{ index + 1 }}</div>
              <div class="history-content">
                <div class="history-time">{{ formatTime(log.loginTime) }}</div>
                <div class="history-detail">
                  <span class="history-ip">
                    <el-icon><Location /></el-icon> {{ log.ipAddress }}
                  </span>
                  <span class="history-device" :title="log.deviceInfo">
                    <el-icon><Monitor /></el-icon> {{ parseDeviceInfo(log.deviceInfo) }}
                  </span>
                </div>
              </div>
            </div>
            <div v-if="loginLogs.length === 0" class="empty-history">
              暂无登录记录
            </div>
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
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, SwitchButton, SuccessFilled, Check, Clock, Location, Monitor } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()
const loginLogs = ref([])

const fetchLoginLogs = async () => {
  try {
    const res = await request.get('/user/login-logs', { params: { limit: 10 } })
    if (res.code === 200) {
      loginLogs.value = res.data
    }
  } catch (error) {
    console.error('获取登录日志失败:', error)
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const parseDeviceInfo = (userAgent) => {
  if (!userAgent) return '未知设备'

  let device = ''

  if (userAgent.includes('Windows')) {
    device = 'Windows'
  } else if (userAgent.includes('Mac')) {
    device = 'Mac OS'
  } else if (userAgent.includes('Linux')) {
    device = 'Linux'
  } else if (userAgent.includes('Android')) {
    device = 'Android'
  } else if (userAgent.includes('iPhone') || userAgent.includes('iPad')) {
    device = 'iOS'
  } else {
    device = '未知系统'
  }

  let browser = ''
  if (userAgent.includes('Chrome')) {
    browser = 'Chrome'
  } else if (userAgent.includes('Firefox')) {
    browser = 'Firefox'
  } else if (userAgent.includes('Safari') && !userAgent.includes('Chrome')) {
    browser = 'Safari'
  } else if (userAgent.includes('Edge')) {
    browser = 'Edge'
  } else {
    browser = '未知浏览器'
  }

  return `${device} · ${browser}`
}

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

onMounted(() => {
  fetchLoginLogs()
})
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

.login-history {
  margin-top: 40px;
  padding-top: 40px;
  border-top: 1px solid #eee;
  text-align: left;
}

.login-history h3 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.history-list {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  border-radius: 12px;
  padding: 8px;
}

.history-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 8px;
  transition: all 0.3s;
}

.history-item:last-child {
  margin-bottom: 0;
}

.history-item:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.history-index {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.history-content {
  flex: 1;
  min-width: 0;
}

.history-time {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}

.history-detail {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 13px;
  color: #666;
}

.history-ip,
.history-device {
  display: flex;
  align-items: center;
  gap: 4px;
}

.history-device {
  cursor: help;
}

.empty-history {
  text-align: center;
  padding: 40px;
  color: #999;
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

  .history-detail {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
