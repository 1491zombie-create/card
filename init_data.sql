USE card_trade;

-- 检查 card 表是否存在数据
SELECT COUNT(*) FROM card;

-- 插入测试数据
INSERT INTO card (name, category, price, stock, status, description, image, seller_id) VALUES
('游戏王 - 青眼白龙', '游戏卡牌', 999, 10, 1, '稀有卡牌，收藏价值高', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Yu-Gi-Oh%20Blue-Eyes%20White%20Dragon%20card%20illustration&image_size=square', 1),
('宝可梦 - 皮卡丘', '游戏卡牌', 599, 20, 1, '可爱的皮卡丘卡牌', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Pokemon%20Pikachu%20card%20illustration&image_size=square', 1),
('NBA - 勒布朗·詹姆斯', '体育卡牌', 799, 5, 1, 'NBA球星卡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=NBA%20LeBron%20James%20trading%20card&image_size=square', 2),
('漫威 - 钢铁侠', '动漫卡牌', 499, 15, 1, '漫威超级英雄卡牌', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Marvel%20Iron%20Man%20trading%20card&image_size=square', 2),
('游戏王 - 黑魔导', '游戏卡牌', 899, 8, 1, '经典魔法卡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Yu-Gi-Oh%20Dark%20Magician%20card%20illustration&image_size=square', 1);

-- 再次检查数据
SELECT * FROM card;