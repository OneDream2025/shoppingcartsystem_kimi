-- 电商购物车系统数据库设计
-- 数据库: shopping_cart_system

-- 创建数据库
CREATE DATABASE IF NOT EXISTS shopping_cart_system 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE shopping_cart_system;

-- ============================================
-- 1. 商品分类表 (支持多级分类)
-- ============================================
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    `level` INT DEFAULT 1 COMMENT '分类层级：1-一级，2-二级，3-三级',
    `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '分类图标URL',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_level` (`level`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- ============================================
-- 2. 商品表
-- ============================================
CREATE TABLE `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `description` TEXT COMMENT '商品描述',
    `main_image` VARCHAR(255) DEFAULT NULL COMMENT '主图URL',
    `images` JSON COMMENT '商品图片列表，JSON数组',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `price` DECIMAL(10, 2) NOT NULL COMMENT '商品价格',
    `original_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '原价',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    `sales` INT DEFAULT 0 COMMENT '销量',
    `specifications` JSON COMMENT '商品规格，JSON格式',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架，2-删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_name` (`name`),
    FULLTEXT KEY `ft_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- ============================================
-- 3. 用户表
-- ============================================
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 4. 收货地址表
-- ============================================
CREATE TABLE `address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人手机号',
    `province` VARCHAR(50) NOT NULL COMMENT '省份',
    `city` VARCHAR(50) NOT NULL COMMENT '城市',
    `district` VARCHAR(50) NOT NULL COMMENT '区县',
    `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `zip_code` VARCHAR(10) DEFAULT NULL COMMENT '邮编',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认：0-否，1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_default` (`is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';

-- ============================================
-- 5. 购物车表
-- ============================================
CREATE TABLE `cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '商品数量',
    `selected` TINYINT DEFAULT 1 COMMENT '是否选中：0-否，1-是',
    `specifications` JSON COMMENT '选择的规格，JSON格式',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- ============================================
-- 6. 订单表
-- ============================================
CREATE TABLE `order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号（雪花算法生成）',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `total_amount` DECIMAL(12, 2) NOT NULL COMMENT '订单总金额',
    `pay_amount` DECIMAL(12, 2) NOT NULL COMMENT '应付金额',
    `discount_amount` DECIMAL(12, 2) DEFAULT 0.00 COMMENT '优惠金额',
    `freight_amount` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '运费',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0-待支付，1-已支付，2-待发货，3-已发货，4-已完成，5-已取消',
    `pay_type` TINYINT DEFAULT NULL COMMENT '支付方式：1-支付宝，2-微信，3-银行卡',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `delivery_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '收货时间',
    `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
    `cancel_reason` VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
    `auto_cancel_time` DATETIME NOT NULL COMMENT '自动取消时间（30分钟后）',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人手机号',
    `receiver_address` VARCHAR(500) NOT NULL COMMENT '收货地址（完整）',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_auto_cancel_time` (`auto_cancel_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ============================================
-- 7. 订单商品表
-- ============================================
CREATE TABLE `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单商品ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    `product_price` DECIMAL(10, 2) NOT NULL COMMENT '商品单价',
    `quantity` INT NOT NULL COMMENT '购买数量',
    `total_amount` DECIMAL(12, 2) NOT NULL COMMENT '商品总金额',
    `specifications` JSON COMMENT '规格信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单商品表';

-- ============================================
-- 8. 库存流水表（用于库存变更记录）
-- ============================================
CREATE TABLE `stock_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '流水ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `change_type` TINYINT NOT NULL COMMENT '变更类型：1-下单扣减，2-取消恢复，3-手动调整',
    `change_quantity` INT NOT NULL COMMENT '变更数量（正数为增加，负数为减少）',
    `before_stock` INT NOT NULL COMMENT '变更前库存',
    `after_stock` INT NOT NULL COMMENT '变更后库存',
    `order_no` VARCHAR(32) DEFAULT NULL COMMENT '关联订单号',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存流水表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入商品分类数据
INSERT INTO `category` (`id`, `name`, `parent_id`, `level`, `sort_order`, `icon`, `status`) VALUES
(1, '数码家电', 0, 1, 1, NULL, 1),
(2, '手机通讯', 1, 2, 1, NULL, 1),
(3, '电脑办公', 1, 2, 2, NULL, 1),
(4, '摄影摄像', 1, 2, 3, NULL, 1),
(5, '服装服饰', 0, 1, 2, NULL, 1),
(6, '男装', 5, 2, 1, NULL, 1),
(7, '女装', 5, 2, 2, NULL, 1),
(8, '童装', 5, 2, 3, NULL, 1),
(9, '家居生活', 0, 1, 3, NULL, 1),
(10, '家具', 9, 2, 1, NULL, 1),
(11, '家纺', 9, 2, 2, NULL, 1),
(12, '厨具', 9, 2, 3, NULL, 1);

-- 插入商品数据
INSERT INTO `product` (`id`, `name`, `description`, `main_image`, `images`, `category_id`, `price`, `original_price`, `stock`, `sales`, `specifications`, `status`) VALUES
(1, 'iPhone 15 Pro Max', '苹果最新旗舰手机，钛金属设计，A17 Pro芯片', 'https://picsum.photos/seed/iphone15/400/400', '["https://picsum.photos/seed/iphone15a/400/400", "https://picsum.photos/seed/iphone15b/400/400"]', 2, 9999.00, 10999.00, 100, 50, '[{"name": "颜色", "options": ["原色钛金属", "蓝色钛金属", "白色钛金属", "黑色钛金属"]}, {"name": "存储容量", "options": ["256GB", "512GB", "1TB"]}]', 1),
(2, 'MacBook Pro 14英寸', 'M3 Pro芯片，专业级性能', 'https://picsum.photos/seed/macbook/400/400', '["https://picsum.photos/seed/macbooka/400/400"]', 3, 14999.00, 16999.00, 50, 20, '[{"name": "芯片", "options": ["M3 Pro", "M3 Max"]}, {"name": "内存", "options": ["18GB", "36GB"]}]', 1),
(3, '索尼A7M4相机', '全画幅微单相机，3300万像素', 'https://picsum.photos/seed/sonya7m4/400/400', '["https://picsum.photos/seed/sonya7m4a/400/400"]', 4, 16999.00, 18999.00, 30, 15, '[{"name": "套装", "options": ["单机身", "28-70mm套机", "24-70mm套机"]}]', 1),
(4, '纯棉T恤', '100%纯棉，舒适透气', 'https://picsum.photos/seed/tshirt/400/400', '["https://picsum.photos/seed/tshirta/400/400"]', 6, 99.00, 199.00, 500, 200, '[{"name": "颜色", "options": ["白色", "黑色", "灰色", "蓝色"]}, {"name": "尺码", "options": ["S", "M", "L", "XL", "XXL"]}]', 1),
(5, '连衣裙', '夏季新款，碎花设计', 'https://picsum.photos/seed/dress/400/400', '["https://picsum.photos/seed/dressa/400/400"]', 7, 299.00, 599.00, 200, 80, '[{"name": "颜色", "options": ["粉色", "蓝色", "白色"]}, {"name": "尺码", "options": ["S", "M", "L", "XL"]}]', 1),
(6, '儿童运动鞋', '透气网面，防滑鞋底', 'https://picsum.photos/seed/shoes/400/400', '["https://picsum.photos/seed/shoesa/400/400"]', 8, 159.00, 299.00, 300, 150, '[{"name": "颜色", "options": ["红色", "蓝色", "黑色"]}, {"name": "尺码", "options": ["26", "27", "28", "29", "30", "31", "32"]}]', 1),
(7, '北欧风沙发', '简约设计，舒适坐感', 'https://picsum.photos/seed/sofa/400/400', '["https://picsum.photos/seed/sofaa/400/400"]', 10, 2999.00, 4999.00, 20, 10, '[{"name": "颜色", "options": ["灰色", "米色", "蓝色"]}, {"name": "人数", "options": ["双人", "三人", "L型"]}]', 1),
(8, '纯棉四件套', '100%纯棉，亲肤舒适', 'https://picsum.photos/seed/bedding/400/400', '["https://picsum.photos/seed/beddinga/400/400"]', 11, 399.00, 799.00, 100, 60, '[{"name": "颜色", "options": ["粉色", "蓝色", "灰色"]}, {"name": "尺寸", "options": ["1.5m床", "1.8m床", "2.0m床"]}]', 1),
(9, '不粘锅套装', '三层涂层，健康无油烟', 'https://picsum.photos/seed/pan/400/400', '["https://picsum.photos/seed/pana/400/400"]', 12, 299.00, 599.00, 150, 90, '[{"name": "套装", "options": ["三件套", "五件套", "七件套"]}]', 1),
(10, '无线蓝牙耳机', '降噪功能，长续航', 'https://picsum.photos/seed/earphone/400/400', '["https://picsum.photos/seed/earphonea/400/400"]', 2, 199.00, 399.00, 400, 250, '[{"name": "颜色", "options": ["白色", "黑色", "粉色"]}]', 1),
(11, '机械键盘', 'RGB背光，青轴手感', 'https://picsum.photos/seed/keyboard/400/400', '["https://picsum.photos/seed/keyboards/400/400"]', 3, 399.00, 699.00, 80, 45, '[{"name": "轴体", "options": ["青轴", "红轴", "茶轴", "黑轴"]}, {"name": "颜色", "options": ["白色", "黑色"]}]', 1),
(12, '运动手表', '心率监测，GPS定位', 'https://picsum.photos/seed/watch/400/400', '["https://picsum.photos/seed/watcha/400/400"]', 2, 1299.00, 1999.00, 60, 35, '[{"name": "颜色", "options": ["黑色", "银色", "金色"]}]', 1);

-- 插入测试用户
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `avatar`, `phone`, `email`, `status`) VALUES
(1, 'testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '测试用户', 'https://example.com/avatar.jpg', '13800138000', 'test@example.com', 1);

-- 插入测试收货地址
INSERT INTO `address` (`id`, `user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `zip_code`, `is_default`) VALUES
(1, 1, '张三', '13800138000', '广东省', '深圳市', '南山区', '科技园南区XX栋XX室', '518000', 1),
(2, 1, '张三', '13800138000', '广东省', '广州市', '天河区', '珠江新城XX路XX号', '510000', 0);
