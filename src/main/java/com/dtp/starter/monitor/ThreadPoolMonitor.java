package com.dtp.starter.monitor;

import com.dtp.starter.core.DynamicThreadPool;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 线程池监控器
 * 用于监控线程池的负载、拒绝次数等指标
 */
public class ThreadPoolMonitor {

    /** 被监控的线程池 */
    private final DynamicThreadPool pool;

    /** 任务拒绝计数器 */
    private final AtomicLong rejectCount = new AtomicLong(0);

    /** 记录开始时间 */
    private final long startTime = System.currentTimeMillis();

    public ThreadPoolMonitor(DynamicThreadPool pool) {
        this.pool = pool;
    }

    public void recordReject() {
        rejectCount.incrementAndGet();
    }

    /**
     * 计算线程池负载因子
     * 负载因子 = 活跃线程数 / 最大线程数
     */
    public double getLoadFactor() {
        int max = pool.getMaximumPoolSize();
        if (max == 0) return 0;
        return (double) pool.getActiveCount() / max;
    }

    /**
     * 判断线程池是否过载
     * 当负载因子超过80%时认为过载
     */
    public boolean isOverloaded() {
        return getLoadFactor() > 0.8;
    }

    /**
     * 获取监控数据（Map格式，方便JSON返回）
     */
    public java.util.Map<String, Object> getMetrics() {
        java.util.Map<String, Object> metrics = new java.util.HashMap<>();
        metrics.put("name", pool.getName());
        metrics.put("corePoolSize", pool.getCorePoolSize());
        metrics.put("maximumPoolSize", pool.getMaximumPoolSize());
        metrics.put("activeCount", pool.getActiveCount());
        metrics.put("queueSize", pool.getQueueSize());
        metrics.put("queueCapacity", pool.getQueueCapacity());
        metrics.put("queueUsage", pool.getQueueCapacity() > 0
            ? (double) pool.getQueueSize() / pool.getQueueCapacity() * 100 : 0);
        metrics.put("taskCount", pool.getTaskCount());
        metrics.put("rejectCount", rejectCount.get());
        metrics.put("loadFactor", getLoadFactor() * 100);
        metrics.put("loadLevel", getLoadLevel());
        metrics.put("isOverloaded", isOverloaded());
        metrics.put("uptime", System.currentTimeMillis() - startTime);
        return metrics;
    }

    /**
     * 获取负载等级：LOW, MEDIUM, HIGH, CRITICAL
     */
    private String getLoadLevel() {
        double load = getLoadFactor();
        if (load < 0.5) return "LOW";
        if (load < 0.7) return "MEDIUM";
        if (load < 0.9) return "HIGH";
        return "CRITICAL";
    }

    public String getReport() {
        long uptime = System.currentTimeMillis() - startTime;
        int queueTotal = pool.getQueueSize() + pool.getQueueCapacity();

        return String.format(
            "=== [%s] 监控报告 ===\n" +
            "运行时间: %ds\n" +
            "核心线程: %d, 最大线程: %d\n" +
            "活跃线程: %d (负载: %.1f%%)\n" +
            "队列状态: %d/%d\n" +
            "总任务数: %d\n" +
            "拒绝次数: %d\n" +
            "状态: %s\n",
            pool.getName(),
            uptime / 1000,
            pool.getCorePoolSize(),
            pool.getMaximumPoolSize(),
            pool.getActiveCount(),
            getLoadFactor() * 100,
            pool.getQueueSize(),
            queueTotal,
            pool.getTaskCount(),
            rejectCount.get(),
            isOverloaded() ? "⚠️ 过载" : "✓ 正常"
        );
    }
}
