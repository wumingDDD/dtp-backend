package com.dtp.starter.annotation;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD,ElementType.TYPE})
@Documented
public @interface DynamicThreadPool {
    String name() default "default";
    int corePoolSize() default 10;
    int maximumPoolSize() default 20;
    int queueCapacity() default 100;
}
