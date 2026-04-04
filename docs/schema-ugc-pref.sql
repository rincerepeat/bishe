-- 执行一次即可：为本地服务表增加「与 UGC 内容类型」的关联字段，用于基于用户点赞偏好的推荐排序。
-- 在 MySQL 客户端或 Navicat 中对库 ugc_platform 执行。
-- 若报错 Duplicate column name 'match_content_type'，说明已加过列，可忽略。

ALTER TABLE `services`
    ADD COLUMN `match_content_type` VARCHAR(20) NOT NULL DEFAULT 'any'
        COMMENT 'image=偏图文类服务, video=偏短视频类服务, any=不限' AFTER `rating`;

-- 示例：按业务把部分服务标成更匹配图文或视频（可按实际 id 修改）
-- UPDATE `services` SET `match_content_type` = 'image' WHERE `id` = '你的服务uuid';
-- UPDATE `services` SET `match_content_type` = 'video' WHERE `id` = '你的服务uuid';
