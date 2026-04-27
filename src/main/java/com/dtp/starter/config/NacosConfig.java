package com.dtp.starter.config;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;
import com.dtp.starter.core.DynamicThreadPool;
import com.dtp.starter.core.ThreadPoolRegistry;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Properties;
import java.util.concurrent.Executor;

@Component
public class NacosConfig {

    @Value("${nacos.server-addr}")
    private String nacosAddr;

    @Value("${nacos.data-id}")
    private String dataId;

    @Value("${nacos.group}")
    private String group;

    @Value("${nacos.timeout}")
    private Long timeout;

    @Autowired
    private ThreadPoolRegistry registry;

    @EventListener(ContextRefreshedEvent.class)
    public void init() throws NacosException {
        System.out.println("========== Nacos 配置监听启动 ==========");
        System.out.println("服务器地址: " + nacosAddr);
        System.out.println("配置 DataId: " + dataId);
        System.out.println("配置 Group: " + group);

        Properties properties = new Properties();
        properties.put("serverAddr", nacosAddr);

        ConfigService configService = NacosFactory.createConfigService(properties);

        // 首次加载配置
        String config = configService.getConfig(dataId, group, timeout);
        if (config != null && !config.isEmpty()) {
            System.out.println("========== 首次加载 Nacos 配置 ==========");
            updateThreadPool(config);
        } else {
            System.out.println("Nacos 首次配置为空，使用代码中的默认值");
        }

        // 添加监听器，配置变化时自动更新
        configService.addListener(dataId, group, new Listener() {
            @Override
            public Executor getExecutor() {
                return null;
            }

            @Override
            public void receiveConfigInfo(String configInfo) {
                System.out.println("========== 收到 Nacos 配置变更 ==========");
                updateThreadPool(configInfo);
            }
        });

        System.out.println("========== Nacos 配置监听已启动 ==========");
    }

    private void updateThreadPool(String config) {
        System.out.println("解析配置: " + config);
        try {
            JsonNode root = new ObjectMapper().readTree(config);
            registry.getAll().forEach((name, pool) -> {
                JsonNode poolConfig = root.get(name);
                if (poolConfig != null) {
                    System.out.println("开始更新线程池 [" + name + "]: " + pool.getStats());

                    int newCore = pool.getCorePoolSize();
                    int newMax = pool.getMaximumPoolSize();

                    if (poolConfig.has("corePoolSize")) {
                        newCore = poolConfig.get("corePoolSize").asInt();
                    }
                    if (poolConfig.has("maximumPoolSize")) {
                        newMax = poolConfig.get("maximumPoolSize").asInt();
                    }

                    // 校验：core <= max
                    if (newCore <= newMax) {
                        pool.setMaximumPoolSize(newMax);
                        pool.setCorePoolSize(newCore);
                        System.out.println("线程池 [" + name + "] 更新后: " + pool.getStats());
                    } else {
                        System.out.println("  -> 配置不合理: core(" + newCore + ") > max(" + newMax + ")，跳过");
                    }
                } else {
                    System.out.println("Nacos 配置中未找到线程池 [" + name + "]，跳过");
                }
            });
        } catch (Exception e) {
            System.err.println("解析配置失败: " + e.getMessage());
        }
    }
}
