package com.dtp.starter.core;

import lombok.Getter;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 核心动态线程池类
 */
public class DynamicThreadPool {
    private final ThreadPoolExecutor executor;
    @Getter
    private final String name;
    //累计提交数：只增不减，记录历史总共提交了多少任务
    private final AtomicLong taskCount = new AtomicLong(0);
    private final AtomicLong totalExecuteTime = new AtomicLong(0);

    public DynamicThreadPool(String name, int corePoolSize, int maximumPoolSize, int queueCapacity) {
        this.name = name;
        this.executor = new ThreadPoolExecutor(
                corePoolSize,//核心线程数，池中保持的最小线程数
                maximumPoolSize,//最大线程数，池中允许的最大线程数
                60L,//空闲线程存活时间，非核心线程空闲后存活时长
                TimeUnit.SECONDS,//keepAliveTime 的时间单位（TimeUnit）
                new LinkedBlockingQueue<>(queueCapacity),//任务队列，用于存放待执行的任务
                new ThreadPoolExecutor.CallerRunsPolicy()//拒绝策略
        );
    }


    /**
     * 动态线程池执行任务方法
     *
     * @param task 任务
     */
    public void execute(Runnable task) {
        //安全自增任务数量
        taskCount.incrementAndGet();
        long start = System.currentTimeMillis();
        //执行任务
        try {
            executor.execute(task);
        } finally {
            totalExecuteTime.addAndGet(System.currentTimeMillis() - start);
        }


    }

    /**
     * 动态线程池提交任务方法
     *
     * @param task 任务
     * @param <T>  范形
     * @return 带返回值的Future
     */
    public <T> Future<T> submit(Callable<T> task) {
        taskCount.incrementAndGet();
        return executor.submit(task);
    }

    /**
     * 核心线程数setter
     *
     * @param corePoolSize 核心线程数
     */
    public void setCorePoolSize(int corePoolSize) {
        executor.setCorePoolSize(corePoolSize);
    }

    /**
     * 最大线程数setter
     *
     * @param maximumPoolSize 最大线程数
     */
    public void setMaximumPoolSize(int maximumPoolSize) {
        executor.setMaximumPoolSize(maximumPoolSize);
    }


    /**
     * 核心线程数getter
     *
     * @return 核心线程数
     */
    public int getCorePoolSize() {
        return executor.getCorePoolSize();
    }

    /**
     * 最大线程数getter
     *
     * @return 最大线程数
     */
    public int getMaximumPoolSize() {
        return executor.getMaximumPoolSize();
    }


    /**
     * 获取活跃线程数（正在执行任务的线程）
     *
     * @return 活跃线程数
     */
    public int getActiveCount() {
        return executor.getActiveCount();
    }

    /**
     * 当前任务队列大小
     *
     * @return 当前任务队列大小
     */
    public int getQueueSize() {
        return executor.getQueue().size();
    }

    /**
     * 剩余任务队列容量
     *
     * @return 任务队列剩余容量
     */
    public int getQueueCapacity() {
        return executor.getQueue().remainingCapacity();
    }

    /**
     * 获取任务总数量
     *
     * @return 任务总数量
     */
    public long getTaskCount() {
        return taskCount.get();
    }

    public String getName() {
        return name;
    }

    /**
     * 打印状态信息
     *
     * @return 状态信息
     */
    public String getStats() {
        return String.format(
                "[%s] 核心:%d/%d, 活跃:%d, 队列:%d/%d, 总任务:%d",
                name,
                executor.getCorePoolSize(),
                executor.getMaximumPoolSize(),
                executor.getActiveCount(),
                executor.getQueue().size(),
                executor.getQueue().remainingCapacity(),
                taskCount.get()
        );
    }

    /**
     * - 停止接收新任务
     * - 已提交的任务继续执行完毕
     * - 阻塞的任务会继续执行
     */
    public void shutdown() {
        executor.shutdown();
    }

    /**
     * 暴力关闭
     */
    public void shutdownNow() {
        executor.shutdownNow();
    }

    /**
     * 等待任务完成或者超市
     * @param time 等待时间
     * @param unit 时间单位
     * @return 完成true 超市false
     * @throws InterruptedException 中断异常
     */
    public boolean awaitTermination(long time ,TimeUnit unit) throws InterruptedException {
       return executor.awaitTermination(time,unit);
    }

}
