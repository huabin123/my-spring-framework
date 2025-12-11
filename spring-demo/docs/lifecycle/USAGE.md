# 使用指南 (Usage Guide)

## 项目概述

这是一个完整的Spring Framework核心功能演示项目，包含了Bean生命周期、容器启动流程和AOP实现的详细示例。

## 项目已创建的文件

### 核心代码文件

```
spring-lifecycle-demo/
├── src/main/java/com/example/
│   ├── DemoApplication.java                    # 主程序入口
│   ├── config/
│   │   └── AppConfig.java                      # Spring配置类
│   ├── lifecycle/                              # Bean生命周期演示
│   │   ├── LifecycleBean.java                  # 完整生命周期Bean
│   │   ├── CustomBeanPostProcessor.java        # Bean后置处理器
│   │   └── CustomBeanFactoryPostProcessor.java # BeanFactory后置处理器
│   ├── container/                              # 容器启动流程演示
│   │   ├── ContainerStartupListener.java       # 容器启动监听器
│   │   ├── ApplicationEventPublisherDemo.java  # 事件发布器
│   │   ├── CustomApplicationEvent.java         # 自定义事件
│   │   └── CustomEventListener.java            # 事件监听器
│   ├── aop/                                    # AOP演示
│   │   ├── UserService.java                    # 业务服务类
│   │   ├── LogExecutionTime.java               # 自定义注解
│   │   └── LoggingAspect.java                  # AOP切面
│   └── advanced/                               # 高级特性演示
│       └── AdvancedFeaturesDemo.java           # 高级特性
└── src/test/java/com/example/
    └── LifecycleDemoTest.java                  # 测试类
```

### 文档文件

- **README.md** - 完整的项目说明文档
- **QUICKSTART.md** - 快速开始指南
- **USAGE.md** - 本使用指南

## 运行方式

### 方式1: 直接在IDE中运行（推荐）

由于Spring Framework源码编译需要特定的环境配置，最简单的方式是：

1. **在IDE中打开项目**
2. **找到并运行 `DemoApplication.java`**
   - 右键点击文件 -> Run 'DemoApplication.main()'
   - 或者打开文件后，点击main方法旁边的运行按钮

3. **运行测试类**
   - 打开 `LifecycleDemoTest.java`
   - 右键点击 -> Run 'LifecycleDemoTest'
   - 或者单独运行某个测试方法

### 方式2: 使用Gradle运行

如果Spring Framework源码已经编译成功，可以使用：

```bash
# 运行主程序
./gradlew :spring-lifecycle-demo:run

# 运行测试
./gradlew :spring-lifecycle-demo:test

# 编译项目
./gradlew :spring-lifecycle-demo:build
```

### 方式3: 创建独立项目（推荐用于学习）

如果你想独立运行这个演示项目，可以：

1. **复制代码到新项目**
   - 将 `src/main/java/com/example/` 下的所有代码复制到新的Spring项目
   
2. **添加依赖**（使用Maven或Gradle）

Maven依赖：
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>5.3.30</version>
    </dependency>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-aop</artifactId>
        <version>5.3.30</version>
    </dependency>
    <dependency>
        <groupId>org.aspectj</groupId>
        <artifactId>aspectjweaver</artifactId>
        <version>1.9.7</version>
    </dependency>
    <dependency>
        <groupId>javax.annotation</groupId>
        <artifactId>javax.annotation-api</artifactId>
        <version>1.3.2</version>
    </dependency>
</dependencies>
```

Gradle依赖：
```gradle
dependencies {
    implementation 'org.springframework:spring-context:5.3.30'
    implementation 'org.springframework:spring-aop:5.3.30'
    implementation 'org.aspectj:aspectjweaver:1.9.7'
    compileOnly 'javax.annotation:javax.annotation-api:1.3.2'
}
```

## 学习路径

### 第一步：理解Bean生命周期

1. **运行程序**，观察控制台输出
2. **阅读 `LifecycleBean.java`**，理解生命周期接口
3. **关键点**：
   - 构造器执行
   - Aware接口回调（BeanNameAware, BeanFactoryAware, ApplicationContextAware）
   - @PostConstruct 注解方法
   - InitializingBean.afterPropertiesSet()
   - 自定义初始化方法
   - @PreDestroy 注解方法
   - DisposableBean.destroy()
   - 自定义销毁方法

### 第二步：理解BeanPostProcessor

1. **阅读 `CustomBeanPostProcessor.java`**
2. **理解两个关键方法**：
   - `postProcessBeforeInitialization()` - 在初始化前执行
   - `postProcessAfterInitialization()` - 在初始化后执行
3. **观察输出**，看BeanPostProcessor在生命周期中的位置

### 第三步：理解容器启动流程

1. **阅读 `CustomBeanFactoryPostProcessor.java`**
   - 在Bean定义加载后、实例化前执行
   - 可以修改Bean定义

2. **阅读事件相关类**：
   - `ContainerStartupListener.java` - 监听容器刷新事件
   - `CustomApplicationEvent.java` - 自定义事件
   - `CustomEventListener.java` - 事件监听器
   - `ApplicationEventPublisherDemo.java` - 事件发布

### 第四步：理解AOP实现

1. **阅读 `LoggingAspect.java`**，理解五种通知类型：
   - `@Before` - 前置通知
   - `@AfterReturning` - 后置通知
   - `@AfterThrowing` - 异常通知
   - `@After` - 最终通知
   - `@Around` - 环绕通知

2. **阅读 `UserService.java`**，看被AOP拦截的目标方法

3. **运行程序**，观察AOP的执行顺序

### 第五步：探索高级特性

1. **阅读 `AdvancedFeaturesDemo.java`**
2. **理解高级特性**：
   - `@Lazy` - 延迟初始化
   - `@Scope` - Bean作用域
   - `@Value` - 属性注入
   - `@Autowired` - 依赖注入

## 核心知识点

### 1. Bean生命周期完整流程

```
1. 实例化Bean（构造器）
2. 设置Bean属性
3. BeanNameAware.setBeanName()
4. BeanFactoryAware.setBeanFactory()
5. ApplicationContextAware.setApplicationContext()
6. BeanPostProcessor.postProcessBeforeInitialization()
7. @PostConstruct
8. InitializingBean.afterPropertiesSet()
9. 自定义init-method
10. BeanPostProcessor.postProcessAfterInitialization()
11. Bean可以使用了
12. @PreDestroy
13. DisposableBean.destroy()
14. 自定义destroy-method
```

### 2. AOP执行顺序

**正常执行流程**：
```
@Before
@Around (开始)
目标方法执行
@Around (结束)
@AfterReturning
@After
```

**异常执行流程**：
```
@Before
@Around (开始)
目标方法执行（抛出异常）
@AfterThrowing
@After
```

### 3. 容器启动流程

```
1. 加载配置
2. 扫描组件
3. 注册Bean定义
4. 执行BeanFactoryPostProcessor
5. 实例化Bean
6. 执行BeanPostProcessor
7. 初始化Bean
8. 发布ContextRefreshedEvent
9. 容器就绪
```

## 实验建议

### 实验1: 修改Bean生命周期

在 `LifecycleBean.java` 中：
- 添加更多Aware接口实现
- 添加字段注入，观察注入时机
- 修改初始化和销毁方法

### 实验2: 自定义BeanPostProcessor

创建新的BeanPostProcessor：
- 实现自动注入自定义注解标记的字段
- 实现Bean的自动验证
- 实现Bean的增强功能

### 实验3: 扩展AOP功能

在 `LoggingAspect.java` 中：
- 添加更多切点表达式
- 实现方法缓存
- 实现权限检查
- 实现事务模拟

### 实验4: 事件驱动编程

- 创建更多自定义事件
- 实现异步事件监听（@Async）
- 实现事件的条件过滤
- 实现事件的优先级

## 常见问题

### Q1: 为什么AOP没有生效？

**检查清单**：
1. 配置类上是否添加了 `@EnableAspectJAutoProxy`
2. 切面类是否添加了 `@Aspect` 和 `@Component`
3. 依赖中是否包含了 `aspectjweaver`
4. 切点表达式是否正确

### Q2: Bean生命周期方法没有执行？

**检查清单**：
1. Bean是否被Spring容器管理（是否有@Component等注解）
2. 方法签名是否正确
3. 是否正确实现了接口
4. @PostConstruct和@PreDestroy注解是否正确导入

### Q3: 如何调试Spring容器启动过程？

**调试技巧**：
1. 在各个生命周期方法中设置断点
2. 在BeanPostProcessor中设置断点
3. 在BeanFactoryPostProcessor中设置断点
4. 开启Spring的debug日志

### Q4: 如何查看容器中的所有Bean？

在 `DemoApplication.java` 中添加：
```java
String[] beanNames = context.getBeanDefinitionNames();
for (String beanName : beanNames) {
    System.out.println("Bean: " + beanName);
}
```

## 扩展阅读

### Spring官方文档
- [Spring Framework Reference](https://docs.spring.io/spring-framework/docs/current/reference/html/)
- [Spring Core Technologies](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html)
- [Spring AOP](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html#aop)

### 推荐学习资源
- Spring Framework源码阅读
- Spring Boot自动配置原理
- Spring Cloud微服务架构

## 总结

这个演示项目涵盖了Spring Framework的核心功能：

✅ **Bean生命周期** - 完整展示从创建到销毁的全过程  
✅ **容器启动流程** - 理解Spring容器的初始化过程  
✅ **AOP实现** - 掌握面向切面编程的使用  
✅ **事件驱动** - 学习Spring的事件发布和监听机制  
✅ **依赖注入** - 理解IoC容器的核心功能  

通过学习这个项目，你将深入理解Spring Framework的核心原理和最佳实践。
