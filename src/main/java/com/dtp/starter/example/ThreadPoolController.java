package com.dtp.starter.example;

import com.dtp.starter.core.DynamicThreadPool;
import com.dtp.starter.core.ThreadPoolRegistry;
import jakarta.annotation.Nonnull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/threadpool")
public class ThreadPoolController {
    
    @Autowired
    private ThreadPoolRegistry registry;
    
    @GetMapping("/list")
    public Map<String, Object> listAll() {
        Map<String, Object> result = new HashMap<>();
        Map<String, DynamicThreadPool> pools = registry.getAll();
        
        Map<String, Map<String, Object>> poolData = new HashMap<>();
        for (Map.Entry<String, DynamicThreadPool> entry : pools.entrySet()) {
            Map<String, Object> data = getStringObjectMap(entry);
            poolData.put(entry.getKey(), data);
        }
        
        result.put("code", 200);
        result.put("data", poolData);
        return result;
    }

    @Nonnull
    private static Map<String, Object> getStringObjectMap(Map.Entry<String, DynamicThreadPool> entry) {
        DynamicThreadPool pool = entry.getValue();
        Map<String, Object> data = new HashMap<>();
        data.put("name", entry.getKey());
        data.put("corePoolSize", pool.getCorePoolSize());
        data.put("maximumPoolSize", pool.getMaximumPoolSize());
        data.put("activeCount", pool.getActiveCount());
        data.put("queueSize", pool.getQueueSize());
        data.put("queueCapacity", pool.getQueueCapacity());
        data.put("taskCount", pool.getTaskCount());
        return data;
    }

    @GetMapping("/info/{name}")
    public Map<String, Object> info(@PathVariable String name) {
        Map<String, Object> result = new HashMap<>();
        DynamicThreadPool pool = registry.get(name);
        
        if (pool == null) {
            result.put("code", 404);
            result.put("message", "线程池不存在: " + name);
            return result;
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("corePoolSize", pool.getCorePoolSize());
        data.put("maximumPoolSize", pool.getMaximumPoolSize());
        data.put("activeCount", pool.getActiveCount());
        data.put("queueSize", pool.getQueueSize());
        data.put("queueCapacity", pool.getQueueCapacity());
        data.put("taskCount", pool.getTaskCount());
        data.put("stats", pool.getStats());
        
        result.put("code", 200);
        result.put("data", data);
        return result;
    }
    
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
            pool.setCorePoolSize(corePoolSize);
        }
        if (maximumPoolSize != null) {
            pool.setMaximumPoolSize(maximumPoolSize);
        }
        
        result.put("code", 200);
        result.put("message", "更新成功");
        result.put("data", pool.getStats());
        return result;
    }
}