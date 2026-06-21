-- =====================================================================
-- 测试工具平台 - 数据库结构
-- MySQL 8.x  utf8mb4
-- =====================================================================
CREATE DATABASE IF NOT EXISTS `test_tool` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `test_tool`;

-- ---------------------------------------------------------------------
-- 系统模块（RBAC）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`    VARCHAR(64)  NOT NULL COMMENT '登录账号',
  `nickname`    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
  `password`    VARCHAR(128) NOT NULL COMMENT '密码(BCrypt)',
  `email`       VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `phone`       VARCHAR(32)  DEFAULT NULL COMMENT '手机号',
  `status`      CHAR(1)      DEFAULT '0' COMMENT '状态 0正常 1停用',
  `create_by`   BIGINT       DEFAULT NULL,
  `create_time` DATETIME     DEFAULT NULL,
  `update_by`   BIGINT       DEFAULT NULL,
  `update_time` DATETIME     DEFAULT NULL,
  `del_flag`    TINYINT      DEFAULT 0 COMMENT '0存在 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name`   VARCHAR(64) NOT NULL COMMENT '角色名称',
  `role_key`    VARCHAR(64) NOT NULL COMMENT '角色权限字符(如 admin/tester/leader)',
  `sort`        INT         DEFAULT 0 COMMENT '显示顺序',
  `status`      CHAR(1)     DEFAULT '0' COMMENT '状态 0正常 1停用',
  `create_by`   BIGINT      DEFAULT NULL,
  `create_time` DATETIME    DEFAULT NULL,
  `update_by`   BIGINT      DEFAULT NULL,
  `update_time` DATETIME    DEFAULT NULL,
  `del_flag`    TINYINT     DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色';

DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id`   BIGINT       DEFAULT 0 COMMENT '父菜单ID',
  `menu_name`   VARCHAR(64)  NOT NULL COMMENT '菜单名称',
  `menu_type`   CHAR(1)      DEFAULT 'C' COMMENT 'M目录 C菜单 F按钮',
  `path`        VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
  `component`   VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
  `perms`       VARCHAR(128) DEFAULT NULL COMMENT '权限标识',
  `icon`        VARCHAR(64)  DEFAULT NULL COMMENT '图标',
  `sort`        INT          DEFAULT 0 COMMENT '显示顺序',
  `visible`     CHAR(1)      DEFAULT '0' COMMENT '0显示 1隐藏',
  `create_by`   BIGINT       DEFAULT NULL,
  `create_time` DATETIME     DEFAULT NULL,
  `update_by`   BIGINT       DEFAULT NULL,
  `update_time` DATETIME     DEFAULT NULL,
  `del_flag`    TINYINT      DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单';

DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `user_id` BIGINT NOT NULL,
  `role_id` BIGINT NOT NULL,
  PRIMARY KEY (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联';

DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `role_id` BIGINT NOT NULL,
  `menu_id` BIGINT NOT NULL,
  PRIMARY KEY (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联';

-- ---------------------------------------------------------------------
-- 快捷访问模块
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `ql_link`;
CREATE TABLE `ql_link` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '链接ID',
  `name`        VARCHAR(128) NOT NULL COMMENT '名称',
  `url`         VARCHAR(512) NOT NULL COMMENT '地址',
  `category`    VARCHAR(64)  DEFAULT NULL COMMENT '分类/标签',
  `icon`        VARCHAR(64)  DEFAULT NULL COMMENT '图标',
  `remark`      VARCHAR(512) DEFAULT NULL COMMENT '备注',
  `sort`        INT          DEFAULT 0 COMMENT '排序',
  `is_top`      TINYINT      DEFAULT 0 COMMENT '是否置顶 1是 0否',
  `create_by`   BIGINT       DEFAULT NULL,
  `create_time` DATETIME     DEFAULT NULL,
  `update_by`   BIGINT       DEFAULT NULL,
  `update_time` DATETIME     DEFAULT NULL,
  `del_flag`    TINYINT      DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_create_by` (`create_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='快捷链接';

DROP TABLE IF EXISTS `ql_account`;
CREATE TABLE `ql_account` (
  `id`                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '账号ID',
  `link_id`            BIGINT       NOT NULL COMMENT '所属链接ID',
  `username`           VARCHAR(128) DEFAULT NULL COMMENT '账号',
  `password_encrypted` VARCHAR(512) DEFAULT NULL COMMENT '密码(AES加密)',
  `remark`             VARCHAR(512) DEFAULT NULL COMMENT '备注(如二级验证)',
  `is_shared`          TINYINT      DEFAULT 0 COMMENT '0仅本人可见 1共享',
  `shared_role_id`     BIGINT       DEFAULT NULL COMMENT '共享给的角色ID(NULL=全团队)',
  `create_by`          BIGINT       DEFAULT NULL,
  `create_time`        DATETIME     DEFAULT NULL,
  `update_by`          BIGINT       DEFAULT NULL,
  `update_time`        DATETIME     DEFAULT NULL,
  `del_flag`           TINYINT      DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_link_id` (`link_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='链接关联账号';

-- ---------------------------------------------------------------------
-- 工作台模块
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `wb_task`;
CREATE TABLE `wb_task` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `title`       VARCHAR(255) NOT NULL COMMENT '标题',
  `project`     VARCHAR(128) DEFAULT NULL COMMENT '所属项目/游戏',
  `priority`    CHAR(1)      DEFAULT '1' COMMENT '优先级 0低 1中 2高',
  `status`      VARCHAR(16)  DEFAULT 'todo' COMMENT 'todo/doing/done/blocked',
  `progress`    INT          DEFAULT 0 COMMENT '进度百分比 0-100',
  `deadline`    DATE         DEFAULT NULL COMMENT '截止日期',
  `description` TEXT         DEFAULT NULL COMMENT '描述(富文本)',
  `ref_links`   VARCHAR(1024) DEFAULT NULL COMMENT '关联外部链接(JSON,如Jira/用例)',
  `create_by`   BIGINT       DEFAULT NULL,
  `create_time` DATETIME     DEFAULT NULL,
  `update_by`   BIGINT       DEFAULT NULL,
  `update_time` DATETIME     DEFAULT NULL,
  `del_flag`    TINYINT      DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作台任务';

DROP TABLE IF EXISTS `wb_task_log`;
CREATE TABLE `wb_task_log` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `task_id`     BIGINT   DEFAULT NULL COMMENT '关联任务ID(可空,纯日报)',
  `content`     TEXT     NOT NULL COMMENT '工作内容',
  `log_date`    DATE     NOT NULL COMMENT '记录日期',
  `hours`       DECIMAL(4,1) DEFAULT NULL COMMENT '工时(可选)',
  `create_by`   BIGINT   DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  `update_by`   BIGINT   DEFAULT NULL,
  `update_time` DATETIME DEFAULT NULL,
  `del_flag`    TINYINT  DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_create_by_date` (`create_by`, `log_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作记录';

-- ---------------------------------------------------------------------
-- ADB 元数据模块（由各成员本地代理上报，中心库仅存元数据）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `adb_device`;
CREATE TABLE `adb_device` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `serial`           VARCHAR(128) NOT NULL COMMENT '设备序列号',
  `model`            VARCHAR(128) DEFAULT NULL COMMENT '型号',
  `android_version`  VARCHAR(32)  DEFAULT NULL COMMENT 'Android版本',
  `status`           VARCHAR(32)  DEFAULT NULL COMMENT 'device/offline/unauthorized',
  `connect_type`     VARCHAR(16)  DEFAULT NULL COMMENT 'usb/network',
  `owner_user_id`    BIGINT       DEFAULT NULL COMMENT '上报人(代理所属用户)',
  `last_connect_time` DATETIME    DEFAULT NULL,
  `create_time`      DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_owner` (`owner_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ADB设备元数据';

DROP TABLE IF EXISTS `adb_operation_log`;
CREATE TABLE `adb_operation_log` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT,
  `serial`        VARCHAR(128) DEFAULT NULL COMMENT '设备序列号',
  `owner_user_id` BIGINT       DEFAULT NULL COMMENT '操作人',
  `action`        VARCHAR(64)  DEFAULT NULL COMMENT 'install/uninstall/pull/...',
  `package_name`  VARCHAR(255) DEFAULT NULL,
  `result`        VARCHAR(16)  DEFAULT NULL COMMENT 'success/fail',
  `detail`        TEXT         DEFAULT NULL COMMENT '命令/输出摘要',
  `create_time`   DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_owner` (`owner_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ADB操作记录';

DROP TABLE IF EXISTS `adb_install_package`;
CREATE TABLE `adb_install_package` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT,
  `file_name`     VARCHAR(255) NOT NULL COMMENT '文件名',
  `package_type`  VARCHAR(8)   DEFAULT NULL COMMENT 'APK/AAB',
  `local_path`    VARCHAR(512) DEFAULT NULL COMMENT '本地存储路径',
  `file_size`     BIGINT       DEFAULT NULL COMMENT '字节',
  `owner_user_id` BIGINT       DEFAULT NULL COMMENT '上传人',
  `upload_time`   DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_owner` (`owner_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='本地安装包仓库索引';

DROP TABLE IF EXISTS `adb_aab_convert_record`;
CREATE TABLE `adb_aab_convert_record` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT,
  `file_name`     VARCHAR(255) NOT NULL COMMENT 'AAB文件名',
  `output_path`   VARCHAR(512) DEFAULT NULL COMMENT 'APK产物路径',
  `convert_type`  VARCHAR(32)  DEFAULT NULL COMMENT 'universal/device-spec',
  `status`        VARCHAR(16)  DEFAULT NULL COMMENT 'success/fail',
  `is_path_valid` TINYINT      DEFAULT 1 COMMENT '产物文件是否仍存在(代理扫描回填)',
  `owner_user_id` BIGINT       DEFAULT NULL COMMENT '操作人',
  `create_time`   DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_owner` (`owner_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AAB转换记录(永久保留)';
