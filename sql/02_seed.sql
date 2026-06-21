-- =====================================================================
-- 测试工具平台 - 初始化种子数据
-- 默认登录账号: admin / admin123     tester / admin123
-- =====================================================================
USE `test_tool`;

-- 用户（密码均为 admin123 的 BCrypt 值）
INSERT INTO `sys_user` (`id`, `username`, `nickname`, `password`, `email`, `status`, `create_time`) VALUES
(1, 'admin',  '超级管理员', '$2a$10$N1.wr/uFCVan19jG/5IXN.lYWTX0FR5K4JSFF5pLiK13kwZN.itkK', 'admin@test.local', '0', NOW()),
(2, 'tester', '测试工程师', '$2a$10$N1.wr/uFCVan19jG/5IXN.lYWTX0FR5K4JSFF5pLiK13kwZN.itkK', 'tester@test.local', '0', NOW());

-- 角色
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `sort`, `status`, `create_time`) VALUES
(1, '超级管理员', 'admin',  1, '0', NOW()),
(2, '测试工程师', 'tester', 2, '0', NOW());

-- 用户-角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2);

-- 菜单（目录 M / 菜单 C）
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `create_time`) VALUES
(1,  0, '工作台',     'C', '/workbench', 'workbench/index', 'workbench:view',     'Monitor',   1, '0', NOW()),
(2,  0, '快捷访问',   'C', '/quicklink', 'quicklink/index', 'quicklink:link:list','Link',      2, '0', NOW()),
(10, 0, 'ADB 管理',   'M', '/adb',       NULL,              NULL,                 'Cellphone', 3, '0', NOW()),
(11, 10,'设备与应用', 'C', 'device',     'adb/device',      'adb:device:list',    'Iphone',    1, '0', NOW()),
(12, 10,'安装包仓库', 'C', 'package',    'adb/package',     'adb:package:list',   'Box',       2, '0', NOW()),
(13, 10,'AAB 转换',   'C', 'aab',        'adb/aab',         'adb:aab:list',       'RefreshRight', 3, '0', NOW()),
(20, 0, '任务管理',   'M', '/work',      NULL,              NULL,                 'List',      4, '0', NOW()),
(21, 20,'我的任务',   'C', 'task',       'task/index',      'workbench:task:list','Tickets',   1, '0', NOW()),
(22, 20,'工作记录',   'C', 'tasklog',    'tasklog/index',   'workbench:log:list', 'Notebook',  2, '0', NOW()),
(90, 0, '系统管理',   'M', '/system',    NULL,              NULL,                 'Setting',   9, '0', NOW()),
(91, 90,'用户管理',   'C', 'user',       'system/user',     'system:user:list',   'User',      1, '0', NOW());

-- admin 拥有全部菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu`;

-- tester 拥有业务菜单（不含系统管理）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1), (2, 2),
(2, 10), (2, 11), (2, 12), (2, 13),
(2, 20), (2, 21), (2, 22);
