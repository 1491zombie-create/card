USE card_trade;

-- 更新卡牌配图（本地分类路径）
UPDATE card SET image = '/images/cards/game/blue_eyes.jpg' WHERE id = 1;
UPDATE card SET image = '/images/cards/game/pikachu.jpg' WHERE id = 2;
UPDATE card SET image = '/images/cards/sports/lebron.jpg' WHERE id = 3;
UPDATE card SET image = '/images/cards/anime/iron_man.jpg' WHERE id = 4;
UPDATE card SET image = '/images/cards/game/dark_magician.jpg' WHERE id = 5;
