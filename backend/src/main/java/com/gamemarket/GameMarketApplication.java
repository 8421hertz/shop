package com.gamemarket;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 游戏道具交易平台启动类
 */
@SpringBootApplication
@MapperScan("com.gamemarket.mapper")
public class GameMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(GameMarketApplication.class, args);
        System.out.println("===========================================");
        System.out.println("   游戏道具交易平台启动成功！");
        System.out.println("   API文档: http://localhost:8080/api");
        System.out.println("===========================================");
    }
}

