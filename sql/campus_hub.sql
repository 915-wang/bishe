/*
 Navicat Premium Dump SQL

 Source Server         : 本地
 Source Server Type    : MySQL
 Source Server Version : 80012 (8.0.12)
 Source Host           : localhost:3306
 Source Schema         : campus_hub

 Target Server Type    : MySQL
 Target Server Version : 80012 (8.0.12)
 File Encoding         : 65001

 Date: 07/03/2026 21:01:48
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for carousel
-- ----------------------------
DROP TABLE IF EXISTS `carousel`;
CREATE TABLE `carousel`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '图片URL',
  `link_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '跳转链接',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0=禁用, 1=启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '轮播图表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of carousel
-- ----------------------------
INSERT INTO `carousel` VALUES (1, '校园文化节盛大开幕', 'https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=1200&h=500&fit=crop', '/posts?category=2', 1, 1, '2026-02-20 08:00:00', '2026-03-01 09:00:00');
INSERT INTO `carousel` VALUES (2, '期末考试备考攻略大全', 'https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=1200&h=500&fit=crop', '/posts?category=1', 2, 1, '2026-02-25 10:30:00', '2026-03-07 20:34:30');
INSERT INTO `carousel` VALUES (3, '二手好物 物尽其用', 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=1200&h=500&fit=crop', '/posts?category=4', 3, 1, '2026-02-28 14:45:00', '2026-03-03 16:20:00');
INSERT INTO `carousel` VALUES (4, '失物招领 温暖校园', 'https://images.unsplash.com/photo-1558981403-c5f9899a28bc?w=1200&h=500&fit=crop', '/posts?category=3', 4, 1, '2026-03-01 12:00:00', '2026-03-04 13:30:00');
INSERT INTO `carousel` VALUES (6, '测试轮播图', '/uploads/2026/03/07/290e12528ffb4fcbb64d8b8b8cf039b5.jpg', '', 0, 1, '2026-03-07 20:59:40', '2026-03-07 20:59:39');

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'document' COMMENT '图标名',
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '#4F7CFF' COMMENT '颜色',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类描述',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0=禁用, 1=启用',
  `post_count` int(11) NOT NULL DEFAULT 0 COMMENT '帖子数',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '信息分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '学习交流', 'book', '#4F7CFF', '学习资料分享、考试备考经验、课程笔记交流', 1, 1, 3, '2026-03-07 19:05:25');
INSERT INTO `category` VALUES (2, '校园活动', 'calendar', '#FF6B6B', '社团活动、文艺演出、体育赛事、志愿服务', 2, 1, 3, '2026-03-07 19:05:25');
INSERT INTO `category` VALUES (3, '失物招领', 'search', '#FFB347', '寻物启示与失物招领信息发布', 3, 1, 3, '2026-03-07 19:05:25');
INSERT INTO `category` VALUES (4, '二手交易', 'shopping-cart', '#52C41A', '二手教材、电子产品、生活用品出售与求购', 4, 1, 3, '2026-03-07 19:05:25');
INSERT INTO `category` VALUES (5, '求职兼职', 'briefcase', '#722ED1', '兼职信息、实习机会、校园招聘', 5, 1, 2, '2026-03-07 19:05:25');
INSERT INTO `category` VALUES (6, '生活服务', 'home', '#13C2C2', '拼车出行、代拿快递、维修服务等生活互助', 6, 1, 1, '2026-03-07 19:05:25');

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `post_id` bigint(20) NOT NULL COMMENT '帖子ID',
  `user_id` bigint(20) NOT NULL COMMENT '评论者ID',
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '父评论ID(回复)',
  `reply_user_id` bigint(20) NULL DEFAULT NULL COMMENT '被回复用户ID',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论内容',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0=隐藏, 1=正常',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------
INSERT INTO `comment` VALUES (1, 1, 3, NULL, NULL, '太感谢了！正好在备考期末，这份攻略真的很有用！', 1, '2026-02-26 20:15:00');
INSERT INTO `comment` VALUES (2, 1, 4, NULL, NULL, '请问有线性代数的复习资料吗？', 1, '2026-02-27 09:30:00');
INSERT INTO `comment` VALUES (3, 1, 2, 2, 4, '有的，我下周整理一下发出来！', 1, '2026-02-27 14:20:00');
INSERT INTO `comment` VALUES (4, 1, 5, NULL, NULL, '收藏了，感谢博主分享！', 1, '2026-02-28 11:45:00');
INSERT INTO `comment` VALUES (5, 2, 2, NULL, NULL, '文化节好期待！去年的晚会太精彩了！', 1, '2026-02-21 16:30:00');
INSERT INTO `comment` VALUES (6, 2, 7, NULL, NULL, '摄影社会去拍吗？想要参加', 1, '2026-02-21 18:45:00');
INSERT INTO `comment` VALUES (7, 2, 3, 6, 7, '当然！摄影社每年文化节都会去记录精彩瞬间', 1, '2026-02-22 10:15:00');
INSERT INTO `comment` VALUES (8, 3, 5, NULL, NULL, '好心人一定会还给你的，加油！', 1, '2026-03-06 09:20:00');
INSERT INTO `comment` VALUES (9, 3, 6, NULL, NULL, '我帮你在班群里转发了，希望能找到', 1, '2026-03-06 11:30:00');
INSERT INTO `comment` VALUES (10, 4, 2, NULL, NULL, '高数还有吗？我想买', 1, '2026-03-01 13:40:00');
INSERT INTO `comment` VALUES (11, 4, 5, 10, 2, '我也要！', 1, '2026-03-01 15:20:00');
INSERT INTO `comment` VALUES (12, 8, 3, NULL, NULL, '价格还能再优惠一点吗', 1, '2026-03-02 10:30:00');
INSERT INTO `comment` VALUES (13, 8, 2, 12, 3, '可以面谈，私信我', 1, '2026-03-02 14:15:00');
INSERT INTO `comment` VALUES (14, 9, 4, NULL, NULL, '考研英语二78分，大佬！请问你用的什么词书？', 1, '2026-02-28 19:45:00');
INSERT INTO `comment` VALUES (15, 9, 3, 14, 4, '主要用的朱伟恋词，配合真题词汇整理', 1, '2026-02-28 08:30:00');
INSERT INTO `comment` VALUES (16, 11, 6, NULL, NULL, '我们学院要报名！请问怎么提交报名表？', 1, '2026-03-04 16:20:00');
INSERT INTO `comment` VALUES (17, 11, 5, 16, 6, '可以直接到体育部报名，或者在官网填写报名表', 1, '2026-03-04 17:50:00');
INSERT INTO `comment` VALUES (18, 9, 7, NULL, NULL, '请问作文有没有推荐的模板？', 1, '2026-03-01 12:10:00');
INSERT INTO `comment` VALUES (19, 1, 6, NULL, NULL, '楼主能分享一下期中的知识点吗？', 1, '2026-02-27 15:35:00');
INSERT INTO `comment` VALUES (20, 6, 8, NULL, NULL, '想加入摄影社！我有一台入门级单反', 1, '2026-02-19 14:25:00');
INSERT INTO `comment` VALUES (28, 1, 11, NULL, NULL, '测试评论', 1, '2026-03-07 20:53:17');
INSERT INTO `comment` VALUES (29, 4, 11, NULL, NULL, '测试咨询价格', 1, '2026-03-07 20:54:14');
INSERT INTO `comment` VALUES (30, 22, 11, NULL, NULL, '***', 0, '2026-03-07 20:59:15');
INSERT INTO `comment` VALUES (31, 22, 11, NULL, NULL, '***', 0, '2026-03-07 20:59:21');

-- ----------------------------
-- Table structure for notification
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '内容',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图',
  `type` tinyint(4) NOT NULL DEFAULT 0 COMMENT '类型: 0=普通公告, 1=重要通知, 2=活动通知',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0=草稿, 1=发布',
  `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `is_top` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `admin_id` bigint(20) NOT NULL COMMENT '发布管理员ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notification
-- ----------------------------
INSERT INTO `notification` VALUES (1, '2025-2026学年第二学期期末考试安排通知', '各位同学：\n\n2025-2026学年第二学期期末考试即将到来，现将有关事项通知如下：\n\n一、考试时间\n期末考试将于2026年3月20日至3月31日进行，具体科目考试时间请查看教务系统。\n\n二、考试注意事项\n1. 请同学们凭学生证和准考证参加考试，两证缺一不可。\n2. 考试前15分钟入场，开考30分钟后不得进入考场。\n3. 严禁携带手机等通讯工具进入考场。\n4. 考试过程中保持安静，不得有任何舞弊行为。\n\n三、缺考处理\n无故缺考者，该科目成绩记为0分，并给予相应纪律处分。\n\n请全体同学认真备考，诚信应试，祝大家考出满意成绩！\n\n教务处\n2026年3月1日', 'https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?w=800', 1, 1, 3210, 1, 1, '2026-03-01 08:00:00', '2026-03-07 20:51:20');
INSERT INTO `notification` VALUES (2, '清明节放假及返校时间安排', '各位同学、教职工：\n\n根据学校学年历安排，现将清明节放假及返校时间通知如下：\n\n放假时间：2026年4月4日（周六）至4月6日（周一）\n返校时间：2026年4月7日（周二）\n\n请同学们注意以下事项：\n1. 离校前请做好宿舍整理和贵重物品妥善保管工作\n2. 关好水、电、门窗，防止安全事故\n3. 假期注意人身和财产安全，遵守交通法规\n4. 如有特殊情况需要留校，请向辅导员申请\n\n祝大家假期愉快！\n\n学生处\n2026年3月15日', 'https://images.unsplash.com/photo-1482961674540-0b0e8363a005?w=800', 0, 1, 2159, 1, 1, '2026-03-15 09:30:00', '2026-03-07 20:53:41');
INSERT INTO `notification` VALUES (3, '关于开展宿舍安全检查的通知', '各位同学：\n\n为切实保障同学们的人身财产安全，维护良好的宿舍环境，学校将于本周对全体学生宿舍进行安全检查。\n\n检查内容包括：\n1. 违禁电器排查（热得快、大功率电器等）\n2. 私拉乱接电线情况\n3. 消防通道堵塞情况\n4. 宿舍卫生整洁状况\n\n请各位同学积极配合检查工作，自查自纠，及时整改。对于存在严重安全隐患的宿舍，将依据学校相关规定进行处理。\n\n后勤管理处\n2026年2月28日', NULL, 0, 1, 1432, 0, 1, '2026-02-28 10:00:00', '2026-02-28 10:00:00');
INSERT INTO `notification` VALUES (4, '图书馆延长开放时间通知（考试周专项）', '各位同学：\n\n为保障同学们在期末备考期间有良好的学习环境，图书馆将在考试周期间（3月20日-3月31日）延长开放时间至晚上23:00，延长服务时间将持续到考试结束。\n\n同时，图书馆将在以下时段提供热饮和小食服务：\n晚间20:00-23:00（大厅休息区）\n\n请同学们文明使用图书馆资源，保持安静，爱护公共设施。\n\n图书馆\n2026年3月5日', 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=800', 2, 1, 1877, 0, 1, '2026-03-05 14:20:00', '2026-03-07 20:53:48');
INSERT INTO `notification` VALUES (5, '关于举办2026年大学生创新创业大赛的通知', '各位同学：\n\n为激发同学们的创新意识和创业热情，培养创新型人才，学校将举办2026年大学生创新创业大赛。\n\n【参赛对象】全校在读本科生和研究生\n\n【参赛形式】\n个人或团队（2-6人）均可报名参赛\n\n【大赛赛程】\n- 报名截止：2026年3月31日\n- 初赛：2026年4月10日\n- 决赛：2026年4月20日\n\n【奖励设置】\n一等奖：5000元+荣誉证书\n二等奖：3000元+荣誉证书\n三等奖：1000元+荣誉证书\n\n详情请关注教务处官网，期待你的参与！\n\n教务处创新创业办公室', 'https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=800', 2, 1, 988, 0, 1, '2026-03-10 11:45:00', '2026-03-07 20:45:52');
INSERT INTO `notification` VALUES (7, '新增测试i公告', '测试哈哈哈', '/uploads/2026/03/07/298d66a02d364560aeef02c850fb4898.png', 1, 1, 0, 1, 1, '2026-03-07 20:57:23', '2026-03-07 20:57:30');

-- ----------------------------
-- Table structure for post
-- ----------------------------
DROP TABLE IF EXISTS `post`;
CREATE TABLE `post`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` bigint(20) NOT NULL COMMENT '发布者ID',
  `category_id` int(11) NOT NULL COMMENT '分类ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '正文内容',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '图片列表(JSON)',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格(二手交易)',
  `contact` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系方式',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态: 0=待审核, 1=已发布, 2=已拒绝',
  `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `comment_count` int(11) NOT NULL DEFAULT 0 COMMENT '评论数',
  `is_top` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `reject_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '拒绝原因',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '帖子信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post
-- ----------------------------
INSERT INTO `post` VALUES (1, 2, 1, '高等数学期末复习攻略与重点题型总结', '大家好！期末考试临近，我整理了一份高数复习攻略，涵盖极限、导数、积分、多元函数等重点章节，附有历年真题解析和常见题型归纳，希望对大家有所帮助。\n\n【复习重点】\n1. 函数极限的计算技巧（洛必达法则、等价无穷小替换）\n2. 导数与微分的几何意义及计算\n3. 不定积分与定积分的方法归纳\n4. 多元函数偏导数、全微分\n5. 级数收敛判别法\n\n有需要完整笔记的同学可以私信我，大家一起加油冲刺！', 'https://images.unsplash.com/photo-1635070041078-e363dbe005cb?w=800', '[\"https://images.unsplash.com/photo-1635070041078-e363dbe005cb?w=800\",\"https://images.unsplash.com/photo-1509228468518-180dd4864904?w=800\"]', NULL, 'QQ: 1234567890', 1, 1259, 24, 1, NULL, '2026-02-25 19:30:00', '2026-03-07 20:53:17');
INSERT INTO `post` VALUES (2, 3, 2, '2026年春季校园文化节活动通知', '各位同学大家好！\n\n一年一度的校园文化节即将盛大开幕！今年文化节以\"青春·梦想·绽放\"为主题，将举办为期一周的丰富活动。\n\n【活动安排】\n- 开幕式晚会：3月15日 19:00 大学生活动中心\n- 社团展示日：3月16日 全天 中心广场\n- 文艺汇演：3月17-18日 大礼堂\n- 知识竞赛：3月19日 图书馆报告厅\n- 闭幕式晚会：3月20日 操场\n\n欢迎全体同学踊跃参与，展现青春风采！', 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800', NULL, NULL, '学生处: 0371-88888888', 1, 2342, 45, 1, NULL, '2026-02-20 09:00:00', '2026-03-07 20:53:35');
INSERT INTO `post` VALUES (3, 4, 3, '寻找丢失的黑色双肩包 急！', '各位同学，我于昨天下午在图书馆三楼自习室丢失一个黑色双肩包（品牌：小米，包内有我的笔记本电脑、学生证、校园卡及若干重要资料）。\n\n【失物特征】\n- 颜色：黑色\n- 品牌：小米双肩包\n- 内有：联想笔记本（贴有航海王贴纸）、蓝色学生证\n- 丢失地点：图书馆三楼阅览室靠窗位置\n- 丢失时间：3月5日下午14:00-16:00\n\n如有好心人捡到，请联系我，必有酬谢！急急急！！', 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=800', NULL, NULL, '手机：138xxxxxxxx，微信同号', 1, 877, 12, 0, NULL, '2026-03-06 07:45:00', '2026-03-07 20:09:39');
INSERT INTO `post` VALUES (4, 5, 4, '出售九成新高数教材（同济大学版第七版）', '因已经修完高数课程，现出售同济大学版《高等数学》第七版上下册，九成新，几乎没有笔记，非常适合大一新生使用。\n\n【商品信息】\n- 书名：高等数学（第七版）上下册\n- 出版社：高等教育出版社\n- 成色：九成新，无破损\n- 原价：59元/册，共118元\n- 出售价：45元（两册一起）\n- 取书地点：南校区3号宿舍楼\n\n有意向的同学请私信或加微信联系！', 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=800', '[\"https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=800\",\"https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=800\"]', 45.00, '微信：study_math666', 1, 540, 9, 0, NULL, '2026-02-28 15:20:00', '2026-03-07 20:55:26');
INSERT INTO `post` VALUES (5, 6, 5, '招募课外辅导家教 高薪诚邀', '本人是工程学院大四学生，有丰富的家教经验，现承接以下科目的一对一辅导：\n\n【辅导科目】\n- 高等数学、线性代数、概率论\n- C语言、Python编程、数据结构\n- 物理（大学物理全程）\n\n【服务说明】\n- 授课形式：线下一对一或小班（2-3人）\n- 时间安排：周末及工作日晚上均可\n- 收费标准：80-120元/小时\n- 已有30余名学生通过辅导顺利过关\n\n有兴趣的同学欢迎联系！', NULL, NULL, 100.00, 'QQ: 9876543210', 1, 723, 6, 0, NULL, '2026-02-22 10:30:00', '2026-03-03 14:20:00');
INSERT INTO `post` VALUES (6, 7, 2, '摄影社招新啦！用镜头记录美好校园生活', '摄影社（Photography Club）2026年春季正式招新！\n\n我们是一个充满活力的摄影爱好者团体，每周组织外拍活动、摄影技巧分享和作品点评交流。无论你是摄影小白还是有经验的摄影爱好者，都欢迎加入！\n\n【招新信息】\n- 招新时间：即日起至3月31日\n- 招新地点：学生活动中心208室\n- 招新要求：对摄影有兴趣即可，无需经验\n- 福利：精品摄影课程、器材借用权限、参加各类比赛\n\n期待与你共同记录校园的每一个精彩瞬间！', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=800', NULL, NULL, '微信公众号：XX摄影社', 1, 1102, 19, 0, NULL, '2026-02-18 16:45:00', '2026-03-01 09:15:00');
INSERT INTO `post` VALUES (7, 8, 3, '操场附近捡到一串钥匙', '今日上午在操场北门附近捡到一串钥匙，共3把，钥匙环上挂有一个小熊挂件。\n\n如果是你丢失的请联系我认领，请描述钥匙特征和丢失时间以确认。\n\n捡到时间：今天上午9:30左右\n捡到地点：操场北门外侧花坛旁', NULL, NULL, NULL, '手机：152xxxxxxxx', 1, 421, 5, 0, NULL, '2026-03-04 10:00:00', '2026-03-04 10:00:00');
INSERT INTO `post` VALUES (8, 2, 4, '转让苹果AirPods Pro第二代 自用9成新', '因升级换代，出售自用AirPods Pro第二代，9成新，功能完好，充电盒无划痕。\n\n【商品详情】\n- 型号：AirPods Pro（第二代）\n- 成色：9成新，外观好\n- 功能：降噪、通透模式均正常\n- 电池寿命：约95%\n- 配件：原装充电盒、数据线、原装耳帽\n- 原价：1899元，出售1200元\n\n同城自取，支持当面测试验货！', 'https://images.unsplash.com/photo-1606220838315-056192d5e927?w=800', '[\"https://images.unsplash.com/photo-1606220838315-056192d5e927?w=800\"]', 1200.00, '微信：airpods_transfer', 1, 894, 14, 0, NULL, '2026-03-01 13:15:00', '2026-03-07 20:53:57');
INSERT INTO `post` VALUES (9, 3, 1, '考研英语二真题解析与备考策略分享', '备考考研英语二的同学们注意了！我今年成功上岸，考研英语二得了78分，来分享一下我的备考心得。\n\n【备考时间规划】\n- 3月-6月：打基础，背单词（推荐朱伟恋词）\n- 7月-9月：真题演练，重点练阅读\n- 10月-12月：冲刺阶段，练写作、翻译\n\n【各题型技巧】\n完型填空：注意上下文逻辑，选和文章主题契合的选项\n阅读理解：先读题再读文，定位关键词\n作文：背模板+真题范文，积累好词好句\n\n有问题的同学欢迎在评论区交流！', 'https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=800', NULL, NULL, 'QQ群: 123456789', 1, 1876, 32, 0, NULL, '2026-02-27 20:10:00', '2026-03-02 18:45:00');
INSERT INTO `post` VALUES (10, 4, 6, '拼车回武汉 本周五下午出发', '本周五（3月7日）下午3点从学校出发，目的地武汉市区，途经高速，预计4.5小时到达。\n\n【拼车信息】\n- 出发时间：3月7日 15:00\n- 出发地点：南校区正门\n- 目的地：武汉市江汉区（可商量顺路送）\n- 费用：80元/人（平摊油费高速费）\n- 剩余座位：2个\n\n有意向的同学请尽快联系，先到先得！', NULL, NULL, NULL, '手机：186xxxxxxxx', 1, 316, 4, 0, NULL, '2026-03-05 12:00:00', '2026-03-07 20:35:06');
INSERT INTO `post` VALUES (11, 5, 2, '2026年校园篮球联赛报名开始啦', '一年一度的校园篮球联赛即将开赛！欢迎各学院组队参赛，展示你们的篮球风采！\n\n【比赛信息】\n- 比赛时间：4月1日-4月20日\n- 比赛地点：体育馆及室外篮球场\n- 参赛资格：全校在读本科生、研究生均可参赛\n- 组队要求：每队10-15人，设队长1人\n- 报名截止：3月28日\n\n【奖励设置】\n冠军：奖杯+1000元奖金\n亚军：奖杯+600元奖金\n季军：奖杯+300元奖金', 'https://images.unsplash.com/photo-1546519638-68e109498ffc?w=800', NULL, NULL, '体育部：0371-77777777', 1, 1543, 28, 0, NULL, '2026-03-03 08:30:00', '2026-03-07 20:34:30');
INSERT INTO `post` VALUES (12, 6, 4, '出售大学四年全套专业课教材', '毕业清仓！出售4年积累的专业课教材，涵盖工程力学、材料力学、机械设计、自动控制等多门课程，全部八九成新。\n\n书目清单（部分）：\n1.《工程力学》刘鸿文版 - 35元\n2.《机械设计》濮良贵版 - 40元\n3.《材料力学》 - 30元\n4.《自动控制原理》 - 38元\n5.《单片机原理及应用》 - 25元\n\n打包购买另有优惠！详情请私信询问。', 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=800', NULL, NULL, '宿舍：北区7栋302', 1, 445, 7, 0, NULL, '2026-02-24 17:30:00', '2026-03-01 12:45:00');
INSERT INTO `post` VALUES (13, 7, 1, '室内设计专业作品集制作经验分享', '作为艺设学院大三的学生，今天来分享一下作品集制作的心得体会，希望对学弟学妹们有所帮助！\n\n【软件推荐】\n- Adobe Illustrator：矢量图形设计必备\n- Adobe Photoshop：图像处理与合成\n- Sketch/Figma：UI/UX设计\n- Adobe InDesign：排版与装帧\n\n【作品集要点】\n1. 主题统一、视觉风格一致\n2. 展示设计思维过程，不只是结果\n3. 每件作品配上简要的设计说明\n4. 封面设计要抓人眼球\n\n有问题的同学欢迎在评论区留言！', 'https://images.unsplash.com/photo-1561070791-2526d30994b5?w=800', NULL, NULL, '微信：design_zhaoxin', 1, 679, 11, 0, NULL, '2026-03-02 15:20:00', '2026-03-07 20:45:15');
INSERT INTO `post` VALUES (14, 8, 3, '捡到女生钱包 请认领', '今天中午在食堂二楼捡到一个粉色女生钱包，内有现金、银行卡和学生证。请失主携带相关身份证明前来认领，或者私信我。\n\n捡到地点：东区食堂二楼靠窗位置\n捡到时间：今日12:30左右', NULL, NULL, NULL, '手机：133xxxxxxxx', 1, 358, 9, 0, NULL, '2026-03-05 13:00:00', '2026-03-07 20:45:59');
INSERT INTO `post` VALUES (15, 2, 5, '招募Python学习小组成员 共同进步', '组建Python学习小组，每周定期线下学习交流，互相督促，共同进步！\n\n【小组定位】\n适合有一定编程基础，希望系统提升Python技能的同学。学习内容包括：数据分析（pandas/numpy）、机器学习入门、Web开发（Django/Flask）等。\n\n【活动安排】\n每周六下午2-5点，图书馆四楼讨论室\n\n欢迎感兴趣的同学加入，一起学习！', 'https://images.unsplash.com/photo-1587620962725-abab7fe55159?w=800', NULL, NULL, 'QQ群：987654321', 1, 523, 10, 0, NULL, '2026-02-26 18:40:00', '2026-03-07 20:36:35');
INSERT INTO `post` VALUES (21, 11, 1, '新增学习交流', '测试哈哈哈哈哈哈哈哈', '/uploads/2026/03/07/cff6f602f87346e8adcaf902b795a6b3.jpg', '[\"/uploads/2026/03/07/2a95cd9ecfc540a396141056eafde976.jpg\",\"/uploads/2026/03/07/a192e6672bc74f7ab367ae2c324187a2.png\",\"/uploads/2026/03/07/b94df44618f2471094387d77e9de290a.jpg\"]', NULL, '18545674567', 1, 2, 0, 1, NULL, '2026-03-07 20:55:01', '2026-03-07 20:55:17');
INSERT INTO `post` VALUES (22, 11, 4, '测试需要审核', '啊实打实大苏打踩踩踩踩踩', '/uploads/2026/03/07/ab923cb325dd4483b3c70169d7c48d7f.png', '[\"/uploads/2026/03/07/3c94d60e32354a2c97b9f744ffd7ce11.jpg\"]', 1500.00, '18545674567', 1, 2, 0, 0, NULL, '2026-03-07 20:58:28', '2026-03-07 21:00:02');

-- ----------------------------
-- Table structure for sensitive_word
-- ----------------------------
DROP TABLE IF EXISTS `sensitive_word`;
CREATE TABLE `sensitive_word`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `word` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '敏感词',
  `replace_with` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '***' COMMENT '替换内容',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '违规词汇' COMMENT '分类',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0=禁用, 1=启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_word`(`word` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '敏感词表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sensitive_word
-- ----------------------------
INSERT INTO `sensitive_word` VALUES (1, '赌博', '***', '违法违规', 1, '2026-01-20 10:00:00', '2026-01-20 10:00:00');
INSERT INTO `sensitive_word` VALUES (2, '诈骗', '***', '违法违规', 1, '2026-01-20 10:00:00', '2026-01-20 10:00:00');
INSERT INTO `sensitive_word` VALUES (3, '黄色', '***', '不良内容', 1, '2026-01-20 10:00:00', '2026-01-20 10:00:00');
INSERT INTO `sensitive_word` VALUES (4, '违禁药品', '***', '违法违规', 1, '2026-01-20 10:00:00', '2026-01-20 10:00:00');
INSERT INTO `sensitive_word` VALUES (5, '传销', '***', '违法违规', 1, '2026-01-20 10:00:00', '2026-01-20 10:00:00');
INSERT INTO `sensitive_word` VALUES (6, '侮辱', '***', '不文明言论', 1, '2026-01-20 10:00:00', '2026-01-20 10:00:00');
INSERT INTO `sensitive_word` VALUES (7, '谩骂', '***', '不文明言论', 1, '2026-01-20 10:00:00', '2026-01-20 10:00:00');
INSERT INTO `sensitive_word` VALUES (8, '作弊', '***', '学术不端', 1, '2026-01-20 10:00:00', '2026-01-20 10:00:00');
INSERT INTO `sensitive_word` VALUES (10, '测试敏感词', '***', '违规词汇', 1, '2026-03-07 20:57:00', '2026-03-07 20:56:59');

-- ----------------------------
-- Table structure for system_config
-- ----------------------------
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置键',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '配置值',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '描述',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of system_config
-- ----------------------------
INSERT INTO `system_config` VALUES (1, 'site_name', '青园 - 大学校园信息共享平台', '网站名称', '2026-01-15 09:00:00', '2026-03-01 10:30:00');
INSERT INTO `system_config` VALUES (2, 'site_description', '连接校园，分享生活，共建美好大学时光', '网站描述', '2026-01-15 09:00:00', '2026-03-01 10:30:00');
INSERT INTO `system_config` VALUES (3, 'post_audit_enabled', 'true', '是否开启帖子审核', '2026-01-15 09:00:00', '2026-03-01 10:30:00');
INSERT INTO `system_config` VALUES (4, 'max_images_per_post', '9', '每帖最多图片数', '2026-01-15 09:00:00', '2026-03-01 10:30:00');
INSERT INTO `system_config` VALUES (5, 'upload_max_size', '10', '上传文件最大MB数', '2026-01-15 09:00:00', '2026-03-01 10:30:00');
INSERT INTO `system_config` VALUES (6, 'contact_email', 'admin@campus.edu.cn', '联系邮箱', '2026-01-15 09:00:00', '2026-03-01 10:30:00');
INSERT INTO `system_config` VALUES (7, 'icp_number', '备案号：粤ICP备XXXXXXXX号', 'ICP备案号', '2026-01-15 09:00:00', '2026-03-01 10:30:00');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码(加密)',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像URL',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `student_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '学号',
  `college` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '学院',
  `role` tinyint(4) NOT NULL DEFAULT 0 COMMENT '角色: 0=普通用户, 1=管理员',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0=冻结, 1=正常',
  `post_count` int(11) NOT NULL DEFAULT 0 COMMENT '发帖数',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$XritFiGrDBpy3/xzbtI4GeMabEoCrWgRg3MerYFUuS16q.trbR8y2', '超级管理员', 'https://api.dicebear.com/7.x/avataaars/svg?seed=admin', 'admin@campus.edu.cn', NULL, NULL, '信息管理中心', 1, 1, 0, '2026-01-15 10:00:00', '2026-03-07 19:52:53');
INSERT INTO `user` VALUES (2, 'zhangwei', '$2a$10$XritFiGrDBpy3/xzbtI4GeMabEoCrWgRg3MerYFUuS16q.trbR8y2', '张威', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhangwei', 'zhangwei@stu.edu.cn', NULL, '2021001001', '计算机学院', 0, 1, 8, '2026-02-01 14:30:00', '2026-03-07 19:52:53');
INSERT INTO `user` VALUES (3, 'liming', '$2a$10$XritFiGrDBpy3/xzbtI4GeMabEoCrWgRg3MerYFUuS16q.trbR8y2', '李明', 'https://api.dicebear.com/7.x/avataaars/svg?seed=liming', 'liming@stu.edu.cn', NULL, '2021002003', '经济管理学院', 0, 1, 5, '2026-02-10 09:15:00', '2026-03-07 19:52:53');
INSERT INTO `user` VALUES (4, 'wangfang', '$2a$10$XritFiGrDBpy3/xzbtI4GeMabEoCrWgRg3MerYFUuS16q.trbR8y2', '王芳', 'https://api.dicebear.com/7.x/avataaars/svg?seed=wangfang', 'wangfang@stu.edu.cn', NULL, '2022003002', '外国语学院', 0, 1, 6, '2026-02-15 16:40:00', '2026-03-07 19:52:53');
INSERT INTO `user` VALUES (5, 'chenxiao', '$2a$10$XritFiGrDBpy3/xzbtI4GeMabEoCrWgRg3MerYFUuS16q.trbR8y2', '陈晓', 'https://api.dicebear.com/7.x/avataaars/svg?seed=chenxiao', 'chenxiao@stu.edu.cn', NULL, '2022004010', '理学院', 0, 1, 4, '2026-02-20 11:25:00', '2026-03-07 19:52:53');
INSERT INTO `user` VALUES (6, 'liuyang', '$2a$10$XritFiGrDBpy3/xzbtI4GeMabEoCrWgRg3MerYFUuS16q.trbR8y2', '刘阳', 'https://api.dicebear.com/7.x/avataaars/svg?seed=liuyang', 'liuyang@stu.edu.cn', NULL, '2020005088', '工程学院', 0, 1, 7, '2026-01-25 13:50:00', '2026-03-07 19:52:53');
INSERT INTO `user` VALUES (7, 'zhaoxin', '$2a$10$XritFiGrDBpy3/xzbtI4GeMabEoCrWgRg3MerYFUuS16q.trbR8y2', '赵欣', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhaoxin', 'zhaoxin@stu.edu.cn', NULL, '2023006012', '艺术设计学院', 0, 1, 3, '2026-02-28 18:20:00', '2026-03-07 19:52:53');
INSERT INTO `user` VALUES (8, 'sunhao', '$2a$10$XritFiGrDBpy3/xzbtI4GeMabEoCrWgRg3MerYFUuS16q.trbR8y2', '孙浩', 'https://api.dicebear.com/7.x/avataaars/svg?seed=sunhao', 'sunhao@stu.edu.cn', NULL, '2021007035', '医学院', 0, 0, 5, '2026-03-02 20:45:00', '2026-03-07 19:52:53');
INSERT INTO `user` VALUES (11, 'test', '$2a$10$MtX49bZ5ZTK9Ek79LdGfceRu8dUCSv4LG7VZvifUMWRbJj1bONSDa', '牛魔王', 'https://api.dicebear.com/7.x/avataaars/svg?seed=test', 'admin@qq.com', '18545674567', '20260001', '测试学院', 0, 1, 2, '2026-03-07 20:52:38', '2026-03-07 20:58:28');

SET FOREIGN_KEY_CHECKS = 1;
