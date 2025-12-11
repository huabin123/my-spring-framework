# @Lazy 循环依赖测试 - 快速启动指南

## 测试环境说明

本测试使用**纯 Spring Framework**（不依赖 Spring Boot），通过 `AnnotationConfigApplicationContext` 创建 Spring 容器。

## 快速开始

### 1. 运行最简单的测试

```java
// 打开文件
SimpleLazyDebugTest.java

// 右键点击测试方法
testSimpleLazyCircularDependency()

// 选择
Run 'testSimpleLazyCircularDependency()'
```

### 2. 调试测试

```java
// 设置断点（推荐位置）
1. ContextAnnotationAutowireCandidateResolver.java:78
2. ContextAnnotationAutowireCandidateResolver.java:148
3. ContextAnnotationAutowireCandidateResolver.java:170

// 右键点击测试方法
testSimpleLazyCircularDependency()

// 选择
Debug 'testSimpleLazyCircularDependency()'
```

## 测试类说明

### SimpleLazyDebugTest.java（推荐新手）

**特点：**
- ✅ 场景简单（2 个 Bean 循环依赖）
- ✅ 详细的控制台输出
- ✅ 适合第一次学习

**测试方法：**
```java
@Test
public void testSimpleLazyCircularDependency() {
    // 最简单的 @Lazy 循环依赖测试
}

@Test
public void testConstructorCircularDependency() {
    // 构造器注入循环依赖测试
}

@Test
public void testComparisonWithAndWithoutLazy() {
    // 对比 @Lazy 和早期单例暴露
}
```

### CircularDependencyTest.java（推荐进阶）

**特点：**
- ✅ 5 种循环依赖场景
- ✅ 包含性能测试
- ✅ 适合深入学习

**测试方法：**
```java
@Test
public void testFieldInjectionWithLazy() {
    // 场景1：属性注入 + @Lazy
}

@Test
public void testFieldInjectionWithoutLazy() {
    // 场景2：属性注入（无 @Lazy）
}

@Test
public void testConstructorInjectionWithLazy() {
    // 场景3：构造器注入 + @Lazy
}

@Test
public void testMixedInjectionCircularDependency() {
    // 场景4：混合注入
}

@Test
public void testThreeBeansCircularDependency() {
    // 场景5：三个 Bean 的循环依赖链
}

@Test
public void testLazyPerformance() {
    // 性能测试
}
```

## 核心代码说明

### 1. Spring 容器创建

```java
@BeforeEach
public void setup() {
    // 创建 Spring 容器（使用 AnnotationConfigApplicationContext）
    context = new AnnotationConfigApplicationContext(TestConfig.class);
    
    // 获取 Bean
    beanA = context.getBean(BeanA.class);
    beanB = context.getBean(BeanB.class);
}
```

### 2. 配置类

```java
@Configuration
@ComponentScan(basePackageClasses = SimpleLazyDebugTest.class)
static class TestConfig {
    // 配置类，启用组件扫描
}
```

### 3. 测试 Bean

```java
@Component
static class BeanA {
    @Lazy  // 关键：使用 @Lazy 注解
    @Autowired
    private BeanB beanB;
    
    public String callBeanB() {
        return beanB.sayHello();
    }
}

@Component
static class BeanB {
    @Autowired
    private BeanA beanA;  // 不使用 @Lazy
    
    public String sayHello() {
        return "Hello from BeanB";
    }
}
```

## 预期输出

运行 `testSimpleLazyCircularDependency()` 会看到：

```
========================================
开始测试：简单的 @Lazy 循环依赖
========================================

>>> BeanA 构造器执行
>>> BeanB 构造器执行

【步骤1】验证 Bean 创建成功
✓ BeanA 和 BeanB 都创建成功

【步骤2】检查 BeanA 中的 BeanB 类型
BeanB 的类名: com.example.SimpleLazyDebugTest$BeanB$$EnhancerBySpringCGLIB$$12345678
✓ BeanB 是代理对象（@Lazy 生效）

【步骤3】首次调用 BeanB 的方法
>>> 在 TargetSource.getTarget() 处打断点，观察真实对象的创建 <<<
调用 beanA.callBeanB()...
>>> BeanA.callBeanB() 被调用
>>> BeanB.sayHello() 被调用
调用结果: Hello from BeanB
✓ BeanB 的方法调用成功

【步骤4】验证循环依赖
检查 BeanA -> BeanB -> BeanA 的引用链...
BeanA -> BeanB -> BeanA: true
✓ 循环依赖验证成功：BeanA -> BeanB -> BeanA

【步骤5】多次调用，观察性能
1000 次调用耗时: 2.5 ms
平均每次调用: 0.0025 ms
✓ 后续调用性能正常（代理开销很小）

========================================
测试完成！
========================================
```

## 调试断点位置

### 关键断点（按执行顺序）

| 序号 | 文件 | 行号 | 说明 |
|------|------|------|------|
| 1 | DefaultListableBeanFactory.java | 1335 | 依赖解析入口 |
| 2 | ContextAnnotationAutowireCandidateResolver.java | 78 | 检查 @Lazy 注解 |
| 3 | ContextAnnotationAutowireCandidateResolver.java | 95 | 判断是否懒加载 |
| 4 | ContextAnnotationAutowireCandidateResolver.java | 148 | 创建懒加载代理 |
| 5 | ContextAnnotationAutowireCandidateResolver.java | 170 | **延迟加载触发（最关键）** |
| 6 | AbstractAutowireCapableBeanFactory.java | 619 | 早期单例暴露（对比） |

### 最重要的断点

**位置：** `ContextAnnotationAutowireCandidateResolver.java:170`

```java
public Object getTarget() {
    // 【关键】只有在代理对象的方法首次被调用时，这里才会执行
    Object target = dlbf.doResolveDependency(descriptor, beanName, autowiredBeanNames, null);
    return target;
}
```

**观察点：**
- 这个断点只有在首次调用代理对象的方法时才会触发
- 查看调用栈，理解完整的调用链
- 观察真实对象的创建过程

## 实验建议

### 实验 1：移除 @Lazy 注解

```java
// 修改 BeanA
@Component
static class BeanA {
    // @Lazy  // 注释掉这行
    @Autowired
    private BeanB beanB;
}
```

**观察：**
- BeanB 不再是代理对象
- 依赖早期单例暴露机制解决循环依赖
- 断点 5（TargetSource.getTarget）不会触发

### 实验 2：构造器注入循环依赖

```java
@Component
static class ConstructorBeanA {
    private final ConstructorBeanB beanB;
    
    // 尝试注释掉 @Lazy，观察会抛出异常
    public ConstructorBeanA(@Lazy ConstructorBeanB beanB) {
        this.beanB = beanB;
    }
}
```

**观察：**
- 构造器注入必须使用 @Lazy
- 否则会抛出 `BeanCurrentlyInCreationException`

### 实验 3：性能对比

运行 `testLazyPerformance()` 方法，对比：
- @Lazy 代理对象的调用性能
- 非 @Lazy 真实对象的调用性能

**预期结果：**
- 首次调用有延迟（创建真实对象）
- 后续调用性能接近（代理开销很小）

## 常见问题

### Q1: 测试运行失败，提示找不到 Bean

**原因：** 组件扫描没有扫描到测试类的内部类

**解决：** 确保配置类上有正确的 `@ComponentScan` 注解

```java
@Configuration
@ComponentScan(basePackageClasses = SimpleLazyDebugTest.class)
static class TestConfig {
}
```

### Q2: 断点没有触发

**原因：** 可能没有正确设置断点，或者代码执行路径不同

**解决：**
1. 确认断点设置在正确的行号
2. 使用 Debug 模式运行测试
3. 检查是否有 @Lazy 注解

### Q3: 代理对象没有创建

**原因：** @Lazy 注解可能没有生效

**解决：**
1. 确认 @Lazy 注解正确标注
2. 确认使用的是 `org.springframework.context.annotation.Lazy`
3. 在 `AnnotationConfigUtils.registerAnnotationConfigProcessors()` 处打断点，确认 `ContextAnnotationAutowireCandidateResolver` 被注册

## 下一步

1. ✅ 运行 `SimpleLazyDebugTest.testSimpleLazyCircularDependency()`
2. ✅ 在关键断点处暂停，观察执行流程
3. ✅ 阅读源码中的中文注释
4. ✅ 运行 `CircularDependencyTest` 的其他测试方法
5. ✅ 阅读 `LAZY_ANNOTATION_SOURCE_CODE_GUIDE.md` 深入理解原理
6. ✅ 阅读 `DEBUG_GUIDE.md` 学习更多调试技巧

## 相关文档

- **LAZY_ANNOTATION_SOURCE_CODE_GUIDE.md** - 完整的源码阅读指南
- **DEBUG_GUIDE.md** - 详细的调试指南
- **BEAN_SCAN_ANALYSIS.md** - Bean 扫描分析
- **ARCHITECTURE.md** - 项目架构说明

---

**祝你学习顺利！🚀**
