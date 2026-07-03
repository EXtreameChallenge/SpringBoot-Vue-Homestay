# 🏨 SpringBoot-Vue-Homestay

> 基于 Spring Boot + Vue3 的民宿酒店管理系统 | JavaEE 大作业 / 毕业设计开箱即用

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.6-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.x-4FC08D?logo=vuedotjs)](https://vuejs.org)
[![Element Plus](https://img.shields.io/badge/Element%20Plus-2.2-409EFF?logo=element)](https://element-plus.org)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql)](https://www.mysql.com)
[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

## 📸 项目截图

> （运行后替换为真实截图，截图是 GitHub 上最有效的"流量密码"）

| 登录页 | 控制台 |
|--------|--------|
| ![login](screenshots/login.png) | ![dashboard](screenshots/dashboard.png) |

| 订单管理 | 营业日报 |
|----------|----------|
| ![order](screenshots/order.png) | ![report](screenshots/report.png) |

## 🎯 为什么这个项目适合你

如果你是 **JavaEE 大作业 / 毕业设计** 选手，这个项目解决了三个痛点：

| 痛点 | 本项目如何解决 |
|------|---------------|
| 😰 技术点凑不够 | Spring Boot + Spring MVC + MyBatis-Plus + Vue3 + Element Plus + **Thymeleaf**，6 个全部覆盖 |
| 😰 跑起来没数据 | 一条 SQL 导入 15 个客户 + 15 间房 + 33 条订单，立刻看到效果 |
| 😰 代码一团糟 | 统一代码风格，注释完整，Bug 已修复，结构清晰可直接答辩 |

## ✅ 考核要求全覆盖

| 考核技术点 | 本项目实现 | 说明 |
|-----------|-----------|------|
| Spring Boot | ✅ 2.7.6 | 后端基础框架 |
| Spring MVC | ✅ RESTful API | Controller + Service + Mapper 三层架构 |
| MyBatis-Plus | ✅ 3.5.2 | 持久层，Lambda 查询 + 分页 |
| Vue.js | ✅ Vue 3 + Composition API | 前端框架 |
| Element Plus | ✅ 2.2.x | UI 组件库（表单 / 表格 / 弹窗 / 菜单） |
| **Thymeleaf** | ✅ 营业日报页面 | **服务端渲染可打印报表**（很多人缺这个） |

## 🚀 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.7.6 | 基础框架 |
| MyBatis-Plus | 3.5.2 | ORM + 分页 |
| MySQL | 8.0 | 数据库 |
| Sa-Token | 1.34 | RBAC 权限认证 |
| AOP | — | 操作日志自动记录 |
| Thymeleaf | — | 营业日报 SSR 渲染 |
| Lombok | 1.18.30 | 简化代码 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.x | 前端框架 |
| Element Plus | 2.2 | UI 组件库 |
| Vue Router | 4.x | 动态路由 + 菜单权限 |
| Vuex | 4.x | 状态管理 |
| ECharts | 5.4 | 数据可视化 |
| Axios | 1.x | HTTP 请求 |
| TypeScript | 4.5 | 类型安全 |

## 📦 功能模块

```
📊 控制台           — 今日运营概览 + 房间状态饼图
🏨 酒店管理
   ├── 📋 订单管理  — 新增 / 编辑 / 删除 / 确认入住 / 退房 / 收款
   ├── 🏠 房间管理  — 新增 / 编辑 / 删除 / 搜索 / 图片上传
   └── 👥 客户管理  — 新增 / 编辑 / 删除 / 搜索
⚙️ 系统管理
   ├── 👤 用户管理  — 新增 / 编辑 / 删除 / 角色筛选
   ├── 🛡️ 角色管理  — 角色定义 + 菜单权限树
   ├── 📑 菜单管理  — 动态菜单 CRUD
   ├── 📝 日志管理  — 操作日志查看 / 批量清理
   └── 📄 营业日报  — Thymeleaf 渲染，支持浏览器打印
💰 财务统计         — 月度收入 + 周收入柱状图
```

## ⚡ 5 分钟跑起来

### 前端条件

- JDK 17+
- Maven 3.8+
- MySQL 8.0
- Node.js 16+

### 1. 导入数据库

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS homestay DEFAULT CHARSET utf8mb4;
USE homestay;

-- 导入初始化脚本（项目根目录）
source demo_data.sql;
```

### 2. 修改后端配置

编辑 `homestayback/src/main/resources/application.yml`，修改数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/homestay
    username: root
    password: 你的MySQL密码
```

### 3. 启动后端

```bash
cd homestayback
mvn spring-boot:run
```

### 4. 启动前端

```bash
cd homestayfront
npm install
npm run serve
```

### 5. 访问系统

打开浏览器访问 `http://localhost:8080`

| 角色 | 账号 | 密码 |
|------|------|------|
| 超级管理员 | admin | 123456 |
| 服务员 | worker | 123456 |

## 📁 项目结构

```
SpringBoot-Vue-Homestay/
├── homestayback/               # Spring Boot 后端
│   └── src/main/java/com/homestay/
│       ├── config/             # 配置（AOP / Sa-Token / MyBatis / CORS）
│       ├── controller/         # 控制器
│       ├── entity/             # 实体类
│       ├── mapper/             # MyBatis-Plus Mapper
│       ├── service/            # 业务逻辑
│       └── utils/              # 工具类
├── homestayfront/              # Vue3 前端
│   └── src/
│       ├── views/              # 页面组件
│       │   ├── h/              # 酒店管理（订单 / 房间 / 客户）
│       │   ├── sys/            # 系统管理（用户 / 角色 / 菜单 / 日志）
│       │   └── error/          # 404
│       ├── layout/             # 布局组件（侧边栏 / 顶栏 / 标签页）
│       ├── router/             # 动态路由
│       ├── store/              # Vuex 状态管理
│       └── utils/              # 工具方法
├── demo_data.sql               # 演示数据（15客户 + 15房间 + 33订单）
├── fix_passwords.sql           # 密码修复脚本
└── role_refactor.sql           # 角色体系重构脚本
```

## 🌟 Star 历史

如果这个项目帮到了你的大作业，点个 Star ⭐ 支持一下吧。

---

> **提示**：本项目已修复 10+ 个已知 Bug，代码结构经过优化，可直接用于课程答辩。
> 如需定制功能或有问题，欢迎提 Issue。
