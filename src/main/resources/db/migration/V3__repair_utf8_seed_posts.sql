DELETE pt FROM post_tag pt JOIN post p ON p.id = pt.post_id WHERE p.slug IN ('end-song-world-archive','first-observatory','archive-favorite-things','static-site-content-order');
UPDATE post SET category_id = NULL WHERE slug IN ('end-song-world-archive','first-observatory','archive-favorite-things','static-site-content-order');
DELETE FROM tag WHERE slug REGEXP '^\\?+$';
DELETE FROM category WHERE slug REGEXP '^\\?+$';

UPDATE post SET title='神人会落幕曲：一张仍在生长的地图', summary='从多维度探索到基地仓储，把整合包世界留在一份可以回看的档案里。', content_md='这不是一份通关记录，而是一张持续更新的世界切片：洞穴、首领、法术、仓储与队伍任务共同构成它的日常。' WHERE slug='end-song-world-archive';
UPDATE post SET title='边境星系的第一座观测站', summary='科研船停在脉冲星旁，未知文明的通讯在星图里闪烁。', content_md='Stellaris 最迷人的地方，是每一次开局都会重新生成一部属于自己的太空史诗。' WHERE slug='first-observatory';
UPDATE post SET title='把喜欢的东西做成可以被翻阅的页面', summary='游戏截图不是堆在硬盘里的文件，它们也可以成为一段有顺序的记忆。', content_md='这个小站会继续收纳音符、像素、星系和每一个值得再次登录的瞬间。' WHERE slug='archive-favorite-things';
UPDATE post SET title='静态小站也需要一套内容秩序', summary='先让文章、标签、相册与留言拥有统一入口，再考虑把它们交给后台管理。', content_md='前端完成阅读体验，Spring Boot 服务承接文章、评论、分类和图片元数据。' WHERE slug='static-site-content-order';

INSERT IGNORE INTO category (name, slug, sort_order) VALUES ('世界记录','world-log',10),('游戏档案','game-archive',20),('创作随笔','creative-notes',30),('技术笔记','tech-notes',40);
INSERT IGNORE INTO tag (name, slug, color) VALUES ('世界记录','world-log','#9dbb61'),('游戏档案','game-archive','#9dbb61'),('创作随笔','creative-notes','#9dbb61'),('技术笔记','tech-notes','#9dbb61'),('Minecraft','minecraft','#9dbb61'),('Stellaris','stellaris','#9dbb61'),('Arcaea','arcaea','#9dbb61'),('Spring Boot','spring-boot','#9dbb61');
UPDATE post SET category_id=(SELECT id FROM category WHERE slug='world-log') WHERE slug='end-song-world-archive';
UPDATE post SET category_id=(SELECT id FROM category WHERE slug='game-archive') WHERE slug='first-observatory';
UPDATE post SET category_id=(SELECT id FROM category WHERE slug='creative-notes') WHERE slug='archive-favorite-things';
UPDATE post SET category_id=(SELECT id FROM category WHERE slug='tech-notes') WHERE slug='static-site-content-order';
INSERT INTO post_tag (post_id,tag_id) SELECT p.id,t.id FROM post p JOIN tag t ON t.slug IN ('world-log','minecraft') WHERE p.slug='end-song-world-archive';
INSERT INTO post_tag (post_id,tag_id) SELECT p.id,t.id FROM post p JOIN tag t ON t.slug IN ('game-archive','stellaris') WHERE p.slug='first-observatory';
INSERT INTO post_tag (post_id,tag_id) SELECT p.id,t.id FROM post p JOIN tag t ON t.slug IN ('creative-notes','arcaea') WHERE p.slug='archive-favorite-things';
INSERT INTO post_tag (post_id,tag_id) SELECT p.id,t.id FROM post p JOIN tag t ON t.slug IN ('tech-notes','spring-boot') WHERE p.slug='static-site-content-order';
