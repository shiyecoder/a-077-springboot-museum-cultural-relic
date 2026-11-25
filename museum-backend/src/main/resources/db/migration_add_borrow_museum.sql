-- 预约表增加借出博物馆字段
ALTER TABLE `appointment` ADD COLUMN `borrow_museum` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '借出到哪个博物馆' AFTER `remark`;
