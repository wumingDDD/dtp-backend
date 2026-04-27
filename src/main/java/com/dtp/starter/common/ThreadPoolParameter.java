package com.dtp.starter.common;

import lombok.Getter;

@Getter
public enum ThreadPoolParameter {
    /**
     * 核心线程数
     */
    CORE_POOL_SIZE("corePoolSize"),
    /**
     * 最大线程数
     */
    MAXIMUM_POOL_SIZE("maximumPoolSize"),
    /**
     * 任务队列容量
     */
    QUEUE_CAPACITY("queueCapacity");


    private final String parameter;

    private ThreadPoolParameter(String parameter) {
        this.parameter = parameter;
    }

}
