-- 创建数据库
CREATE DATABASE IF NOT EXISTS time_bank DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE time_bank;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar_url VARCHAR(255) COMMENT '头像URL',
    time_balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '时间余额',
    credit_score INT DEFAULT 100 COMMENT '信用分',
    total_services INT DEFAULT 0 COMMENT '完成服务次数',
    total_orders INT DEFAULT 0 COMMENT '下单次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否激活',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 服务表
CREATE TABLE IF NOT EXISTS services (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider_id BIGINT NOT NULL COMMENT '服务提供者ID',
    title VARCHAR(100) NOT NULL COMMENT '服务标题',
    description TEXT COMMENT '服务描述',
    category VARCHAR(50) NOT NULL COMMENT '服务分类',
    time_price DECIMAL(5,2) NOT NULL COMMENT '时间价格（小时）',
    location VARCHAR(100) COMMENT '服务地区',
    contact_info VARCHAR(100) COMMENT '联系方式',
    status VARCHAR(20) DEFAULT 'available' COMMENT '状态：available/deleted',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_provider (provider_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    FOREIGN KEY (provider_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务表';

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    service_id BIGINT NOT NULL COMMENT '服务ID',
    consumer_id BIGINT NOT NULL COMMENT '购买者ID',
    time_amount DECIMAL(5,2) NOT NULL COMMENT '交易时间数量',
    service_date TIMESTAMP COMMENT '服务时间',
    service_location VARCHAR(100) COMMENT '服务地点',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    remark TEXT COMMENT '备注',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending/accepted/completed/cancelled',
    provider_rating INT COMMENT '服务者评分',
    consumer_rating INT COMMENT '购买者评分',
    provider_comment TEXT COMMENT '服务者评价',
    consumer_comment TEXT COMMENT '购买者评价',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_service (service_id),
    INDEX idx_consumer (consumer_id),
    INDEX idx_status (status),
    FOREIGN KEY (service_id) REFERENCES services(id),
    FOREIGN KEY (consumer_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 交易记录表
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    order_id BIGINT COMMENT '关联订单ID',
    transaction_type VARCHAR(20) NOT NULL COMMENT '交易类型：income/payment',
    time_amount DECIMAL(10,2) NOT NULL COMMENT '交易时间数量',
    balance_before DECIMAL(10,2) NOT NULL COMMENT '交易前余额',
    balance_after DECIMAL(10,2) NOT NULL COMMENT '交易后余额',
    description TEXT COMMENT '交易描述',
    related_user_id BIGINT COMMENT '关联用户ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user (user_id),
    INDEX idx_order (order_id),
    INDEX idx_type (transaction_type),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易记录表';

-- 插入初始数据
-- 插入测试用户（密码：123456，已加密）
INSERT INTO users (username, password, email, phone, nickname, time_balance, credit_score) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM', 'admin@timebank.com', '13800138000', '管理员', 100.00, 100),
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM', 'user1@timebank.com', '13800138001', '张三', 50.00, 95),
('user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM', 'user2@timebank.com', '13800138002', '李四', 80.00, 98),
('user3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM', 'user3@timebank.com', '13800138003', '王五', 30.00, 92);

-- 插入测试服务
INSERT INTO services (provider_id, title, description, category, time_price, location, contact_info, status, view_count) VALUES
(2, '代取快递', '帮您代取小区门口或驿站的快递，按件计费。', '代购跑腿', 0.5, '北京市朝阳区', '13800138001', 'available', 156),
(2, '陪伴老人聊天', '专业陪伴，陪老人聊天、散步、下棋，温暖陪伴。', '陪伴服务', 2.0, '北京市', '13800138001', 'available', 89),
(3, '英语家教', '英语专业毕业，可辅导小学、初中英语，发音标准。', '技能教学', 3.0, '线上/北京', '13800138002', 'available', 234),
(3, '电脑维修', '电脑系统安装、软件调试、硬件检测。', '日常帮助', 1.5, '北京市海淀区', '13800138002', 'available', 167),
(4, '代买生活用品', '帮您代买超市、药店的生活用品，送货上门。', '代购跑腿', 0.5, '上海市', '13800138003', 'available', 78),
(4, '钢琴教学', '10年钢琴教学经验，可从零开始教学。', '技能教学', 4.0, '广州市', '13800138003', 'available', 112);
