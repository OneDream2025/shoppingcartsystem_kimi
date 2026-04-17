# 电商购物车系统

一个完整的电商购物车系统，采用前后端分离架构，包含商品浏览、购物车管理、订单创建、收货地址管理等核心功能。

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.18
- **ORM**: MyBatis Plus 3.5.3.1
- **数据库**: MySQL 8.0
- **连接池**: Druid
- **其他**: Lombok、Validation

### 前端
- **框架**: Vue 3.3.4
- **路由**: Vue Router 4
- **状态管理**: Pinia
- **UI组件库**: Element Plus
- **构建工具**: Vite

## 项目结构

```
shopping-cart-system/
├── backend/                    # 后端项目
│   ├── src/main/java/com/shoppingcart/
│   │   ├── controller/         # 控制器层
│   │   ├── service/            # 业务逻辑层
│   │   ├── repository/         # 数据访问层
│   │   ├── entity/             # 实体类
│   │   ├── dto/                # 数据传输对象
│   │   ├── enums/              # 枚举类
│   │   ├── utils/              # 工具类
│   │   ├── config/             # 配置类
│   │   └── exception/          # 异常处理
│   ├── src/main/resources/
│   │   ├── db/schema.sql       # 数据库脚本
│   │   └── application.yml     # 配置文件
│   └── pom.xml                 # Maven配置
│
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── components/         # 公共组件
│   │   ├── views/              # 页面视图
│   │   ├── router/             # 路由配置
│   │   ├── store/              # 状态管理
│   │   └── utils/              # 工具函数
│   ├── package.json
│   └── vite.config.js
│
└── docs/                       # 文档
    ├── API.md                  # API接口文档
    ├── DATABASE.md             # 数据库设计文档
    ├── WORKFLOW.md             # 前后端交互流程
    └── ORDER_STATE_DIAGRAM.md  # 订单状态流转图
```

## 功能模块

### 1. 商品管理
- 商品列表分页展示（每页12个商品）
- 商品搜索（按名称、分类）
- 商品详情展示（图片、价格、库存、规格）
- 多级商品分类

### 2. 购物车管理
- 添加商品到购物车（选择规格、数量）
- 修改购物车商品数量
- 删除购物车商品
- 全选/取消全选
- 计算选中商品总价
- 购物车数据持久化

### 3. 订单管理
- 创建订单（选择收货地址、支付方式）
- 订单列表查看
- 订单详情查看
- 订单状态管理（待支付、已支付、待发货、已发货、已完成、已取消）
- 取消订单（待支付状态）
- 订单超时自动取消（30分钟）

### 4. 库存管理
- 下单时扣减库存
- 取消订单时恢复库存
- 库存不足时禁止下单
- 库存变更流水记录

### 5. 收货地址管理
- 添加收货地址
- 编辑收货地址
- 删除收货地址
- 设置默认地址

## 快速开始

### 环境要求
- JDK 1.8+
- MySQL 8.0+
- Node.js 16+
- Maven 3.6+

### 1. 数据库初始化

```sql
-- 创建数据库
CREATE DATABASE shopping_cart_system 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 执行初始化脚本
source backend/src/main/resources/db/schema.sql
```

### 2. 启动后端服务

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务默认运行在 `http://localhost:8080`

### 3. 启动前端服务

```bash
cd frontend
npm install
npm run dev
```

前端服务默认运行在 `http://localhost:3000`

### 4. 访问系统

打开浏览器访问 `http://localhost:3000`

## 核心业务规则

### 订单状态流转
```
待支付 ──支付成功──► 已支付 ──商家确认──► 待发货 ──商家发货──► 已发货 ──用户收货──► 已完成
   │
   └── 超时/取消 ───► 已取消
```

### 库存管理
- 下单时立即扣减库存
- 取消订单时恢复库存
- 库存不足禁止下单
- 所有库存变更记录流水

### 购物车规则
- 同一用户同一商品在购物车中只存在一条记录
- 重复添加时数量累加
- 数量不能超过商品库存

### 订单超时
- 订单创建后30分钟未支付自动取消
- 每分钟检查一次过期订单
- 自动取消时恢复库存

## 文档说明

- [API接口文档](docs/API.md) - 完整的RESTful API文档
- [数据库设计文档](docs/DATABASE.md) - 数据库表结构设计
- [前后端交互流程](docs/WORKFLOW.md) - 详细的数据流和业务流程
- [订单状态流转图](docs/ORDER_STATE_DIAGRAM.md) - 订单状态机说明

## 项目特点

1. **分层架构清晰**: Controller-Service-Repository三层架构
2. **DTO数据传输**: 使用DTO进行前后端数据交互
3. **雪花算法**: 订单号使用雪花算法生成，保证唯一性
4. **事务控制**: 订单操作使用数据库事务，保证数据一致性
5. **定时任务**: 自动取消过期订单
6. **模块化设计**: 前端采用模块化设计，易于维护扩展
