# 🎮 GameMarket - 游戏道具交易平台

一个基于 **Spring Boot 3 + Vue 3** 的全栈游戏道具交易平台，提供安全便捷的游戏虚拟物品买卖服务。

## ✨ 功能特性

### 用户功能
- 👤 用户注册/登录（JWT Token 认证）
- 💰 账户余额充值
- 🔐 密码修改
- 📧 消息通知系统

### 道具交易
- 🎁 道具发布与管理
- 📷 **图片上传功能**
- 🛒 购物车功能
- 📦 订单管理（买家/卖家视角）
- 💳 **多种支付方式**（余额/支付宝/微信模拟）

### 商城功能
- 🔍 道具搜索与筛选
- 📂 分类浏览
- 🔥 热门道具推荐
- ⭐ **用户评价系统**

### 管理后台
- 📊 **数据统计报表**
- 👥 用户管理
- 🎮 道具管理
- 📑 分类管理
- 📢 系统公告

## 🛠️ 技术栈

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.1 | 核心框架 |
| MyBatis-Plus | 3.5.5 | ORM框架 |
| MySQL | 8.0+ | 数据库 |
| Redis | 7.0+ | 缓存 |
| JWT | 0.12.3 | 身份认证 |
| Hutool | 5.8.24 | 工具类库 |
| Druid | 1.2.20 | 数据库连接池 |

### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 3.4 | 前端框架 |
| Vue Router | 4.2 | 路由管理 |
| Pinia | 2.1 | 状态管理 |
| Element Plus | 2.4 | UI组件库 |
| Axios | 1.6 | HTTP客户端 |
| Vite | 5.0 | 构建工具 |
| Sass | 1.69 | CSS预处理器 |

## 📁 项目结构

```
prj/
├── backend/                          # 后端项目
│   ├── pom.xml                       # Maven配置
│   ├── sql/
│   │   └── init.sql                  # 数据库初始化脚本
│   └── src/main/
│       ├── java/com/gamemarket/
│       │   ├── GameMarketApplication.java
│       │   ├── common/               # 通用类
│       │   ├── config/               # 配置类
│       │   ├── controller/           # 控制器层
│       │   │   ├── UserController.java
│       │   │   ├── GameItemController.java
│       │   │   ├── OrderController.java
│       │   │   ├── CartController.java
│       │   │   ├── CategoryController.java
│       │   │   ├── FileController.java      # 文件上传
│       │   │   ├── PaymentController.java   # 支付
│       │   │   ├── MessageController.java   # 消息
│       │   │   ├── ReviewController.java    # 评价
│       │   │   ├── StatisticsController.java # 统计
│       │   │   └── AdminController.java     # 管理后台
│       │   ├── dto/                  # 数据传输对象
│       │   ├── entity/               # 实体类
│       │   │   ├── User.java
│       │   │   ├── GameItem.java
│       │   │   ├── Order.java
│       │   │   ├── Cart.java
│       │   │   ├── Category.java
│       │   │   ├── Message.java      # 消息通知
│       │   │   ├── Review.java       # 用户评价
│       │   │   └── PaymentRecord.java # 支付记录
│       │   ├── interceptor/
│       │   ├── mapper/
│       │   ├── service/
│       │   └── util/
│       └── resources/
│           └── application.yml
│
├── frontend/                         # 前端项目
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── api/
│       ├── components/
│       ├── router/
│       ├── stores/
│       ├── styles/
│       └── views/
│           ├── Home.vue
│           ├── Login.vue
│           ├── Register.vue
│           ├── Items.vue
│           ├── ItemDetail.vue
│           ├── Cart.vue
│           ├── Orders.vue
│           ├── Profile.vue
│           ├── Publish.vue
│           ├── MyItems.vue
│           ├── Messages.vue          # 消息通知
│           ├── Reviews.vue           # 评价管理
│           ├── Dashboard.vue         # 数据中心
│           ├── Pay.vue               # 支付页面
│           └── Admin.vue             # 管理后台
│
└── README.md
```

## 🚀 快速开始

### 环境要求

- **JDK** 17+
- **Maven** 3.8+
- **Node.js** 18+
- **MySQL** 8.0+
- **Redis** 7.0+

### 1. 数据库初始化

```bash
# 登录MySQL并执行初始化脚本
mysql -u root -p < backend/sql/init.sql
```

### 2. 修改配置

编辑 `backend/src/main/resources/application.yml`，配置数据库和Redis连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/game_market
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端将在 `http://localhost:8080` 启动，API基础路径为 `/api`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端将在 `http://localhost:3000` 启动

## 📡 API 接口

### 用户模块 `/api/user`
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /register | 用户注册 |
| POST | /login | 用户登录 |
| GET | /info | 获取用户信息 |
| PUT | /info | 更新用户信息 |
| POST | /recharge | 充值余额 |
| POST | /password | 修改密码 |

### 文件上传 `/api/file`
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /upload | 上传图片 |
| POST | /upload/batch | 批量上传 |
| GET | /image/{path} | 获取图片 |

### 支付模块 `/api/payment`
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /balance/{orderId} | 余额支付 |
| POST | /alipay/{orderId} | 支付宝支付 |
| POST | /wechat/{orderId} | 微信支付 |
| POST | /mock/{paymentNo}/success | 模拟支付成功 |
| GET | /status/{paymentNo} | 查询支付状态 |

### 消息模块 `/api/message`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /list | 获取消息列表 |
| GET | /unread-count | 未读消息数量 |
| POST | /read/{id} | 标记已读 |
| POST | /read-all | 全部已读 |

### 评价模块 `/api/review`
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /create | 创建评价 |
| POST | /reply/{id} | 回复评价 |
| GET | /item/{itemId} | 道具评价列表 |
| GET | /seller/{sellerId} | 卖家评价列表 |
| GET | /my | 我的评价 |
| GET | /received | 收到的评价 |

### 统计模块 `/api/statistics`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /overview | 平台概览 |
| GET | /sales-trend | 销售趋势 |
| GET | /hot-games | 热门游戏 |
| GET | /hot-items | 热门道具 |
| GET | /top-sellers | 卖家排行 |
| GET | /seller | 卖家统计 |

### 管理后台 `/api/admin`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /users | 用户列表 |
| POST | /users/{id}/disable | 禁用用户 |
| POST | /users/{id}/enable | 启用用户 |
| GET | /items | 道具列表 |
| POST | /items/{id}/off-shelf | 强制下架 |
| DELETE | /items/{id} | 删除道具 |
| POST | /categories | 添加分类 |
| PUT | /categories/{id} | 更新分类 |
| DELETE | /categories/{id} | 删除分类 |
| POST | /broadcast | 发送公告 |

## 🔐 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 测试用户 | testuser | 123456 |
| 卖家 | seller01 | 123456 |

## 📸 界面预览

项目采用赛博朋克风格设计，主要特点：
- 🌙 深色主题
- 🎨 霓虹渐变色彩
- ✨ 发光效果和动画
- 🔤 科幻风格字体（Orbitron）

## 🆕 V2.0 新增功能

1. **📷 文件上传**
   - 支持图片上传（jpg、png、gif、webp）
   - 按日期分目录存储
   - 自动生成访问URL

2. **💳 模拟支付**
   - 支持余额支付
   - 模拟支付宝/微信支付流程
   - 支付状态查询

3. **📬 消息通知**
   - 系统通知
   - 订单消息
   - 交易消息
   - 评价消息
   - 未读消息提醒

4. **⭐ 用户评价**
   - 订单完成后评价
   - 1-5星评分
   - 图片评价
   - 卖家回复

5. **🛡️ 管理后台**
   - 用户管理（禁用/启用）
   - 道具管理（强制下架/删除）
   - 分类管理
   - 系统公告广播

6. **📊 数据统计**
   - 平台数据概览
   - 销售趋势图
   - 热门游戏/道具排行
   - 卖家排行榜
   - 卖家个人数据统计

## 📄 许可证

本项目仅供学习交流使用，请勿用于商业用途。

---

Made with ❤️ by GameMarket Team
