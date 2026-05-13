

# AI 健康管理系统

一个前后端分离的健康管理系统，后端采用 Spring Boot 框架，前端使用 Vue.js + Element UI 构建。系统提供用户管理、角色管理、运动信息管理、身体数据记录等功能，并集成了 AI 智能问答功能。

## 技术栈

### 后端
- Spring Boot 2.x
- MyBatis Plus
- Redis
- JWT 认证
- WebSocket
- MySQL

### 前端
- Vue.js
- Element UI
- Vuex
- Vue Router

## 功能特性

- 用户登录注册（含微信登录）
- 用户管理与角色权限控制
- 菜单动态路由
- 运动信息管理
- 身体健康数据记录与分析
- AI 智能健康问答（WebSocket 实时对话）
- 身体数据趋势追踪

## 快速开始

### 后端启动

```bash
cd health-backend

# 配置数据库和 Redis 连接（在 src/main/resources/application.yml 中）

# 启动应用
mvn spring-boot:run
```

后端默认运行在 http://localhost:8080

### 前端启动

```bash
cd health-frontend

# 安装依赖
npm install 或 yarn

# 开发模式
npm run dev

# 构建生产版本
npm run build
```

前端默认运行在 http://localhost:9527

## 项目结构

```
├── health-backend/          # 后端服务
│   └── src/main/java/com/whj/health/
│       ├── config/        # 配置类
│       ├── controller/   # 控制器
│       ├── entity/       # 实体类
│       ├── mapper/      # 数据访问层
│       ├── service/    # 业务逻辑
│       └── websocket/   # WebSocket 配置
│
└── health-frontend/       # 前端应用
    └── src/
        ├── api/         # API 接口
        ├── components/  # 公共组件
        ├── layout/      # 布局组件
        ├── router/      # 路由配置
        ├── store/       # 状态管理
        ├── utils/       # 工具函数
        └── views/       # 页面视图
```

## API 文档

### 用户接口
- `POST /user/login` - 用户登录
- `POST /user/register` - 用户注册
- `GET /user/info` - 获取用户信息
- `POST /user/logout` - 用户登出

### 运动信息
- `GET /sport/getAllSportInfo` - 获取所有运动信息
- `GET /sport/getSportList` - 分页获取运动列表
- `POST /sport/add` - 添加运动信息

### 身体健康
- `POST /user/BodyInformation` - 上传身体数据
- `GET /user/getBodyNotes/{id}` - 获取身体记录

### AI 问答
通过 WebSocket 连接 `/ws/chat` 进行实时 AI 健康问答

## 许可证

MIT License
