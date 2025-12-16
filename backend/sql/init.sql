-- 游戏道具交易平台数据库初始化脚本 V2
-- 创建数据库
CREATE DATABASE IF NOT EXISTS game_market DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE game_market;

-- 用户表
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（加密）',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    balance DECIMAL(12, 2) DEFAULT 0.00 COMMENT '账户余额',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    role TINYINT DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 分类表
DROP TABLE IF EXISTS t_category;
CREATE TABLE t_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(255) COMMENT '分类图标',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级',
    sort INT DEFAULT 0 COMMENT '排序权重',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';

-- 游戏道具表
DROP TABLE IF EXISTS t_game_item;
CREATE TABLE t_game_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '道具ID',
    name VARCHAR(100) NOT NULL COMMENT '道具名称',
    description TEXT COMMENT '道具描述',
    image VARCHAR(255) COMMENT '道具图片',
    game_name VARCHAR(100) COMMENT '所属游戏',
    category_id BIGINT COMMENT '分类ID',
    price DECIMAL(12, 2) NOT NULL COMMENT '售价',
    original_price DECIMAL(12, 2) COMMENT '原价',
    stock INT DEFAULT 0 COMMENT '库存数量',
    sales INT DEFAULT 0 COMMENT '销量',
    seller_id BIGINT NOT NULL COMMENT '卖家用户ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-在售，2-已售完',
    rarity VARCHAR(20) COMMENT '稀有度',
    server_name VARCHAR(50) COMMENT '服务器/区服',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_seller_id (seller_id),
    INDEX idx_category_id (category_id),
    INDEX idx_game_name (game_name),
    INDEX idx_status (status),
    INDEX idx_sales (sales DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏道具表';

-- 订单表
DROP TABLE IF EXISTS t_order;
CREATE TABLE t_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    buyer_id BIGINT NOT NULL COMMENT '买家用户ID',
    seller_id BIGINT NOT NULL COMMENT '卖家用户ID',
    item_id BIGINT NOT NULL COMMENT '道具ID',
    item_name VARCHAR(100) COMMENT '道具名称（冗余）',
    item_image VARCHAR(255) COMMENT '道具图片（冗余）',
    quantity INT NOT NULL COMMENT '购买数量',
    unit_price DECIMAL(12, 2) NOT NULL COMMENT '单价',
    total_amount DECIMAL(12, 2) NOT NULL COMMENT '总金额',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待付款，1-已付款，2-已发货，3-已完成，4-已取消，5-退款中，6-已退款',
    pay_time DATETIME COMMENT '支付时间',
    finish_time DATETIME COMMENT '完成时间',
    remark VARCHAR(255) COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_no (order_no),
    INDEX idx_buyer_id (buyer_id),
    INDEX idx_seller_id (seller_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 购物车表
DROP TABLE IF EXISTS t_cart;
CREATE TABLE t_cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    item_id BIGINT NOT NULL COMMENT '道具ID',
    quantity INT DEFAULT 1 COMMENT '数量',
    selected TINYINT DEFAULT 1 COMMENT '是否选中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    UNIQUE KEY uk_user_item (user_id, item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- 消息通知表
DROP TABLE IF EXISTS t_message;
CREATE TABLE t_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(100) NOT NULL COMMENT '消息标题',
    content TEXT COMMENT '消息内容',
    type TINYINT DEFAULT 1 COMMENT '消息类型：1-系统通知，2-订单消息，3-交易消息，4-评价消息',
    biz_id BIGINT COMMENT '关联业务ID',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- 用户评价表
DROP TABLE IF EXISTS t_review;
CREATE TABLE t_review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    item_id BIGINT NOT NULL COMMENT '道具ID',
    buyer_id BIGINT NOT NULL COMMENT '买家用户ID（评价人）',
    seller_id BIGINT NOT NULL COMMENT '卖家用户ID（被评价人）',
    rating TINYINT NOT NULL COMMENT '评分（1-5分）',
    content TEXT COMMENT '评价内容',
    images TEXT COMMENT '评价图片（JSON数组）',
    reply TEXT COMMENT '卖家回复',
    reply_time DATETIME COMMENT '回复时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    INDEX idx_item_id (item_id),
    INDEX idx_buyer_id (buyer_id),
    INDEX idx_seller_id (seller_id),
    INDEX idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户评价表';

-- 支付记录表
DROP TABLE IF EXISTS t_payment_record;
CREATE TABLE t_payment_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    payment_no VARCHAR(50) NOT NULL UNIQUE COMMENT '支付流水号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(12, 2) NOT NULL COMMENT '支付金额',
    pay_method TINYINT NOT NULL COMMENT '支付方式：1-余额支付，2-支付宝，3-微信',
    status TINYINT DEFAULT 0 COMMENT '支付状态：0-待支付，1-支付成功，2-支付失败，3-已退款',
    third_party_no VARCHAR(100) COMMENT '第三方支付流水号',
    pay_time DATETIME COMMENT '支付时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_payment_no (payment_no),
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';

-- 插入初始数据

-- 插入管理员账户（密码：admin123，使用BCrypt加密）
INSERT INTO t_user (username, password, nickname, email, balance, status, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'admin@gamemarket.com', 10000.00, 1, 1);

-- 插入测试用户（密码：123456）
INSERT INTO t_user (username, password, nickname, email, balance, status, role) VALUES
('testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '测试用户', 'test@gamemarket.com', 5000.00, 1, 0),
('seller01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '金牌卖家', 'seller@gamemarket.com', 8000.00, 1, 0);

-- 插入游戏分类
INSERT INTO t_category (name, icon, parent_id, sort, status) VALUES
('网络游戏', '🎮', 0, 1, 1),
('手机游戏', '📱', 0, 2, 1),
('主机游戏', '🎯', 0, 3, 1),
('王者荣耀', '👑', 2, 1, 1),
('原神', '⭐', 2, 2, 1),
('英雄联盟', '🏆', 1, 1, 1),
('DNF', '⚔️', 1, 2, 1),
('魔兽世界', '🐉', 1, 3, 1);

-- 插入示例道具
INSERT INTO t_game_item (name, description, image, game_name, category_id, price, original_price, stock, sales, seller_id, status, rarity, server_name) VALUES
('传说皮肤-凤求凰', '李白传说皮肤，特效华丽，手感极佳', 'https://picsum.photos/400/300?random=1', '王者荣耀', 4, 888.00, 1288.00, 10, 156, 3, 1, '传说', '微信区'),
('五星角色-钟离', '岩系五星角色，护盾超强', 'https://picsum.photos/400/300?random=2', '原神', 5, 328.00, 648.00, 5, 89, 3, 1, '五星', '官服'),
('无限火力皮肤礼包', '包含5款限定皮肤', 'https://picsum.photos/400/300?random=3', '英雄联盟', 6, 199.00, 299.00, 20, 234, 3, 1, '限定', '艾欧尼亚'),
('+15史诗武器', '全属性强化+15，无红字', 'https://picsum.photos/400/300?random=4', 'DNF', 7, 2888.00, 3888.00, 3, 12, 3, 1, '史诗', '跨一'),
('坐骑-无敌', '稀有绝版坐骑', 'https://picsum.photos/400/300?random=5', '魔兽世界', 8, 5888.00, 8888.00, 1, 5, 3, 1, '绝版', '国服'),
('荣耀典藏-盘古', '限定典藏皮肤', 'https://picsum.photos/400/300?random=6', '王者荣耀', 4, 1888.00, 2888.00, 8, 67, 3, 1, '典藏', '微信区'),
('五星武器-护摩之杖', '顶级火系法器', 'https://picsum.photos/400/300?random=7', '原神', 5, 488.00, 648.00, 15, 143, 3, 1, '五星', '官服'),
('至臻皮肤-亚索', 'S赛限定至臻皮肤', 'https://picsum.photos/400/300?random=8', '英雄联盟', 6, 299.00, 399.00, 25, 312, 3, 1, '至臻', '艾欧尼亚');

SELECT '数据库初始化完成！（V2版本含消息、评价、支付记录表）' AS message;
