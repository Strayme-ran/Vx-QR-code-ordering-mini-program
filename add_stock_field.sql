ALTER TABLE dishes ADD COLUMN stock INT DEFAULT 999 COMMENT '库存数量' AFTER sales_count;

UPDATE dishes SET stock = 999 WHERE stock IS NULL;