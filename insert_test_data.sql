USE restaurant;

-- 插入店铺数据
INSERT INTO shops (id, name, address, phone, business_hours, status) VALUES
(1, '测试餐厅', '测试地址', '13800138000', '09:00-22:00', 1)
ON DUPLICATE KEY UPDATE name = '测试餐厅';

-- 插入桌位数据
INSERT INTO tables (id, shop_id, table_no, seat_count, status) VALUES
(1, 1, 'A01', 4, 0),
(2, 1, 'A02', 4, 0),
(3, 1, 'A03', 6, 0),
(4, 1, 'B01', 2, 0),
(5, 1, 'B02', 2, 0)
ON DUPLICATE KEY UPDATE table_no = VALUES(table_no);

-- 插入菜品分类数据
INSERT INTO categories (id, shop_id, name, sort_order) VALUES
(1, 1, '热销推荐', 1),
(2, 1, '主食', 2),
(3, 1, '小吃', 3),
(4, 1, '饮品', 4),
(5, 1, '汤类', 5)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 插入菜品数据
INSERT INTO dishes (id, shop_id, category_id, name, price, description, status, sort_order, sales_count) VALUES
(1, 1, 1, '宫保鸡丁', 38.00, '经典川菜，鸡肉鲜嫩，花生酥脆', 1, 1, 100),
(2, 1, 1, '麻婆豆腐', 22.00, '麻辣鲜香，口感嫩滑', 1, 2, 80),
(3, 1, 2, '扬州炒饭', 28.00, '粒粒分明，配料丰富', 1, 1, 120),
(4, 1, 2, '蛋炒饭', 18.00, '简单美味，老少皆宜', 1, 2, 90),
(5, 1, 3, '炸鸡翅', 16.00, '外酥里嫩，香气四溢', 1, 1, 150),
(6, 1, 3, '薯条', 12.00, '金黄酥脆，搭配番茄酱', 1, 2, 200),
(7, 1, 4, '可乐', 8.00, '冰镇可乐，清爽解渴', 1, 1, 300),
(8, 1, 4, '橙汁', 12.00, '新鲜榨取，维C满满', 1, 2, 180),
(9, 1, 5, '紫菜蛋花汤', 15.00, '清淡鲜美，营养丰富', 1, 1, 110),
(10, 1, 5, '西红柿蛋汤', 12.00, '家常味道，暖心暖胃', 1, 2, 95)
ON DUPLICATE KEY UPDATE name = VALUES(name), price = VALUES(price);
