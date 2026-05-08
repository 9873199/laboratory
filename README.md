# 多校区实验室设备预约系统

## 项目简介

这是一个完整的多校区实验室设备预约系统，支持学生、教师和管理员三种角色，提供设备预约、审批、签到、报修等功能。

## 技术栈

### 后端
- Spring Boot 3.x
- Spring Data JPA
- Spring Security (JWT认证)
- H2 内存数据库
- WebSocket (实时通知)
- Spring Task (定时任务)

### 前端
- Vue 3
- Element Plus
- Axios
- Vue Router
- Pinia

## 功能特性

### 用户角色
- **学生**：只能预约本校区设备，单次预约不超过4小时，每天最多预约3次
- **教师**：可跨校区预约，可审批高价值设备
- **管理员**：管理设备基础信息，查看所有预约，处理报修，解除爽约限制

### 核心功能
- 设备管理：设备归属校区/实验室，支持设置是否需要审批
- 预约管理：时间粒度30分钟，可预约未来7天
- 审批流程：教师审批，24小时超时自动驳回
- 签到功能：开始前30分钟可签到，开始后15分钟未签到算爽约
- 爽约机制：累计爽约3次禁用预约30天
- 报修系统：用户提交报修，管理员处理后设备状态变为维修中
- 实时通知：WebSocket推送通知

## 快速开始

### 后端启动

1. 进入后端目录
```bash
cd backend
```

2. 使用Maven启动项目
```bash
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

H2数据库控制台：`http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:labdb`
- User Name: `sa`
- Password: (留空)

### 前端启动

1. 进入前端目录
```bash
cd frontend
```

2. 安装依赖
```bash
npm install
```

3. 启动开发服务器
```bash
npm run dev
```

前端将在 `http://localhost:5173` 启动

## 测试账号

系统已预置以下测试账号：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 教师 | teacher | teacher123 |
| 学生 | student1 | student123 |

## 项目结构

```
laboratory/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/laboratory/
│   │       │   ├── controller/      # 控制器
│   │       │   ├── service/         # 服务层
│   │       │   ├── repository/      # 数据访问层
│   │       │   ├── entity/          # 实体类
│   │       │   ├── dto/             # 数据传输对象
│   │       │   ├── security/        # 安全配置
│   │       │   ├── config/          # 配置类
│   │       │   ├── scheduler/       # 定时任务
│   │       │   └── util/            # 工具类
│   │       └── resources/
│   │           └── application.yml
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── views/          # 页面组件
│   │   ├── layouts/        # 布局组件
│   │   ├── router/         # 路由配置
│   │   ├── stores/         # 状态管理
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── README.md
```

## API 端点

### 认证
- POST /api/auth/login - 用户登录
- POST /api/auth/register - 用户注册

### 预约
- POST /api/reservations - 创建预约
- GET /api/reservations/my - 获取我的预约
- GET /api/reservations/pending - 获取待审批预约（教师/管理员）
- POST /api/reservations/{id}/approve - 批准预约
- POST /api/reservations/{id}/reject - 拒绝预约
- POST /api/reservations/{id}/checkin - 签到
- POST /api/reservations/{id}/cancel - 取消预约

### 设备
- GET /api/devices - 获取设备列表
- GET /api/devices/lab/{labId} - 按实验室获取设备
- POST /api/devices - 创建设备（管理员）
- PUT /api/devices/{id} - 更新设备（管理员）
- PUT /api/devices/{id}/status - 更新设备状态（管理员）
- DELETE /api/devices/{id} - 删除设备（管理员）

### 校区
- GET /api/campuses - 获取校区列表
- POST /api/campuses - 创建校区（管理员）
- DELETE /api/campuses/{id} - 删除校区（管理员）

### 实验室
- GET /api/labs - 获取实验室列表
- GET /api/labs/campus/{campusId} - 按校区获取实验室
- POST /api/labs - 创建实验室（管理员）
- DELETE /api/labs/{id} - 删除实验室（管理员）

### 报修
- GET /api/repairs - 获取报修列表
- POST /api/repairs - 提交报修
- POST /api/repairs/{id}/resolve - 处理报修（管理员）

### 通知
- GET /api/notifications - 获取通知列表
- PUT /api/notifications/{id}/read - 标记为已读
- PUT /api/notifications/read-all - 全部标记为已读

## 定时任务

- **审批超时检查**：每分钟执行，自动驳回超过24小时未处理的待审批预约
- **爽约检查**：每分钟执行，检查已批准但未按时签到的预约

## License

MIT
