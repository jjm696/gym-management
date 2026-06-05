# Gym Management System

基于 Spring Boot、Vue 和 MySQL 的健身俱乐部管理系统，采用前后端分离 B/S 架构实现。系统面向管理员和会员两类角色，覆盖会员卡管理、课程预约、商品购买、购物车结算、健身百科和余额流水等业务场景。

## 技术栈

- 后端：Java 8、Spring Boot 2.7、MyBatis-Plus、MySQL
- 前端：Vue 3、Vite、Axios
- 数据库：MySQL 8.0
- 构建工具：Maven、npm

## 目录结构

```text
.
├── backend     # Spring Boot 后端项目
├── frontend    # Vue 前端项目
├── database    # 数据库建表和迁移脚本
└── README.md
```

## 主要功能

- 登录认证与角色权限控制
- 管理员端会员、会员卡、教练、课程、商品、健身百科管理
- 会员端个人中心、课程预约、商品购买、购物车结算
- 会员卡充值、余额扣减和余额流水记录
- 课程排期冲突检测、课程上下架、商品上下架和库存扣减

## 数据库初始化

1. 创建 MySQL 数据库：

```sql
CREATE DATABASE gym_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

2. 执行数据库脚本：

```text
database/schema.sql
database/migration_v2.sql
```

## 后端启动

```bash
cd backend
mvn spring-boot:run
```

后端默认地址：

```text
http://localhost:8080/api
```

后端配置支持环境变量覆盖：

```text
DB_HOST=localhost
DB_PORT=3306
DB_NAME=gym_management
DB_USERNAME=root
DB_PASSWORD=your_password
JWT_SECRET=your_jwt_secret
APP_UPLOAD_DIR=uploads
```

## 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端默认地址：

```text
http://localhost:5173
```

## 说明

本仓库仅保留项目源代码和数据库脚本，论文、答辩资料、临时文档、运行日志、上传文件、依赖目录和构建产物均未纳入版本管理。
