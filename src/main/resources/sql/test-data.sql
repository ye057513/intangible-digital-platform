-- 测试数据

-- 非遗项目数据
INSERT INTO `intangible_culture` (`name`, `type`, `intro`, `description`, `tags`, `status`, `view_count`, `cover_url`, `create_time`) VALUES
('剪纸', '民间艺术', '中国民间传统装饰艺术', '剪纸是一种用剪刀或刻刀在纸上剪刻图案的传统装饰艺术，历史悠久，风格独特，深受人民喜爱。', '民间艺术,剪纸,手工,装饰', 1, 1250, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=traditional%20chinese%20paper%20cutting%20art%20with%20red%20paper%20and%20scissors%20folk%20craft&image_size=portrait_4_3', NOW()),
('刺绣', '传统美术', '用绣针引彩线在织物上刺绣', '刺绣是用绣针引彩线，将设计的图案在织物上刺绣运针，以绣迹构成图案的传统工艺。', '民间艺术,刺绣,手工,纺织', 1, 980, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=traditional%20chinese%20embroidery%20art%20silk%20fabric%20colorful%20thread%20craft&image_size=portrait_4_3', NOW()),
('京剧', '传统戏剧', '中国五大戏曲剧种之首', '京剧是在徽戏和汉戏的基础上，吸收了昆曲、秦腔等剧种的优点和特长逐渐演变而成的。', '传统戏剧,京剧,戏曲,表演', 1, 2100, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=beijing%20opera%20chinese%20traditional%20theater%20costume%20performance&image_size=portrait_4_3', NOW()),
('昆曲', '传统戏剧', '百戏之祖', '昆曲是中国最古老的剧种之一，被称为"百戏之祖"，以演唱细腻、行腔优美著称。', '传统戏剧,昆曲,戏曲,表演', 1, 850, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=kunqu%20opera%20traditional%20chinese%20opera%20elegant%20performance&image_size=portrait_4_3', NOW()),
('景泰蓝', '传统技艺', '特种金属工艺品', '景泰蓝是中国著名的特种金属工艺品之一，因其在明朝景泰年间技艺最为精湛而得名。', '传统技艺,景泰蓝,金属工艺,装饰', 1, 1100, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=cloisonne%20enamel%20traditional%20chinese%20craft%20colorful%20metal%20art&image_size=portrait_4_3', NOW()),
('端午节', '民俗', '中国四大传统节日之一', '端午节是中国传统节日，为纪念爱国诗人屈原而设立，有赛龙舟、吃粽子等习俗。', '民俗,端午节,传统节日,文化', 1, 1800, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=chinese%20dragon%20boat%20festival%20traditional%20zongzi%20rice%20dumplings&image_size=portrait_4_3', NOW()),
('古琴', '传统音乐', '四艺之首', '古琴是中国最古老的弹拨乐器之一，被视为"琴棋书画"四艺之首。', '传统音乐,古琴,乐器,弹拨', 1, 720, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=guqin%20ancient%20chinese%20string%20instrument%20traditional%20music&image_size=portrait_4_3', NOW()),
('龙泉青瓷', '传统技艺', '瓷器中的翡翠', '龙泉青瓷是中国传统名瓷，以其"青如玉、明如镜、薄如纸、声如磬"的特点著称。', '传统技艺,龙泉青瓷,瓷器,陶瓷', 1, 650, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=longquan%20celadon%20porcelain%20chinese%20traditional%20ceramic%20jade%20green&image_size=portrait_4_3', NOW()),
('苏绣', '传统美术', '四大名绣之一', '苏绣是江苏地区刺绣产品的总称，其发源地在苏州一带，是中国四大名绣之一。', '传统美术,苏绣,刺绣,江苏', 1, 890, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=suzhou%20embroidery%20chinese%20traditional%20silk%20art%20delicate%20craft&image_size=portrait_4_3', NOW()),
('太极拳', '传统医药', '中国传统武术', '太极拳是一种内外兼修的传统拳术，以柔克刚、以静制动，具有强身健体的功效。', '传统医药,太极拳,武术,养生', 1, 2500, 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=tai%20chi%20chinese%20martial%20arts%20traditional%20exercise%20meditation&image_size=portrait_4_3', NOW());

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

-- 视频数据
INSERT INTO `video` (`title`, `video_url`, `cover_url`, `culture_id`, `publisher_id`, `status`, `description`, `create_time`) VALUES
('剪纸基础教程', 'https://example.com/videos/paper-cut-1.mp4', 'https://example.com/covers/paper-cut.jpg', 1, 1, 1, '剪纸艺术入门教程，适合初学者学习', NOW()),
('剪纸进阶技法', 'https://example.com/videos/paper-cut-2.mp4', 'https://example.com/covers/paper-cut2.jpg', 1, 1, 1, '剪纸进阶技巧，复杂图案制作', NOW()),
('苏绣针法教学', 'https://example.com/videos/embroidery-1.mp4', 'https://example.com/covers/embroidery.jpg', 2, 2, 1, '苏绣基础针法演示', NOW()),
('京剧 basics', 'https://example.com/videos/opera-1.mp4', 'https://example.com/covers/opera.jpg', 3, 3, 1, '京剧表演基础入门', NOW()),
('古琴入门教学', 'https://example.com/videos/guqin-1.mp4', 'https://example.com/covers/guqin.jpg', 7, 6, 1, '古琴基础指法教学', NOW()),
('太极拳24式', 'https://example.com/videos/taichi-1.mp4', 'https://example.com/covers/taichi.jpg', 10, 8, 1, '太极拳24式完整演示', NOW()),
('景泰蓝制作工艺', 'https://example.com/videos/cloisonne-1.mp4', 'https://example.com/covers/cloisonne.jpg', 5, 5, 1, '景泰蓝制作全过程', NOW()),
('昆曲牡丹亭选段', 'https://example.com/videos/kunqu-1.mp4', 'https://example.com/covers/kunqu.jpg', 4, 4, 1, '昆曲经典剧目牡丹亭选段', NOW());

-- 材料数据
INSERT INTO `material` (`name`, `culture_id`, `usage`, `source`, `description`, `create_time`) VALUES
('红纸', 1, '剪纸主要材料', '文具店、网上商城', '红色宣纸或卡纸，适合剪纸作品制作', NOW()),
('剪刀', 1, '剪纸工具', '文具店、五金店', '专业剪纸剪刀，刀口锋利', NOW()),
('绣花针', 2, '刺绣工具', '工艺品店、网上商城', '苏绣专用细针，针身细长', NOW()),
('丝绸', 2, '刺绣底料', '布料市场、专卖店', '白色或浅色丝绸面料', NOW()),
('丝线', 2, '刺绣线材', '工艺品店', '彩色丝线，分为粗细多种规格', NOW()),
('景泰蓝铜胎', 5, '制作胎体', '工艺品原料供应商', '紫铜板制作的铜胎', NOW()),
('釉料', 5, '点蓝材料', '工艺品原料供应商', '彩色釉料，用于点蓝工艺', NOW()),
('古琴弦', 7, '古琴配件', '乐器店', '琴弦，蚕丝弦或钢弦', NOW()),
('紫砂泥', 8, '紫砂壶制作', '宜兴陶瓷市场', '宜兴紫砂原矿泥料', NOW()),
('太极拳服', 10, '练功服装', '武术用品店', '白色棉麻练功服', NOW());

-- 聊天室数据
INSERT INTO `chat_room` (`name`, `description`, `culture_id`, `status`, `create_time`) VALUES
('剪纸爱好者交流群', '欢迎剪纸爱好者交流学习', 1, 1, NOW()),
('京剧票友会', '京剧爱好者交流平台', 3, 1, NOW()),
('古琴学习交流', '古琴爱好者学习交流', 7, 1, NOW()),
('太极拳交流群', '太极拳爱好者交流', 10, 1, NOW());