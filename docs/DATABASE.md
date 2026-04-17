# 电商购物车系统数据库设计文档

## 一、数据库概述

- **数据库名称**: shopping_cart_system
- **数据库类型**: MySQL 8.0
- **字符集**: utf8mb4
- **排序规则**: utf8mb4_unicode_ci

## 二、数据表清单

| 序号 | 表名 | 中文名 | 说明 |
|------|------|--------|------|
| 1 | category | 商品分类表 | 存储商品分类信息，支持多级分类 |
| 2 | product | 商品表 | 存储商品基本信息 |
| 3 | user | 用户表 | 存储用户信息 |
| 4 | address | 收货地址表 | 存储用户收货地址 |
| 5 | cart | 购物车表 | 存储购物车商品 |
| 6 | order | 订单表 | 存储订单主信息 |
| 7 | order_item | 订单商品表 | 存储订单中的商品明细 |
| 8 | stock_log | 库存流水表 | 记录库存变更历史 |

## 三、表结构详细设计

### 3.1 商品分类表 (category)

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | 否 | AUTO_INCREMENT | 主键，分类ID |
| name | VARCHAR | 100 | 否 | - | 分类名称 |
| parent_id | BIGINT | - | 是 | 0 | 父分类ID，0表示顶级分类 |
| level | INT | - | 是 | 1 | 分类层级：1-一级，2-二级，3-三级 |
| sort_order | INT | - | 是 | 0 | 排序顺序 |
| icon | VARCHAR | 255 | 是 | NULL | 分类图标URL |
| status | TINYINT | - | 是 | 1 | 状态：0-禁用，1-启用 |
| create_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- INDEX idx_parent_id (parent_id)
- INDEX idx_level (level)
- INDEX idx_status (status)

### 3.2 商品表 (product)

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | 否 | AUTO_INCREMENT | 主键，商品ID |
| name | VARCHAR | 200 | 否 | - | 商品名称 |
| description | TEXT | - | 是 | NULL | 商品描述 |
| main_image | VARCHAR | 255 | 是 | NULL | 主图URL |
| images | JSON | - | 是 | NULL | 商品图片列表，JSON数组 |
| category_id | BIGINT | - | 否 | - | 分类ID |
| price | DECIMAL | 10,2 | 否 | - | 商品价格 |
| original_price | DECIMAL | 10,2 | 是 | NULL | 原价 |
| stock | INT | - | 否 | 0 | 库存数量 |
| sales | INT | - | 是 | 0 | 销量 |
| specifications | JSON | - | 是 | NULL | 商品规格，JSON格式 |
| status | TINYINT | - | 是 | 1 | 状态：0-下架，1-上架，2-删除 |
| create_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- INDEX idx_category_id (category_id)
- INDEX idx_status (status)
- INDEX idx_name (name)
- FULLTEXT INDEX ft_name (name)

### 3.3 用户表 (user)

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | 否 | AUTO_INCREMENT | 主键，用户ID |
| username | VARCHAR | 50 | 否 | - | 用户名 |
| password | VARCHAR | 100 | 否 | - | 密码（加密存储） |
| nickname | VARCHAR | 50 | 是 | NULL | 昵称 |
| avatar | VARCHAR | 255 | 是 | NULL | 头像URL |
| phone | VARCHAR | 20 | 是 | NULL | 手机号 |
| email | VARCHAR | 100 | 是 | NULL | 邮箱 |
| status | TINYINT | - | 是 | 1 | 状态：0-禁用，1-启用 |
| create_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_username (username)
- UNIQUE KEY uk_phone (phone)
- INDEX idx_status (status)

### 3.4 收货地址表 (address)

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | 否 | AUTO_INCREMENT | 主键，地址ID |
| user_id | BIGINT | - | 否 | - | 用户ID |
| receiver_name | VARCHAR | 50 | 否 | - | 收货人姓名 |
| receiver_phone | VARCHAR | 20 | 否 | - | 收货人手机号 |
| province | VARCHAR | 50 | 否 | - | 省份 |
| city | VARCHAR | 50 | 否 | - | 城市 |
| district | VARCHAR | 50 | 否 | - | 区县 |
| detail_address | VARCHAR | 255 | 否 | - | 详细地址 |
| zip_code | VARCHAR | 10 | 是 | NULL | 邮编 |
| is_default | TINYINT | - | 是 | 0 | 是否默认：0-否，1-是 |
| create_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)
- INDEX idx_is_default (is_default)

### 3.5 购物车表 (cart)

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | 否 | AUTO_INCREMENT | 主键，购物车ID |
| user_id | BIGINT | - | 否 | - | 用户ID |
| product_id | BIGINT | - | 否 | - | 商品ID |
| quantity | INT | - | 否 | 1 | 商品数量 |
| selected | TINYINT | - | 是 | 1 | 是否选中：0-否，1-是 |
| specifications | JSON | - | 是 | NULL | 选择的规格，JSON格式 |
| create_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_user_product (user_id, product_id)
- INDEX idx_user_id (user_id)
- INDEX idx_product_id (product_id)

### 3.6 订单表 (order)

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | 否 | AUTO_INCREMENT | 主键，订单ID |
| order_no | VARCHAR | 32 | 否 | - | 订单编号（雪花算法生成） |
| user_id | BIGINT | - | 否 | - | 用户ID |
| total_amount | DECIMAL | 12,2 | 否 | - | 订单总金额 |
| pay_amount | DECIMAL | 12,2 | 否 | - | 应付金额 |
| discount_amount | DECIMAL | 12,2 | 是 | 0.00 | 优惠金额 |
| freight_amount | DECIMAL | 10,2 | 是 | 0.00 | 运费 |
| status | TINYINT | - | 否 | 0 | 订单状态 |
| pay_type | TINYINT | - | 是 | NULL | 支付方式 |
| pay_time | DATETIME | - | 是 | NULL | 支付时间 |
| delivery_time | DATETIME | - | 是 | NULL | 发货时间 |
| receive_time | DATETIME | - | 是 | NULL | 收货时间 |
| cancel_time | DATETIME | - | 是 | NULL | 取消时间 |
| cancel_reason | VARCHAR | 255 | 是 | NULL | 取消原因 |
| auto_cancel_time | DATETIME | - | 否 | - | 自动取消时间（30分钟后） |
| receiver_name | VARCHAR | 50 | 否 | - | 收货人姓名 |
| receiver_phone | VARCHAR | 20 | 否 | - | 收货人手机号 |
| receiver_address | VARCHAR | 500 | 否 | - | 收货地址（完整） |
| remark | VARCHAR | 500 | 是 | NULL | 订单备注 |
| create_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_order_no (order_no)
- INDEX idx_user_id (user_id)
- INDEX idx_status (status)
- INDEX idx_create_time (create_time)
- INDEX idx_auto_cancel_time (auto_cancel_time)

### 3.7 订单商品表 (order_item)

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | 否 | AUTO_INCREMENT | 主键，订单商品ID |
| order_id | BIGINT | - | 否 | - | 订单ID |
| order_no | VARCHAR | 32 | 否 | - | 订单编号 |
| product_id | BIGINT | - | 否 | - | 商品ID |
| product_name | VARCHAR | 200 | 否 | - | 商品名称 |
| product_image | VARCHAR | 255 | 是 | NULL | 商品图片 |
| product_price | DECIMAL | 10,2 | 否 | - | 商品单价 |
| quantity | INT | - | 否 | - | 购买数量 |
| total_amount | DECIMAL | 12,2 | 否 | - | 商品总金额 |
| specifications | JSON | - | 是 | NULL | 规格信息 |
| create_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- PRIMARY KEY (id)
- INDEX idx_order_id (order_id)
- INDEX idx_order_no (order_no)
- INDEX idx_product_id (product_id)

### 3.8 库存流水表 (stock_log)

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | 否 | AUTO_INCREMENT | 主键，流水ID |
| product_id | BIGINT | - | 否 | - | 商品ID |
| change_type | TINYINT | - | 否 | - | 变更类型 |
| change_quantity | INT | - | 否 | - | 变更数量 |
| before_stock | INT | - | 否 | - | 变更前库存 |
| after_stock | INT | - | 否 | - | 变更后库存 |
| order_no | VARCHAR | 32 | 是 | NULL | 关联订单号 |
| remark | VARCHAR | 255 | 是 | NULL | 备注 |
| create_time | DATETIME | - | 是 | CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- PRIMARY KEY (id)
- INDEX idx_product_id (product_id)
- INDEX idx_order_no (order_no)
- INDEX idx_create_time (create_time)

## 四、数据字典

### 4.1 订单状态 (order.status)

| 状态码 | 状态名称 | 说明 |
|--------|----------|------|
| 0 | 待支付 | 订单创建成功，等待支付 |
| 1 | 已支付 | 用户已完成支付 |
| 2 | 待发货 | 商家准备发货 |
| 3 | 已发货 | 商品已发出 |
| 4 | 已完成 | 订单完成 |
| 5 | 已取消 | 订单已取消 |

### 4.2 支付方式 (order.pay_type)

| 支付类型 | 支付方式 |
|----------|----------|
| 1 | 支付宝 |
| 2 | 微信支付 |
| 3 | 银行卡 |

### 4.3 库存变更类型 (stock_log.change_type)

| 类型码 | 类型名称 | 说明 |
|--------|----------|------|
| 1 | 下单扣减 | 用户下单时扣减库存 |
| 2 | 取消恢复 | 订单取消时恢复库存 |
| 3 | 手动调整 | 管理员手动调整库存 |

### 4.4 商品状态 (product.status)

| 状态码 | 状态名称 |
|--------|----------|
| 0 | 下架 |
| 1 | 上架 |
| 2 | 删除 |

### 4.5 分类层级 (category.level)

| 层级码 | 层级名称 |
|--------|----------|
| 1 | 一级分类 |
| 2 | 二级分类 |
| 3 | 三级分类 |

## 五、数据库关系图

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│   category  │       │   product   │       │    user     │
├─────────────┤       ├─────────────┤       ├─────────────┤
│ id          │◄──────│ category_id │       │ id          │◄──────┐
│ parent_id   │       │ ...         │       │ ...         │       │
│ ...         │       └─────────────┘       └─────────────┘       │
└─────────────┘                                                   │
                                                                  │
┌─────────────┐       ┌─────────────┐       ┌─────────────┐       │
│    cart     │       │    order    │       │   address   │       │
├─────────────┤       ├─────────────┤       ├─────────────┤       │
│ user_id     │──────►│ user_id     │       │ user_id     │───────┘
│ product_id  │──────►│ ...         │       │ ...         │
│ ...         │       └─────────────┘       └─────────────┘
└─────────────┘              │
                             │
                             ▼
                      ┌─────────────┐
                      │  order_item │
                      ├─────────────┤
                      │ order_id    │
                      │ order_no    │
                      │ ...         │
                      └─────────────┘

┌─────────────┐
│  stock_log  │
├─────────────┤
│ product_id  │──────► product.id
│ order_no    │──────► order.order_no
│ ...         │
└─────────────┘
```

## 六、关键业务说明

### 6.1 订单号生成规则

使用雪花算法生成唯一订单号，格式为：`yyyyMMdd` + 14位随机数字

示例：`20240417123456789012345678`

### 6.2 库存管理策略

1. **下单扣减库存**: 用户创建订单时立即扣减库存
2. **取消恢复库存**: 订单取消时自动恢复库存
3. **库存不足处理**: 下单时检查库存，不足则返回错误
4. **库存流水记录**: 所有库存变更都记录到stock_log表

### 6.3 订单自动取消

- 订单创建后30分钟未支付自动取消
- 通过定时任务每分钟检查一次过期订单
- 自动取消时恢复商品库存

### 6.4 购物车合并策略

- 同一用户同一商品在购物车中只存在一条记录
- 重复添加时数量累加
- 数量不能超过商品库存
