-- =====================================================
-- 个人博客系统 - 数据库初始化脚本
-- 使用方法：在 MySQL 中执行此脚本
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS blog_db 
  DEFAULT CHARACTER SET utf8mb4 
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE blog_db;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER' COMMENT '角色：ROLE_USER/ROLE_ADMIN',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建文章表
CREATE TABLE IF NOT EXISTS articles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '文章标题',
    content TEXT NOT NULL COMMENT '文章内容',
    summary VARCHAR(500) COMMENT '文章摘要',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '文章状态：DRAFT/PENDING_REVIEW/PUBLISHED/ARCHIVED',
    category VARCHAR(50) COMMENT '文章分类',
    cover_image VARCHAR(500) COMMENT '封面图片URL',
    author_id BIGINT NOT NULL COMMENT '作者ID',
    reviewer_id BIGINT COMMENT '审核人ID',
    review_comment VARCHAR(500) COMMENT '审核意见',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME NOT NULL COMMENT '更新时间',
    published_at DATETIME COMMENT '发布时间',
    archived_at DATETIME COMMENT '归档时间',
    FOREIGN KEY (author_id) REFERENCES users(id),
    FOREIGN KEY (reviewer_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 插入默认管理员和普通用户（密码使用 BCrypt 加密）
-- admin / admin123
-- user / user123
INSERT INTO users (username, password, email, role, created_at, updated_at) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'admin@blog.com', 'ROLE_ADMIN', NOW(), NOW()),
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iK7vZ5Fh', 'user@blog.com', 'ROLE_USER', NOW(), NOW());
