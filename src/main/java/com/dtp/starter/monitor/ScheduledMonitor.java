package com.dtp.starter.monitor;

import com.dtp.starter.core.DynamicThreadPool;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 定时监控器
 * 定期输出线程池状态到控制台
 */
@Slf4j
public class ScheduledMonitor {
    /**
     * 监控任务执行器
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    /**
     * 线程池监控器
     */
    private final ThreadPoolMonitor monitor;

    /**
     * 监控间隔（秒）
     */
    private final int interval;

    /**
     * 构造方法
     *
     * @param pool            要监控的线程池
     * @param intervalSeconds 监控间隔（秒）
     */
    public ScheduledMonitor(DynamicThreadPool pool, int intervalSeconds) {
        this.monitor = new ThreadPoolMonitor(pool);
        this.interval = intervalSeconds;
    }

    /**
     * 启动定时监控
     * 按照指定的间隔定期输出线程池状态
     */
    public void start() {
        //创建定时任务，每隔一段时间执行一次监控输出
        scheduler.scheduleAtFixedRate(() -> {
            System.out.println(monitor.getReport());
            System.out.println("---");
        }, 0, interval, TimeUnit.SECONDS);
    }

    /**
     * 停止监控
     */
    public void stop(){
        scheduler.shutdown();
    }

}
