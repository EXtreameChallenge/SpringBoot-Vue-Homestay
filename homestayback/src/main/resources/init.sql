-- 民宿酒店管理系统初始化脚本
-- 数据库：homestay

CREATE DATABASE IF NOT EXISTS `homestay` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `homestay`;

-- ----------------------------
-- 表结构：sys_role（角色表）
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色主键ID',
  `status` bigint(20) DEFAULT '0' COMMENT '角色状态（0正常 1停用）',
  `name` varchar(50) DEFAULT NULL COMMENT '角色名称',
  `code` varchar(50) DEFAULT NULL COMMENT '角色权限字符串',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 表结构：sys_menu（菜单表）
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单主键ID',
  `status` bigint(20) DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `menu_name` varchar(50) DEFAULT NULL COMMENT '菜单名称',
  `menu_icon` varchar(100) DEFAULT NULL COMMENT '菜单图标',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父菜单ID',
  `order_num` int(11) DEFAULT '0' COMMENT '显示顺序',
  `menu_url` varchar(200) DEFAULT NULL COMMENT '路由地址',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `menu_type` char(1) DEFAULT NULL COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `perms` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ----------------------------
-- 表结构：sys_role_menu（角色菜单关联表）
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色菜单主键ID',
  `role_id` bigint(20) DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(20) DEFAULT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ----------------------------
-- 表结构：sys_user（系统用户表）
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `role` int(11) DEFAULT NULL COMMENT '权限id',
  `status` int(11) DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `password` varchar(100) DEFAULT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '用户真实姓名',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号码',
  `gender` varchar(10) DEFAULT NULL COMMENT '性别',
  `address` varchar(200) DEFAULT NULL COMMENT '地址',
  `avatar` varchar(500) DEFAULT NULL COMMENT '用户头像',
  `email` varchar(50) DEFAULT NULL COMMENT '用户邮箱',
  `phonenumber` varchar(20) DEFAULT NULL COMMENT '手机号码',
  `login_date` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ----------------------------
-- 表结构：sys_file（文件表）
-- ----------------------------
DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `uuid` varchar(100) DEFAULT NULL COMMENT '上传文件的UUID',
  `name` varchar(200) DEFAULT NULL COMMENT '服务器存储的文件名',
  `type` varchar(50) DEFAULT NULL COMMENT '文件种类',
  `path` varchar(500) DEFAULT NULL COMMENT '文件地址',
  `size` bigint(20) DEFAULT NULL COMMENT '文件大小，单位：B',
  `format_size` varchar(50) DEFAULT NULL COMMENT '格式化文件大小',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `user_id` int(11) DEFAULT NULL COMMENT '上传者的user_id',
  `username` varchar(50) DEFAULT NULL COMMENT '上传者的用户名',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- ----------------------------
-- 表结构：sys_log（系统日志表）
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `operation` varchar(200) DEFAULT NULL COMMENT '操作',
  `method` varchar(500) DEFAULT NULL COMMENT '方法',
  `uri` varchar(500) DEFAULT NULL COMMENT '请求地址',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP',
  `params` text COMMENT '参数',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人名称',
  `use_time` double DEFAULT NULL COMMENT '耗时',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `status` int(11) DEFAULT '0' COMMENT '访问状态（0成功 1失败）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

-- ----------------------------
-- 表结构：h_user（前台用户表）
-- ----------------------------
DROP TABLE IF EXISTS `h_user`;
CREATE TABLE `h_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `username` varchar(50) DEFAULT NULL COMMENT '用户登录用户名',
  `password` varchar(100) DEFAULT NULL COMMENT '用户登录密码',
  `avatar` varchar(500) DEFAULT NULL COMMENT '用户头像',
  `real_name` varchar(50) DEFAULT NULL COMMENT '用户真实姓名',
  `id_card` varchar(20) DEFAULT NULL COMMENT '用户身份证号码',
  `phone` varchar(20) DEFAULT NULL COMMENT '用户手机号',
  `gender` varchar(10) DEFAULT NULL COMMENT '用户性别',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后一次更新时间',
  `login_time` datetime DEFAULT NULL COMMENT '最后一次登陆时间',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `total` decimal(10,2) DEFAULT '0.00' COMMENT '用户总消费金额',
  `status` int(11) DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='前台用户表';

-- ----------------------------
-- 表结构：h_room（房间表）
-- ----------------------------
DROP TABLE IF EXISTS `h_room`;
CREATE TABLE `h_room` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `status` int(11) DEFAULT '0' COMMENT '房间状态：0启用(default)，1禁用',
  `name` varchar(100) DEFAULT NULL COMMENT '民宿名字',
  `city` varchar(50) DEFAULT NULL COMMENT '所在城市',
  `device` varchar(500) DEFAULT NULL COMMENT '配套设施',
  `address` varchar(200) DEFAULT NULL COMMENT '详细地址',
  `code` varchar(50) DEFAULT NULL COMMENT '房间号',
  `category` varchar(50) DEFAULT NULL COMMENT '分类',
  `price` decimal(10,2) DEFAULT NULL COMMENT '房间价格',
  `state` varchar(20) DEFAULT '空闲' COMMENT '房间使用状态，空闲/预订/入住',
  `banner` varchar(500) DEFAULT NULL COMMENT 'banner图地址',
  `seat` int(11) DEFAULT NULL COMMENT '床位数',
  `describe` varchar(1000) DEFAULT NULL COMMENT '描述',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `weight` int(11) DEFAULT '0' COMMENT '权重，排序规则',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `end_time` datetime DEFAULT '2022-01-01 01:02:03' COMMENT '该房间服务结束日期',
  PRIMARY KEY (`id`),
  KEY `idx_state` (`state`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- ----------------------------
-- 表结构：h_room_img（房间图片表）
-- ----------------------------
DROP TABLE IF EXISTS `h_room_img`;
CREATE TABLE `h_room_img` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '客房图片id',
  `room_id` int(11) DEFAULT NULL COMMENT '所属房间id',
  `file_id` bigint(20) DEFAULT NULL COMMENT '文件id',
  `name` varchar(200) DEFAULT NULL COMMENT '文件名',
  `url` varchar(500) DEFAULT NULL COMMENT '文件路径',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `status` int(11) DEFAULT '0' COMMENT '状态：0启用，1禁用',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间图片表';

-- ----------------------------
-- 表结构：h_order（订单表）
-- ----------------------------
DROP TABLE IF EXISTS `h_order`;
CREATE TABLE `h_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单号',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `id_card` varchar(20) DEFAULT NULL COMMENT '用户身份证号码',
  `phone` varchar(20) DEFAULT NULL COMMENT '用户电话号码',
  `start_date` date DEFAULT NULL COMMENT '入住日期',
  `end_date` date DEFAULT NULL COMMENT '离开日期',
  `amount` int(11) DEFAULT NULL COMMENT '入住人数',
  `room_id` int(11) DEFAULT NULL COMMENT '选择的房间ID',
  `room_code` varchar(50) DEFAULT NULL COMMENT '房间号',
  `user_info` varchar(500) DEFAULT NULL COMMENT '用户添加的备注',
  `user_remark` varchar(500) DEFAULT NULL COMMENT '用户添加的备注',
  `state` varchar(20) DEFAULT NULL COMMENT '预定状态：预订/入住/取消/完成/删除',
  `total` decimal(10,2) DEFAULT NULL COMMENT '订单总价',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `pay_state` int(11) DEFAULT '0' COMMENT '支付状态：0:未支付/1:已支付',
  `status` int(11) DEFAULT '0' COMMENT '订单状态：0：正常，1：完成，2：关闭，3：删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `days` int(11) DEFAULT NULL COMMENT '入住天数',
  `rate` int(11) DEFAULT '0' COMMENT '评分',
  `comment` varchar(500) DEFAULT NULL COMMENT '评价',
  PRIMARY KEY (`id`),
  KEY `idx_state` (`state`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ----------------------------
-- 初始化角色数据（2角色体系：admin/服务员）
-- ----------------------------
INSERT INTO `sys_role` (`id`, `status`, `name`, `code`, `remark`) VALUES
(1, 0, '管理员', 'admin', '系统最高权限'),
(2, 0, '服务员', 'worker', '酒店管理权限');

-- ----------------------------
-- 初始化系统用户数据（密码：123456）
-- ----------------------------
INSERT INTO `sys_user` (`id`, `role`, `status`, `username`, `password`, `real_name`, `phonenumber`, `remark`) VALUES
(1, 1, 0, 'admin', '$2a$10$RaINBk/KAMHz3sfB/kUV6OLvmsKcj18epkr7dXShw6l0NPBaUdNfy', '系统管理员', '13800138000', '超级管理员账号'),
(2, 2, 0, 'zhangwei',  '$2a$10$RaINBk/KAMHz3sfB/kUV6OLvmsKcj18epkr7dXShw6l0NPBaUdNfy', '张伟',  '13910001001', '服务员');

-- ----------------------------
-- 初始化菜单数据
-- ----------------------------
INSERT INTO `sys_menu` (`menu_id`, `status`, `menu_name`, `menu_icon`, `parent_id`, `order_num`, `menu_url`, `component`, `menu_type`, `perms`) VALUES
(1, 0, '控制台', 'HomeFilled', 0, 1, '/dashboard', 'DashboardView', 'C', NULL),
(2, 0, '酒店管理', 'House', 0, 2, '/hotel', NULL, 'M', NULL),
(3, 0, '订单管理', 'Tickets', 2, 1, '/h/order', 'h/order/HOrderView', 'C', NULL),
(8, 0, '房间管理', 'OfficeBuilding', 2, 2, '/h/room', 'h/room/HRoomView', 'C', NULL),
(9, 0, '客户管理', 'User', 2, 3, '/h/user', 'h/user/HUserView', 'C', NULL),
(10, 0, '系统管理', 'Setting', 0, 3, '/sys', NULL, 'M', NULL),
(11, 0, '用户管理', 'UserFilled', 10, 1, '/sys/user', 'sys/user/SysUserView', 'C', NULL),
(12, 0, '角色管理', 'Avatar', 10, 2, '/sys/role', 'sys/role/SysRoleView', 'C', NULL),
(15, 0, '日志管理', 'Notebook', 10, 3, '/sys/log', 'sys/log/SysLogView', 'C', NULL);

-- ----------------------------
-- 初始化角色菜单关联数据
-- ----------------------------
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
-- 管理员：所有菜单
(1, 1), (1, 2), (1, 3), (1, 8), (1, 9),
(1, 10), (1, 11), (1, 12), (1, 15),
-- 服务员：控制台 + 酒店管理（订单/房间/客户）
(2, 1), (2, 2), (2, 3), (2, 8), (2, 9);

-- ----------------------------
-- 初始化示例前台用户（密码：123456）
-- ----------------------------
INSERT INTO `h_user` (`id`, `username`, `password`, `real_name`, `phone`, `status`) VALUES
(1, 'user1', '$2a$10$RaINBk/KAMHz3sfB/kUV6OLvmsKcj18epkr7dXShw6l0NPBaUdNfy', '张三', '13800138001', 0);

-- ----------------------------
-- 初始化示例房间数据
-- ----------------------------
INSERT INTO `h_room` (`id`, `status`, `name`, `city`, `device`, `address`, `code`, `category`, `price`, `state`, `seat`, `describe`, `weight`) VALUES
(1, 0, '温馨大床房', '北京', '空调、WiFi、热水器、电视', '北京市朝阳区xxx路1号', '101', '大床房', 299.00, '空闲', 2, '舒适温馨的大床房，适合情侣或商务出行', 10),
(2, 0, '舒适双床房', '上海', '空调、WiFi、热水器、电视', '上海市浦东新区xxx路2号', '102', '双床房', 399.00, '空闲', 4, '宽敞舒适的双床房，适合家庭或朋友出行', 9),
(3, 0, '豪华套房', '广州', '空调、WiFi、热水器、电视、浴缸', '广州市天河区xxx路3号', '201', '套房', 599.00, '空闲', 4, '豪华套房，享受尊贵入住体验', 8);
