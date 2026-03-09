-- More Venues
INSERT INTO venue (name, address, description, open_time, close_time, price_per_hour, status, created_at)
SELECT * FROM (SELECT '奥体中心羽毛球馆', '奥林匹克公园南路1号', '专业比赛级场地，木地板+塑胶地胶', '09:00:00', '22:00:00', 60.00, 1, NOW()) AS tmp
WHERE NOT EXISTS (SELECT name FROM venue WHERE name = '奥体中心羽毛球馆') LIMIT 1;

INSERT INTO venue (name, address, description, open_time, close_time, price_per_hour, status, created_at)
SELECT * FROM (SELECT '朝阳公园篮球中心', '朝阳公园南路1号', '室内木地板，中央空调', '08:00:00', '22:00:00', 200.00, 1, NOW()) AS tmp
WHERE NOT EXISTS (SELECT name FROM venue WHERE name = '朝阳公园篮球中心') LIMIT 1;

INSERT INTO venue (name, address, description, open_time, close_time, price_per_hour, status, created_at)
SELECT * FROM (SELECT '国家网球中心', '林萃路2号', '法网同款红土场地', '08:00:00', '20:00:00', 150.00, 1, NOW()) AS tmp
WHERE NOT EXISTS (SELECT name FROM venue WHERE name = '国家网球中心') LIMIT 1;

INSERT INTO venue (name, address, description, open_time, close_time, price_per_hour, status, created_at)
SELECT * FROM (SELECT '工人体育场游泳馆', '工人体育场北路', '50米标准泳池，水质优良', '10:00:00', '21:00:00', 40.00, 1, NOW()) AS tmp
WHERE NOT EXISTS (SELECT name FROM venue WHERE name = '工人体育场游泳馆') LIMIT 1;

INSERT INTO venue (name, address, description, open_time, close_time, price_per_hour, status, created_at)
SELECT * FROM (SELECT '东单体育中心足球场', '东单北大街', '市中心稀缺灯光球场，人造草皮', '08:00:00', '23:00:00', 300.00, 1, NOW()) AS tmp
WHERE NOT EXISTS (SELECT name FROM venue WHERE name = '东单体育中心足球场') LIMIT 1;

-- Courts for Venues
-- 1. Badminton (assume ID is fetched dynamically, but for simplicity we rely on auto-inc order or just insert if not exists)
-- Better to use subqueries for IDs

-- Helper procedure or just direct inserts based on name
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '1号场', '羽毛球', 1, NOW() FROM venue WHERE name = '奥体中心羽毛球馆' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '1号场');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '2号场', '羽毛球', 1, NOW() FROM venue WHERE name = '奥体中心羽毛球馆' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '2号场');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '3号场', '羽毛球', 1, NOW() FROM venue WHERE name = '奥体中心羽毛球馆' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '3号场');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '4号场', '羽毛球', 1, NOW() FROM venue WHERE name = '奥体中心羽毛球馆' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '4号场');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '5号场', '羽毛球', 1, NOW() FROM venue WHERE name = '奥体中心羽毛球馆' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '5号场');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '6号场', '羽毛球', 1, NOW() FROM venue WHERE name = '奥体中心羽毛球馆' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '6号场');

INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, 'VIP场', '篮球', 1, NOW() FROM venue WHERE name = '朝阳公园篮球中心' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = 'VIP场');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '普通场A', '篮球', 1, NOW() FROM venue WHERE name = '朝阳公园篮球中心' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '普通场A');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '普通场B', '篮球', 1, NOW() FROM venue WHERE name = '朝阳公园篮球中心' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '普通场B');

INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '中心球场', '网球', 1, NOW() FROM venue WHERE name = '国家网球中心' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '中心球场');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '1号训练场', '网球', 1, NOW() FROM venue WHERE name = '国家网球中心' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '1号训练场');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '2号训练场', '网球', 1, NOW() FROM venue WHERE name = '国家网球中心' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '2号训练场');

INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '深水区', '游泳', 1, NOW() FROM venue WHERE name = '工人体育场游泳馆' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '深水区');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '浅水区', '游泳', 1, NOW() FROM venue WHERE name = '工人体育场游泳馆' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '浅水区');

INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '5人制场A', '足球', 1, NOW() FROM venue WHERE name = '东单体育中心足球场' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '5人制场A');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '5人制场B', '足球', 1, NOW() FROM venue WHERE name = '东单体育中心足球场' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '5人制场B');
INSERT INTO court (venue_id, name, type, status, created_at)
SELECT id, '7人制场', '足球', 1, NOW() FROM venue WHERE name = '东单体育中心足球场' AND NOT EXISTS (SELECT * FROM court WHERE venue_id = venue.id AND name = '7人制场');
