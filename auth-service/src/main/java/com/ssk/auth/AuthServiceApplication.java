package com.ssk.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import com.ssk.auth.config.TenantInviteProperties;
import com.ssk.security.LocalKeyManager;

@SpringBootApplication
@ComponentScan(basePackages = {"com.ssk.auth", "com.ssk.config"})
@EnableConfigurationProperties(TenantInviteProperties.class)
public class AuthServiceApplication {
    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println("    SSK IDENTITY & AUTH ENGINE (PORT 8081) STARTING... ");
        System.out.println("=====================================================");
        SpringApplication.run(AuthServiceApplication.class, args);
        
        
    }
    
    @Bean
    public LocalKeyManager localKeyManager() {
        return new LocalKeyManager();
    }
}
