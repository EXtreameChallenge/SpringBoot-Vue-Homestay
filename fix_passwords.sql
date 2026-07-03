-- 快速修复：将数据库中所有明文密码更新为BCrypt哈希
-- 在MySQL中执行此脚本即可，无需重新导入整个库
USE `homestay`;

-- 更新系统用户密码（admin等）
UPDATE `sys_user` SET `password` = '$2a$10$RaINBk/KAMHz3sfB/kUV6OLvmsKcj18epkr7dXShw6l0NPBaUdNfy' WHERE `password` = '123456';

-- 更新前台用户密码
UPDATE `h_user` SET `password` = '$2a$10$RaINBk/KAMHz3sfB/kUV6OLvmsKcj18epkr7dXShw6l0NPBaUdNfy' WHERE `password` = '123456';

-- 验证：查看更新结果
SELECT 'sys_user' AS table_name, COUNT(*) AS updated_count FROM `sys_user` WHERE `password` LIKE '$2a$%'
UNION ALL
SELECT 'h_user' AS table_name, COUNT(*) AS updated_count FROM `h_user` WHERE `password` LIKE '$2a$%';
