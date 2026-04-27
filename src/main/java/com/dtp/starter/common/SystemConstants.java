package com.dtp.starter.common;

import lombok.Data;

@Data
// 1. 使用 final 防止被继承
public final class SystemConstants {

    // 2. 私有构造函数，防止外部实例化
    private SystemConstants() {
        throw new AssertionError("不允许实例化常量类");
    }
    public static final String CORE_POOL_SIZE = "corePoolSize";
    public static final String MAXIMUM_POOL_SIZE ="maximumPoolSize";
    public static final String CAPACITY_SIZE ="capacitySize";

}
