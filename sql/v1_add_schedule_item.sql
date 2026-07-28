-- Create schedule_item table
CREATE TABLE IF NOT EXISTS `schedule_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `schedule_id` bigint(20) NOT NULL COMMENT '排班ID',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `total_quota` int(11) NOT NULL DEFAULT '0' COMMENT '总号源',
  `remaining_quota` int(11) NOT NULL DEFAULT '0' COMMENT '剩余号源',
  `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态：1-正常，0-停诊',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_schedule_id` (`schedule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班时段表';

-- Add columns to appointment table
ALTER TABLE `appointment`
ADD COLUMN `schedule_item_id` bigint(20) DEFAULT NULL COMMENT '排班时段ID',
ADD COLUMN `expect_start_time` datetime DEFAULT NULL COMMENT '预计开始时间',
ADD COLUMN `expect_end_time` datetime DEFAULT NULL COMMENT '预计结束时间';
