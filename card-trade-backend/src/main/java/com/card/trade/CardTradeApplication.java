package com.card.trade;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.card.trade.mapper")
public class CardTradeApplication {
    public static void main(String[] args) {
        SpringApplication.run(CardTradeApplication.class, args);
    }
}