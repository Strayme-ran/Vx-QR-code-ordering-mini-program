-- 检查所有表中的重复数据

-- 1. 检查分类表中的重复数据
SELECT '分类表重复数据：' AS info, name, shop_id, COUNT(*) AS count
FROM categories
GROUP BY name, shop_id
HAVING COUNT(*) > 1;

-- 2. 检查菜品表中的重复数据
SELECT '菜品表重复数据：' AS info, name, shop_id, COUNT(*) AS count
FROM dishes
GROUP BY name, shop_id
HAVING COUNT(*) > 1;

-- 3. 查看所有分类数据
SELECT '所有分类：' AS info, id, name, shop_id, sortOrder
FROM categories
ORDER BY id;

-- 4. 查看所有菜品数据
SELECT '所有菜品：' AS info, id, name, shop_id, categoryId, price
FROM dishes
ORDER BY id;

-- 5. 查看每个分类下的菜品数量
SELECT 
  c.name AS category_name,
  COUNT(d.id) AS dish_count
FROM categories c
LEFT JOIN dishes d ON c.id = d.categoryId
GROUP BY c.id, c.name
ORDER BY c.id;