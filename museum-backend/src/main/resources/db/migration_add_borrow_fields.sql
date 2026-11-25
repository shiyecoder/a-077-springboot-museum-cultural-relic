-- 为artifact表添加借出相关字段
ALTER TABLE `artifact` 
ADD COLUMN `borrowed_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '在馆' COMMENT '借出状态：在馆、已借出' AFTER `status`,
ADD COLUMN `borrowed_museum` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '借出到哪个博物馆' AFTER `borrowed_status`,
ADD COLUMN `borrowed_time` datetime NULL DEFAULT NULL COMMENT '借出时间' AFTER `borrowed_museum`,
ADD COLUMN `return_time` datetime NULL DEFAULT NULL COMMENT '归还时间' AFTER `borrowed_time`;

-- 更新status字段的注释，添加"已借出"状态（维护中已包含修复中）
ALTER TABLE `artifact` 
MODIFY COLUMN `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '在展' COMMENT '文物状态：在展、维护中、库房、已借出';

