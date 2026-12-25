-- 对已有 campus_findit_live 数据库的增量升级。可重复执行，不清理帖子。
USE campus_findit_live;

SET @has_campus = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='find_post' AND column_name='campus');
SET @sql = IF(@has_campus=0, 'ALTER TABLE find_post ADD COLUMN campus VARCHAR(50) NOT NULL DEFAULT ''未填写'' AFTER color', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_building = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='find_post' AND column_name='building');
SET @sql = IF(@has_building=0, 'ALTER TABLE find_post ADD COLUMN building VARCHAR(80) NOT NULL DEFAULT ''未填写'' AFTER campus', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_photo = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='find_post' AND column_name='photo_path');
SET @sql = IF(@has_photo=0, 'ALTER TABLE find_post ADD COLUMN photo_path VARCHAR(255) NULL AFTER description', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_campus_idx = (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='find_post' AND index_name='idx_post_campus_building_date');
SET @sql = IF(@has_campus_idx=0, 'CREATE INDEX idx_post_campus_building_date ON find_post(campus,building,event_date)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
