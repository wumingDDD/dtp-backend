package com.dtp.backend.controller;

import com.dtp.starter.core.DynamicThreadPool;
import com.dtp.starter.core.ThreadPoolRegistry;
import com.dtp.starter.monitor.ThreadPoolMonitor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/threadpool")
@Slf4j
public class ThreadPoolController {

    @Autowired
    private ThreadPoolRegistry registry;

    private final Map<String, ThreadPoolMonitor> monitors = new HashMap<>();

    private ThreadPoolMonitor getMonitor(DynamicThreadPool pool) {
        return monitors.computeIfAbsent(pool.getName(), k -> new ThreadPoolMonitor(pool));
    }

    /**
     * 获取所有线程池列表
     */
    @GetMapping("/list")
    public Map<String, Object> listAll() {
        Map<String, Object> result = new HashMap<>();
        Map<String, DynamicThreadPool> pools = registry.getAll();

        List<Map<String, Object>> poolList = new ArrayList<>();
        for (Map.Entry<String, DynamicThreadPool> entry : pools.entrySet()) {
            poolList.add(getPoolInfo(entry.getKey(), entry.getValue()));
        }

        result.put("code", 200);
        result.put("data", poolList);
        result.put("total", poolList.size());
        return result;
    }

    /**
     * 获取单个线程池详情
     */
    @GetMapping("/info/{name}")
    public Map<String, Object> info(@PathVariable String name) {
        Map<String, Object> result = new HashMap<>();
        DynamicThreadPool pool = registry.get(name);

        if (pool == null) {
            result.put("code", 404);
            result.put("message", "线程池不存在: " + name);
            return result;
        }

        result.put("code", 200);
        result.put("data", getPoolInfo(name, pool));
        return result;
    }

    /**
     * 动态更新线程池参数
     */
    @PostMapping("/update/{name}")
    public Map<String, Object> update(
            @PathVariable String name,
            @RequestParam(required = false) Integer corePoolSize,
            @RequestParam(required = false) Integer maximumPoolSize) {

        Map<String, Object> result = new HashMap<>();
        DynamicThreadPool pool = registry.get(name);

        if (pool == null) {
            result.put("code", 404);
            result.put("message", "线程池不存在: " + name);
            return result;
        }

        if (corePoolSize != null) {
            if (corePoolSize > pool.getMaximumPoolSize()) {
                result.put("code", 400);
                result.put("message", "corePoolSize不能大于maximumPoolSize");
                return result;
            }
            pool.setCorePoolSize(corePoolSize);
        }
        if (maximumPoolSize != null) {
            if (maximumPoolSize < pool.getCorePoolSize()) {
                result.put("code", 400);
                result.put("message", "maximumPoolSize不能小于corePoolSize");
                return result;
            }
            pool.setMaximumPoolSize(maximumPoolSize);
        }

        result.put("code", 200);
        result.put("message", "更新成功");
        result.put("data", getPoolInfo(name, pool));
        return result;
    }

    /**
     * 删除线程池
     */
    @DeleteMapping("/delete/{name}")
    public Map<String, Object> delete(@PathVariable String name) {
        Map<String, Object> result = new HashMap<>();
        DynamicThreadPool pool = registry.get(name);

        if (pool == null) {
            result.put("code", 404);
            result.put("message", "线程池不存在: " + name);
            return result;
        }

        pool.shutdown();
        registry.remove(name);

        result.put("code", 200);
        result.put("message", "线程池已关闭: " + name);
        return result;
    }

    /**
     * 获取单个线程池监控指标
     */
    @GetMapping("/monitor/{name}")
    public Map<String, Object> monitor(@PathVariable String name) {
        Map<String, Object> result = new HashMap<>();
        DynamicThreadPool pool = registry.get(name);

        if (pool == null) {
            result.put("code", 404);
            result.put("message", "线程池不存在: " + name);
            return result;
        }

        result.put("code", 200);
        result.put("data", getMonitor(pool).getMetrics());
        return result;
    }

    /**
     * 获取所有线程池监控指标
     */
    @GetMapping("/monitor/all")
    public Map<String, Object> monitorAll() {
        Map<String, Object> result = new HashMap<>();
        Map<String, DynamicThreadPool> pools = registry.getAll();

        List<Map<String, Object>> metricsList = new ArrayList<>();
        for (DynamicThreadPool pool : pools.values()) {
            metricsList.add(getMonitor(pool).getMetrics());
        }

        result.put("code", 200);
        result.put("data", metricsList);
        result.put("total", metricsList.size());
        return result;
    }

    /**
     * 获取线程池健康状态
     */
    @GetMapping("/health/{name}")
    public Map<String, Object> health(@PathVariable String name) {
        Map<String, Object> result = new HashMap<>();
        DynamicThreadPool pool = registry.get(name);

        if (pool == null) {
            result.put("code", 404);
            result.put("message", "线程池不存在: " + name);
            return result;
        }

        ThreadPoolMonitor monitor = getMonitor(pool);
        Map<String, Object> health = new HashMap<>();
        health.put("name", name);
        health.put("status", monitor.isOverloaded() ? "WARNING" : "HEALTHY");
        health.put("loadFactor", monitor.getLoadFactor() * 100);
        health.put("loadLevel", getLoadLevel(monitor.getLoadFactor()));
        health.put("queueUsage", pool.getQueueCapacity() > 0
            ? (double) pool.getQueueSize() / pool.getQueueCapacity() * 100 : 0);

        result.put("code", 200);
        result.put("data", health);
        return result;
    }

    private String getLoadLevel(double load) {
        if (load < 0.5) return "LOW";
        if (load < 0.7) return "MEDIUM";
        if (load < 0.9) return "HIGH";
        return "CRITICAL";
    }

    private Map<String, Object> getPoolInfo(String name, DynamicThreadPool pool) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("corePoolSize", pool.getCorePoolSize());
        data.put("maximumPoolSize", pool.getMaximumPoolSize());
        data.put("activeCount", pool.getActiveCount());
        data.put("queueSize", pool.getQueueSize());
        data.put("queueCapacity", pool.getQueueCapacity());
        data.put("taskCount", pool.getTaskCount());
        data.put("stats", pool.getStats());
        return data;
    }

    /**
     * 测试接口 - 向所有线程池提交测试任务
     */
    @PostMapping("/test")
    public Map<String, Object> testAll() {
        Map<String, Object> result = new HashMap<>();
        Map<String, DynamicThreadPool> pools = registry.getAll();

        int count = 100;
        log.info("向所有线程池提交{}个任务",count);
        for (Map.Entry<String, DynamicThreadPool> entry : pools.entrySet()) {
            for (int i = 0; i < count; i++) {
                final int taskId = i;
                String name=entry.getValue().getName();
                entry.getValue().execute(() -> {
                    try {
                        Thread.sleep(1000);
                        log.info("{}线程池，第{}个任务完成",name,taskId);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        }

        result.put("code", 200);
        result.put("message", "已向所有线程池提交测试任务");
        result.put("data", Map.of(
            "poolCount", pools.size(),
            "taskCount", count,
            "timestamp", System.currentTimeMillis()
        ));
        return result;
    }

    /**
     * 测试接口 - 向指定线程池提交测试任务
     */
    @PostMapping("/test/{name}")
    public Map<String, Object> test(@PathVariable String name, @RequestParam(defaultValue = "5") int count) {
        Map<String, Object> result = new HashMap<>();
        DynamicThreadPool pool = registry.get(name);

        if (pool == null) {
            result.put("code", 404);
            result.put("message", "线程池不存在: " + name);
            return result;
        }

        log.info("向线程池{}提交{}任务",name,count);
        for (int i = 0; i < count; i++) {
            final int taskId = i;
            pool.execute(() -> {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        result.put("code", 200);
        result.put("message", "已向线程池 [" + name + "] 提交 " + count + " 个测试任务");
        result.put("data", pool.getStats());
        return result;
    }
}
