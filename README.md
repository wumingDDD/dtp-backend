# Dynamic Thread Pool - 动态线程池管理平台

## 简介

一个轻量级的 Java 动态线程池管理框架，基于 Spring Boot + Nacos 实现。无需修改代码，即可在运行时动态调整线程池参数，支持配置中心统一管理。

## 功能特性

- **动态调参**：运行时动态调整 corePoolSize、maximumPoolSize
- **注解注入**：简洁的 `@DynamicThreadPool` 注解，快速创建线程池
- **Nacos 集成**：配置变更实时推送到线程池
- **实时监控**：提供完整的监控指标 API
- **REST API**：完整的线程池管理接口

## 技术栈

- Java 17
- Spring Boot 3.0.2
- Nacos 2.x
- Jackson

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.dtp</groupId>
    <artifactId>dynamic-thread-pool-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 配置文件

```yaml
spring:
  application:
    name: dynamic-thread-pool

nacos:
  server-addr: 127.0.0.1:8848
  data-id: threadpool-config.json
  group: DEFAULT_GROUP
  timeout: 3000

server:
  port: 8080
```

### 3. 使用示例

#### 方式一：注解方式（推荐）

```java
@Component
public class OrderService {

    @DynamicThreadPool(name = "orderPool", corePoolSize = 10, maximumPoolSize = 20, queueCapacity = 100)
    private DynamicThreadPool orderPool;

    public void processOrder() {
        orderPool.execute(() -> {
            // 业务逻辑
        });
    }
}
```

#### 方式二：手动注册

```java
@Autowired
private ThreadPoolRegistry registry;

public void init() {
    DynamicThreadPool pool = registry.register("orderPool", 10, 20, 100);
    pool.execute(() -> {
        // 业务逻辑
    });
}
```

### 4. Nacos 配置格式

```json
{
  "orderPool": {
    "corePoolSize": 15,
    "maximumPoolSize": 30
  },
  "paymentPool": {
    "corePoolSize": 8,
    "maximumPoolSize": 16
  }
}
```

## API 接口

### 线程池管理

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/threadpool/list` | GET | 获取所有线程池 |
| `/api/threadpool/info/{name}` | GET | 获取单个线程池详情 |
| `/api/threadpool/update/{name}` | POST | 更新线程池参数 |
| `/api/threadpool/delete/{name}` | DELETE | 删除线程池 |

### 监控接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/threadpool/monitor/{name}` | GET | 获取监控指标 |
| `/api/threadpool/monitor/all` | GET | 获取所有监控指标 |
| `/api/threadpool/health/{name}` | GET | 获取健康状态 |

### 测试接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/threadpool/test` | POST | 向所有线程池提交测试任务 |
| `/api/threadpool/test/{name}` | POST | 向指定线程池提交测试任务 |

## 项目结构

```
src/main/java/com/dtp/
├── annotation/           # 注解定义
│   └── DynamicThreadPool.java
├── config/               # 配置类
│   ├── NacosConfig.java
│   ├── DynamicThreadPoolProcessor.java
│   └── ThreadPoolAutoConfig.java
├── core/                 # 核心类
│   ├── DynamicThreadPool.java
│   └── ThreadPoolRegistry.java
├── monitor/              # 监控
│   ├── ThreadPoolMonitor.java
│   └── ScheduledMonitor.java
├── common/               # 公共类
│   └── ThreadPoolParameter.java
└── exception/            # 异常类
    ├── DtpException.java
    └── ErrorCodeEnum.java

src/main/java/com/dtp/backend/
├── controller/
│   └── ThreadPoolController.java
└── DtyBackendApplication.java
```

## 核心类说明

### DynamicThreadPool
核心线程池类，提供：
- `execute(Runnable)` - 执行任务
- `submit(Callable)` - 提交任务
- `setCorePoolSize(int)` - 动态调整核心线程数
- `setMaximumPoolSize(int)` - 动态调整最大线程数
- `getStats()` - 获取状态信息

### ThreadPoolRegistry
线程池注册中心，提供：
- `register(name, core, max, queue)` - 注册线程池
- `get(name)` - 获取线程池
- `getAll()` - 获取所有线程池
- `shutdownAll()` - 关闭所有线程池

### NacosConfig
Nacos 配置监听器，监听配置变更并自动更新线程池参数。

## 监控指标

| 指标 | 说明 |
|------|------|
| loadFactor | 负载因子（活跃线程数/最大线程数）|
| loadLevel | 负载等级（LOW/MEDIUM/HIGH/CRITICAL）|
| queueUsage | 队列使用率 |
| rejectCount | 拒绝次数 |
| isOverloaded | 是否过载 |

## 负载等级说明

| 等级 | 负载范围 | 说明 |
|------|---------|------|
| LOW | < 50% | 正常 |
| MEDIUM | 50-70% | 注意 |
| HIGH | 70-90% | 警告 |
| CRITICAL | >= 90% | 严重 |

## 编译运行

```bash
# 编译
mvn clean compile

# 运行
mvn spring-boot:run

# 打包
mvn package
```

## License

MIT