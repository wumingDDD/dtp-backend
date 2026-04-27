package com.dtp.starter.config;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;
import com.dtp.starter.common.ThreadPoolParameter;
import com.dtp.starter.core.DynamicThreadPool;
import com.dtp.starter.core.ThreadPoolRegistry;
import com.dtp.exeception.DtpException;
import com.dtp.exeception.ErrorCodeEnum;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Properties;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Nacos配置监听器
 * 监听Nacos配置参数，动态更新线程池参数
 */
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

    //    @PostConstruct
    @EventListener(ContextRefreshedEvent.class)
    public void init() throws NacosException {
        Properties properties = new Properties();
        properties.put("serverAddr", nacosAddr);

        ConfigService configService = NacosFactory.createConfigService(properties);
        //首次加载配置
        log.info("首次加载nacos配置");
        String config = configService.getConfig(dataId, group, timeout);
        if (config != null && !config.isEmpty()) {
            //更新线程池配置
            updateThreadPool(config);
        }

        //添加监听器，配置变化是自动更新
        configService.addListener(dataId, group, new Listener() {
            @Override
            public Executor getExecutor() {
                return null;
            }

            @Override
            public void receiveConfigInfo(String s) {
                log.info("配置变更，开始更新");
                //配置变更时，更新
                updateThreadPool(s);
            }
        });
        log.info("naco配置监听已经启动");
    }

    /**
     * 解析 JSON 配置并更新线程池
     * 配置格式：
     * {
     * "orderPool": {
     * "corePoolSize": 10,
     * "maximumPoolSize": 20,
     * "queueCapacity": 100
     * },
     * "paymentPool": {
     * "corePoolSize": 8,
     * "maximumPoolSize": 15,
     * "queueCapacity": 80
     * }
     * }
     */
    private void updateThreadPool(String config) {
        log.info("收到更新通知：{}", config);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(config);
            registry.getAll().forEach((name, pool) -> {
                JsonNode poolConfig = root.get(name);
                if (poolConfig != null) {
                    //更新核心线程数(如果存在）
                    if (poolConfig.has(ThreadPoolParameter.CORE_POOL_SIZE.getParameter())) {
                        int corePoolSize = poolConfig.get(ThreadPoolParameter.CORE_POOL_SIZE.getParameter()).asInt();
                        if (corePoolSize != pool.getCorePoolSize() && corePoolSize <= pool.getMaximumPoolSize()) {
                            log.info("更新核心线程数corePollSize:{}", corePoolSize);
                            pool.setCorePoolSize(corePoolSize);
                        }

                    }
                    //更新最大线程数(如果存在）
                    if (poolConfig.has(ThreadPoolParameter.MAXIMUM_POOL_SIZE.getParameter())) {
                        int maximumPoolSize = poolConfig.get(ThreadPoolParameter.MAXIMUM_POOL_SIZE.getParameter()).asInt();
                        if (maximumPoolSize >= pool.getCorePoolSize() && maximumPoolSize != pool.getMaximumPoolSize()) {
                            log.info("更新最大线程数corePollSize:{}", maximumPoolSize);
                            pool.setMaximumPoolSize(maximumPoolSize);
                        }

                    }

                    //更新任务队列最大容量(如果存在）
                    int queueSize = pool.getQueueSize();
                    if (poolConfig.has(ThreadPoolParameter.QUEUE_CAPACITY.getParameter())) {
                        int newCapacity = poolConfig.get(ThreadPoolParameter.QUEUE_CAPACITY.getParameter()).asInt();
                        if (newCapacity < queueSize) {
                            log.error("无法更新线程池:{},因为当前任务队列大小:{} > newCapacity:{}", name, queueSize, newCapacity);
                            throw new DtpException(ErrorCodeEnum.PARA_ERROR);
                        } else {
                            log.info("更新任务队列容量");
                            //替换为新的线程池
                            replacePoolSafely(name, pool, newCapacity);
                        }
                    }
                    log.info("线程池 [{}] 已更新: {}", name, pool.getStats());
                }
            });
        } catch (Exception e) {
            log.error("解析配置失败:{}", e.getMessage());
        }
    }


    /**
     * 安全替换动态线程池
     * 步骤：
     * 1. 旧池不再接收新任务（已有任务继续执行）
     * 2. 等待队列任务 + 执行中任务都完成
     * 3. 创建新池
     * 4. 替换
     *
     * @param name        线程池名称
     * @param oldPool     旧的线程池
     * @param newCapacity 新任务队列容量
     */
    public void replacePoolSafely(String name, DynamicThreadPool oldPool, int newCapacity) {
        int corePoolSize = oldPool.getCorePoolSize();
        int maximumPoolSize = oldPool.getMaximumPoolSize();
        log.info("等待 {} 线程池结束任务...", name);
        registry.shutdownOne(oldPool);
        try {
            // 等待任务完成，最多60秒
            long time = 60;
            log.info("等待 {} 线程池任务完成，最多{}秒", name, time);
            if (!oldPool.awaitTermination(time, TimeUnit.SECONDS)) {
                log.info("等待时间结束线程池{},任务仍未完成，准备强制关闭", name);
                registry.shutdownNowOne(oldPool);
            }
        } catch (InterruptedException e) {
            log.error("等待线程池{}任务结束出现异常，准备强制关闭", name);
            registry.shutdownNowOne(oldPool);
            log.error("线程池{}任务结束出现异常，强制关闭完成", name);
            Thread.currentThread().interrupt();//恢复中断状态
        }
        // 此时旧池已关闭，创建新池替换
        log.info("旧线程池{}所有任务结束,准备创建新的线程池", name);
        registry.register(name, corePoolSize, maximumPoolSize, newCapacity);
        log.info("创建新的线程池{}成功", name);
    }
}
