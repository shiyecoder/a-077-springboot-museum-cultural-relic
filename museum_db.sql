/*
 Navicat Premium Dump SQL

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80041 (8.0.41)
 Source Host           : localhost:3306
 Source Schema         : museum_db

 Target Server Type    : MySQL
 Target Server Version : 80041 (8.0.41)
 File Encoding         : 65001

 Date: 16/01/2026 09:22:07
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for appointment
-- ----------------------------
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `artifact_id` bigint NOT NULL COMMENT '文物ID',
  `appointment_date` date NOT NULL COMMENT '预约日期',
  `appointment_time` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '预约时间段',
  `visitor_count` int NOT NULL COMMENT '参观人数',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系电话',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '待审核' COMMENT '预约状态：待审核、已通过、已拒绝、已取消',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注信息',
  `audit_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `audit_by` bigint NULL DEFAULT NULL COMMENT '审核人ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_artifact_id`(`artifact_id` ASC) USING BTREE,
  INDEX `idx_appointment_date`(`appointment_date` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_appointment_artifact` FOREIGN KEY (`artifact_id`) REFERENCES `artifact` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 34 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '预约表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of appointment
-- ----------------------------
INSERT INTO `appointment` VALUES (17, 2, 1, '2024-02-10', '上午', 2, '13800138001', '待审核', '希望参观司母戊鼎，了解商代青铜文化。', NULL, NULL, '2024-01-28 10:00:00', NULL);
INSERT INTO `appointment` VALUES (18, 3, 2, '2024-02-11', '下午', 3, '13800138002', '待审核', '带家人一起参观，希望了解四羊方尊的历史背景。', NULL, NULL, '2024-01-29 11:00:00', NULL);
INSERT INTO `appointment` VALUES (19, 4, 4, '2024-02-12', '上午', 1, '13800138003', '待审核', '对青花瓷很感兴趣，想近距离观赏。', NULL, NULL, '2024-01-30 12:00:00', NULL);
INSERT INTO `appointment` VALUES (20, 5, 5, '2024-02-13', '下午', 4, '13800138004', '待审核', '学校组织参观，希望了解唐三彩的制作工艺。', NULL, NULL, '2024-01-31 13:00:00', NULL);
INSERT INTO `appointment` VALUES (21, 2, 3, '2024-02-01', '上午', 2, '13800138001', '已通过', '预约参观毛公鼎，学习西周历史。', '2024-01-25 15:00:00', 1, '2024-01-20 10:00:00', NULL);
INSERT INTO `appointment` VALUES (22, 3, 7, '2024-02-02', '下午', 1, '13800138002', '已通过', '书法爱好者，想欣赏王羲之兰亭序。', '2024-01-26 16:00:00', 1, '2024-01-21 11:00:00', NULL);
INSERT INTO `appointment` VALUES (23, 4, 8, '2024-02-03', '上午', 3, '13800138003', '已通过', '对清明上河图很感兴趣，想了解宋代社会生活。', '2024-01-27 17:00:00', 1, '2024-01-22 12:00:00', NULL);
INSERT INTO `appointment` VALUES (24, 6, 9, '2024-02-04', '下午', 2, '13800138005', '已通过', '预约参观良渚文化玉琮，了解新石器时代文化。', '2024-01-28 18:00:00', 1, '2024-01-23 13:00:00', NULL);
INSERT INTO `appointment` VALUES (25, 7, 11, '2024-02-05', '上午', 1, '13800138006', '已通过', '对唐代金碗感兴趣，想了解唐代金银器工艺。', '2024-01-29 19:00:00', 1, '2024-01-24 14:00:00', NULL);
INSERT INTO `appointment` VALUES (26, 8, 1, '2024-02-06', '上午', 5, '13800138007', '已拒绝', '希望参观司母戊鼎。', '2024-01-30 20:00:00', 1, '2024-01-25 15:00:00', NULL);
INSERT INTO `appointment` VALUES (27, 2, 2, '2024-02-07', '下午', 6, '13800138001', '已拒绝', '团队参观，人数较多。', '2024-01-31 21:00:00', 1, '2024-01-26 16:00:00', NULL);
INSERT INTO `appointment` VALUES (28, 3, 4, '2024-02-08', '上午', 2, '13800138002', '已取消', '因个人原因取消预约。', NULL, NULL, '2024-01-27 17:00:00', NULL);
INSERT INTO `appointment` VALUES (29, 4, 5, '2024-02-09', '下午', 1, '13800138003', '已取消', '临时有事，取消预约。', NULL, NULL, '2024-01-28 18:00:00', NULL);
INSERT INTO `appointment` VALUES (30, 6, 7, '2026-01-13', '上午', 2, '13800138005', '已通过', '今日预约参观兰亭序。', '2026-01-13 22:05:59', 1, '2026-01-13 21:05:59', NULL);
INSERT INTO `appointment` VALUES (31, 7, 8, '2026-01-13', '下午', 1, '13800138006', '已通过', '今日预约参观清明上河图。', '2026-01-13 22:05:59', 1, '2026-01-13 21:05:59', NULL);
INSERT INTO `appointment` VALUES (32, 8, 9, '2026-01-13', '上午', 3, '13800138007', '待审核', '今日预约参观良渚玉琮。', NULL, NULL, '2026-01-13 22:05:59', NULL);
INSERT INTO `appointment` VALUES (33, 12, 13, '2026-01-17', '上午', 2, '15212345678', '待审核', '', NULL, NULL, '2026-01-16 09:05:46', NULL);

-- ----------------------------
-- Table structure for artifact
-- ----------------------------
DROP TABLE IF EXISTS `artifact`;
CREATE TABLE `artifact`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文物ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文物名称',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `dynasty` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属朝代',
  `material` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '材质',
  `size` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '尺寸',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '文物描述',
  `history` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '历史背景',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片地址（JSON格式存储多张图片）',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '在展' COMMENT '文物状态：在展、维护中、库房、已借出',
  `borrowed_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '在馆' COMMENT '借出状态：在馆、已借出',
  `borrowed_museum` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '借出到哪个博物馆',
  `borrowed_time` datetime NULL DEFAULT NULL COMMENT '借出时间',
  `return_time` datetime NULL DEFAULT NULL COMMENT '归还时间',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '存放位置',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  FULLTEXT INDEX `ft_name_desc`(`name`, `description`),
  CONSTRAINT `fk_artifact_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文物表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of artifact
-- ----------------------------
INSERT INTO `artifact` VALUES (1, '司母戊鼎', 1, '商代', '青铜', '高133cm，口长110cm，口宽79cm', '司母戊鼎是商代后期青铜器，是中国现存最大的青铜器之一，具有极高的历史价值和艺术价值。', '司母戊鼎出土于河南安阳殷墟，是商王武丁为祭祀其母戊而铸造的礼器。鼎身饰有精美的饕餮纹和云雷纹，体现了商代青铜铸造工艺的高超水平。', '[\"/images/simuwuding_1.jpg\", \"/images/simuwuding_2.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第一展厅A区', 1250, '2024-01-15 10:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (2, '四羊方尊', 1, '商代', '青铜', '高58.3cm，口长52.4cm', '四羊方尊是商代青铜器中的精品，器型独特，装饰精美，是商代青铜艺术的代表作。', '四羊方尊出土于湖南宁乡，是商代晚期青铜礼器。尊的四角各铸有一只卷角羊，羊身与器身融为一体，造型生动，工艺精湛。', '[\"/images/siyangfangzun_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第一展厅B区', 980, '2024-01-16 11:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (3, '毛公鼎', 1, '西周', '青铜', '高53.8cm，口径47.9cm', '毛公鼎是西周晚期青铜器，以铭文最长而著称，是研究西周历史的重要文物。', '毛公鼎出土于陕西岐山，鼎内壁铸有499字铭文，是现存青铜器铭文最长的一件。铭文记录了周宣王对毛公的册命，具有重要的史料价值。', '[\"/images/maogongding_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第一展厅C区', 756, '2024-01-17 12:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (4, '青花瓷瓶', 2, '元代', '陶瓷', '高45cm，口径12cm', '元代青花瓷瓶，釉色莹润，纹饰精美，是元代青花瓷的典型代表。', '元代青花瓷是中国陶瓷史上的重要成就，这件青花瓷瓶采用进口钴料绘制，发色浓艳，纹饰层次丰富，体现了元代制瓷工艺的高超水平。', '[\"/images/qinghuaci_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第二展厅A区', 632, '2024-01-18 13:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (5, '唐三彩马', 2, '唐代', '陶瓷', '高58cm，长52cm', '唐代三彩陶马，造型生动，色彩绚丽，是唐代三彩艺术的精品。', '唐三彩是唐代陶瓷工艺的代表，这件三彩马出土于陕西西安，马身施以黄、绿、白三色釉，釉色自然流淌，形成独特的艺术效果。', '[\"/images/tangsancaima_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第二展厅B区', 845, '2024-01-19 14:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (6, '汝窑天青釉碗', 2, '宋代', '陶瓷', '高6.5cm，口径17cm', '宋代汝窑天青釉碗，釉色如雨过天晴，是宋代五大名窑之一汝窑的代表作。', '汝窑是宋代五大名窑之首，以天青釉色著称。这件汝窑碗釉色纯净，开片自然，体现了宋代瓷器追求简约、典雅的审美情趣。', '[\"/images/ruyao_1.jpg\"]', '维护中', '在馆', NULL, NULL, NULL, '维护室', 456, '2024-01-20 15:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (7, '王羲之兰亭序（摹本）', 3, '东晋', '纸本', '纵24.5cm，横69.9cm', '王羲之《兰亭序》的唐代摹本，书法精妙，是书法史上的经典之作。', '《兰亭序》是王羲之的代表作，被誉为\"天下第一行书\"。此件为唐代摹本，虽非真迹，但较好地保留了原作的神韵，具有极高的艺术价值。', '[\"/images/lantingxu_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第三展厅A区', 1234, '2024-01-21 16:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (8, '清明上河图（摹本）', 3, '宋代', '绢本', '纵24.8cm，横528.7cm', '宋代张择端《清明上河图》的摹本，描绘了北宋都城汴京的繁华景象。', '《清明上河图》是中国古代风俗画的巅峰之作，此摹本虽非原作，但完整地再现了原作的艺术风貌，是研究宋代社会生活的重要资料。', '[\"/images/qingmingshanghetu_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第三展厅B区', 1567, '2024-01-22 17:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (9, '良渚文化玉琮', 4, '新石器时代', '玉石', '高8.9cm，射径17.1cm', '良渚文化时期的玉琮，制作精美，是良渚文化玉器的典型代表。', '良渚文化是中国新石器时代晚期的重要文化，这件玉琮出土于浙江良渚，器型规整，纹饰精美，体现了良渚文化高超的玉器制作工艺。', '[\"/images/liangzhuyucong_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第四展厅A区', 678, '2024-01-23 18:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (10, '汉代玉璧', 4, '汉代', '玉石', '直径15.5cm，厚0.6cm', '汉代玉璧，玉质温润，制作精良，是汉代玉器的精品。', '汉代是中国玉器发展的重要时期，这件玉璧采用优质和田玉制作，器型规整，打磨精细，体现了汉代制玉工艺的高超水平。', '[\"/images/handaiyubi_1.jpg\"]', '维护中', '在馆', NULL, NULL, NULL, '修复室', 234, '2024-01-24 19:00:00', '2026-01-16 08:59:44', 1);
INSERT INTO `artifact` VALUES (11, '唐代金碗', 5, '唐代', '黄金', '高6.5cm，口径15.2cm', '唐代金碗，制作精美，装饰华丽，是唐代金银器的代表作。', '唐代金银器制作工艺达到高峰，这件金碗采用锤揲、錾刻等工艺制作，器身饰有精美的花卉纹饰，体现了唐代金银器制作的精湛技艺。', '[\"/images/tangdaijinwan_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第五展厅A区', 567, '2024-01-25 20:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (12, '明代银壶', 5, '明代', '白银', '高18cm，口径8cm', '明代银壶，造型典雅，制作精良，是明代银器的精品。', '明代银器制作工艺承袭前代，这件银壶采用錾刻工艺装饰，纹饰精美，体现了明代银器制作的工艺水平。', '[\"/images/mingdaiyinhui_1.jpg\"]', '库房', '在馆', NULL, NULL, NULL, '库房A区', 123, '2024-01-26 21:00:00', NULL, 1);
INSERT INTO `artifact` VALUES (13, '商代甲骨文', 6, '商代', '甲骨', '长8cm，宽5cm', '商代甲骨文，刻有完整的卜辞，是研究商代历史的重要资料。', '甲骨文是中国最早的成熟文字，这件甲骨出土于河南安阳殷墟，刻有完整的卜辞，记录了商代的社会生活和宗教信仰，具有重要的史料价值。', '[\"/images/jiaguwen_1.jpg\"]', '在展', '在馆', NULL, NULL, NULL, '第六展厅A区', 891, '2024-01-27 22:00:00', '2026-01-16 09:05:36', 1);
INSERT INTO `artifact` VALUES (14, '汉代漆器盒', 6, '汉代', '漆器', '高12cm，直径18cm', '汉代漆器盒，制作精美，装饰华丽，是汉代漆器的精品。', '汉代漆器制作工艺发达，这件漆器盒采用夹纻工艺制作，器身饰有精美的彩绘纹饰，色彩鲜艳，保存完好，体现了汉代漆器制作的高超技艺。', '[\"/images/qicaihe_1.jpg\"]', '在展', '在馆', '123', '2026-01-16 09:21:09', '2026-01-16 09:21:16', '第六展厅B区', 347, '2024-01-28 23:00:00', '2026-01-16 09:21:16', 1);

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序序号',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文物分类表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '青铜器', 0, 1, '2026-01-13 22:35:48');
INSERT INTO `category` VALUES (2, '陶瓷', 0, 2, '2026-01-13 22:35:48');
INSERT INTO `category` VALUES (3, '书画', 0, 3, '2026-01-13 22:35:48');
INSERT INTO `category` VALUES (4, '玉器', 0, 4, '2026-01-13 22:35:48');
INSERT INTO `category` VALUES (5, '金银器', 0, 5, '2026-01-13 22:35:48');
INSERT INTO `category` VALUES (6, '其他', 0, 6, '2026-01-13 22:35:48');
INSERT INTO `category` VALUES (7, '商代青铜器', 1, 1, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (8, '周代青铜器', 1, 2, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (9, '春秋战国青铜器', 1, 3, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (10, '青瓷', 2, 1, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (11, '白瓷', 2, 2, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (12, '彩瓷', 2, 3, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (13, '唐三彩', 2, 4, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (14, '书法', 3, 1, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (15, '绘画', 3, 2, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (16, '碑帖', 3, 3, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (17, '古玉', 4, 1, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (18, '现代玉器', 4, 2, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (19, '金器', 5, 1, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (20, '银器', 5, 2, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (21, '石器', 6, 1, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (22, '木器', 6, 2, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (23, '漆器', 6, 3, '2024-01-15 10:00:00');
INSERT INTO `category` VALUES (24, '纺织品', 6, 4, '2024-01-15 10:00:00');

-- ----------------------------
-- Table structure for consultation
-- ----------------------------
DROP TABLE IF EXISTS `consultation`;
CREATE TABLE `consultation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '咨询ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `admin_id` bigint NULL DEFAULT NULL COMMENT '管理员ID',
  `question` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '咨询问题',
  `answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '回复内容',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '待回复' COMMENT '状态：待回复、已回复',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `reply_time` datetime NULL DEFAULT NULL COMMENT '回复时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_admin_id`(`admin_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_consultation_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '咨询表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of consultation
-- ----------------------------
INSERT INTO `consultation` VALUES (1, 2, NULL, '请问司母戊鼎是什么时候出土的？在哪里发现的？', NULL, '待回复', '2024-01-28 10:00:00', NULL);
INSERT INTO `consultation` VALUES (2, 3, NULL, '四羊方尊的四个羊头有什么特殊含义吗？', NULL, '待回复', '2024-01-29 11:00:00', NULL);
INSERT INTO `consultation` VALUES (3, 4, NULL, '青花瓷瓶上的纹饰有什么寓意？', NULL, '待回复', '2024-01-30 12:00:00', NULL);
INSERT INTO `consultation` VALUES (4, 5, NULL, '唐三彩的制作工艺是怎样的？', NULL, '待回复', '2024-01-31 13:00:00', NULL);
INSERT INTO `consultation` VALUES (5, 6, NULL, '王羲之的兰亭序真迹现在在哪里？', NULL, '待回复', '2024-02-01 14:00:00', NULL);
INSERT INTO `consultation` VALUES (6, 7, NULL, '清明上河图描绘的是哪个城市？', NULL, '待回复', '2024-02-02 15:00:00', NULL);
INSERT INTO `consultation` VALUES (7, 8, NULL, '良渚文化玉琮的用途是什么？', NULL, '待回复', '2024-02-03 16:00:00', NULL);
INSERT INTO `consultation` VALUES (8, 2, 1, '司母戊鼎的重量是多少？', '司母戊鼎重832.84公斤，是中国现存最大的青铜器之一。鼎身和鼎足采用分铸法制作，体现了商代高超的青铜铸造工艺。', '已回复', '2024-01-20 10:00:00', '2024-01-20 15:00:00');
INSERT INTO `consultation` VALUES (9, 3, 1, '毛公鼎的铭文内容主要讲什么？', '毛公鼎的铭文共499字，记录了周宣王对毛公的册命。铭文内容涉及政治、军事、经济等多个方面，是研究西周历史的重要史料。铭文详细记载了周宣王对毛公的任命和赏赐，反映了西周的政治制度。', '已回复', '2024-01-21 11:00:00', '2024-01-21 16:00:00');
INSERT INTO `consultation` VALUES (10, 4, 1, '汝窑天青釉为什么这么珍贵？', '汝窑是宋代五大名窑之首，以天青釉色著称。汝窑瓷器存世极少，全世界已知的汝窑瓷器不足百件，因此极为珍贵。汝窑天青釉色如雨过天晴，釉面开片自然，体现了宋代瓷器追求简约、典雅的审美情趣。', '已回复', '2024-01-22 12:00:00', '2024-01-22 17:00:00');
INSERT INTO `consultation` VALUES (11, 5, 1, '汉代玉璧的纹饰有什么特点？', '汉代玉璧的纹饰主要有谷纹、蒲纹、云纹等。谷纹象征五谷丰登，蒲纹象征吉祥，云纹象征祥瑞。汉代玉璧制作精良，纹饰规整，体现了汉代制玉工艺的高超水平。', '已回复', '2024-01-23 13:00:00', '2024-01-23 18:00:00');
INSERT INTO `consultation` VALUES (12, 6, 1, '唐代金碗的制作工艺是怎样的？', '唐代金碗采用锤揲、錾刻等工艺制作。锤揲是将金片放在模具上敲打成型，錾刻是用錾子在金器表面刻出纹饰。唐代金银器制作工艺达到高峰，装饰华丽，制作精美，体现了唐代高超的金银器制作技艺。', '已回复', '2024-01-24 14:00:00', '2024-01-24 19:00:00');
INSERT INTO `consultation` VALUES (13, 7, 1, '商代甲骨文主要记录了什么内容？', '商代甲骨文主要记录了商代的社会生活、宗教信仰、政治制度等内容。甲骨文是商代占卜的记录，通过占卜来预测吉凶、决定行动。甲骨文是研究商代历史的重要资料，为我们了解商代社会提供了宝贵的史料。', '已回复', '2024-01-25 15:00:00', '2024-01-25 20:00:00');
INSERT INTO `consultation` VALUES (14, 8, 1, '汉代漆器盒的制作工艺是什么？', '汉代漆器盒采用夹纻工艺制作。夹纻是在木胎或竹胎上反复涂刷漆料，形成坚硬的漆层。汉代漆器制作工艺发达，器型多样，装饰精美，色彩鲜艳，保存完好的漆器具有很高的艺术价值和历史价值。', '已回复', '2024-01-26 16:00:00', '2024-01-26 21:00:00');
INSERT INTO `consultation` VALUES (15, 2, 1, '博物馆的开放时间是什么？', '博物馆开放时间为周二至周日9:00-17:00，周一闭馆。节假日开放时间请关注博物馆官网公告。', '已回复', '2024-01-15 10:00:00', '2024-01-15 14:00:00');
INSERT INTO `consultation` VALUES (16, 3, 1, '如何预约参观？', '您可以通过博物馆官网或微信公众号进行预约。预约成功后，请在预约时间携带有效证件到馆参观。', '已回复', '2024-01-16 11:00:00', '2024-01-16 15:00:00');
INSERT INTO `consultation` VALUES (17, 4, 1, '参观需要收费吗？', '博物馆实行免费开放政策，但需要提前预约。部分特展可能需要收费，具体请关注博物馆公告。', '已回复', '2024-01-17 12:00:00', '2024-01-17 16:00:00');
INSERT INTO `consultation` VALUES (18, 5, 1, '可以拍照吗？', '展厅内可以拍照，但请勿使用闪光灯和三脚架。部分文物可能禁止拍照，请遵守现场规定。', '已回复', '2024-01-18 13:00:00', '2024-01-18 17:00:00');
INSERT INTO `consultation` VALUES (19, 6, 1, '有讲解服务吗？', '博物馆提供免费讲解服务，每天定时讲解。也可以租用语音导览设备，或通过手机扫描二维码听取讲解。', '已回复', '2024-01-19 14:00:00', '2024-01-19 18:00:00');
INSERT INTO `consultation` VALUES (20, 12, NULL, '123', NULL, '待回复', '2026-01-16 09:05:29', NULL);

-- ----------------------------
-- Table structure for maintenance
-- ----------------------------
DROP TABLE IF EXISTS `maintenance`;
CREATE TABLE `maintenance`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '维护记录ID',
  `artifact_id` bigint NOT NULL COMMENT '文物ID',
  `maintenance_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '维护类型：日常维护、定期检查、修复处理',
  `maintenance_date` date NOT NULL COMMENT '维护日期',
  `maintenance_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '维护人员姓名',
  `maintenance_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '维护内容',
  `maintenance_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '维护结果',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '维护费用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_artifact_id`(`artifact_id` ASC) USING BTREE,
  INDEX `idx_maintenance_date`(`maintenance_date` ASC) USING BTREE,
  INDEX `idx_maintenance_type`(`maintenance_type` ASC) USING BTREE,
  CONSTRAINT `fk_maintenance_artifact` FOREIGN KEY (`artifact_id`) REFERENCES `artifact` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '维护记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of maintenance
-- ----------------------------
INSERT INTO `maintenance` VALUES (1, 1, '日常维护', '2024-01-10', '张维护', '对司母戊鼎进行日常清洁和检查，使用软毛刷清除表面灰尘，检查器身是否有裂纹或损伤。', '文物状态良好，表面清洁，无异常情况。', 500.00, '2024-01-10 09:00:00', 1);
INSERT INTO `maintenance` VALUES (2, 2, '日常维护', '2024-01-11', '李维护', '对四羊方尊进行日常清洁，检查器身和底座连接处是否牢固。', '文物状态正常，连接处无松动。', 450.00, '2024-01-11 09:00:00', 1);
INSERT INTO `maintenance` VALUES (3, 3, '日常维护', '2024-01-12', '王维护', '对毛公鼎进行日常检查，测量环境温湿度，确保保存环境适宜。', '环境参数正常，文物状态良好。', 400.00, '2024-01-12 09:00:00', 1);
INSERT INTO `maintenance` VALUES (4, 4, '日常维护', '2024-01-13', '张维护', '对青花瓷瓶进行日常清洁，检查釉面是否有裂纹。', '釉面完好，无裂纹，状态良好。', 350.00, '2024-01-13 09:00:00', 1);
INSERT INTO `maintenance` VALUES (5, 5, '日常维护', '2024-01-14', '李维护', '对唐三彩马进行日常检查，检查色彩是否褪色。', '色彩保持良好，无明显褪色。', 380.00, '2024-01-14 09:00:00', 1);
INSERT INTO `maintenance` VALUES (6, 1, '定期检查', '2024-01-20', '王维护', '对司母戊鼎进行季度定期检查，全面检查器身、底座、铭文等各个部分，使用专业设备检测内部结构。', '经过全面检查，文物整体状态良好，内部结构稳定，无安全隐患。建议继续保持当前保存环境。', 1500.00, '2024-01-20 10:00:00', 1);
INSERT INTO `maintenance` VALUES (7, 2, '定期检查', '2024-01-21', '张维护', '对四羊方尊进行季度定期检查，检查羊身装饰是否完整，器身是否有锈蚀。', '检查结果：装饰完整，器身无锈蚀，状态良好。', 1200.00, '2024-01-21 10:00:00', 1);
INSERT INTO `maintenance` VALUES (8, 3, '定期检查', '2024-01-22', '李维护', '对毛公鼎进行定期检查，重点检查铭文清晰度，测量器身尺寸变化。', '铭文清晰可辨，器身尺寸稳定，无变化。', 1300.00, '2024-01-22 10:00:00', 1);
INSERT INTO `maintenance` VALUES (9, 6, '定期检查', '2024-01-23', '王维护', '对汝窑天青釉碗进行定期检查，检查釉面开片情况，评估保存状态。', '釉面开片自然，保存状态良好，建议继续维护。', 1100.00, '2024-01-23 10:00:00', 1);
INSERT INTO `maintenance` VALUES (10, 6, '修复处理', '2024-01-25', '赵修复', '对汝窑天青釉碗进行修复处理，发现碗口有轻微磕碰，使用专业材料进行修复，恢复原貌。', '修复完成，碗口磕碰已修复，外观恢复原状，不影响文物价值。', 3500.00, '2024-01-25 14:00:00', 1);
INSERT INTO `maintenance` VALUES (11, 11, '修复处理', '2024-01-26', '钱修复', '对汉代玉璧进行修复处理，发现玉璧边缘有裂纹，使用传统工艺进行加固修复。', '修复完成，裂纹已加固，玉璧结构稳定，可正常展出。', 2800.00, '2024-01-26 14:00:00', 1);
INSERT INTO `maintenance` VALUES (12, 1, '修复处理', '2023-12-15', '孙修复', '对司母戊鼎进行修复处理，发现底座有轻微松动，进行加固处理。', '底座已加固，连接牢固，文物可正常展出。', 4200.00, '2023-12-15 15:00:00', 1);
INSERT INTO `maintenance` VALUES (13, 4, '日常维护', '2024-02-01', '周维护', '对青花瓷瓶进行日常清洁，检查保存环境。', '状态良好，环境适宜。', 360.00, '2024-02-01 09:00:00', 1);
INSERT INTO `maintenance` VALUES (14, 5, '定期检查', '2024-02-02', '周维护', '对唐三彩马进行定期检查，全面评估保存状态。', '保存状态良好，建议继续维护。', 1250.00, '2024-02-02 10:00:00', 1);
INSERT INTO `maintenance` VALUES (15, 7, '日常维护', '2024-02-03', '周维护', '对王羲之兰亭序摹本进行日常检查，检查纸张状态。', '纸张状态良好，无虫蛀、霉变。', 420.00, '2024-02-03 09:00:00', 1);
INSERT INTO `maintenance` VALUES (16, 8, '定期检查', '2024-02-04', '吴维护', '对清明上河图摹本进行定期检查，检查画面完整性。', '画面完整，色彩保持良好。', 1350.00, '2024-02-04 10:00:00', 1);
INSERT INTO `maintenance` VALUES (17, 9, '日常维护', '2024-02-05', '吴维护', '对良渚文化玉琮进行日常清洁，检查玉质状态。', '玉质温润，状态良好。', 380.00, '2024-02-05 09:00:00', 1);
INSERT INTO `maintenance` VALUES (18, 10, '修复处理', '2024-02-06', '吴维护', '对汉代玉璧进行修复处理，修复边缘裂纹。', '修复完成，裂纹已处理。', 2900.00, '2024-02-06 14:00:00', 1);

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色代码',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, '普通用户', 'ROLE_USER', '普通注册用户', '2026-01-13 22:35:48');
INSERT INTO `role` VALUES (2, '管理员', 'ROLE_ADMIN', '系统管理员', '2026-01-13 22:35:48');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（BCrypt加密）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '账号状态：0-禁用，1-启用',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像地址',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$dt9lns3YbO6Ag3C7MuOTRuoTVY/.WfneDtcd6A2b7HxXSEaThNpeG', '系统管理员', NULL, NULL, 2, 1, NULL, '2026-01-13 22:35:59', '2026-01-13 23:12:15');
INSERT INTO `user` VALUES (2, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '张三', '13800138021', 'zhangsan@example.com', 1, 1, NULL, '2024-01-15 10:00:00', '2026-01-16 09:17:32');
INSERT INTO `user` VALUES (3, 'user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '李四', '13800138002', 'lisi@example.com', 1, 1, NULL, '2024-01-16 11:00:00', NULL);
INSERT INTO `user` VALUES (4, 'user3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '王五', '13800138003', 'wangwu@example.com', 1, 1, NULL, '2024-01-17 12:00:00', NULL);
INSERT INTO `user` VALUES (5, 'user4', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '赵六', '13800138004', 'zhaoliu@example.com', 1, 1, NULL, '2024-01-18 13:00:00', NULL);
INSERT INTO `user` VALUES (6, 'user5', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '钱七', '13800138005', 'qianqi@example.com', 1, 0, NULL, '2024-01-19 14:00:00', NULL);
INSERT INTO `user` VALUES (7, 'user6', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '孙八', '13800138006', 'sunba@example.com', 1, 1, NULL, '2024-01-20 15:00:00', NULL);
INSERT INTO `user` VALUES (8, 'user7', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '周九', '13800138007', 'zhoujiu@example.com', 1, 1, NULL, '2024-01-21 16:00:00', NULL);
INSERT INTO `user` VALUES (9, 'user8', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '吴十', '13800138008', 'wushi@example.com', 1, 1, NULL, '2024-01-22 17:00:00', NULL);
INSERT INTO `user` VALUES (10, 'test01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '测试用户01', '13900139001', 'test01@example.com', 1, 1, NULL, '2024-01-23 18:00:00', NULL);
INSERT INTO `user` VALUES (11, 'test02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pL5O', '测试用户02', '13900139002', 'test02@example.com', 1, 1, NULL, '2024-01-24 19:00:00', NULL);
INSERT INTO `user` VALUES (12, 'xiaoxin', '$2a$10$ZIEX6h/ElJZ3Xi10i6pbFOz8ruet4I9WIt4mdJBZHsqcZO1zTuOSK', '小新', '15212345678', '1@qq.com', 1, 1, NULL, '2026-01-16 09:05:10', NULL);

SET FOREIGN_KEY_CHECKS = 1;
