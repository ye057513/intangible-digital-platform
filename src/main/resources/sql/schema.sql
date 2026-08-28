-- ========================================
-- 非遗文化数字化传承平台 数据库建表脚本
-- ========================================

-- 现有表字段扩展
-- ----------------------------------------

-- user 表新增字段
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL';
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `bio` VARCHAR(500) DEFAULT NULL COMMENT '个人简介';
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `admin_type` INT DEFAULT 0 COMMENT '管理员类型：0-非管理员，1-默认管理员，2-授权管理员';

-- inheritor 表新增字段
ALTER TABLE `inheritor` ADD COLUMN IF NOT EXISTS `user_id` BIGINT DEFAULT NULL COMMENT '关联用户账号ID';
ALTER TABLE `inheritor` ADD COLUMN IF NOT EXISTS `background` TEXT DEFAULT NULL COMMENT '传承背景';
ALTER TABLE `inheritor` ADD COLUMN IF NOT EXISTS `level` VARCHAR(50) DEFAULT NULL COMMENT '级别（如国家级、省级）';
ALTER TABLE `inheritor` ADD COLUMN IF NOT EXISTS `status` INT DEFAULT 0 COMMENT '状态：0-待审核，1-通过，2-禁用';
ALTER TABLE `inheritor` ADD COLUMN IF NOT EXISTS `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- intangible_culture 表新增字段
ALTER TABLE `intangible_culture` ADD COLUMN IF NOT EXISTS `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签（逗号分隔，如"民间艺术,剪纸,手工"）';
ALTER TABLE `intangible_culture` ADD COLUMN IF NOT EXISTS `status` INT DEFAULT 0 COMMENT '状态：0-待审核，1-已发布，2-已下架';
ALTER TABLE `intangible_culture` ADD COLUMN IF NOT EXISTS `view_count` INT DEFAULT 0 COMMENT '浏览量';

-- 新建表
-- ----------------------------------------

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `target_type` VARCHAR(50) NOT NULL COMMENT '评论目标类型：culture/video/news',
    `target_id` BIGINT NOT NULL COMMENT '评论目标ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID（回复功能）',
    `likes` INT DEFAULT 0 COMMENT '点赞数',
    `status` INT DEFAULT 1 COMMENT '状态：0-删除，1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_target` (`target_type`, `target_id`),
    INDEX `idx_parent_id` (`parent_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 评论点赞表（一个用户对一条评论只能点赞一次）
CREATE TABLE IF NOT EXISTS `comment_like` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `comment_id` BIGINT NOT NULL COMMENT '评论ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
    INDEX `idx_comment_id` (`comment_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞表';

-- 视频表
CREATE TABLE IF NOT EXISTS `video` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `title` VARCHAR(200) NOT NULL COMMENT '视频标题',
    `video_url` VARCHAR(500) NOT NULL COMMENT '视频文件URL',
    `cover_url` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
    `culture_id` BIGINT DEFAULT NULL COMMENT '关联非遗项目ID',
    `publisher_id` BIGINT DEFAULT NULL COMMENT '发布人ID（传承人的userId）',
    `status` INT DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已下架',
    `description` TEXT COMMENT '视频描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_culture_id` (`culture_id`),
    INDEX `idx_publisher_id` (`publisher_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='视频表';

-- 材料表
CREATE TABLE IF NOT EXISTS `material` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `name` VARCHAR(200) NOT NULL COMMENT '材料名称',
    `culture_id` BIGINT DEFAULT NULL COMMENT '关联非遗项目ID',
    `usage` VARCHAR(500) DEFAULT NULL COMMENT '用途',
    `source` VARCHAR(500) DEFAULT NULL COMMENT '获取渠道',
    `description` TEXT COMMENT '详细描述',
    `image_url` VARCHAR(500) DEFAULT NULL COMMENT '材料图片URL',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_culture_id` (`culture_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='材料表';

-- 聊天室表
CREATE TABLE IF NOT EXISTS `chat_room` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '房间名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '房间描述',
    `culture_id` BIGINT DEFAULT NULL COMMENT '关联非遗项目ID',
    `status` INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `meeting_status` INT DEFAULT 0 COMMENT '会议状态：0-无会议，1-会议进行中',
    `meeting_host_id` BIGINT DEFAULT NULL COMMENT '当前会议发起人ID',
    `meeting_start_time` DATETIME DEFAULT NULL COMMENT '会议开始时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_culture_id` (`culture_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天室表';

-- 聊天消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `room_id` BIGINT NOT NULL COMMENT '所属房间ID',
    `sender_id` BIGINT NOT NULL COMMENT '发送者用户ID',
    `sender_name` VARCHAR(100) DEFAULT NULL COMMENT '发送者名称',
    `sender_role` INT DEFAULT 1 COMMENT '发送者系统角色：1-普通用户，2-传承人，3-管理员',
    `receiver_id` BIGINT DEFAULT NULL COMMENT '接收者用户ID（预留）',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_room_id` (`room_id`),
    INDEX `idx_sender_id` (`sender_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天消息表';

-- 学习记录表
CREATE TABLE IF NOT EXISTS `learning_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `culture_id` BIGINT DEFAULT NULL COMMENT '非遗项目ID',
    `video_id` BIGINT DEFAULT NULL COMMENT '视频ID（可选）',
    `duration` INT DEFAULT 0 COMMENT '学习时长（秒）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_culture_id` (`culture_id`),
    INDEX `idx_video_id` (`video_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习记录表';

-- 用户标签表
CREATE TABLE IF NOT EXISTS `user_tag` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `tag` VARCHAR(100) NOT NULL COMMENT '标签名称',
    `weight` DOUBLE DEFAULT 0.0 COMMENT '标签权重（0.0-1.0）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_tag` (`tag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户标签表';

-- 内容审核表
CREATE TABLE IF NOT EXISTS `content_audit` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `target_type` VARCHAR(50) NOT NULL COMMENT '审核目标类型：video/culture',
    `target_id` BIGINT NOT NULL COMMENT '审核目标ID',
    `status` INT DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-拒绝',
    `auditor_id` BIGINT DEFAULT NULL COMMENT '审核员ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_target` (`target_type`, `target_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_auditor_id` (`auditor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='内容审核表';

-- 分类表
CREATE TABLE IF NOT EXISTS `culture_category` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID（0表示顶级分类）',
    `level` INT DEFAULT 1 COMMENT '层级（1=一级，2=二级，3=三级）',
    `sort_order` INT DEFAULT 0 COMMENT '排序（数字越小越靠前）',
    `status` INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_parent_id` (`parent_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='非遗分类表';

-- 插入默认管理员数据（admin_type=1 为默认超级管理员）
INSERT INTO `user` (username, password, phone, email, role, status, admin_type, create_time, update_time) 
VALUES (
    'admin', 
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 
    '13800000000', 
    'admin@example.com', 
    3, 
    1,
    1,
    NOW(), 
    NOW()
) ON DUPLICATE KEY UPDATE admin_type = 1;
INSERT INTO `culture_category` (`name`, `parent_id`, `level`, `sort_order`, `status`) VALUES 
('民间艺术', 0, 1, 1, 1),
('传统戏剧', 0, 1, 2, 1),
('传统技艺', 0, 1, 3, 1),
('传统医药', 0, 1, 4, 1),
('民俗', 0, 1, 5, 1),
('传统音乐', 0, 1, 6, 1),
('传统舞蹈', 0, 1, 7, 1),
('传统美术', 0, 1, 8, 1);

-- 子分类
INSERT INTO `culture_category` (`name`, `parent_id`, `level`, `sort_order`, `status`) VALUES 
('昆曲', 2, 2, 1, 1),
('京剧', 2, 2, 2, 1),
('越剧', 2, 2, 3, 1);

-- ========================================
-- 测试数据
-- ========================================

-- 非遗项目数据
INSERT INTO `intangible_culture` (`name`, `type`, `intro`, `description`, `tags`, `status`, `view_count`, `create_time`) VALUES
('剪纸', '民间艺术', '中国民间传统装饰艺术', '剪纸是一种用剪刀或刻刀在纸上剪刻图案的传统装饰艺术，历史悠久，风格独特，深受人民喜爱。', '民间艺术,剪纸,手工,装饰', 1, 1250, NOW()),
('刺绣', '传统美术', '用绣针引彩线在织物上刺绣', '刺绣是用绣针引彩线，将设计的图案在织物上刺绣运针，以绣迹构成图案的传统工艺。', '民间艺术,刺绣,手工,纺织', 1, 980, NOW()),
('京剧', '传统戏剧', '中国五大戏曲剧种之首', '京剧是在徽戏和汉戏的基础上，吸收了昆曲、秦腔等剧种的优点和特长逐渐演变而成的。', '传统戏剧,京剧,戏曲,表演', 1, 2100, NOW()),
('昆曲', '传统戏剧', '百戏之祖', '昆曲是中国最古老的剧种之一，被称为"百戏之祖"，以演唱细腻、行腔优美著称。', '传统戏剧,昆曲,戏曲,表演', 1, 850, NOW()),
('景泰蓝', '传统技艺', '特种金属工艺品', '景泰蓝是中国著名的特种金属工艺品之一，因其在明朝景泰年间技艺最为精湛而得名。', '传统技艺,景泰蓝,金属工艺,装饰', 1, 1100, NOW()),
('端午节', '民俗', '中国四大传统节日之一', '端午节是中国传统节日，为纪念爱国诗人屈原而设立，有赛龙舟、吃粽子等习俗。', '民俗,端午节,传统节日,文化', 1, 1800, NOW()),
('古琴', '传统音乐', '四艺之首', '古琴是中国最古老的弹拨乐器之一，被视为"琴棋书画"四艺之首。', '传统音乐,古琴,乐器,弹拨', 1, 720, NOW()),
('龙泉青瓷', '传统技艺', '瓷器中的翡翠', '龙泉青瓷是中国传统名瓷，以其"青如玉、明如镜、薄如纸、声如磬"的特点著称。', '传统技艺,龙泉青瓷,瓷器,陶瓷', 1, 650, NOW()),
('苏绣', '传统美术', '四大名绣之一', '苏绣是江苏地区刺绣产品的总称，其发源地在苏州一带，是中国四大名绣之一。', '传统美术,苏绣,刺绣,江苏', 1, 890, NOW()),
('太极拳', '传统医药', '中国传统武术', '太极拳是一种内外兼修的传统拳术，以柔克刚、以静制动，具有强身健体的功效。', '传统医药,太极拳,武术,养生', 1, 2500, NOW());

-- 传承人数据
INSERT INTO `inheritor` (`name`, `phone`, `culture_id`, `intro`, `level`, `status`, `create_time`) VALUES
('张小红', '13900000001', 1, '从事剪纸艺术40年，作品多次获奖，国家级非遗传承人', '国家级', 1, NOW()),
('李秀英', '13900000002', 2, '苏绣世家第五代传承人，作品被多家博物馆收藏', '省级', 1, NOW()),
('王建国', '13900000003', 3, '著名京剧表演艺术家，梅派传人，从事京剧表演50年', '国家级', 1, NOW()),
('陈淑芳', '13900000004', 4, '昆曲表演艺术家，主攻闺门旦，嗓音甜美圆润', '省级', 1, NOW()),
('赵明华', '13900000005', 5, '景泰蓝制作技艺传承人，多次参加国际工艺美术展览', '市级', 1, NOW()),
('刘建华', '13900000006', 7, '古琴演奏家，古琴制作技艺传承人', '国家级', 1, NOW()),
('周美珍', '13900000007', 9, '苏绣高级工艺师，作品多次获得国家级奖项', '省级', 1, NOW()),
('吴振宇', '13900000008', 10, '陈式太极拳嫡传弟子，国际太极拳比赛冠军', '国家级', 1, NOW());

-- 视频数据（12个精品教程）
INSERT INTO `video` (`title`, `video_url`, `cover_url`, `culture_id`, `publisher_id`, `status`, `description`, `view_count`, `create_time`) VALUES
('剪纸基础入门教程', 'https://example.com/videos/paper-cut-1.mp4', 'https://example.com/covers/paper-cut.jpg', 1, 1, 1, '从零开始学习剪纸艺术，掌握基本折纸和剪裁技巧', 12580, NOW()),
('苏绣针法详解 - 平绣篇', 'https://example.com/videos/embroidery-1.mp4', 'https://example.com/covers/embroidery.jpg', 2, 2, 1, '详细讲解苏绣平绣技法，适合初学者入门学习', 9860, NOW()),
('京剧脸谱绘制技艺', 'https://example.com/videos/opera-1.mp4', 'https://example.com/covers/opera.jpg', 3, 3, 1, '国家级传承人亲授京剧脸谱绘制全过程', 15230, NOW()),
('昆曲《牡丹亭》选段赏析', 'https://example.com/videos/kunqu-1.mp4', 'https://example.com/covers/kunqu.jpg', 4, 4, 1, '经典昆曲唱段解析，感受中国戏曲之美', 8750, NOW()),
('景泰蓝制作工艺全流程', 'https://example.com/videos/cloisonne-1.mp4', 'https://example.com/covers/cloisonne.jpg', 5, 5, 1, '探访景泰蓝工坊，揭秘掐丝珐琅的精湛工艺', 11200, NOW()),
('古琴演奏基础指法', 'https://example.com/videos/guqin-1.mp4', 'https://example.com/covers/guqin.jpg', 7, 6, 1, '学习古琴基本指法和经典曲目《流水》', 7680, NOW()),
('龙泉青瓷烧制技术', 'https://example.com/videos/longquan-1.mp4', 'https://example.com/covers/longquan.jpg', 8, 6, 1, '千年青瓷烧制秘技，从制坯到入窑全程记录', 9340, NOW()),
('太极拳二十四式教学', 'https://example.com/videos/taichi-1.mp4', 'https://example.com/covers/taichi.jpg', 10, 8, 1, '简化太极拳套路教学，强身健体首选', 18650, NOW()),
('端午节粽子包法大全', 'https://example.com/videos/dragonboat-1.mp4', 'https://example.com/covers/dragonboat.jpg', 6, 3, 1, '南北粽子包法大比拼，甜粽咸粽总有一款适合你', 14200, NOW()),
('刺绣图案设计入门', 'https://example.com/videos/design-1.mp4', 'https://example.com/covers/design.jpg', 2, 2, 1, '学习传统刺绣图案设计原理和色彩搭配技巧', 6540, NOW()),
('皮影戏表演艺术', 'https://example.com/videos/shadow-1.mp4', 'https://example.com/covers/shadow.jpg', 1, 1, 1, '了解皮影戏的历史渊源和操作技巧', 5890, NOW()),
('中医针灸基础理论', 'https://example.com/videos/acupuncture-1.mp4', 'https://example.com/covers/acupuncture.jpg', 10, 8, 1, '传承千年的中医智慧，了解人体经络和穴位', 12340, NOW());

-- 材料数据（16种专业材料）
INSERT INTO `material` (`name`, `culture_id`, `usage`, `source`, `description`, `create_time`) VALUES
('宣纸', 1, '剪纸、书法、国画创作的基础材料', '安徽泾县传统手工造纸作坊', '选用优质青檀皮和沙田稻草，经过蒸煮、制浆、捞纸等108道工序制成。纸质洁白、柔韧、吸墨性好，是中国传统艺术创作的首选纸张。分为生宣、熟宣、半熟宣三种类型，适用于不同创作需求。', NOW()),
('红纸', 1, '剪纸专用红色纸张，用于制作窗花、喜字等', '各地文具店或专业剪纸用品店', '采用特殊工艺染色的优质纸张，色泽鲜艳持久，不易褪色。有单面红和双面红两种规格，厚度从薄型到加厚型可选，适合不同复杂程度的剪纸作品使用。', NOW()),
('蚕丝线', 2, '苏绣、湘绣等刺绣工艺的主要缝纫材料', '苏州刺绣研究所指定供应商', '精选上等桑蚕丝捻制而成，光泽柔和、质地坚韧、色彩丰富。按粗细分为1-16丝等多个规格，颜色超过1200种。具有不易起毛、不易褪色、手感顺滑等特点，是高档刺绣作品的理想用线。', NOW()),
('缎面底料', 2, '刺绣作品的载体面料，用于苏绣、蜀绣等', '杭州丝绸厂、南京云锦研究所', '采用真丝织造的平滑缎面织物，表面光亮如镜，触感柔软细腻。常用的有软缎、织锦缎、古香缎等品种，颜色以浅色系为主（如米白、淡黄、浅蓝），以便更好地衬托绣线的色彩效果。', NOW()),
('京剧脸谱颜料', 3, '绘制京剧脸谱的专用矿物颜料', '中国京剧院脸谱研究室特供', '由朱砂、石青、石绿、赭石等天然矿物研磨而成，加入动物胶调和。色彩饱和度高、覆盖力强、经久不褪色。主要包含红、白、黑、黄、蓝、绿、紫、金、银九种基本色，可调配出上百种中间色。', NOW()),
('铜胎', 5, '景泰蓝制作的金属胎体，决定器物的基本造型', '北京珐琅厂定制加工', '采用纯度99.9%的紫铜板，经剪切、锤揲、焊接成型。胎体厚度均匀（通常1-2mm），表面平整光滑，无砂眼气孔。常见器型有瓶、盘、碗、罐、鼎等，也可根据设计要求定制异形胎体。', NOW()),
('掐丝', 5, '景泰蓝工艺中用于粘焊图案轮廓的扁铜丝', '北京工艺美术集团供应', '直径0.3-0.8mm的紫铜丝，经退火处理后变得柔软易弯。工匠需根据图纸将铜丝掐成各种图案纹样，再用白芨胶粘在铜胎上，经高温烧结后与胎体牢固结合。一根1米长的铜丝可掐制约15cm²的图案面积。', NOW()),
('珐琅釉料', 5, '填充于掐丝轮廓内的彩色玻璃质涂料', '北京珐琅厂配方研制', '由石英、长石、硼砂、氧化金属等原料配制，经1300℃高温熔炼后淬冷成颗粒状。常用颜色有宝蓝、浅蓝、大红、墨绿、鹅黄、白色等数十种，每种颜色的熔点和流动性略有不同，需掌握好填料厚度和烧制温度。', NOW()),
('老杉木', 7, '制作古琴琴身的主体木材', '四川、贵州深山老林采伐', '选用树龄200年以上的天然枯死杉木，经自然风干5-10年方可使用。木质轻软、纹理直顺、共振性能优异。面板多用梧桐木或梓木，底板用梓木或硬杂木，两者通过漆灰粘合形成共鸣箱体。', NOW()),
('丝弦/钢弦', 7, '古琴的发声部件，决定音色品质', '苏州民族乐器一厂、北京星海钢琴厂', '传统使用蚕丝制成的丝弦，音色温润古朴但音量较小；现代多采用尼龙钢丝弦，音量大且音色明亮。标准古琴有七根弦，从外向内依次为一至七弦，音高分别为C-D-F-G-A-C-D（散音）。', NOW()),
('龙泉瓷土', 8, '烧制龙泉青瓷的基础原料', '浙江龙泉当地瓷土矿', '由高岭土、石英、长石等矿物按特定比例配制而成，含铁量约2%。经粉碎、淘洗、陈腐、练泥等工序处理后的坯料具有良好的可塑性和干燥强度，烧成后呈青灰色或灰白色胎体，为釉色发色提供良好基底。', NOW()),
('石灰碱釉', 8, '龙泉青瓷的标志性青绿色釉料', '龙泉青瓷研究所秘方配制', '以石灰石、草木灰、石英、长石等为助熔剂，加入少量氧化铁（Fe2O3含量0.8-1.5%）作为着色剂。在还原气氛下1300℃左右烧成，呈现"千峰翠色"般的青绿釉色。著名的粉青、梅子青即是通过控制釉层厚度和烧成曲线实现的。', NOW()),
('糯米粽叶', 6, '包裹粽子的天然植物叶片', '湖南岳阳、湖北宜昌等地采集', '选用新鲜宽大、无病虫害的箬竹叶片，采摘后经清洗、煮沸、晾干处理。好的粽叶应呈翠绿色、质地柔韧、清香宜人。每片长约20-30cm、宽5-8cm，可包裹150g左右的糯米粽子。使用前需提前浸泡软化。', NOW()),
('五彩丝线', 6, '制作香囊、编织五彩绳的彩色棉线', '苏州刺绣线厂生产', '采用优质长绒棉纱染色而成，红、黄、蓝、绿、紫五色代表五行相生之意。线径约1mm，结实耐用不褪色。常用于编制端午节的五彩手绳、挂饰香囊，也用于缝制虎头鞋、五毒肚兜等民俗服饰配件。', NOW()),
('艾草与菖蒲', 6, '端午节悬挂于门楣的驱邪避疫植物', '河南南阳艾草种植基地、湖北洪湖菖蒲产区', '艾草选择叶片肥厚、香气浓郁的三年陈艾；菖蒲选取根茎粗壮、叶片修长的水菖蒲。民间认为二者可驱除蚊虫、净化空气、辟邪消灾。常捆扎成束倒挂门首，或切碎后点燃熏屋，是端午节最具代表性的植物符号。', NOW()),
('朱砂', 10, '太极拳练习时印在拳谱上的红色印记', '贵州铜仁朱砂矿区', '天然硫化汞矿物，呈鲜红色或暗红色块状或粉末状。在中国传统文化中象征阳气、正气，有镇惊安神、解毒防腐之功效。老一辈拳师习惯用朱砂笔在传授的拳谱上批注要领，以示郑重传承。', NOW());

-- 聊天室数据
INSERT INTO `chat_room` (`name`, `description`, `culture_id`, `status`, `create_time`) VALUES
('剪纸爱好者交流群', '欢迎剪纸爱好者交流学习', 1, 1, NOW()),
('京剧票友会', '京剧爱好者交流平台', 3, 1, NOW()),
('古琴学习交流', '古琴爱好者学习交流', 7, 1, NOW()),
('太极拳交流群', '太极拳爱好者交流', 10, 1, NOW());
