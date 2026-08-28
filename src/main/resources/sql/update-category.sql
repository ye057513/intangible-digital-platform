-- 添加category_id字段到intangible_culture表
ALTER TABLE `intangible_culture` ADD COLUMN IF NOT EXISTS `category_id` BIGINT DEFAULT NULL COMMENT '关联分类ID';

-- 创建索引
CREATE INDEX IF NOT EXISTS `idx_category_id` ON `intangible_culture` (`category_id`);

-- 更新非遗项目的分类ID
-- 民间艺术
UPDATE `intangible_culture` SET `category_id` = 1 WHERE `type` = '民间艺术';

-- 传统戏剧
UPDATE `intangible_culture` SET `category_id` = 2 WHERE `type` = '传统戏剧';

-- 传统技艺
UPDATE `intangible_culture` SET `category_id` = 3 WHERE `type` = '传统技艺';

-- 传统医药
UPDATE `intangible_culture` SET `category_id` = 4 WHERE `type` = '传统医药';

-- 民俗
UPDATE `intangible_culture` SET `category_id` = 5 WHERE `type` = '民俗';

-- 传统音乐
UPDATE `intangible_culture` SET `category_id` = 6 WHERE `type` = '传统音乐';

-- 传统美术
UPDATE `intangible_culture` SET `category_id` = 8 WHERE `type` = '传统美术';

-- 查看更新结果
SELECT `id`, `name`, `type`, `category_id` FROM `intangible_culture`;
