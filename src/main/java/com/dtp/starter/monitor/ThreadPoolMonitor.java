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

    /** 记录开始时间，用于计算运行时长 */
    private final long startTime = System.currentTimeMillis();

    /**
     * 构造方法，传入被监控的线程池
     */
    public ThreadPoolMonitor(DynamicThreadPool pool) {
        this.pool = pool;
    }

    /**
     * 记录一次任务被拒绝
     * 当线程池队列满且线程数达到最大值时，会触发拒绝
     */
    public void recordReject() {
        rejectCount.incrementAndGet();
    }

    /**
     * 计算线程池负载因子
     * 负载因子 = 活跃线程数 / 最大线程数
     * 越接近1表示线程池越繁忙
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
     * 生成监控报告
     * 包含线程池的各项指标和状态
     */
    public String getReport() {
        // 计算运行时长（秒）
        long uptime = System.currentTimeMillis() - startTime;

        // 计算队列总容量
        int queueTotal = pool.getQueueSize() + pool.getQueueCapacity();

        // 格式化输出报告
        return String.format(
                "=== [%s] 监控报告 ===\n" +
                        "运行时间: %ds\n" +
                        "核心线程: %d, 最大线程: %d\n" +
                        "活跃线程: %d (负载: %.1f%%)\n" +
                        "队列状态: %d/%d\n" +
                        "总任务数: %d\n" +
                        "拒绝次数: %d\n" +
                        "状态: %s\n",
                // 从线程池状态字符串中提取名称
                pool.getStats().split("\\[")[1].split("]")[0],
                // 运行时间（秒）
                uptime / 1000,
                // 核心线程数
                pool.getCorePoolSize(),
                // 最大线程数
                pool.getMaximumPoolSize(),
                // 当前活跃线程数
                pool.getActiveCount(),
                // 负载百分比
                getLoadFactor() * 100,
                // 当前队列任务数 / 队列总容量
                pool.getQueueSize(),
                queueTotal,
                // 已执行的任务总数
                pool.getTaskCount(),
                // 被拒绝的任务数
                rejectCount.get(),
                // 根据负载判断状态：过载或正常
                isOverloaded() ? "⚠️ 过载" : "✓ 正常"
        );
    }
}
