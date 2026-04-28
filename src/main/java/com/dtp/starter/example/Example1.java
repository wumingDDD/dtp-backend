package com.dtp.starter.example;

import com.dtp.starter.annotation.DynamicThreadPool;
import lombok.Setter;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 通过注解方式使用动态线程池
 */
@Setter
@Component
public class Example1 {

    @DynamicThreadPool(name = "orderPool", corePoolSize = 5, maximumPoolSize = 10, queueCapacity = 50)
    private com.dtp.starter.core.DynamicThreadPool orderPool;

    @DynamicThreadPool(name = "paymentPool", corePoolSize = 8, maximumPoolSize = 15, queueCapacity = 80)
    private com.dtp.starter.core.DynamicThreadPool paymentPool;


    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== 注解方式使用动态线程池 ===\n");
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext("com.dtp.starter");
        Example1 bean = context.getBean(Example1.class);
        bean.run();
        context.close();
    }

    public void run() throws InterruptedException {
        int count = 10000;
        for (int i = 0; i < count; i++) {
            int taskId = i;
            orderPool.execute(() -> {
                try {
                    Thread.sleep(1000);
                    System.out.println(LocalDate.now() + ":" + Thread.currentThread().getName() + "开始执行任务：" + taskId);
                    System.out.println(LocalDate.now() + ":" + Thread.currentThread().getName() + "执行任务中...：" + taskId);
                    System.out.println(LocalDate.now() + ":" + Thread.currentThread().getName() + "任务执行完：" + taskId);

                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        for (int i = 0; i < count; i++) {
            int taskId = i;
            Thread.sleep(1000);
            paymentPool.execute(() -> {
                try {
                    Thread.sleep(1000);
                    System.out.println(LocalDate.now() + ":" + Thread.currentThread().getName() + "开始执行任务：" + taskId);
                    System.out.println(LocalDate.now() + ":" + Thread.currentThread().getName() + "执行任务中...：" + taskId);
                    System.out.println(LocalDate.now() + ":" + Thread.currentThread().getName() + "任务执行完：" + taskId);

                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        System.out.println("\n" + orderPool.getStats());
        System.out.println(paymentPool.getStats());
        System.out.println("\n=== 动态调整线程池 ===\n");
        orderPool.setCorePoolSize(8);
        System.out.println("调整后: " + orderPool.getStats());
    }

}
