package com.dtp.starter.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 线程池注册管理器，用于管理和存储多个线程池
 */
public class ThreadPoolRegistry {
    private final Map<String, DynamicThreadPool> pools = new ConcurrentHashMap<>();

    /**
     * 动态线程池注册函数
     *
     * @param name            动态线程池名称
     * @param corePoolSize    核心线程数
     * @param maximumPoolSize 最大线程数
     * @param queueCapacity   任务队列容量
     * @return 动态线程池
     */
    public DynamicThreadPool register(String name, int corePoolSize, int maximumPoolSize, int queueCapacity) {
        DynamicThreadPool pool = new DynamicThreadPool(name, corePoolSize, maximumPoolSize, queueCapacity);
        pools.put(name, pool);
        return pool;
    }

    /**
     * 通过名称获取动态线程池
     *
     * @param name 动态线程池名称
     * @return 动态线程池
     */
    public DynamicThreadPool get(String name) {
        return pools.get(name);
    }

    public DynamicThreadPool remove(String name) {
        return pools.remove(name);
    }

    /**
     * 获取所有的线程池
     *
     * @return 包含所有动态线程池的一个Map
     */
    public Map<String, DynamicThreadPool> getAll() {
        return pools;
    }

    /**
     * 停止所有动态线程池中的任务
     */
    public void shutdownAll() {
        pools.values().forEach(DynamicThreadPool::shutdown);
        pools.clear();
    }

    /**
     * 平滑关闭线程池
     */
    public void shutdownOne(DynamicThreadPool pool){
        String name=pool.getName();
        pool.shutdown();
        pools.remove(name);
    }

    /**
     * 立即关闭线程池
     */
    public void shutdownNowOne(DynamicThreadPool pool){
        String name=pool.getName();
        pool.shutdownNow();
        pools.remove(name);
    }


}

