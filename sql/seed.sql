USE mall;
INSERT INTO sys_user (username, password, nickname, role) VALUES
('buyer', '$2a$10$XxK/DZSqqBpIesyEwlqwweAn5q5CmMrj1u7.CS1g9OUy2n92ZPR2W', '演示买家', 'BUYER'),
('seller', '$2a$10$XxK/DZSqqBpIesyEwlqwweAn5q5CmMrj1u7.CS1g9OUy2n92ZPR2W', '演示卖家', 'SELLER'),
('admin', '$2a$10$XxK/DZSqqBpIesyEwlqwweAn5q5CmMrj1u7.CS1g9OUy2n92ZPR2W', '系统管理员', 'ADMIN')
ON DUPLICATE KEY UPDATE password = VALUES(password), nickname = VALUES(nickname);
INSERT INTO product_category (name, parent_id) VALUES ('数码产品', 0), ('家居用品', 0), ('服装鞋包', 0)
ON DUPLICATE KEY UPDATE name = VALUES(name);