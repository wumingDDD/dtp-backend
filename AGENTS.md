# dty-backend

Spring Boot 3.0.2 项目，Java 17，构建动态线程池框架。

## 构建命令

```bash
# 编译
mvn compile

# 运行测试
mvn test

# 打包
mvn package
```

## 项目结构

- `src/main/java/com/dtp/backend/DtyBackendApplication.java` - Spring Boot 入口
- 空项目，无其他源码文件，需要从头创建

## 注意

- Spring Boot repackage 默认跳过（`<skip>true</skip>`），需改为 false 才能生成可执行 jar
