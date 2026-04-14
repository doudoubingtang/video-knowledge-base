-- ===============================================
-- AI 视频知识库平台 - 数据库初始化脚本
-- ===============================================

-- 创建用户数据库
CREATE DATABASE IF NOT EXISTS vkb_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vkb_user;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar_url` VARCHAR(500) COMMENT '头像URL',
    `status` TINYINT DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_username` (`username`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ===============================================
-- 视频数据库
-- ===============================================

CREATE DATABASE IF NOT EXISTS vkb_video DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vkb_video;

-- 视频表
CREATE TABLE IF NOT EXISTS `video` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(255) NOT NULL COMMENT '标题',
    `description` TEXT COMMENT '描述',
    `cover_url` VARCHAR(500) COMMENT '封面URL',
    `video_url` VARCHAR(500) COMMENT '视频URL',
    `duration` INT COMMENT '时长(秒)',
    `file_size` BIGINT COMMENT '文件大小(字节)',
    `file_path` VARCHAR(500) COMMENT '文件路径',
    `status` TINYINT DEFAULT 0 COMMENT '状态 0-待处理 1-已上传 2-分析中 3-已完成 4-失败',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频表';

-- AI 分析结果表
CREATE TABLE IF NOT EXISTS `video_analysis` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `video_id` BIGINT NOT NULL UNIQUE COMMENT '视频ID',
    `transcript` TEXT COMMENT '语音识别文本',
    `ai_summary` TEXT COMMENT 'AI 摘要',
    `ai_keywords` JSON COMMENT '关键词',
    `ai_tags` JSON COMMENT '标签',
    `ai_chapters` JSON COMMENT '章节划分',
    `mindmap_data` JSON COMMENT '思维导图数据',
    `embedding_vector` JSON COMMENT '向量存储引用',
    `analysis_status` TINYINT DEFAULT 0 COMMENT '分析状态',
    `analysis_time` DATETIME COMMENT '分析完成时间',
    `error_message` VARCHAR(500) COMMENT '错误信息',
    INDEX `idx_video_id` (`video_id`),
    FOREIGN KEY (`video_id`) REFERENCES `video`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI分析结果表';

-- ===============================================
-- AI 数据库
-- ===============================================

CREATE DATABASE IF NOT EXISTS vkb_ai DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vkb_ai;

-- AI 分析任务表
CREATE TABLE IF NOT EXISTS `ai_analysis_task` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `video_id` BIGINT NOT NULL COMMENT '视频ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `task_type` TINYINT DEFAULT 1 COMMENT '任务类型 1-全量分析 2-仅摘要 3-仅标签',
    `status` TINYINT DEFAULT 0 COMMENT '状态 0-进行中 1-完成 2-失败',
    `progress` VARCHAR(20) DEFAULT '0' COMMENT '进度',
    `result` TEXT COMMENT '结果JSON',
    `error_message` VARCHAR(500) COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_video_id` (`video_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI分析任务表';

-- ===============================================
-- 知识库数据库
-- ===============================================

CREATE DATABASE IF NOT EXISTS vkb_knowledge DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vkb_knowledge;

-- 知识库表
CREATE TABLE IF NOT EXISTS `knowledge_base` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `name` VARCHAR(100) NOT NULL COMMENT '知识库名称',
    `description` TEXT COMMENT '描述',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父目录 0-根目录',
    `icon` VARCHAR(50) COMMENT '图标',
    `color` VARCHAR(20) COMMENT '颜色',
    `item_count` INT DEFAULT 0 COMMENT '条目数量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库表';

-- 知识条目表
CREATE TABLE IF NOT EXISTS `knowledge_item` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `kb_id` BIGINT NOT NULL COMMENT '知识库ID',
    `video_id` BIGINT COMMENT '关联视频ID',
    `title` VARCHAR(255) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `item_type` TINYINT COMMENT '类型 1-视频摘要 2-手动笔记 3-思维导图 4-标签集合',
    `source` VARCHAR(50) DEFAULT 'manual' COMMENT '来源 video/manual/ai',
    `metadata` JSON COMMENT '附加信息',
    `embedding_vector` VARCHAR(500) COMMENT '向量ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_kb_id` (`kb_id`),
    INDEX `idx_video_id` (`video_id`),
    INDEX `idx_create_time` (`create_time`),
    FOREIGN KEY (`kb_id`) REFERENCES `knowledge_base`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识条目表';

-- 思维导图表
CREATE TABLE IF NOT EXISTS `mindmap` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `item_id` BIGINT NOT NULL COMMENT '知识条目ID',
    `video_id` BIGINT COMMENT '视频ID',
    `title` VARCHAR(255) COMMENT '标题',
    `data` JSON NOT NULL COMMENT '思维导图JSON',
    `style` JSON COMMENT '样式配置',
    `version` INT DEFAULT 1 COMMENT '版本',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_item_id` (`item_id`),
    FOREIGN KEY (`item_id`) REFERENCES `knowledge_item`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='思维导图表';

-- ===============================================
-- 初始化测试数据
-- ===============================================

-- 插入测试用户 (密码是 123456 的 MD5)
USE vkb_user;
INSERT INTO `user` (`username`, `password`, `email`, `status`) VALUES
('test', 'e10adc3949ba59abbe56e057f20f883e', 'test@example.com', 1);
