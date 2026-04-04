-- 将指定用户设为管理员（role 需与库中 enum 一致，一般为 admin）
-- 任选其一执行：

UPDATE `users` SET `role` = 'admin' WHERE `username` = 'demo_user' LIMIT 1;

-- 或单独管理员（密码 admin123，请登录后尽快修改）：
-- INSERT IGNORE INTO `users` (`id`, `username`, `email`, `password`, `register_date`, `status`, `role`, `created_at`, `updated_at`)
-- VALUES ('a9999999-9999-4000-8000-999999999999', 'admin', 'admin@bishe.local', 'admin123', CURDATE(), 'active', 'admin', NOW(), NOW());
