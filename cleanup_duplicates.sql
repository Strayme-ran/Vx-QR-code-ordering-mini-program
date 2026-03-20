-- 关闭安全模式
SET SQL_SAFE_UPDATES = 0;

-- 清理重复的分类数据（保留ID最小的）
DELETE FROM categories WHERE id NOT IN (
  SELECT * FROM (
    SELECT MIN(id) FROM categories GROUP BY name, shop_id
  ) AS temp
);

-- 清理重复的菜品数据（保留ID最小的）
DELETE FROM dishes WHERE id NOT IN (
  SELECT * FROM (
    SELECT MIN(id) FROM dishes GROUP BY name, shop_id
  ) AS temp
);

-- 重新开启安全模式
SET SQL_SAFE_UPDATES = 1;

-- 查看清理后的数据
SELECT '分类数量：' AS info, COUNT(*) AS count FROM categories
UNION ALL
SELECT '菜品数量：', COUNT(*) FROM dishes;

-- 查看所有分类
SELECT id, name, shop_id, sortOrder FROM categories ORDER BY id;

-- 查看所有菜品
SELECT id, name, shop_id, categoryId, price FROM dishes ORDER BY id;