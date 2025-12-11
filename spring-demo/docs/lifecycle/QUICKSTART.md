# 快速开始指南 (Quick Start Guide)

## 运行演示程序

### 方法1: 使用Gradle运行主程序

在项目根目录执行：

```bash
./gradlew :spring-lifecycle-demo:run
```

这将启动 `DemoApplication` 主程序，展示完整的演示流程。

### 方法2: 运行测试

```bash
./gradlew :spring-lifecycle-demo:test
```

这将运行所有测试用例，验证各个功能模块。

### 方法3: 在IDE中运行

1. 在IDE中打开项目
2. 找到 `com.example.DemoApplication` 类
3. 右键点击 -> Run 'DemoApplication.main()'

## 预期输出示例

运行程序后，你将看到类似以下的输出：

```
========================================
Spring Framework 核心功能演示
Spring Framework Core Features Demo
========================================

>>> 开始创建Spring容器...

=== BeanFactoryPostProcessor执行 ===
容器中已注册的Bean定义数量: XX
可以在此修改Bean定义信息

1. 构造器执行 - Constructor called
2. BeanNameAware.setBeanName() - Bean名称: lifecycleBean
3. BeanFactoryAware.setBeanFactory() - BeanFactory注入
4. ApplicationContextAware.setApplicationContext() - ApplicationContext注入
   [BeanPostProcessor] postProcessBeforeInitialization - 初始化前处理: lifecycleBean
5. @PostConstruct注解方法执行 - @PostConstruct method called
6. InitializingBean.afterPropertiesSet() - 属性设置完成后执行
7. 自定义初始化方法 - Custom init method called
   [BeanPostProcessor] postProcessAfterInitialization - 初始化后处理: lifecycleBean

=== 容器启动完成事件 - Container Refresh Completed ===
ApplicationContext: ...
Bean定义数量: XX

========================================
1. Bean生命周期演示 (Bean Lifecycle Demo)
========================================

>>> Bean正在工作中... - Bean is working...

========================================
2. 容器事件发布演示 (Event Publishing Demo)
========================================

>>> 发布自定义事件: 测试事件消息 - Test Event Message
   [EventListener] 接收到自定义事件: 测试事件消息 - Test Event Message

========================================
3. AOP功能演示 (AOP Demo)
========================================

--- 测试1: 正常方法调用 (带@LogExecutionTime注解) ---

[AOP-Before] 方法执行前 - 方法: getUserInfo, 参数: [12345]
[AOP-Around] 开始执行 - 方法: getUserInfo
   [UserService] 执行getUserInfo方法，参数: 12345
[AOP-Around] 执行完成 - 方法: getUserInfo, 耗时: 100ms
[AOP-AfterReturning] 方法正常返回 - 方法: getUserInfo, 返回值: User-12345
[AOP-After] 方法执行完成（finally） - 方法: getUserInfo

返回结果: User-12345

--- 测试2: void方法调用 (带@LogExecutionTime注解) ---
...

--- 测试3: 异常处理演示 ---
...

========================================
4. 容器关闭与Bean销毁 (Container Shutdown)
========================================

8. @PreDestroy注解方法执行 - @PreDestroy method called
9. DisposableBean.destroy() - 销毁方法执行
10. 自定义销毁方法 - Custom destroy method called

========================================
演示完成！
Demo Completed!
========================================
```

## 代码结构说明

### 1. Bean生命周期相关类

- **LifecycleBean**: 实现了多个生命周期接口的Bean
  - `BeanNameAware`: 获取Bean名称
  - `BeanFactoryAware`: 获取BeanFactory
  - `ApplicationContextAware`: 获取ApplicationContext
  - `InitializingBean`: 属性设置后的初始化
  - `DisposableBean`: Bean销毁时的清理

- **CustomBeanPostProcessor**: Bean后置处理器
  - 在Bean初始化前后执行自定义逻辑

- **CustomBeanFactoryPostProcessor**: BeanFactory后置处理器
  - 在Bean定义加载后、实例化前修改Bean定义

### 2. 容器启动流程相关类

- **ContainerStartupListener**: 监听容器刷新事件
- **ApplicationEventPublisherDemo**: 事件发布器
- **CustomApplicationEvent**: 自定义事件
- **CustomEventListener**: 自定义事件监听器

### 3. AOP相关类

- **UserService**: 业务服务类（被代理的目标对象）
- **LoggingAspect**: AOP切面类
  - `@Before`: 前置通知
  - `@AfterReturning`: 后置通知
  - `@AfterThrowing`: 异常通知
  - `@After`: 最终通知
  - `@Around`: 环绕通知

- **@LogExecutionTime**: 自定义注解，用于标记需要记录执行时间的方法

## 学习建议

1. **先运行程序**，观察完整的输出，了解整体流程
2. **阅读源码**，理解每个类的作用和实现方式
3. **修改代码**，尝试添加新的功能或修改现有行为
4. **调试代码**，在关键位置设置断点，观察执行流程

## 常见问题

### Q: 为什么看不到AOP的输出？
A: 确保在配置类上添加了 `@EnableAspectJAutoProxy` 注解，并且项目依赖了AspectJ相关的库。

### Q: Bean生命周期的顺序是什么？
A: 参考上面的"预期输出示例"中的编号顺序，从1到10。

### Q: 如何添加自己的Bean？
A: 在任意包下创建类，添加 `@Component`、`@Service` 等注解，或在配置类中使用 `@Bean` 方法。

## 下一步

- 尝试添加更多的Aware接口实现
- 实现自定义的BeanPostProcessor
- 创建更复杂的AOP切面
- 实现异步事件监听
- 添加条件化的Bean创建
