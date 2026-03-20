-- 更新菜品数据 - 添加更多不同的菜品
USE restaurant;

-- 1. 先清理现有的重复数据
DELETE d1 FROM dishes d1
INNER JOIN dishes d2 
WHERE d1.id > d2.id 
  AND d1.name = d2.name 
  AND d1.shop_id = d2.shop_id;

DELETE c1 FROM categories c1
INNER JOIN categories c2 
WHERE c1.id > c2.id 
  AND c1.name = c2.name 
  AND c1.shop_id = c2.shop_id;

-- 2. 清空现有菜品数据（如果需要保留订单数据，请注释掉这行）
TRUNCATE TABLE dishes;

-- 3. 插入新的菜品数据
-- 热菜 (category_id = 1)
INSERT INTO dishes (shop_id, category_id, name, image, price, description, status, sort_order) VALUES
(1, 1, '宫保鸡丁', '', 38.00, '经典川菜，香辣可口', 1, 1),
(1, 1, '鱼香肉丝', '', 32.00, '酸甜开胃，下饭神器', 1, 2),
(1, 1, '麻婆豆腐', '', 28.00, '麻辣鲜香，嫩滑可口', 1, 3),
(1, 1, '回锅肉', '', 42.00, '肥而不腻，咸香微辣', 1, 4),
(1, 1, '糖醋里脊', '', 36.00, '外酥里嫩，酸甜可口', 1, 5),
(1, 1, '水煮鱼', '', 68.00, '麻辣鲜香，鱼肉嫩滑', 1, 6),
(1, 1, '辣子鸡', '', 48.00, '外酥里嫩，麻辣干香', 1, 7);

-- 凉菜 (category_id = 2)
INSERT INTO dishes (shop_id, category_id, name, image, price, description, status, sort_order) VALUES
(1, 2, '凉拌黄瓜', '', 12.00, '清爽解腻，夏日必备', 1, 1),
(1, 2, '拍黄瓜', '', 10.00, '清脆爽口，蒜香浓郁', 1, 2),
(1, 2, '凉拌木耳', '', 14.00, '爽脆可口，营养丰富', 1, 3),
(1, 2, '口水鸡', '', 32.00, '麻辣鲜香，肉质细嫩', 1, 4),
(1, 2, '夫妻肺片', '', 38.00, '麻辣浓香，片薄入味', 1, 5);

-- 饮品 (category_id = 3)
INSERT INTO dishes (shop_id, category_id, name, image, price, description, status, sort_order) VALUES
(1, 3, '可乐', '', 5.00, '冰镇可乐，清爽解渴', 1, 1),
(1, 3, '雪碧', '', 5.00, '透心凉，心飞扬', 1, 2),
(1, 3, '橙汁', '', 12.00, '鲜榨橙汁，维 C 满满', 1, 3),
(1, 3, '酸梅汤', '', 8.00, '传统工艺，酸甜解暑', 1, 4),
(1, 3, '豆浆', '', 6.00, '现磨豆浆，香浓醇厚', 1, 5),
(1, 3, '王老吉', '', 6.00, '怕上火喝王老吉', 1, 6);

-- 主食 (category_id = 4)
INSERT INTO dishes (shop_id, category_id, name, image, price, description, status, sort_order) VALUES
(1, 4, '米饭', '', 2.00, '香软米饭，管饱', 1, 1),
(1, 4, '馒头', '', 1.00, '北方手工馒头', 1, 2),
(1, 4, '炒饭', '', 15.00, '蛋炒饭，粒粒分明', 1, 3),
(1, 4, '水饺', '', 18.00, '猪肉白菜馅，10 个', 1, 4),
(1, 4, '面条', '', 12.00, '手工拉面，汤鲜味美', 1, 5),
(1, 4, '包子', '', 8.00, '鲜肉大包，2 个', 1, 6);

-- 4. 查看更新后的数据
SELECT '===== 分类列表 =====' as info;
SELECT id, name FROM categories WHERE shop_id = 1 ORDER BY sort_order;

SELECT '===== 菜品列表 =====' as info;
SELECT d.id, c.name as category_name, d.name as dish_name, d.price, d.description 
FROM dishes d 
LEFT JOIN categories c ON d.category_id = c.id 
WHERE d.shop_id = 1 
ORDER BY d.category_id, d.sort_order;

SELECT '===== 统计信息 =====' as info;
SELECT c.name as category_name, COUNT(d.id) as dish_count 
FROM categories c 
LEFT JOIN dishes d ON c.id = d.category_id AND d.shop_id = 1
WHERE c.shop_id = 1
GROUP BY c.id, c.name;
