-- 首次部署建库脚本：只创建结构，不插入虚构账号或帖子，也不会清空已有数据。
CREATE DATABASE IF NOT EXISTS campus_findit_live CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE campus_findit_live;

CREATE TABLE IF NOT EXISTS app_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(40) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt password hash',
  display_name VARCHAR(60) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS find_post (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  post_type VARCHAR(10) NOT NULL COMMENT 'LOST 遗失，FOUND 拾获',
  title VARCHAR(80) NOT NULL,
  category VARCHAR(30) NOT NULL,
  color VARCHAR(30) NOT NULL,
  campus VARCHAR(50) NOT NULL,
  building VARCHAR(80) NOT NULL,
  location VARCHAR(80) NOT NULL,
  event_date DATE NOT NULL,
  description VARCHAR(500),
  photo_path VARCHAR(255) NULL,
  contact VARCHAR(100) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN 待处理，MATCHED 已归还，CLOSED 已结束',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_find_post_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE,
  INDEX idx_post_type_status_date(post_type,status,event_date),
  INDEX idx_post_category(category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS app_session (
  token_hash CHAR(64) PRIMARY KEY,
  user_id BIGINT NOT NULL,
  expires_at DATETIME NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_session_user FOREIGN KEY(user_id) REFERENCES app_user(id) ON DELETE CASCADE,
  INDEX idx_session_expiry(expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS chat_conversation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  post_id BIGINT NOT NULL,
  visitor_user_id BIGINT NOT NULL,
  owner_user_id BIGINT NOT NULL,
  post_title VARCHAR(80) NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_chat_post FOREIGN KEY(post_id) REFERENCES find_post(id) ON DELETE CASCADE,
  CONSTRAINT fk_chat_visitor FOREIGN KEY(visitor_user_id) REFERENCES app_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_chat_owner FOREIGN KEY(owner_user_id) REFERENCES app_user(id) ON DELETE CASCADE,
  CONSTRAINT uq_chat_post_visitor UNIQUE(post_id,visitor_user_id),
  INDEX idx_chat_visitor_updated(visitor_user_id,updated_at),
  INDEX idx_chat_owner_updated(owner_user_id,updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS chat_message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  conversation_id BIGINT NOT NULL,
  sender_user_id BIGINT NOT NULL,
  content VARCHAR(1000) NOT NULL,
  is_read BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_message_conversation FOREIGN KEY(conversation_id) REFERENCES chat_conversation(id) ON DELETE CASCADE,
  CONSTRAINT fk_message_sender FOREIGN KEY(sender_user_id) REFERENCES app_user(id) ON DELETE CASCADE,
  INDEX idx_message_conversation(conversation_id,id),
  INDEX idx_message_unread(conversation_id,is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
