-- 球迷说查找用户：260 / 400260 是 UED 客服，400426 是 UED 活动运营专员。
-- 同号已经被别人占用时不改。

INSERT INTO `im_user` (`id`, `user_name`, `nick_name`, `head_image`, `head_image_thumb`, `password`, `sex`, `type`, `signature`, `status`, `is_banned`, `talk_enabled`, `talk_slug`, `merchant_no`)
SELECT 400260, '260', 'UED 客服',
  'https://zhiquan.78chat0.com/static/cs/ued-400260.jpg',
  'https://zhiquan.78chat0.com/static/cs/ued-400260.jpg',
  'bot_disabled_login', 0, 1, '24小时在线官网客服', 0, 0, 1, 'u400260', 'sport'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `im_user` WHERE `id` = 400260 OR `user_name` IN ('260', '400260'));

INSERT INTO `im_user` (`id`, `user_name`, `nick_name`, `head_image`, `head_image_thumb`, `password`, `sex`, `type`, `signature`, `status`, `is_banned`, `talk_enabled`, `talk_slug`, `merchant_no`)
SELECT 400426, '400426', 'UED 活动运营专员',
  'https://zhiquan.78chat0.com/static/cs/ued-400426.jpg',
  'https://zhiquan.78chat0.com/static/cs/ued-400426.jpg',
  'bot_disabled_login', 0, 1, '上班时间 10:00-19:00 (周六日休息) 永久域名：ut88.me', 0, 0, 1, 'u400426', 'sport'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `im_user` WHERE `id` = 400426 OR `user_name` = '400426');

UPDATE `im_user`
SET `user_name` = '260',
    `nick_name` = 'UED 客服',
    `signature` = '24小时在线官网客服',
    `head_image` = 'https://zhiquan.78chat0.com/static/cs/ued-400260.jpg',
    `head_image_thumb` = 'https://zhiquan.78chat0.com/static/cs/ued-400260.jpg',
    `status` = 0,
    `is_banned` = 0,
    `talk_enabled` = 1
WHERE `id` = 400260 AND `user_name` IN ('260', '400260');

UPDATE `im_user`
SET `nick_name` = 'UED 活动运营专员',
    `signature` = '上班时间 10:00-19:00 (周六日休息) 永久域名：ut88.me',
    `head_image` = 'https://zhiquan.78chat0.com/static/cs/ued-400426.jpg',
    `head_image_thumb` = 'https://zhiquan.78chat0.com/static/cs/ued-400426.jpg',
    `status` = 0,
    `is_banned` = 0,
    `talk_enabled` = 1
WHERE `id` = 400426 AND `user_name` = '400426';
