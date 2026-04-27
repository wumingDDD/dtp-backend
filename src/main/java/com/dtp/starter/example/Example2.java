package com.dtp.starter.example;

import com.dtp.starter.annotation.DynamicThreadPool;
import com.dtp.starter.monitor.ScheduledMonitor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class Example2 {
    @DynamicThreadPool(name = "orderPool",corePoolSize = 5,maximumPoolSize = 10,queueCapacity = 20)
    private com.dtp.starter.core.DynamicThreadPool orderPool;


    public static void main(String[] args) throws InterruptedException {
        System.out.println("测试监控功能");
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext("com.dtp.starter");
        Example2 bean = context.getBean(Example2.class);
        bean.run();
    }

    public void run() throws InterruptedException {
        //创建定时任务监控器，每2s输出一次报告
        ScheduledMonitor monitor = new ScheduledMonitor(orderPool,2);
        monitor.start();

        //提交任务
        for(int i=0;i<20;i++){
            int taskId=i;
            orderPool.execute(()->{
                System.out.println(LocalDate.now() + ":" + Thread.currentThread().getName() + " 执行任务：" + taskId);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            });
        }

        //运行10秒后停止监控
        Thread.sleep(10000);
        monitor.stop();

        System.out.println("\n=== 最终状态 ===");
        System.out.println(orderPool.getStats());
    }

}
