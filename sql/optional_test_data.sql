-- OPTIONAL LOCAL TEST FIXTURE ONLY.
-- Do not run this script against a production/live campus database.
-- Test password for both accounts: CampusFindit-Test-Only-2026!
-- This file is never loaded automatically by Spring Boot.

USE campus_findit_live;

INSERT INTO app_user(username,password,display_name) VALUES
('local_lost_test','$2a$10$./99auDpmYJUx0aUjUqjGOVlEwR//SgC/IbOHDsX.g6y3dLYfIHS.','本地测试寻物者'),
('local_found_test','$2a$10$./99auDpmYJUx0aUjUqjGOVlEwR//SgC/IbOHDsX.g6y3dLYfIHS.','本地测试拾获者')
ON DUPLICATE KEY UPDATE display_name=VALUES(display_name);

SET @lost_user_id=(SELECT id FROM app_user WHERE username='local_lost_test');
SET @found_user_id=(SELECT id FROM app_user WHERE username='local_found_test');
DELETE FROM find_post WHERE user_id IN (@lost_user_id,@found_user_id);

INSERT INTO find_post(user_id,post_type,title,category,color,location,event_date,description,contact,status) VALUES
(@lost_user_id,'LOST','测试用蓝色水杯','水杯','蓝色','北区图书馆一楼','2026-12-20','杯盖有白色圆形贴纸','local-test-lost@example.invalid','OPEN'),
(@found_user_id,'FOUND','图书馆拾获蓝色水杯','水杯','蓝色','北区图书馆服务台','2026-12-20','蓝色杯身，白色杯盖','local-test-found@example.invalid','OPEN'),
(@lost_user_id,'LOST','测试用校园卡卡套','校园卡','绿色','东区教学楼二层','2026-12-19','透明卡套内有绿色卡片','local-test-lost@example.invalid','OPEN'),
(@found_user_id,'FOUND','东区教学楼拾获卡套','校园卡','绿色','东区教学楼走廊','2026-12-19','拾获物暂存教学楼服务台','local-test-found@example.invalid','OPEN');
