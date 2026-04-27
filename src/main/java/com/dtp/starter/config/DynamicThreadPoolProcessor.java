package com.dtp.starter.config;

import com.dtp.starter.annotation.DynamicThreadPool;
import com.dtp.starter.core.ThreadPoolRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Map;


/**
 * 动态线程池注解处理器
 */
@Component
public class DynamicThreadPoolProcessor {
    @Autowired
    private ApplicationContext context;
    @Autowired
    private ThreadPoolRegistry registry;

    @EventListener(ContextRefreshedEvent.class)
    public void process() {
        //扫描所有的bean
        Map<String, Object> beans = context.getBeansWithAnnotation(Component.class);
        for (Map.Entry<String,Object> entry : beans.entrySet()) {
            //通过名称获取bean
            Object bean = entry.getValue();
            //获取bean的反射
            Class<?> clazz = bean.getClass();
            //获取所有字段，判断是否有@DynamicThreadPool注解
            for (Field field : clazz.getDeclaredFields()) {
                if (field.isAnnotationPresent(DynamicThreadPool.class)) {
                    DynamicThreadPool annotation = field.getAnnotation(DynamicThreadPool.class);




                    com.dtp.starter.core.DynamicThreadPool pool = registry.register(
                            annotation.name(),
                            annotation.corePoolSize(),
                            annotation.maximumPoolSize(),
                            annotation.queueCapacity()
                    );
                    //允许访问 private/protected 字段，跳过 Java 访问权限检查。
                    field.setAccessible(true);
                    try{
                        //将bean的field字段的值设置为pool
                        field.set(bean,pool);
                    }catch (IllegalAccessException e){
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }
}
