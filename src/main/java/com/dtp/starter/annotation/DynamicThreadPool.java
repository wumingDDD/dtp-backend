package com.dtp.starter.annotation;

import java.lang.annotation.*;

/**
 * 动态线程池注解
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD,ElementType.TYPE})
@Documented
public @interface DynamicThreadPool {
    String name() default "default";
    int corePoolSize() default 10;
    int maximumPoolSize() default 20;
    int queueCapacity() default 100;
}
