-- 社团负责人申请表
CREATE TABLE IF NOT EXISTS `leader_application` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '申请人ID',
    `club_id` BIGINT NOT NULL COMMENT '申请社团ID',
    `status` INT DEFAULT 0 COMMENT '0=待审核 1=已通过 2=已拒绝',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团负责人申请表';
