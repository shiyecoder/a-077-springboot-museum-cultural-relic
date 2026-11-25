-- ============================================================
-- 博物馆文物管理系统 - 增量迁移脚本（合并版）
-- 适用于：在已有基础表结构和数据的旧数据库上执行
-- 说明：所有操作前都会检测是否已执行过，可安全重复运行
-- 使用方法：在另一台电脑的 MySQL 中执行
--   mysql -u root -p123456 museum_db < incremental_migration.sql
-- ============================================================

-- 1. artifact 表 —— 添加借出相关字段
-- ============================================================
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'artifact' AND column_name = 'borrowed_status');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `artifact` 
        ADD COLUMN `borrowed_status` varchar(20) DEFAULT ''在馆'' COMMENT ''借出状态：在馆、已借出'' AFTER `status`,
        ADD COLUMN `borrowed_museum` varchar(200) DEFAULT NULL COMMENT ''借出到哪个博物馆'' AFTER `borrowed_status`,
        ADD COLUMN `borrowed_time` datetime DEFAULT NULL COMMENT ''借出时间'' AFTER `borrowed_museum`,
        ADD COLUMN `return_time` datetime DEFAULT NULL COMMENT ''归还时间'' AFTER `borrowed_time`',
    'SELECT ''artifact borrow fields already exist, skipped.''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 更新 artifact.status 字段注释（添加已借出状态）
ALTER TABLE `artifact` 
MODIFY COLUMN `status` varchar(20) NOT NULL DEFAULT '在展' COMMENT '文物状态：在展、维护中、库房、已借出';


-- 2. appointment 表 —— 添加 borrow_museum 字段
-- ============================================================
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'appointment' AND column_name = 'borrow_museum');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `appointment` ADD COLUMN `borrow_museum` varchar(200) DEFAULT NULL COMMENT ''借出到哪个博物馆'' AFTER `remark`',
    'SELECT ''appointment.borrow_museum already exists, skipped.''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


-- 3. appointment 表 —— 移除 artifact_id 外键约束，改为可空
-- ============================================================
SET @fk_exists = (SELECT COUNT(*) FROM information_schema.table_constraints 
    WHERE table_schema = DATABASE() AND table_name = 'appointment' AND constraint_name = 'fk_appointment_artifact');
SET @sql = IF(@fk_exists > 0, 
    'ALTER TABLE `appointment` DROP FOREIGN KEY `fk_appointment_artifact`',
    'SELECT ''fk_appointment_artifact already dropped, skipped.''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 将 artifact_id 改为可空（个人预约参观不需要绑定文物）
ALTER TABLE `appointment` MODIFY COLUMN `artifact_id` bigint NULL COMMENT '文物ID（参观预约可为空）';


-- 4. 创建 banner 轮播图表
-- ============================================================
CREATE TABLE IF NOT EXISTS `banner` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `image_url` varchar(500) NOT NULL COMMENT '图片地址',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '轮播图表';

-- 仅当 banner 表为空时插入默认数据
INSERT INTO `banner` (`title`, `description`, `image_url`, `sort_order`, `status`)
SELECT '探索千年文明', '感受历史的厚重与文化的传承', '/banner1.jpg', 1, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `banner` LIMIT 1);

INSERT INTO `banner` (`title`, `description`, `image_url`, `sort_order`, `status`)
SELECT '文物精品展示', '领略古代工艺的精湛技艺', '/banner2.jpg', 2, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `banner` WHERE `sort_order` = 2 LIMIT 1);

INSERT INTO `banner` (`title`, `description`, `image_url`, `sort_order`, `status`)
SELECT '预约参观', '近距离欣赏珍贵文物', '/banner3.jpg', 3, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `banner` WHERE `sort_order` = 3 LIMIT 1);


-- ============================================================
-- 完成！以上脚本可以安全地在新旧数据库上重复执行。
-- ============================================================
