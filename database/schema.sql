CREATE DATABASE IF NOT EXISTS gym_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE gym_management;

DROP TABLE IF EXISTS wiki;
DROP TABLE IF EXISTS goods;
DROP TABLE IF EXISTS goods_orders;
DROP TABLE IF EXISTS course_bookings;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS member_cards;
DROP TABLE IF EXISTS coaches;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '鐢ㄦ埛ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '鐧诲綍璐﹀彿',
    password VARCHAR(100) NOT NULL COMMENT '鐧诲綍瀵嗙爜',
    real_name VARCHAR(50) COMMENT '鐪熷疄濮撳悕',
    phone VARCHAR(20) COMMENT '鎵嬫満鍙?,
    role VARCHAR(20) NOT NULL DEFAULT 'MEMBER' COMMENT 'ADMIN绠＄悊鍛?MEMBER鏅€氫細鍛?,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='鐢ㄦ埛琛?;

CREATE TABLE coaches (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '鏁欑粌ID',
    name VARCHAR(50) NOT NULL COMMENT '濮撳悕',
    phone VARCHAR(20) COMMENT '鎵嬫満鍙?,
    qualification VARCHAR(200) COMMENT '璧勮川璇佷功',
    specialty VARCHAR(200) COMMENT '鎿呴暱棰嗗煙',
    introduction TEXT COMMENT '鏁欑粌绠€浠?
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='鏁欑粌琛?;

CREATE TABLE member_cards (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '浼氬憳鍗D',
    user_id BIGINT NOT NULL COMMENT '鎵€灞炵敤鎴稩D',
    card_no VARCHAR(40) NOT NULL UNIQUE COMMENT '浼氬憳鍗″彿',
    card_type VARCHAR(50) NOT NULL COMMENT '鍗＄',
    balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '浣欓',
    expire_date DATE NOT NULL COMMENT '鍒版湡鏃ユ湡',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE姝ｅ父 EXPIRED杩囨湡 DISABLED鍋滅敤',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '寮€鍗℃椂闂?,
    CONSTRAINT fk_member_cards_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浼氬憳鍗¤〃';

CREATE TABLE courses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '璇剧▼ID',
    name VARCHAR(100) NOT NULL COMMENT '璇剧▼鍚?,
    type VARCHAR(50) NOT NULL COMMENT '璇剧▼绫诲瀷',
    start_time DATETIME NOT NULL COMMENT '寮€濮嬫椂闂?,
    end_time DATETIME NOT NULL COMMENT '缁撴潫鏃堕棿',
    coach_id BIGINT NOT NULL COMMENT '鏁欑粌ID',
    capacity INT NOT NULL DEFAULT 20 COMMENT '瀹归噺',
    classroom VARCHAR(50) COMMENT '涓婅鏁欏',
    CONSTRAINT fk_courses_coach FOREIGN KEY (coach_id) REFERENCES coaches(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='璇剧▼琛?;

CREATE TABLE course_bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '棰勭害ID',
    user_id BIGINT NOT NULL COMMENT '鐢ㄦ埛ID',
    course_id BIGINT NOT NULL COMMENT '璇剧▼ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '鎵ｈ垂閲戦',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '棰勭害鏃堕棿',
    CONSTRAINT fk_course_bookings_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_course_bookings_course FOREIGN KEY (course_id) REFERENCES courses(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='璇剧▼棰勭害琛?;

CREATE TABLE goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '鍟嗗搧ID',
    name VARCHAR(100) NOT NULL COMMENT '鍚嶇О',
    price DECIMAL(10,2) NOT NULL COMMENT '浠锋牸',
    stock INT NOT NULL DEFAULT 0 COMMENT '搴撳瓨',
    image_path VARCHAR(255) COMMENT '鍥剧墖璺緞',
    description TEXT COMMENT '鍟嗗搧鎻忚堪'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='鍟嗗搧琛?;

CREATE TABLE goods_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '璁㈠崟ID',
    user_id BIGINT NOT NULL COMMENT '鐢ㄦ埛ID',
    goods_id BIGINT NOT NULL COMMENT '鍟嗗搧ID',
    quantity INT NOT NULL COMMENT '璐拱鏁伴噺',
    amount DECIMAL(10,2) NOT NULL COMMENT '璁㈠崟閲戦',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '涓嬪崟鏃堕棿',
    CONSTRAINT fk_goods_orders_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_goods_orders_goods FOREIGN KEY (goods_id) REFERENCES goods(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='鍟嗗搧璁㈠崟琛?;

CREATE TABLE wiki (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '鐧剧ID',
    title VARCHAR(150) NOT NULL COMMENT '鏂囩珷鏍囬',
    category VARCHAR(50) NOT NULL COMMENT '鍒嗙被',
    cover_path VARCHAR(255) COMMENT '灏侀潰璺緞',
    content TEXT NOT NULL COMMENT '鏂囩珷鍐呭',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='鍋ヨ韩鐧剧琛?;

INSERT INTO users (username, password, real_name, phone, role) VALUES
('admin', '123456', '绯荤粺绠＄悊鍛?, '13800000000', 'ADMIN'),
('member01', '123456', '寮犱笁', '13800000001', 'MEMBER');

INSERT INTO coaches (name, phone, qualification, specialty, introduction) VALUES
('鏉庢暀缁?, '13900000001', '鍥藉鑱屼笟鍋ヨ韩鏁欑粌璁よ瘉', '鍔涢噺璁粌銆佸噺鑴傚褰?, '鎷ユ湁澶氬勾绉佹暀缁忛獙锛屾搮闀垮埗瀹氫釜鎬у寲璁粌璁″垝銆?),
('鐜嬫暀缁?, '13900000002', '鐟滀冀鎸囧甯堣瘉涔?, '鐟滀冀銆佹櫘鎷夋彁', '娉ㄩ噸浣撴€佹敼鍠勫拰鏌旈煣鎬ф彁鍗囥€?);

INSERT INTO member_cards (user_id, card_no, card_type, balance, expire_date, status) VALUES
(2, 'CARD20260001', '年卡', 1000.00, '2027-04-22', 'ACTIVE');

INSERT INTO courses (name, type, start_time, end_time, coach_id, capacity, classroom) VALUES
('鐕冭剛鍥㈣', '鏈夋哀', '2026-04-23 10:00:00', '2026-04-23 11:00:00', 1, 25, 'A101'),
('鍩虹鐟滀冀', '鐟滀冀', '2026-04-23 15:00:00', '2026-04-23 16:00:00', 2, 20, 'B201');

INSERT INTO goods (name, price, stock, image_path, description) VALUES
('铔嬬櫧绮?, 199.00, 50, '/uploads/goods/protein.png', '璁粌鍚庤惀鍏昏ˉ鍏呫€?),
('杩愬姩姣涘肪', 29.90, 120, '/uploads/goods/towel.png', '鍚告睏閫熷共锛岄€傚悎鍋ヨ韩浣跨敤銆?);

INSERT INTO wiki (title, category, cover_path, content) VALUES
('鏂版墜鍋ヨ韩鍓嶉渶瑕佹敞鎰忎粈涔?, '鍏ラ棬鎸囧崡', '/uploads/wiki/beginner.png', '璁粌鍓嶅簲鍏呭垎鐑韩锛屽惊搴忔笎杩涘畨鎺掕缁冨己搴︺€?),
('鍑忚剛鏈熼棿濡備綍瀹夋帓楗', '钀ュ吇楗', '/uploads/wiki/diet.png', '鍑忚剛鏈熷簲鎺у埗鎬荤儹閲忥紝淇濊瘉铔嬬櫧璐ㄦ憚鍏ュ苟淇濇寔瑙勫緥浣滄伅銆?);
