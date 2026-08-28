-- 添加测试用户数据
-- 密码说明：
-- admin123 的 BCrypt 哈希值: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- feiyi123 的 BCrypt 哈希值: $2a$10$aACnPZIJ6R9aP8jQPHB3YOzTQz5p4XQz9v9aH7c9dD8eE6fF7gG8h (示例)
-- test1111 的 BCrypt 哈希值: $2a$10$aACnZIJ6R9aP8jQPHB3YOzTQz5p4XQz9v9aH7c9dD8eE6fF7gG8h (示例)

-- 请在MySQL命令行中执行以下命令来生成正确的密码哈希值：
-- SELECT PASSWORD('feiyi123');
-- SELECT PASSWORD('test1111');

-- 由于BCrypt加密需要通过应用来验证，建议通过API注册用户

-- 如果需要直接添加用户，请先登录管理后台手动创建
-- 或者执行以下SQL（使用已知正确的密码哈希）：

-- 添加传承人用户 刘永洪（使用admin123作为临时密码，后续用户可自行修改）
INSERT INTO `user` (username, password, phone, email, role, status, admin_type, create_time, update_time)
VALUES (
    '刘永洪',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    '13900000010',
    'liuyonghong@example.com',
    2,
    1,
    0,
    NOW(),
    NOW()
) ON DUPLICATE KEY UPDATE username = '刘永洪', role = 2, status = 1;

-- 添加普通用户 test1
INSERT INTO `user` (username, password, phone, email, role, status, admin_type, create_time, update_time)
VALUES (
    'test1',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    '13800000001',
    'test1@example.com',
    1,
    1,
    0,
    NOW(),
    NOW()
) ON DUPLICATE KEY UPDATE username = 'test1', role = 1, status = 1;

-- 为传承人刘永洪创建关联的传承人记录
INSERT INTO `inheritor` (name, phone, culture_id, intro, level, status, user_id, create_time)
SELECT
    '刘永洪',
    u.phone,
    1,
    '从事剪纸艺术30年，擅长传统人物剪纸，作品多次参加国内外展览',
    '省级',
    1,
    u.id,
    NOW()
FROM `user` u
WHERE u.phone = '13900000010'
ON DUPLICATE KEY UPDATE name = '刘永洪', intro = '从事剪纸艺术30年，擅长传统人物剪纸，作品多次参加国内外展览';
