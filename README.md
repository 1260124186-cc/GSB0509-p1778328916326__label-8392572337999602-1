# 登录管理系统 (Login Management System)

基于 Spring Boot + Vue3 构建的登录管理系统,集成图形验证码和国密加密传输。

## 🛠 技术栈

### 前端 (Frontend)
- **框架**: Vue 3.3.4 + Vite 4.5.0
- **UI组件库**: Element Plus 2.4.2
- **状态管理**: Pinia 2.1.6
- **路由**: Vue Router 4.2.4
- **HTTP客户端**: Axios 1.5.0
- **加密**: sm-crypto 0.3.13 (国密算法)

### 后端 (Backend)
- **框架**: Spring Boot 2.7.18
- **ORM**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.0
- **加密**: Bouncy Castle 1.70 (SM2/SM4国密算法)
- **验证码**: EasyCaptcha 1.6.2
- **认证**: JWT (jjwt 0.11.5)
- **工具类**: Hutool 5.8.25

### 基础设施 (Infrastructure)
- **容器化**: Docker + Docker Compose
- **Web服务器**: Nginx (前端)
- **Java版本**: JDK 17
- **Node版本**: Node 20

---

## 🚀 启动指南 (How to Run)

### 前置要求
- Docker Desktop 已安装并启动
# 启动所有服务 (首次启动约需3-5分钟)
docker compose up --build

# 等待所有服务启动完成
# 看到以下日志表示启动成功:
# ✅ login-mysql    | ready for connections
# ✅ login-backend  | 登录系统启动成功!
# ✅ login-frontend | start worker process
```

### 停止服务

```bash
# 停止并删除容器
docker compose down

# 停止并删除容器及数据卷
docker compose down -v
```

---

## 🔗 服务地址 (Services)

| 服务 | 地址 | 说明 |
|------|------|------|
| **前端页面** | http://localhost:3000 | Vue3 登录界面 |
| **后端API** | http://localhost:8080/api | Spring Boot REST API |
| **MySQL数据库** | localhost:3307 | 数据库连接 |

### 数据库连接信息
- **Host**: localhost
- **Port**: 3307
- **Database**: login_system
- **Username**: root
- **Password**: root123456

---

## 🧪 测试账号

系统预置了3个测试账号,密码均为 `123456`:

| 用户名 | 真实姓名 | 邮箱 |
|--------|----------|------|
| **admin** | 系统管理员 | admin@example.com |
| **user001** | 张三 | zhangsan@example.com |
| **user002** | 李四 | lisi@example.com |

---

## ✨ 核心功能

### 1. 图形验证码
- 使用 EasyCaptcha 生成4位数字字母混合验证码
- 验证码存储在 Session 中
- 支持点击刷新验证码
- 验证码验证后自动失效

### 2. 国密加密传输
- **SM2 非对称加密**: 前端加密密码,后端解密
- **SM4 对称加密**: 后端加密响应数据,前端解密
- 使用 Bouncy Castle 提供的国密算法库
- 前端使用 sm-crypto JavaScript 库

### 3. JWT 认证
- 登录成功后生成 JWT Token
- Token 有效期 24 小时
- 前端自动携带 Token 访问受保护接口
- Token 存储在 LocalStorage,支持刷新页面保持登录

### 4. 现代化UI
- 渐变背景 + 毛玻璃效果
- Element Plus 组件库
- 响应式布局,支持移动端
- 流畅的交互动画

---

## 📁 项目结构

```
.
├── backend/                    # Spring Boot后端
│   ├── src/main/java/com/example/login/
│   │   ├── entity/            # 实体类
│   │   ├── dto/               # 数据传输对象
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── service/           # 业务逻辑层
│   │   ├── controller/        # 控制器层
│   │   ├── config/            # 配置类
│   │   ├── util/              # 工具类
│   │   └── common/            # 公共类
│   ├── src/main/resources/
│   │   ├── application.yml    # Spring Boot配置
│   │   └── init.sql           # 数据库初始化脚本
│   ├── pom.xml                # Maven依赖
│   └── Dockerfile             # 后端Docker配置
│
├── frontend/                   # Vue3前端
│   ├── src/
│   │   ├── views/             # 页面组件
│   │   ├── stores/            # Pinia状态管理
│   │   ├── router/            # 路由配置
│   │   ├── utils/             # 工具类
│   │   ├── App.vue            # 根组件
│   │   └── main.js            # 入口文件
│   ├── package.json           # npm依赖
│   ├── vite.config.js         # Vite配置
│   ├── nginx.conf             # Nginx配置
│   └── Dockerfile             # 前端Docker配置
│
├── docker-compose.yml          # Docker Compose配置
├── .dockerignore              # Docker忽略文件
├── .gitignore                 # Git忽略文件
└── README.md                  # 项目说明文档
```

---

## 🔧 开发指南

### 本地开发 (不使用Docker)

#### 后端开发
```bash
cd backend
mvn spring-boot:run
```

#### 前端开发
```bash
cd frontend
npm install
npm run dev
```

### 构建生产版本
```bash
# 构建Docker镜像
docker compose build

# 启动生产环境
docker compose up -d
```

---

## 🐛 常见问题

### 1. 端口被占用
如果端口冲突,可以修改 `docker-compose.yml` 中的端口映射:
```yaml
ports:
  - "3001:80"    # 前端改为3001
  - "8081:8080"  # 后端改为8081
  - "3308:3306"  # MySQL改为3308
```

### 2. 数据库连接失败
- 确保 MySQL 容器健康检查通过
- 查看日志: `docker compose logs db`
- 等待更长时间让数据库完全启动

### 3. 前端无法访问后端
- 检查 Nginx 配置中的代理设置
- 确保使用服务名 `backend` 而非 `localhost`
- 查看网络配置: `docker network inspect login-network`

### 4. 验证码不显示
- 检查浏览器控制台是否有错误
- 确认后端 `/api/auth/captcha` 接口正常
- 清除浏览器缓存重试

---

## 📄 许可证

MIT License

---

## 👥 贡献者

本项目由 AI 智能体协作完成:
- 🗄️ **数据库架构师**: 设计用户表结构、索引、初始数据
- 🔧 **后端架构师**: 设计 Spring Boot 分层架构、加密方案、API 接口
- 🎨 **Vue 架构师**: 设计前端组件结构、状态管理、加密集成
- 🔍 **代码审计师**: 确保代码质量、安全性、工程规范