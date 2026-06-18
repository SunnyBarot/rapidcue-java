package com.rapidcue;

import com.rapidcue.config.AppConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties(AppConfig.class)
public class RapidCueApplication {
    public static void main(String[] args) {
        SpringApplication.run(RapidCueApplication.class, args);
    }
}
