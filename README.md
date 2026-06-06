# Gym Management System

一个基于 Spring Boot、Vue 3 和 MySQL 的健身俱乐部管理系统，采用前后端分离架构实现。系统面向管理员和会员两类角色，覆盖会员管理、课程预约、商品购买、购物车结算、会员卡余额流水和健身百科等业务场景。

## 技术栈

- 后端：Java 8、Spring Boot 2.7、MyBatis-Plus、JWT、MySQL
- 前端：Vue 3、Vite、Axios
- 数据库：MySQL 8.0
- 构建工具：Maven、npm

## 核心功能

- 登录认证：基于 JWT 的登录认证、角色识别和接口权限控制。
- 管理员端：会员、会员卡、教练、课程、课程类型、商品、健身百科等基础数据管理。
- 会员端：个人中心、课程预约、商品浏览、购物车结算、订单记录和会员卡余额查询。
- 余额流水：支持会员卡充值、课程预约扣费、商品购买扣费和余额变动记录。
- 课程管理：支持课程排期、容量控制、上下架管理和同一教练时间段冲突检测。
- 商品交易：支持商品库存维护、购物车结算和订单生成。
- 文件资源：支持商品图片、百科封面等上传资源的访问配置。

## 项目亮点

- 完整实现管理员端和会员端双角色业务闭环，不只是单页面展示。
- 使用 JWT 拦截器和角色注解控制接口权限，保证管理员和会员操作边界清晰。
- 设计会员卡余额流水机制，便于追踪充值、消费和扣款来源。
- 在课程排期中加入时间区间重叠判断，避免同一教练重复排课。
- 使用统一响应结构和全局异常处理，降低前后端联调成本。

## 目录结构

```text
.
├── backend/              # Spring Boot 后端服务
│   ├── src/main/java/    # Controller、Service、Mapper、Entity、DTO 等
│   ├── src/main/resources/application.yml
│   └── pom.xml
├── frontend/             # Vue 3 前端项目
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── vite.config.js
├── database/             # 数据库建表和迁移脚本
│   ├── schema.sql
│   └── migration_v2.sql
└── README.md
```

## 本地运行

### 1. 初始化数据库

创建数据库：

```sql
CREATE DATABASE gym_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

依次执行：

```text
database/schema.sql
database/migration_v2.sql
```

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端默认地址：

```text
http://localhost:8080/api
```

可通过环境变量覆盖本地配置：

```text
DB_HOST=localhost
DB_PORT=3306
DB_NAME=gym_management
DB_USERNAME=root
DB_PASSWORD=your_password
JWT_SECRET=your_jwt_secret
JWT_EXPIRE_HOURS=12
APP_UPLOAD_DIR=uploads
```

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认地址：

```text
http://localhost:5173
```

## 部署与安全说明

- 不要提交 `.env`、本地数据库密码、JWT 密钥、上传文件、日志和构建产物。
- 生产环境建议使用独立的 `JWT_SECRET`，并将上传目录放在服务端可控路径。
- GitHub 仓库建议补充项目截图、在线演示地址和测试账号，便于简历投递时快速展示。

