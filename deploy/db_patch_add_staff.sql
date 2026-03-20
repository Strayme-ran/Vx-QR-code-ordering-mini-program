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

INSERT INTO staff (shop_id, name, phone, role, status)
SELECT 1, '管理员', '13800000000', 'admin', 1
WHERE NOT EXISTS (SELECT 1 FROM staff WHERE shop_id = 1 AND phone = '13800000000');

