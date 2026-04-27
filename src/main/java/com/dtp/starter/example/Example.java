package com.dtp.starter.example;

import com.dtp.starter.core.DynamicThreadPool;
import com.dtp.starter.core.ThreadPoolRegistry;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * 演示是例，直接使用动态线程池
 */
public class Example {


    public static void main(String[] args) throws InterruptedException {
        //根据类路径扫描所有配置类
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext("com.dtp.starter.config");
        //获取到容器中线程池注册器
        ThreadPoolRegistry registry = context.getBean(ThreadPoolRegistry.class);
        //创建一个动态线程池
        DynamicThreadPool pool = registry.register("orderPool", 10, 20, 100);


        for(int i=0;i<5;i++){
            int taskId=i;
            pool.execute(()->{
                System.out.println("任务"+taskId+"开始执行");
                try{

                    Thread.sleep(1000);
                    System.out.println("hello");
                    System.out.println("world");
                }catch (InterruptedException e){
                    e.printStackTrace();
                }
                System.out.println("任务"+taskId+"执行完成");
            });
        }

        System.out.println(pool.getStats());
        pool.setCorePoolSize(15);
        System.out.println("调整为核心线程数为15后："+pool.getStats());

        Thread.sleep(3000);
        registry.shutdownAll();
        context.close();
    }
}
