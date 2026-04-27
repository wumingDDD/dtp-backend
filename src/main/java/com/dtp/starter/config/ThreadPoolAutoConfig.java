package com.dtp.starter.config;

import com.dtp.starter.core.ThreadPoolRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 动态线程池配置类，能让注册管理器被spring管理
 */
@Configuration
@ComponentScan("com.dtp.starter")
public class ThreadPoolAutoConfig {
    @Bean
    public ThreadPoolRegistry threadPoolRegistry(){
        return new ThreadPoolRegistry();
    }
}
