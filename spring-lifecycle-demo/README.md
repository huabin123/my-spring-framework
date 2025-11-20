# Spring Framework 核心功能演示项目

## 项目简介

这是一个全面的Spring Framework核心功能演示项目，包含以下三个主要部分：

1. **Bean生命周期** - 完整展示Spring Bean从创建到销毁的整个生命周期
2. **容器启动流程** - 演示Spring容器的启动过程和事件机制
3. **AOP实现** - 展示Spring AOP的各种通知类型和使用方式

## 项目结构

```
spring-lifecycle-demo/
├── src/main/java/com/example/
│   ├── DemoApplication.java                    # 主程序入口
│   ├── config/
│   │   └── AppConfig.java                      # Spring配置类
│   ├── lifecycle/                              # Bean生命周期相关
│   │   ├── LifecycleBean.java                  # 演示完整生命周期的Bean
│   │   ├── CustomBeanPostProcessor.java        # 自定义BeanPostProcessor
│   │   └── CustomBeanFactoryPostProcessor.java # 自定义BeanFactoryPostProcessor
│   ├── container/                              # 容器启动流程相关
│   │   ├── ContainerStartupListener.java       # 容器启动监听器
│   │   ├── ApplicationEventPublisherDemo.java  # 事件发布演示
│   │   ├── CustomApplicationEvent.java         # 自定义事件
│   │   └── CustomEventListener.java            # 自定义事件监听器
│   └── aop/                                    # AOP相关
│       ├── UserService.java                    # 业务服务类
│       ├── LogExecutionTime.java               # 自定义注解
│       └── LoggingAspect.java                  # AOP切面类
└── spring-lifecycle-demo.gradle                # Gradle配置文件
```

## 功能详解

### 1. Bean生命周期演示

`LifecycleBean` 类实现了多个Spring生命周期接口，完整展示了Bean的生命周期：

**生命周期顺序：**
1. 构造器执行
2. `BeanNameAware.setBeanName()` - 注入Bean名称
3. `BeanFactoryAware.setBeanFactory()` - 注入BeanFactory
4. `ApplicationContextAware.setApplicationContext()` - 注入ApplicationContext
5. `@PostConstruct` 注解方法执行
6. `InitializingBean.afterPropertiesSet()` - 属性设置完成
7. 自定义初始化方法（通过`@Bean(initMethod)`指定）
8. Bean可以正常使用
9. `@PreDestroy` 注解方法执行
10. `DisposableBean.destroy()` - 销毁方法
11. 自定义销毁方法（通过`@Bean(destroyMethod)`指定）

**关键组件：**
- `CustomBeanPostProcessor` - 在Bean初始化前后执行自定义逻辑
- `CustomBeanFactoryPostProcessor` - 在Bean定义加载后、实例化前修改Bean定义

### 2. 容器启动流程演示

展示Spring容器的启动过程和事件驱动机制：

**关键组件：**
- `ContainerStartupListener` - 监听容器刷新完成事件（`ContextRefreshedEvent`）
- `ApplicationEventPublisherDemo` - 演示如何发布自定义事件
- `CustomApplicationEvent` - 自定义应用事件
- `CustomEventListener` - 监听并处理自定义事件

**容器启动流程：**
1. 加载配置类
2. 扫描组件
3. 注册Bean定义
4. 执行BeanFactoryPostProcessor
5. 实例化Bean
6. 执行BeanPostProcessor
7. 初始化Bean
8. 发布容器刷新完成事件

### 3. AOP实现演示

展示Spring AOP的五种通知类型和使用方式：

**通知类型：**
- `@Before` - 前置通知：在目标方法执行前执行
- `@AfterReturning` - 后置通知：在目标方法正常返回后执行
- `@AfterThrowing` - 异常通知：在目标方法抛出异常后执行
- `@After` - 最终通知：无论目标方法是否抛出异常都会执行
- `@Around` - 环绕通知：完全控制目标方法的执行

**关键组件：**
- `UserService` - 业务服务类，包含被AOP拦截的方法
- `LoggingAspect` - AOP切面类，定义切点和各种通知
- `@LogExecutionTime` - 自定义注解，用于标记需要记录执行时间的方法

**AOP配置：**
- 使用 `@EnableAspectJAutoProxy` 启用AspectJ自动代理
- 使用 `@Pointcut` 定义切点表达式
- 演示基于注解和基于表达式的切点定义

## 运行项目

### 方式1: 使用Gradle运行

```bash
# 在项目根目录下执行
./gradlew :spring-lifecycle-demo:run
```

### 方式2: 在IDE中运行

直接运行 `com.example.DemoApplication` 类的 `main` 方法

### 方式3: 编译后运行

```bash
# 编译项目
./gradlew :spring-lifecycle-demo:build

# 运行
java -cp spring-lifecycle-demo/build/classes/java/main:spring-lifecycle-demo/build/libs/* com.example.DemoApplication
```

## 预期输出

运行程序后，你将看到详细的日志输出，展示：

1. **容器启动阶段**
   - BeanFactoryPostProcessor执行
   - Bean定义加载
   - Bean实例化和初始化过程

2. **Bean生命周期阶段**
   - 完整的生命周期回调执行顺序
   - BeanPostProcessor的前置和后置处理

3. **事件发布阶段**
   - 容器刷新完成事件
   - 自定义事件的发布和监听

4. **AOP拦截阶段**
   - 各种通知的执行顺序
   - 方法执行时间统计
   - 异常处理演示

5. **容器关闭阶段**
   - Bean销毁回调执行
   - 资源清理

## 学习要点

### Bean生命周期
- 理解Bean的完整生命周期
- 掌握各种Aware接口的作用
- 了解BeanPostProcessor的工作原理
- 掌握初始化和销毁方法的多种配置方式

### 容器启动流程
- 理解Spring容器的启动过程
- 掌握事件驱动编程模型
- 了解BeanFactoryPostProcessor的作用时机
- 理解ApplicationContext的功能

### AOP实现
- 理解AOP的核心概念（切面、切点、通知）
- 掌握五种通知类型的使用场景
- 了解切点表达式的编写
- 理解代理模式在AOP中的应用

## 扩展练习

1. **添加更多Aware接口**
   - 实现 `ResourceLoaderAware`
   - 实现 `MessageSourceAware`

2. **自定义BeanPostProcessor**
   - 实现自动注入自定义注解标记的字段
   - 实现Bean的自动验证

3. **扩展AOP功能**
   - 实现方法缓存
   - 实现事务管理模拟
   - 实现权限检查

4. **事件驱动**
   - 实现异步事件监听
   - 实现事件的条件过滤

## 依赖说明

项目依赖Spring Framework的核心模块：
- `spring-core` - 核心工具类
- `spring-beans` - Bean管理
- `spring-context` - 应用上下文
- `spring-aop` - AOP支持

## 注意事项

1. 本项目使用注解配置方式，不使用XML配置
2. 使用 `@EnableAspectJAutoProxy` 启用AOP功能
3. 所有组件使用 `@Component`、`@Service` 等注解标记
4. 使用 `@ComponentScan` 自动扫描组件

## 参考资料

- [Spring Framework官方文档](https://docs.spring.io/spring-framework/docs/current/reference/html/)
- [Spring AOP文档](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html#aop)
- [Spring Bean生命周期](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html#beans-factory-lifecycle)
