CREATE TABLE IF NOT EXISTS `visit_follow_up` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `appoint_id` bigint(20) NOT NULL COMMENT '预约ID',
  `patient_id` bigint(20) NOT NULL COMMENT '就诊人ID',
  `admin_id` bigint(20) DEFAULT NULL COMMENT '回访人ID',
  `admin_name` varchar(50) DEFAULT NULL COMMENT '回访人姓名',
  `connect_status` int(11) DEFAULT '1' COMMENT '联络状态：1-已接通，2-无人接听，3-拒接，4-号码错误',
  `satisfaction` int(11) DEFAULT NULL COMMENT '满意度：1-5分',
  `content` text COMMENT '回访内容',
  `result` varchar(255) DEFAULT NULL COMMENT '回访结果',
  `next_time` datetime DEFAULT NULL COMMENT '下次计划回访时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '逻辑删除 1:已删除 0:未删除',
  PRIMARY KEY (`id`),
  KEY `idx_appoint_id` (`appoint_id`),
  KEY `idx_patient_id` (`patient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就诊回访记录表';
