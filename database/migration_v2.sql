USE gym_management;

SET @coach_photo_exists := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'gym_management'
      AND TABLE_NAME = 'coaches'
      AND COLUMN_NAME = 'photo_path'
);
SET @sql := IF(
    @coach_photo_exists = 0,
    'ALTER TABLE coaches ADD COLUMN photo_path VARCHAR(255) NULL',
    'SELECT ''photo_path already exists'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @course_price_exists := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'gym_management'
      AND TABLE_NAME = 'courses'
      AND COLUMN_NAME = 'price'
);
SET @sql := IF(
    @course_price_exists = 0,
    'ALTER TABLE courses ADD COLUMN price DECIMAL(10,2) NOT NULL DEFAULT 39.90',
    'SELECT ''price already exists'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @goods_image_paths_exists := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'gym_management'
      AND TABLE_NAME = 'goods'
      AND COLUMN_NAME = 'image_paths'
);
SET @sql := IF(
    @goods_image_paths_exists = 0,
    'ALTER TABLE goods ADD COLUMN image_paths TEXT NULL',
    'SELECT ''image_paths already exists'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @user_avatar_exists := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'gym_management'
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'avatar_url'
);
SET @sql := IF(
    @user_avatar_exists = 0,
    'ALTER TABLE users ADD COLUMN avatar_url VARCHAR(255) NULL',
    'SELECT ''avatar_url already exists'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS course_bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_course_bookings_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_course_bookings_course FOREIGN KEY (course_id) REFERENCES courses(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS goods_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    goods_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_goods_orders_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_goods_orders_goods FOREIGN KEY (goods_id) REFERENCES goods(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    goods_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cart_items_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_cart_items_goods FOREIGN KEY (goods_id) REFERENCES goods(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS wiki (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    category VARCHAR(50) NOT NULL,
    cover_path VARCHAR(255) NULL,
    content TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO wiki (title, category, cover_path, content)
SELECT '新手健身前需要注意什么', '入门指南', '/uploads/wiki/beginner.png', '训练前应充分热身，循序渐进安排训练强度。'
WHERE NOT EXISTS (SELECT 1 FROM wiki);

DROP TEMPORARY TABLE IF EXISTS temp_member_card_numbers;
CREATE TEMPORARY TABLE temp_member_card_numbers (
    id BIGINT PRIMARY KEY,
    new_card_no VARCHAR(40) NOT NULL
);

SET @base := 20260000;

INSERT INTO temp_member_card_numbers (id, new_card_no)
SELECT id, CONCAT('CARD', @base + ROW_NUMBER() OVER (ORDER BY id))
FROM member_cards;

UPDATE member_cards mc
JOIN temp_member_card_numbers t ON mc.id = t.id
SET mc.card_no = t.new_card_no;

DROP TEMPORARY TABLE IF EXISTS temp_member_card_numbers;
