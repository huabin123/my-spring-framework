# 项目文档索引 (Documentation Index)

欢迎使用Spring Framework核心功能演示项目！本文档索引将帮助你快速找到所需的信息。

## 📚 快速导航

### 🚀 新手入门
1. **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - 从这里开始！
   - 项目概览
   - 完成情况
   - 快速了解项目

2. **[QUICKSTART.md](QUICKSTART.md)** - 快速开始
   - 运行方法
   - 预期输出
   - 常见问题

### 📖 详细文档
3. **[README.md](README.md)** - 完整项目文档
   - 项目结构
   - 功能详解
   - 学习要点
   - 扩展练习

4. **[USAGE.md](USAGE.md)** - 使用指南
   - 运行方式
   - 学习路径
   - 实验建议
   - 问题排查

5. **[ARCHITECTURE.md](ARCHITECTURE.md)** - 架构设计
   - 架构图
   - 流程图
   - 类关系图
   - 接口说明

## 📂 源代码导航

### 主程序
- **[DemoApplication.java](src/main/java/com/example/DemoApplication.java)**
  - 主程序入口
  - 演示所有功能
  - 推荐从这里开始阅读代码

### 配置类
- **[AppConfig.java](src/main/java/com/example/config/AppConfig.java)**
  - Spring配置类
  - 组件扫描配置
  - AOP启用配置

### Bean生命周期模块

#### 核心类
- **[LifecycleBean.java](src/main/java/com/example/lifecycle/LifecycleBean.java)** ⭐
  - 完整的Bean生命周期演示
  - 实现所有生命周期接口
  - 包含详细注释

#### 处理器类
- **[CustomBeanPostProcessor.java](src/main/java/com/example/lifecycle/CustomBeanPostProcessor.java)**
  - Bean后置处理器
  - 初始化前后处理

- **[CustomBeanFactoryPostProcessor.java](src/main/java/com/example/lifecycle/CustomBeanFactoryPostProcessor.java)**
  - BeanFactory后置处理器
  - Bean定义修改

### 容器启动流程模块

#### 事件相关
- **[ContainerStartupListener.java](src/main/java/com/example/container/ContainerStartupListener.java)**
  - 容器启动监听器
  - 监听ContextRefreshedEvent

- **[ApplicationEventPublisherDemo.java](src/main/java/com/example/container/ApplicationEventPublisherDemo.java)**
  - 事件发布演示
  - 自定义事件发布

- **[CustomApplicationEvent.java](src/main/java/com/example/container/CustomApplicationEvent.java)**
  - 自定义事件定义

- **[CustomEventListener.java](src/main/java/com/example/container/CustomEventListener.java)**
  - 自定义事件监听器

### AOP模块

#### 切面类
- **[LoggingAspect.java](src/main/java/com/example/aop/LoggingAspect.java)** ⭐
  - AOP切面类
  - 五种通知类型演示
  - 切点表达式示例

#### 业务类
- **[UserService.java](src/main/java/com/example/aop/UserService.java)**
  - 业务服务类
  - 被AOP拦截的目标对象

#### 注解
- **[LogExecutionTime.java](src/main/java/com/example/aop/LogExecutionTime.java)**
  - 自定义注解
  - 用于标记需要记录执行时间的方法

### 高级特性模块
- **[AdvancedFeaturesDemo.java](src/main/java/com/example/advanced/AdvancedFeaturesDemo.java)**
  - @Lazy延迟初始化
  - @Scope作用域
  - @Value属性注入
  - @Autowired依赖注入

### 测试类
- **[LifecycleDemoTest.java](src/test/java/com/example/LifecycleDemoTest.java)**
  - 单元测试
  - 功能验证

## 🎯 按学习目标导航

### 学习Bean生命周期
1. 阅读 [README.md - Bean生命周期部分](README.md#1-bean生命周期演示)
2. 查看 [ARCHITECTURE.md - 生命周期流程图](ARCHITECTURE.md#bean生命周期流程图)
3. 阅读源码：
   - [LifecycleBean.java](src/main/java/com/example/lifecycle/LifecycleBean.java)
   - [CustomBeanPostProcessor.java](src/main/java/com/example/lifecycle/CustomBeanPostProcessor.java)
4. 运行 [DemoApplication.java](src/main/java/com/example/DemoApplication.java)

### 学习容器启动流程
1. 阅读 [README.md - 容器启动流程部分](README.md#2-容器启动流程演示)
2. 查看 [ARCHITECTURE.md - 容器启动流程图](ARCHITECTURE.md#容器启动流程图)
3. 阅读源码：
   - [CustomBeanFactoryPostProcessor.java](src/main/java/com/example/lifecycle/CustomBeanFactoryPostProcessor.java)
   - [ContainerStartupListener.java](src/main/java/com/example/container/ContainerStartupListener.java)
4. 观察容器启动日志

### 学习AOP实现
1. 阅读 [README.md - AOP实现部分](README.md#3-aop实现演示)
2. 查看 [ARCHITECTURE.md - AOP执行流程图](ARCHITECTURE.md#aop执行流程图)
3. 阅读源码：
   - [LoggingAspect.java](src/main/java/com/example/aop/LoggingAspect.java)
   - [UserService.java](src/main/java/com/example/aop/UserService.java)
4. 运行并观察AOP拦截效果

### 学习事件驱动
1. 阅读 [ARCHITECTURE.md - 事件发布流程图](ARCHITECTURE.md#事件发布流程图)
2. 阅读源码：
   - [ApplicationEventPublisherDemo.java](src/main/java/com/example/container/ApplicationEventPublisherDemo.java)
   - [CustomApplicationEvent.java](src/main/java/com/example/container/CustomApplicationEvent.java)
   - [CustomEventListener.java](src/main/java/com/example/container/CustomEventListener.java)
3. 运行并观察事件发布和监听

## 🔧 按任务导航

### 运行项目
→ 参考 [QUICKSTART.md](QUICKSTART.md)

### 理解架构
→ 参考 [ARCHITECTURE.md](ARCHITECTURE.md)

### 学习使用
→ 参考 [USAGE.md](USAGE.md)

### 扩展功能
→ 参考 [README.md - 扩展练习](README.md#扩展练习)

### 排查问题
→ 参考 [USAGE.md - 常见问题](USAGE.md#常见问题)

## 📊 文档类型说明

| 文档 | 类型 | 适合人群 | 阅读时长 |
|------|------|----------|----------|
| PROJECT_SUMMARY.md | 总览 | 所有人 | 5分钟 |
| QUICKSTART.md | 快速入门 | 初学者 | 10分钟 |
| README.md | 详细文档 | 深入学习 | 30分钟 |
| USAGE.md | 使用指南 | 实践者 | 20分钟 |
| ARCHITECTURE.md | 架构设计 | 架构师 | 25分钟 |
| INDEX.md | 导航索引 | 所有人 | 5分钟 |

## 🎓 推荐学习路径

### 初学者路径
```
PROJECT_SUMMARY.md → QUICKSTART.md → 运行程序 
→ README.md → 阅读源码 → USAGE.md → 实践练习
```

### 进阶路径
```
ARCHITECTURE.md → 深入源码 → 调试代码 
→ 扩展功能 → 实现自己的示例
```

### 架构师路径
```
ARCHITECTURE.md → 理解设计模式 → 分析实现原理 
→ 阅读Spring源码 → 应用到实际项目
```

## 🔍 快速查找

### 查找特定功能
- **Bean生命周期** → [LifecycleBean.java](src/main/java/com/example/lifecycle/LifecycleBean.java)
- **BeanPostProcessor** → [CustomBeanPostProcessor.java](src/main/java/com/example/lifecycle/CustomBeanPostProcessor.java)
- **AOP切面** → [LoggingAspect.java](src/main/java/com/example/aop/LoggingAspect.java)
- **事件发布** → [ApplicationEventPublisherDemo.java](src/main/java/com/example/container/ApplicationEventPublisherDemo.java)
- **依赖注入** → [AdvancedFeaturesDemo.java](src/main/java/com/example/advanced/AdvancedFeaturesDemo.java)

### 查找特定接口
- **Aware接口** → [LifecycleBean.java](src/main/java/com/example/lifecycle/LifecycleBean.java)
- **InitializingBean** → [LifecycleBean.java](src/main/java/com/example/lifecycle/LifecycleBean.java)
- **DisposableBean** → [LifecycleBean.java](src/main/java/com/example/lifecycle/LifecycleBean.java)
- **BeanPostProcessor** → [CustomBeanPostProcessor.java](src/main/java/com/example/lifecycle/CustomBeanPostProcessor.java)
- **ApplicationListener** → [CustomEventListener.java](src/main/java/com/example/container/CustomEventListener.java)

### 查找特定注解
- **@PostConstruct/@PreDestroy** → [LifecycleBean.java](src/main/java/com/example/lifecycle/LifecycleBean.java)
- **@Aspect/@Pointcut** → [LoggingAspect.java](src/main/java/com/example/aop/LoggingAspect.java)
- **@Before/@After/@Around** → [LoggingAspect.java](src/main/java/com/example/aop/LoggingAspect.java)
- **@Lazy/@Scope** → [AdvancedFeaturesDemo.java](src/main/java/com/example/advanced/AdvancedFeaturesDemo.java)
- **@Value/@Autowired** → [AdvancedFeaturesDemo.java](src/main/java/com/example/advanced/AdvancedFeaturesDemo.java)

## 💡 提示

- ⭐ 标记表示核心文件，建议优先阅读
- 所有源代码都包含详细的中英文注释
- 建议边阅读文档边运行代码，加深理解
- 可以在关键位置设置断点，观察执行流程

## 📞 获取帮助

遇到问题时：
1. 查看 [USAGE.md - 常见问题](USAGE.md#常见问题)
2. 查看 [QUICKSTART.md - 常见问题](QUICKSTART.md#常见问题)
3. 参考Spring官方文档
4. 调试代码理解执行流程

---

**祝学习愉快！Happy Learning! 🎉**
