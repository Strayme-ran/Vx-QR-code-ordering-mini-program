CREATE DATABASE IF NOT EXISTS restaurant DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE restaurant;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    openid VARCHAR(100) NOT NULL COMMENT '微信openid',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像',
    phone VARCHAR(20) COMMENT '手机号',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS shops (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '店铺ID',
    name VARCHAR(100) NOT NULL COMMENT '店铺名称',
    address VARCHAR(255) COMMENT '地址',
    phone VARCHAR(20) COMMENT '电话',
    business_hours VARCHAR(100) COMMENT '营业时间',
    status TINYINT DEFAULT 1 COMMENT '营业状态 1营业 0打烊',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺表';

CREATE TABLE IF NOT EXISTS tables (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '桌位ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    table_no VARCHAR(20) NOT NULL COMMENT '桌号',
    seat_count INT DEFAULT 4 COMMENT '座位数',
    qr_code VARCHAR(255) COMMENT '二维码',
    status TINYINT DEFAULT 0 COMMENT '状态 0空闲 1占用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_shop_id (shop_id),
    INDEX idx_table_no (table_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='桌位表';

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

CREATE TABLE IF NOT EXISTS dishes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜品ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    category_id BIGINT COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '菜品名称',
    image VARCHAR(255) COMMENT '图片URL',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    description VARCHAR(500) COMMENT '描述',
    specs TEXT COMMENT '规格配置JSON',
    status TINYINT DEFAULT 1 COMMENT '状态 1上架 0下架',
    sort_order INT DEFAULT 0 COMMENT '排序',
    sales_count INT DEFAULT 0 COMMENT '销量',
    stock INT DEFAULT 0 COMMENT '库存',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_shop_id (shop_id),
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    table_id BIGINT COMMENT '桌位ID',
    user_id BIGINT COMMENT '用户ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单号',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    status TINYINT DEFAULT 0 COMMENT '订单状态 0待确认 1制作中 2已出餐 3已完成',
    people_count INT DEFAULT 1 COMMENT '用餐人数',
    remark VARCHAR(500) COMMENT '备注',
    payment_status TINYINT DEFAULT 0 COMMENT '支付状态 0未支付 1已支付',
    payment_time DATETIME COMMENT '支付时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_shop_id (shop_id),
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '详情ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    dish_id BIGINT COMMENT '菜品ID',
    dish_name VARCHAR(100) NOT NULL COMMENT '菜品名称',
    dish_price DECIMAL(10,2) NOT NULL COMMENT '菜品价格',
    quantity INT NOT NULL COMMENT '数量',
    specs TEXT COMMENT '选择的规格JSON',
    remark VARCHAR(200) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';

CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_dish_id (dish_id),
    UNIQUE KEY uk_user_dish (user_id, dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

CREATE TABLE IF NOT EXISTS staff (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '员工ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(30) NOT NULL COMMENT '手机号',
    role VARCHAR(30) NOT NULL COMMENT '角色',
    status TINYINT DEFAULT 1 COMMENT '状态 1启用 0停用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_shop_id (shop_id),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

INSERT INTO shops (name, address, phone, business_hours, status) VALUES 
('示例餐厅', '北京市朝阳区示例路123号', '010-12345678', '09:00-22:00', 1);

INSERT INTO categories (shop_id, name, sort_order) VALUES 
(1, '热菜', 1),
(1, '凉菜', 2),
(1, '饮品', 3),
(1, '主食', 4),
(1, '小吃', 5),
(1, '汤类', 6);

INSERT INTO tables (shop_id, table_no, seat_count, status) VALUES 
(1, 'A01', 4, 0),
(1, 'A02', 4, 0),
(1, 'A03', 6, 0),
(1, 'B01', 2, 0),
(1, 'B02', 2, 0);

INSERT INTO staff (shop_id, name, phone, role, status) VALUES
(1, '管理员', '13800000000', 'admin', 1);

INSERT INTO dishes (shop_id, category_id, name, image, price, description, status, sort_order) VALUES 
-- 热菜 (category_id = 1)
(1, 1, '宫保鸡丁', '', 38.00, '经典川菜，香辣可口', 1, 1),
(1, 1, '鱼香肉丝', '', 32.00, '酸甜开胃，下饭神器', 1, 2),
(1, 1, '麻婆豆腐', '', 28.00, '麻辣鲜香，嫩滑可口', 1, 3),
(1, 1, '回锅肉', '', 42.00, '肥而不腻，咸香微辣', 1, 4),
(1, 1, '糖醋里脊', '', 36.00, '外酥里嫩，酸甜可口', 1, 5),
(1, 1, '水煮鱼', '', 68.00, '精选活鱼，麻辣鲜香', 1, 6),
(1, 1, '剁椒鱼头', '', 58.00, '湖南特色，香辣入味', 1, 7),

-- 凉菜 (category_id = 2)
(1, 2, '凉拌黄瓜', '', 12.00, '清爽解腻，夏日必备', 1, 1),
(1, 2, '拍黄瓜', '', 10.00, '清脆爽口，蒜香浓郁', 1, 2),
(1, 2, '凉拌木耳', '', 14.00, '爽脆可口，营养丰富', 1, 3),
(1, 2, '口水鸡', '', 32.00, '麻辣鲜香，肉质细嫩', 1, 4),
(1, 2, '夫妻肺片', '', 38.00, '川味经典，麻辣浓郁', 1, 5),

-- 饮品 (category_id = 3)
(1, 3, '可乐', '', 5.00, '冰镇可乐，清爽解渴', 1, 1),
(1, 3, '雪碧', '', 5.00, '透心凉，心飞扬', 1, 2),
(1, 3, '橙汁', '', 12.00, '鲜榨橙汁，维 C 满满', 1, 3),
(1, 3, '酸梅汤', '', 8.00, '传统工艺，酸甜解暑', 1, 4),
(1, 3, '豆浆', '', 6.00, '现磨豆浆，香浓醇厚', 1, 5),

-- 主食 (category_id = 4)
(1, 4, '米饭', '', 2.00, '香软米饭，管饱', 1, 1),
(1, 4, '馒头', '', 1.00, '北方手工馒头', 1, 2),
(1, 4, '炒饭', '', 15.00, '蛋炒饭，粒粒分明', 1, 3),
(1, 4, '水饺', '', 18.00, '猪肉白菜馅，10 个', 1, 4),
(1, 4, '面条', '', 12.00, '手工拉面，汤鲜味美', 1, 5),

-- 小吃 (category_id = 5)
(1, 5, '炸鸡翅', '', 18.00, '外酥里嫩，肉汁饱满', 1, 1),
(1, 5, '薯条', '', 12.00, '金黄香脆，老少皆宜', 1, 2),
(1, 5, '南瓜饼', '', 15.00, '香甜软糯，口感极佳', 1, 3),
(1, 5, '黄金馒头', '', 12.00, '外焦里嫩，配炼乳更佳', 1, 4),

-- 汤类 (category_id = 6)
(1, 6, '紫菜蛋花汤', '', 12.00, '鲜香滑嫩，清淡解腻', 1, 1),
(1, 6, '西红柿鸡蛋汤', '', 12.00, '酸甜适口，开胃营养', 1, 2),
(1, 6, '养生鸡汤', '', 28.00, '精选土鸡，温补养生', 1, 3);
