package com.card.trade.config;

import com.card.trade.entity.Card;
import com.card.trade.entity.Order;
import com.card.trade.entity.User;
import com.card.trade.service.CardService;
import com.card.trade.service.OrderService;
import com.card.trade.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CardService cardService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        // 初始化数据库表
        initTables();
        
        // 初始化数据
        initUsers();
        initCards();
        initOrders();  // 清空订单数据
        System.out.println("数据初始化完成（订单已清空）");
    }

    private void initTables() {
        try {
            // 创建购物车表（如果不存在）
            String createCartTableSql = "CREATE TABLE IF NOT EXISTS `cart` (" +
                    "`id` BIGINT(20) NOT NULL AUTO_INCREMENT," +
                    "`user_id` BIGINT(20) NOT NULL COMMENT '用户ID'," +
                    "`card_id` BIGINT(20) NOT NULL COMMENT '卡牌ID'," +
                    "`quantity` INT(11) NOT NULL DEFAULT 1 COMMENT '数量'," +
                    "`price` DECIMAL(10,2) NOT NULL COMMENT '价格'," +
                    "`create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "`update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                    "PRIMARY KEY (`id`)," +
                    "KEY `idx_user_id` (`user_id`)," +
                    "KEY `idx_card_id` (`card_id`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表'";
            jdbcTemplate.execute(createCartTableSql);
            System.out.println("购物车表初始化完成");
            
            // 修改 card 表的 user_id 字段，允许为 null（商品可以没有卖家）
            try {
                jdbcTemplate.execute("ALTER TABLE card MODIFY COLUMN user_id BIGINT(20) NULL COMMENT '卖家ID'");
                System.out.println("已修改 card 表的 user_id 字段允许为 null");
            } catch (Exception e) {
                System.err.println("修改 card 表 user_id 字段失败（可能表不存在或已为 null）: " + e.getMessage());
            }
            
            // 确保 card 表有 stock 字段
            try {
                jdbcTemplate.execute("ALTER TABLE card ADD COLUMN stock INT(11) NULL DEFAULT 0 COMMENT '库存数量'");
                System.out.println("已为 card 表添加 stock 字段");
            } catch (Exception e) {
                System.err.println("为 card 表添加 stock 字段失败（可能已存在）: " + e.getMessage());
            }
            
            // 为 user 表添加 shop_description 字段
            try {
                jdbcTemplate.execute("ALTER TABLE user ADD COLUMN shop_description TEXT NULL COMMENT '店铺简介'");
                System.out.println("已为 user 表添加 shop_description 字段");
            } catch (Exception e) {
                System.err.println("为 user 表添加 shop_description 字段失败（可能已存在）: " + e.getMessage());
            }
        } catch (Exception e) {
            System.err.println("初始化购物车表失败: " + e.getMessage());
        }
    }

    private void initUsers() {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        // 强制重新初始化用户数据（确保密码正确加密）
        userService.remove(null);
        // 重置自增ID计数器
        jdbcTemplate.execute("ALTER TABLE user AUTO_INCREMENT = 1");
        System.out.println("已清空用户表并重置自增ID");
        if (userService.count() == 0) {
            // 管理员用户
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setNickname("管理员");
            admin.setEmail("admin@example.com");
            admin.setPhone("13800138000");
            admin.setRole("admin");
            admin.setStatus(1);
            userService.save(admin);

            User user1 = new User();
            user1.setUsername("user1");
            user1.setPassword(passwordEncoder.encode("123456"));
            user1.setNickname("用户1");
            user1.setEmail("user1@example.com");
            user1.setPhone("13800138001");
            user1.setRole("user");
            user1.setStatus(1);
            userService.save(user1);

            User user2 = new User();
            user2.setUsername("user2");
            user2.setPassword(passwordEncoder.encode("123456"));
            user2.setNickname("用户2");
            user2.setEmail("user2@example.com");
            user2.setPhone("13800138002");
            user2.setRole("user");
            user2.setStatus(1);
            userService.save(user2);

            // 卖家账号
            User seller1 = new User();
            seller1.setUsername("seller1");
            seller1.setPassword(passwordEncoder.encode("123456"));
            seller1.setNickname("卖家1");
            seller1.setEmail("seller1@example.com");
            seller1.setPhone("13900139001");
            seller1.setRole("seller");
            seller1.setStatus(1);
            userService.save(seller1);

            User seller2 = new User();
            seller2.setUsername("seller2");
            seller2.setPassword(passwordEncoder.encode("123456"));
            seller2.setNickname("卖家2");
            seller2.setEmail("seller2@example.com");
            seller2.setPhone("13900139002");
            seller2.setRole("seller");
            seller2.setStatus(1);
            userService.save(seller2);

            User collector1 = new User();
            collector1.setUsername("collector1");
            collector1.setPassword(passwordEncoder.encode("123456"));
            collector1.setNickname("收藏家1");
            collector1.setEmail("collector1@example.com");
            collector1.setPhone("13900139003");
            collector1.setRole("user");
            collector1.setStatus(1);
            userService.save(collector1);

            System.out.println("初始化用户数据完成");
        }
    }

    private void initCards() {
        // 清空所有商品
        cardService.remove(null);
        // 重置自增ID从1开始（MySQL语法）
        jdbcTemplate.execute("ALTER TABLE card AUTO_INCREMENT = 1");
        System.out.println("已清空卡牌表");
        
        // 创建商品模板（无卖家，价格为0，表示暂无售价）
        List<Card> cards = new ArrayList<>();
        
        // ===== 游戏王分类 (6种) =====
        Card card1 = new Card();
        card1.setUserId(null);
        card1.setName("游戏王 - 青眼白龙");
        card1.setCategory("yugioh");
        card1.setPrice(new BigDecimal("0"));
        card1.setStock(0);
        card1.setStatus(1);
        card1.setDescription("稀有卡牌，收藏价值高");
        cards.add(card1);

        Card card2 = new Card();
        card2.setUserId(null);
        card2.setName("游戏王 - 黑魔导");
        card2.setCategory("yugioh");
        card2.setPrice(new BigDecimal("0"));
        card2.setStock(0);
        card2.setStatus(1);
        card2.setDescription("经典魔法卡");
        cards.add(card2);

        Card card3 = new Card();
        card3.setUserId(null);
        card3.setName("游戏王 - 真红眼黑龙");
        card3.setCategory("yugioh");
        card3.setPrice(new BigDecimal("0"));
        card3.setStock(0);
        card3.setStatus(1);
        card3.setDescription("强力龙族卡牌");
        cards.add(card3);

        Card card4 = new Card();
        card4.setUserId(null);
        card4.setName("游戏王 - 三幻神-欧贝利斯克巨神兵");
        card4.setCategory("yugioh");
        card4.setPrice(new BigDecimal("0"));
        card4.setStock(0);
        card4.setStatus(1);
        card4.setDescription("传说中的三幻神之一，拥有强大的力量");
        cards.add(card4);

        Card card5 = new Card();
        card5.setUserId(null);
        card5.setName("游戏王 - 三幻神-奥西里斯天空龙");
        card5.setCategory("yugioh");
        card5.setPrice(new BigDecimal("0"));
        card5.setStock(0);
        card5.setStatus(1);
        card5.setDescription("传说中的三幻神之一，攻击力随手牌数量变化");
        cards.add(card5);

        Card card6 = new Card();
        card6.setUserId(null);
        card6.setName("游戏王 - 三幻神-太阳神翼神龙");
        card6.setCategory("yugioh");
        card6.setPrice(new BigDecimal("0"));
        card6.setStock(0);
        card6.setStatus(1);
        card6.setDescription("传说中的三幻神之一，拥有特殊召唤能力");
        cards.add(card6);

        // ===== 宝可梦分类 (6种) =====
        Card card7 = new Card();
        card7.setUserId(null);
        card7.setName("宝可梦 - 皮卡丘");
        card7.setCategory("pokemon");
        card7.setPrice(new BigDecimal("0"));
        card7.setStock(0);
        card7.setStatus(1);
        card7.setDescription("可爱的皮卡丘卡牌");
        cards.add(card7);

        Card card8 = new Card();
        card8.setUserId(null);
        card8.setName("宝可梦 - 喷火龙");
        card8.setCategory("pokemon");
        card8.setPrice(new BigDecimal("0"));
        card8.setStock(0);
        card8.setStatus(1);
        card8.setDescription("强大的火系宝可梦");
        cards.add(card8);

        Card card9 = new Card();
        card9.setUserId(null);
        card9.setName("宝可梦 - 水箭龟");
        card9.setCategory("pokemon");
        card9.setPrice(new BigDecimal("0"));
        card9.setStock(0);
        card9.setStatus(1);
        card9.setDescription("水系宝可梦，防御力强");
        cards.add(card9);

        Card card10 = new Card();
        card10.setUserId(null);
        card10.setName("宝可梦 - 妙蛙花");
        card10.setCategory("pokemon");
        card10.setPrice(new BigDecimal("0"));
        card10.setStock(0);
        card10.setStatus(1);
        card10.setDescription("草系宝可梦，能使用各种草系技能");
        cards.add(card10);

        Card card11 = new Card();
        card11.setUserId(null);
        card11.setName("宝可梦 - 超梦");
        card11.setCategory("pokemon");
        card11.setPrice(new BigDecimal("0"));
        card11.setStock(0);
        card11.setStatus(1);
        card11.setDescription("传说中的宝可梦，超能力强大");
        cards.add(card11);

        Card card12 = new Card();
        card12.setUserId(null);
        card12.setName("宝可梦 - 梦幻");
        card12.setCategory("pokemon");
        card12.setPrice(new BigDecimal("0"));
        card12.setStock(0);
        card12.setStatus(1);
        card12.setDescription("神秘的幻之宝可梦");
        cards.add(card12);

        // ===== NBA分类 (6种) =====
        Card card13 = new Card();
        card13.setUserId(null);
        card13.setName("NBA - 勒布朗·詹姆斯");
        card13.setCategory("nba");
        card13.setPrice(new BigDecimal("0"));
        card13.setStock(0);
        card13.setStatus(1);
        card13.setDescription("NBA球星卡");
        cards.add(card13);

        Card card14 = new Card();
        card14.setUserId(null);
        card14.setName("NBA - 凯文·杜兰特");
        card14.setCategory("nba");
        card14.setPrice(new BigDecimal("0"));
        card14.setStock(0);
        card14.setStatus(1);
        card14.setDescription("NBA球星卡，得分能力出众");
        cards.add(card14);

        Card card15 = new Card();
        card15.setUserId(null);
        card15.setName("NBA - 斯蒂芬·库里");
        card15.setCategory("nba");
        card15.setPrice(new BigDecimal("0"));
        card15.setStock(0);
        card15.setStatus(1);
        card15.setDescription("NBA球星卡，三分球大师");
        cards.add(card15);

        Card card16 = new Card();
        card16.setUserId(null);
        card16.setName("NBA - 詹姆斯·哈登");
        card16.setCategory("nba");
        card16.setPrice(new BigDecimal("0"));
        card16.setStock(0);
        card16.setStatus(1);
        card16.setDescription("NBA球星卡，助攻能力强");
        cards.add(card16);

        Card card17 = new Card();
        card17.setUserId(null);
        card17.setName("NBA - 扬尼斯·阿德托昆博");
        card17.setCategory("nba");
        card17.setPrice(new BigDecimal("0"));
        card17.setStock(0);
        card17.setStatus(1);
        card17.setDescription("NBA球星卡，绰号字母哥");
        cards.add(card17);

        Card card18 = new Card();
        card18.setUserId(null);
        card18.setName("NBA - 尼古拉·约基奇");
        card18.setCategory("nba");
        card18.setPrice(new BigDecimal("0"));
        card18.setStock(0);
        card18.setStatus(1);
        card18.setDescription("NBA球星卡，掘金队核心");
        cards.add(card18);

        // ===== 漫威分类 (6种) =====
        Card card19 = new Card();
        card19.setUserId(null);
        card19.setName("漫威 - 钢铁侠");
        card19.setCategory("marvel");
        card19.setPrice(new BigDecimal("0"));
        card19.setStock(0);
        card19.setStatus(1);
        card19.setDescription("漫威超级英雄卡牌");
        cards.add(card19);

        Card card20 = new Card();
        card20.setUserId(null);
        card20.setName("漫威 - 蜘蛛侠");
        card20.setCategory("marvel");
        card20.setPrice(new BigDecimal("0"));
        card20.setStock(0);
        card20.setStatus(1);
        card20.setDescription("漫威超级英雄卡牌，拥有蜘蛛感应");
        cards.add(card20);

        Card card21 = new Card();
        card21.setUserId(null);
        card21.setName("漫威 - 美国队长");
        card21.setCategory("marvel");
        card21.setPrice(new BigDecimal("0"));
        card21.setStock(0);
        card21.setStatus(1);
        card21.setDescription("漫威超级英雄卡牌，正义的象征");
        cards.add(card21);

        Card card22 = new Card();
        card22.setUserId(null);
        card22.setName("漫威 - 雷神托尔");
        card22.setCategory("marvel");
        card22.setPrice(new BigDecimal("0"));
        card22.setStock(0);
        card22.setStatus(1);
        card22.setDescription("漫威超级英雄卡牌，阿斯加德王子");
        cards.add(card22);

        Card card23 = new Card();
        card23.setUserId(null);
        card23.setName("漫威 - 绿巨人");
        card23.setCategory("marvel");
        card23.setPrice(new BigDecimal("0"));
        card23.setStock(0);
        card23.setStatus(1);
        card23.setDescription("漫威超级英雄卡牌，拥有无敌力量");
        cards.add(card23);

        Card card24 = new Card();
        card24.setUserId(null);
        card24.setName("漫威 - 黑寡妇");
        card24.setCategory("marvel");
        card24.setPrice(new BigDecimal("0"));
        card24.setStock(0);
        card24.setStatus(1);
        card24.setDescription("漫威超级英雄卡牌，神盾局特工");
        cards.add(card24);

        // ===== DC分类 (6种) =====
        Card card25 = new Card();
        card25.setUserId(null);
        card25.setName("DC - 蝙蝠侠");
        card25.setCategory("dc");
        card25.setPrice(new BigDecimal("0"));
        card25.setStock(0);
        card25.setStatus(1);
        card25.setDescription("DC超级英雄卡牌，哥谭市的守护者");
        cards.add(card25);

        Card card26 = new Card();
        card26.setUserId(null);
        card26.setName("DC - 超人");
        card26.setCategory("dc");
        card26.setPrice(new BigDecimal("0"));
        card26.setStock(0);
        card26.setStatus(1);
        card26.setDescription("DC超级英雄卡牌，来自氪星的英雄");
        cards.add(card26);

        Card card27 = new Card();
        card27.setUserId(null);
        card27.setName("DC - 神奇女侠");
        card27.setCategory("dc");
        card27.setPrice(new BigDecimal("0"));
        card27.setStock(0);
        card27.setStatus(1);
        card27.setDescription("DC超级英雄卡牌，亚马逊公主");
        cards.add(card27);

        Card card28 = new Card();
        card28.setUserId(null);
        card28.setName("DC - 闪电侠");
        card28.setCategory("dc");
        card28.setPrice(new BigDecimal("0"));
        card28.setStock(0);
        card28.setStatus(1);
        card28.setDescription("DC超级英雄卡牌，拥有超级速度");
        cards.add(card28);

        Card card29 = new Card();
        card29.setUserId(null);
        card29.setName("DC - 绿灯侠");
        card29.setCategory("dc");
        card29.setPrice(new BigDecimal("0"));
        card29.setStock(0);
        card29.setStatus(1);
        card29.setDescription("DC超级英雄卡牌，拥有能量戒指");
        cards.add(card29);

        Card card30 = new Card();
        card30.setUserId(null);
        card30.setName("DC - 海王");
        card30.setCategory("dc");
        card30.setPrice(new BigDecimal("0"));
        card30.setStock(0);
        card30.setStatus(1);
        card30.setDescription("DC超级英雄卡牌，亚特兰蒂斯之王");
        cards.add(card30);

        for (Card card : cards) {
            cardService.save(card);
            System.out.println("Saved card template: id=" + card.getId() + ", name=" + card.getName());
        }

        System.out.println("初始化卡牌数据完成（商品模板），共" + cards.size() + "种卡牌");
    }

    private void initOrders() {
        // 强制清除现有订单数据（不初始化订单）
        try {
            jdbcTemplate.execute("DELETE FROM payment");
            jdbcTemplate.execute("ALTER TABLE payment AUTO_INCREMENT = 1");
            jdbcTemplate.execute("DELETE FROM `order`");
            jdbcTemplate.execute("ALTER TABLE `order` AUTO_INCREMENT = 1");
            System.out.println("已清空支付表和订单表并重置自增ID（不初始化订单数据）");
        } catch (Exception e) {
            System.err.println("清空订单表失败: " + e.getMessage());
            return;
        }
    }
}
