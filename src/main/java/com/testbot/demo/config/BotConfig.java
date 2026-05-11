package com.testbot.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "telegram.bot")
@Data
public class BotConfig {

    private String username;
    private String token;

}
