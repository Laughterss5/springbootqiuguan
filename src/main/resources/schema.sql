CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(64) NOT NULL UNIQUE,
  `password_hash` VARCHAR(255) NOT NULL,
  `phone` VARCHAR(32),
  `email` VARCHAR(128),
  `role` VARCHAR(32) NOT NULL DEFAULT 'ROLE_USER',
  `status` INT NOT NULL DEFAULT 1,
  `avatar_base64` LONGTEXT,
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Try to add the column (will fail if exists, but continue-on-error=true allows app to start)
ALTER TABLE `user` ADD COLUMN `avatar_base64` LONGTEXT;

CREATE TABLE IF NOT EXISTS `venue` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(128) NOT NULL,
  `address` VARCHAR(255),
  `description` TEXT,
  `open_time` TIME,
  `close_time` TIME,
  `price_per_hour` DECIMAL(10,2),
  `status` INT NOT NULL DEFAULT 1,
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `court` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `venue_id` BIGINT NOT NULL,
  `name` VARCHAR(64) NOT NULL,
  `type` VARCHAR(32),
  `status` INT NOT NULL DEFAULT 1,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_court_venue` FOREIGN KEY (`venue_id`) REFERENCES `venue`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `timeslot` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `court_id` BIGINT NOT NULL,
  `date` DATE NOT NULL,
  `start_time` TIME NOT NULL,
  `end_time` TIME NOT NULL,
  `price` DECIMAL(10,2),
  `status` INT NOT NULL DEFAULT 1,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_timeslot_court` FOREIGN KEY (`court_id`) REFERENCES `court`(`id`),
  UNIQUE KEY `uk_timeslot_court_time` (`court_id`,`date`,`start_time`,`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `reservation` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `timeslot_id` BIGINT NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `status` VARCHAR(32) NOT NULL,
  `order_no` VARCHAR(64),
  `qr_code` VARCHAR(255),
  `customer_name` VARCHAR(50),
  `customer_phone` VARCHAR(20),
  `note` VARCHAR(255),
  `checked_in_at` DATETIME,
  `expire_at` DATETIME,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_reservation_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_reservation_timeslot` FOREIGN KEY (`timeslot_id`) REFERENCES `timeslot`(`id`),
  UNIQUE KEY `uk_reservation_timeslot` (`timeslot_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Ensure columns exist for legacy DBs
ALTER TABLE `reservation` ADD COLUMN `customer_name` VARCHAR(50);
ALTER TABLE `reservation` ADD COLUMN `customer_phone` VARCHAR(20);
ALTER TABLE `reservation` ADD COLUMN `note` VARCHAR(255);
ALTER TABLE `reservation` ADD COLUMN `order_no` VARCHAR(64);
ALTER TABLE `reservation` ADD COLUMN `qr_code` VARCHAR(255);
ALTER TABLE `reservation` ADD COLUMN `checked_in_at` DATETIME;
ALTER TABLE `reservation` ADD COLUMN `expire_at` DATETIME;

CREATE TABLE IF NOT EXISTS `payment` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `reservation_id` BIGINT NOT NULL,
  `method` VARCHAR(16) NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `status` VARCHAR(16) NOT NULL,
  `transaction_no` VARCHAR(64),
  `paid_at` DATETIME,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_payment_reservation` FOREIGN KEY (`reservation_id`) REFERENCES `reservation`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `review` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `venue_id` BIGINT NOT NULL,
  `reservation_id` BIGINT,
  `rating` INT NOT NULL,
  `comment` TEXT,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_review_venue` FOREIGN KEY (`venue_id`) REFERENCES `venue`(`id`),
  CONSTRAINT `fk_review_reservation` FOREIGN KEY (`reservation_id`) REFERENCES `reservation`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `login_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `username` VARCHAR(64),
  `ip` VARCHAR(64),
  `status` VARCHAR(16),
  `message` VARCHAR(128),
  `time` DATETIME,
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `announcement` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `title` VARCHAR(256) NOT NULL,
  `content` TEXT,
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `coach` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(128),
  `avatar` VARCHAR(255),
  `rating` INT,
  `bio` TEXT,
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `course` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `title` VARCHAR(256),
  `cover` VARCHAR(255),
  `price` DECIMAL(10,2),
  `coach_name` VARCHAR(128),
  `unlock_count` INT,
  `desc` TEXT,
  `video_url` VARCHAR(255),
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `competition` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `title` VARCHAR(256) NOT NULL,
  `description` TEXT,
  `start_time` DATETIME NOT NULL,
  `end_time` DATETIME NOT NULL,
  `location` VARCHAR(256),
  `status` VARCHAR(32) DEFAULT 'UPCOMING',
  `cover` VARCHAR(255),
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `goods` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(256),
  `category` VARCHAR(64),
  `stock` INT,
  `price` DECIMAL(10,2),
  `cover` VARCHAR(255),
  `description` TEXT,
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `orders` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `amount` DECIMAL(10,2),
  `status` VARCHAR(32),
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `order_item` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_id` BIGINT,
  `goods_id` BIGINT,
  `price` DECIMAL(10,2),
  `quantity` INT,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `orders`(`id`),
  CONSTRAINT `fk_order_item_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cart_item` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `goods_id` BIGINT,
  `quantity` INT,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_cart_item_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_cart_item_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `coach_appointment` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `coach_id` BIGINT,
  `note` VARCHAR(512),
  `status` VARCHAR(32),
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_coach_appointment_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_coach_appointment_coach` FOREIGN KEY (`coach_id`) REFERENCES `coach`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `rule_config` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `earliest_days_ahead` INT NOT NULL DEFAULT 14,
  `cancel_min_hours` INT NOT NULL DEFAULT 2,
  `payment_timeout_minutes` INT NOT NULL DEFAULT 15,
  `created_at` DATETIME,
  `updated_at` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `blacklist` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `reason` VARCHAR(256),
  `until` DATETIME,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_blacklist_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `type` VARCHAR(32),
  `content` VARCHAR(512),
  `sent_at` DATETIME,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `wallet` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `balance` DECIMAL(12,2) NOT NULL DEFAULT 0,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_wallet_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `venue_coach` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `venue_id` BIGINT NOT NULL,
  `coach_id` BIGINT NOT NULL,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  CONSTRAINT `fk_venue_coach_venue` FOREIGN KEY (`venue_id`) REFERENCES `venue`(`id`),
  CONSTRAINT `fk_venue_coach_coach` FOREIGN KEY (`coach_id`) REFERENCES `coach`(`id`),
  UNIQUE KEY `uk_venue_coach` (`venue_id`,`coach_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;