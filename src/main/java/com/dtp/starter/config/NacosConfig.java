package com.dtp.starter.config;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;
import com.dtp.starter.common.SystemConstants;
import com.dtp.starter.core.ThreadPoolRegistry;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Properties;
import java.util.concurrent.Executor;

@Component
@Slf4j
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
        log.info("========== Nacos 配置监听启动 ==========");
        log.info("服务器地址: {}" , nacosAddr);
        log.info("配置 DataId: {}" , dataId);
        log.info("配置 Group: {}" , group);

        Properties properties = new Properties();
        properties.put("serverAddr", nacosAddr);

        ConfigService configService = NacosFactory.createConfigService(properties);

        // 首次加载配置
        String config = configService.getConfig(dataId, group, timeout);
        if (config != null && !config.isEmpty()) {
            log.info("========== 首次加载 Nacos 配置 ==========");
            updateThreadPool(config);
        } else {
            log.info("Nacos 首次配置为空，使用代码中的默认值");
        }

        // 添加监听器，配置变化时自动更新
        configService.addListener(dataId, group, new Listener() {
            @Override
            public Executor getExecutor() {
                return null;
            }

            @Override
            public void receiveConfigInfo(String configInfo) {
                log.info("========== 收到 Nacos 配置变更 ==========");
                updateThreadPool(configInfo);
            }
        });

        log.info("========== Nacos 配置监听已启动 ==========");
    }

    private void updateThreadPool(String config) {
        System.out.println("解析配置: " + config);
        try {
            JsonNode root = new ObjectMapper().readTree(config);
            registry.getAll().forEach((name, pool) -> {
                JsonNode poolConfig = root.get(name);
                if (poolConfig != null) {
                    log.info("开始更新线程池 [{}]: {}" ,name, pool.getStats());

                    int newCore = pool.getCorePoolSize();
                    int newMax = pool.getMaximumPoolSize();

                    if (poolConfig.has(SystemConstants.CORE_POOL_SIZE)) {
                        newCore = poolConfig.get(SystemConstants.CORE_POOL_SIZE).asInt();
                    }
                    if (poolConfig.has(SystemConstants.MAXIMUM_POOL_SIZE)) {
                        newMax = poolConfig.get(SystemConstants.MAXIMUM_POOL_SIZE).asInt();
                    }

                    // 校验：core <= max
                    if (newCore <= newMax) {
                        pool.setMaximumPoolSize(newMax);
                        pool.setCorePoolSize(newCore);
                        log.info("线程池 [{}] 更新后: {}" ,name, pool.getStats());
                    } else {
                        log.debug("  -> 配置不合理: core({}) > max({})，跳过",newCore,newMax);
                    }
                } else {
                    log.debug("Nacos 配置中未找到线程池 [{}]，跳过",name);
                }
            });
        } catch (Exception e) {
            log.error("解析配置失败: {}" ,e.getMessage());
        }
    }
}
