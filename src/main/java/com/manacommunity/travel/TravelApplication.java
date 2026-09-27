package com.manacommunity.travel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {
    "com.manacommunity.travel",
    "com.manacommunity.common"
})
@EntityScan(basePackages = {
    "com.manacommunity.travel.model",
    "com.manacommunity.common.model",
    "com.manacommunity.common.user.model"
})
@EnableJpaRepositories(basePackages = {
    "com.manacommunity.travel.repository",
    "com.manacommunity.common.repository",
    "com.manacommunity.common.user.repository"
})
public class TravelApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelApplication.class, args);
    }
}
