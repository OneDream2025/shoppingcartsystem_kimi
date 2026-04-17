# 电商购物车系统 API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **Content-Type**: `application/json`
- **响应格式**: 统一返回JSON格式

### 通用响应结构

```json
{
  "code": 200,        // 状态码，200表示成功
  "message": "success", // 提示信息
  "data": {}          // 业务数据
}
```

### 错误码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 500 | 服务器内部错误 |

---

## 一、商品管理模块

### 1.1 获取商品列表

**接口地址**: `GET /product/list`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| keyword | string | 否 | 搜索关键词（商品名称） |
| categoryId | long | 否 | 分类ID |
| current | long | 否 | 当前页码，默认1 |
| size | long | 否 | 每页数量，默认12 |

**响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "current": 1,
    "size": 12,
    "total": 100,
    "pages": 9,
    "records": [
      {
        "id": 1,
        "name": "iPhone 15 Pro Max",
        "description": "苹果最新旗舰手机",
        "mainImage": "https://example.com/iphone15.jpg",
        "images": ["https://example.com/iphone15-1.jpg"],
        "categoryId": 2,
        "categoryName": "手机通讯",
        "price": 9999.00,
        "originalPrice": 10999.00,
        "stock": 100,
        "sales": 50,
        "specifications": [
          {
            "name": "颜色",
            "options": ["原色钛金属", "蓝色钛金属"]
          }
        ],
        "status": 1
      }
    ]
  }
}
```

### 1.2 获取商品详情

**接口地址**: `GET /product/detail/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 商品ID |

**响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "iPhone 15 Pro Max",
    "description": "苹果最新旗舰手机，钛金属设计，A17 Pro芯片",
    "mainImage": "https://example.com/iphone15.jpg",
    "images": ["https://example.com/iphone15-1.jpg", "https://example.com/iphone15-2.jpg"],
    "categoryId": 2,
    "price": 9999.00,
    "originalPrice": 10999.00,
    "stock": 100,
    "sales": 50,
    "specifications": [
      {
        "name": "颜色",
        "options": ["原色钛金属", "蓝色钛金属", "白色钛金属", "黑色钛金属"]
      },
      {
        "name": "存储容量",
        "options": ["256GB", "512GB", "1TB"]
      }
    ],
    "status": 1
  }
}
```

### 1.3 按分类获取商品

**接口地址**: `GET /product/category/{categoryId}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| categoryId | long | 是 | 分类ID |

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| current | long | 否 | 当前页码，默认1 |
| size | long | 否 | 每页数量，默认12 |

---

## 二、商品分类模块

### 2.1 获取分类树

**接口地址**: `GET /category/tree`

**响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "数码家电",
      "parentId": 0,
      "level": 1,
      "children": [
        {
          "id": 2,
          "name": "手机通讯",
          "parentId": 1,
          "level": 2,
          "children": []
        }
      ]
    }
  ]
}
```

### 2.2 按层级获取分类

**接口地址**: `GET /category/level/{level}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| level | int | 是 | 分类层级：1-一级，2-二级，3-三级 |

### 2.3 获取子分类

**接口地址**: `GET /category/children/{parentId}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| parentId | long | 是 | 父分类ID |

---

## 三、购物车模块

### 3.1 获取购物车列表

**接口地址**: `GET /cart/list`

**响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "cartItems": [
      {
        "id": 1,
        "productId": 1,
        "productName": "iPhone 15 Pro Max",
        "productImage": "https://example.com/iphone15.jpg",
        "productPrice": 9999.00,
        "quantity": 1,
        "selected": 1,
        "specifications": {
          "颜色": "原色钛金属",
          "存储容量": "256GB"
        },
        "stock": 100,
        "totalPrice": 9999.00
      }
    ],
    "totalCount": 1,
    "selectedCount": 1,
    "totalAmount": 9999.00,
    "allSelected": true
  }
}
```

### 3.2 添加商品到购物车

**接口地址**: `POST /cart/add`

**请求体**:

```json
{
  "productId": 1,
  "quantity": 1,
  "specifications": {
    "颜色": "原色钛金属",
    "存储容量": "256GB"
  }
}
```

**字段说明**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| productId | long | 是 | 商品ID |
| quantity | int | 是 | 数量，至少为1 |
| specifications | object | 否 | 选择的规格，键值对形式 |

### 3.3 修改购物车商品数量

**接口地址**: `PUT /cart/update`

**请求体**:

```json
{
  "cartId": 1,
  "quantity": 2
}
```

### 3.4 删除购物车商品

**接口地址**: `DELETE /cart/delete/{cartId}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cartId | long | 是 | 购物车ID |

### 3.5 更新商品选中状态

**接口地址**: `PUT /cart/select`

**请求体**:

```json
{
  "cartId": 1,
  "selected": 1
}
```

### 3.6 全选/取消全选

**接口地址**: `PUT /cart/selectAll`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| selected | int | 是 | 1-全选，0-取消全选 |

---

## 四、订单模块

### 4.1 创建订单

**接口地址**: `POST /order/create`

**请求体**:

```json
{
  "addressId": 1,
  "payType": 1,
  "remark": "请尽快发货"
}
```

**字段说明**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| addressId | long | 是 | 收货地址ID |
| payType | int | 否 | 支付方式：1-支付宝，2-微信，3-银行卡 |
| remark | string | 否 | 订单备注 |

**响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": "20240417123456789012345678"
}
```

### 4.2 支付订单

**接口地址**: `POST /order/pay`

**请求体**:

```json
{
  "orderNo": "20240417123456789012345678",
  "payType": 1
}
```

### 4.3 取消订单

**接口地址**: `POST /order/cancel/{orderNo}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | string | 是 | 订单编号 |

**请求体**:

```json
{
  "reason": "不想要了"
}
```

### 4.4 获取订单列表

**接口地址**: `GET /order/list`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | int | 否 | 订单状态筛选 |
| current | long | 否 | 当前页码，默认1 |
| size | long | 否 | 每页数量，默认10 |

**订单状态说明**:

| 状态码 | 说明 |
|--------|------|
| 0 | 待支付 |
| 1 | 已支付 |
| 2 | 待发货 |
| 3 | 已发货 |
| 4 | 已完成 |
| 5 | 已取消 |

**响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "current": 1,
    "size": 10,
    "total": 20,
    "pages": 2,
    "records": [
      {
        "id": 1,
        "orderNo": "20240417123456789012345678",
        "totalAmount": 9999.00,
        "payAmount": 9999.00,
        "discountAmount": 0.00,
        "freightAmount": 0.00,
        "status": 0,
        "statusText": "待支付",
        "payType": null,
        "payTypeText": null,
        "payTime": null,
        "createTime": "2024-04-17 10:00:00",
        "receiverName": "张三",
        "receiverPhone": "13800138000",
        "receiverAddress": "广东省深圳市南山区科技园",
        "remark": "",
        "items": [
          {
            "id": 1,
            "productId": 1,
            "productName": "iPhone 15 Pro Max",
            "productImage": "https://example.com/iphone15.jpg",
            "productPrice": 9999.00,
            "quantity": 1,
            "totalAmount": 9999.00,
            "specifications": {
              "颜色": "原色钛金属"
            }
          }
        ]
      }
    ]
  }
}
```

### 4.5 获取订单详情

**接口地址**: `GET /order/detail/{orderNo}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | string | 是 | 订单编号 |

---

## 五、收货地址模块

### 5.1 获取地址列表

**接口地址**: `GET /address/list`

**响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "receiverName": "张三",
      "receiverPhone": "13800138000",
      "province": "广东省",
      "city": "深圳市",
      "district": "南山区",
      "detailAddress": "科技园南区XX栋XX室",
      "zipCode": "518000",
      "isDefault": 1,
      "fullAddress": "广东省深圳市南山区科技园南区XX栋XX室"
    }
  ]
}
```

### 5.2 获取地址详情

**接口地址**: `GET /address/detail/{addressId}`

### 5.3 获取默认地址

**接口地址**: `GET /address/default`

### 5.4 添加收货地址

**接口地址**: `POST /address/add`

**请求体**:

```json
{
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "province": "广东省",
  "city": "深圳市",
  "district": "南山区",
  "detailAddress": "科技园南区XX栋XX室",
  "zipCode": "518000",
  "isDefault": 1
}
```

### 5.5 修改收货地址

**接口地址**: `PUT /address/update`

**请求体**:

```json
{
  "id": 1,
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "province": "广东省",
  "city": "深圳市",
  "district": "南山区",
  "detailAddress": "科技园南区XX栋XX室",
  "zipCode": "518000",
  "isDefault": 1
}
```

### 5.6 删除收货地址

**接口地址**: `DELETE /address/delete/{addressId}`

### 5.7 设置默认地址

**接口地址**: `PUT /address/setDefault/{addressId}`

---

## 附录：数据字典

### 订单状态

| 状态码 | 状态名称 | 说明 |
|--------|----------|------|
| 0 | 待支付 | 订单创建成功，等待支付 |
| 1 | 已支付 | 用户已完成支付 |
| 2 | 待发货 | 商家准备发货 |
| 3 | 已发货 | 商品已发出 |
| 4 | 已完成 | 订单完成 |
| 5 | 已取消 | 订单已取消 |

### 支付方式

| 支付类型 | 支付方式 |
|----------|----------|
| 1 | 支付宝 |
| 2 | 微信支付 |
| 3 | 银行卡 |

### 商品状态

| 状态码 | 状态名称 |
|--------|----------|
| 0 | 下架 |
| 1 | 上架 |
| 2 | 删除 |
