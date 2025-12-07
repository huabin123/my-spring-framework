# @Lazy 注解解决循环依赖的源码阅读指南

## 一、@Lazy 注解解决循环依赖的底层原理

### 1.1 核心思想

@Lazy 注解通过**延迟依赖解析**的方式解决循环依赖问题。当依赖注入点标注了 @Lazy 注解时，Spring 不会立即创建真实的 Bean 实例，而是注入一个**懒加载代理对象**。只有在首次调用该代理对象的方法时，才会触发真实 Bean 的创建。

### 1.2 解决循环依赖的原理

假设有如下循环依赖场景：

```java
@Component
class A {
    @Lazy
    @Autowired
    private B b;  // 标注了 @Lazy
}

@Component
class B {
    @Autowired
    private A a;  // 没有标注 @Lazy
}
```

**执行流程：**

1. **创建 A**：
   - Spring 开始创建 Bean A
   - 发现 A 依赖 B，且标注了 @Lazy
   - 不创建真实的 B 对象，而是创建 B 的**代理对象**并注入到 A 中
   - 此时 B 还未创建，但 A 已经完成了依赖注入

2. **创建 B**：
   - Spring 开始创建 Bean B
   - 发现 B 依赖 A，且没有标注 @Lazy
   - 由于 A 已经创建完成，可以直接注入到 B 中
   - B 创建完成

3. **首次调用**：
   - 当 A 首次调用 `b.someMethod()` 时
   - 代理对象的方法被触发
   - 此时才真正创建 B 的实例（如果还未创建）
   - 代理对象将方法调用转发给真实的 B 对象

**关键点：**
- A 注入的是 B 的代理对象，不是真实的 B 对象
- 代理对象的创建不依赖于真实 B 对象的存在
- 真实 B 对象的创建被延迟到首次调用时
- 这样就打破了"A 创建依赖 B 创建，B 创建依赖 A 创建"的死锁

### 1.3 与早期单例暴露的对比

Spring 还有另一种解决循环依赖的机制：**早期单例暴露（三级缓存）**

| 特性 | @Lazy 机制 | 早期单例暴露 |
|------|-----------|-------------|
| 注入对象 | 代理对象 | 未完全初始化的真实对象 |
| 真实对象创建时机 | 首次调用时 | 依赖注入时 |
| 适用场景 | 构造器注入循环依赖 | 属性注入循环依赖 |
| 支持的作用域 | 所有作用域 | 仅单例 |
| 性能影响 | 首次调用有延迟 | 创建时全部完成 |

---

## 二、源码阅读链路

### 2.1 完整调用链路图

```
容器启动
  ↓
AnnotationConfigUtils.registerAnnotationConfigProcessors()
  ├─ 配置 ContextAnnotationAutowireCandidateResolver（@Lazy 支持的关键）
  └─ 注册 AutowiredAnnotationBeanPostProcessor（处理 @Autowired）
  ↓
Bean 创建流程
  ↓
AbstractAutowireCapableBeanFactory.doCreateBean()
  ├─ 实例化 Bean
  ├─ 早期单例暴露（三级缓存）
  └─ populateBean()（属性填充）
      ↓
AutowiredAnnotationBeanPostProcessor.postProcessProperties()
  ↓
InjectionMetadata.inject()
  ↓
DefaultListableBeanFactory.resolveDependency()  ← 【@Lazy 关键入口】
  ├─ 调用 AutowireCandidateResolver.getLazyResolutionProxyIfNecessary()
  │   ↓
  │   ContextAnnotationAutowireCandidateResolver.getLazyResolutionProxyIfNecessary()
  │   ├─ isLazy()：检查是否标注了 @Lazy
  │   └─ buildLazyResolutionProxy()：创建懒加载代理
  │       ├─ 创建 TargetSource（延迟获取真实对象）
  │       └─ 使用 ProxyFactory 创建代理对象
  │           ├─ JDK 动态代理（接口）
  │           └─ CGLIB 代理（类）
  │
  └─ 如果没有 @Lazy，调用 doResolveDependency()
      └─ 正常解析依赖，创建真实对象
  ↓
首次调用代理对象的方法
  ↓
TargetSource.getTarget()
  ↓
DefaultListableBeanFactory.doResolveDependency()
  └─ 此时才真正创建真实的 Bean 对象
```

### 2.2 核心源码文件及关键方法

#### 2.2.1 配置阶段

**文件：** `org.springframework.context.annotation.AnnotationConfigUtils`

**关键方法：** `registerAnnotationConfigProcessors(BeanDefinitionRegistry registry, Object source)`

**作用：** 配置 `ContextAnnotationAutowireCandidateResolver`，这是 @Lazy 注解支持的基础

**位置：** 第 156-159 行

```java
// 【配置 ContextAnnotationAutowireCandidateResolver - @Lazy 注解支持的关键配置】
if (!(beanFactory.getAutowireCandidateResolver() instanceof ContextAnnotationAutowireCandidateResolver)) {
    beanFactory.setAutowireCandidateResolver(new ContextAnnotationAutowireCandidateResolver());
}
```

---

#### 2.2.2 依赖解析入口

**文件：** `org.springframework.beans.factory.support.DefaultListableBeanFactory`

**关键方法：** `resolveDependency(DependencyDescriptor descriptor, String requestingBeanName, ...)`

**作用：** 依赖注入的核心入口，判断是否需要创建懒加载代理

**位置：** 第 1317-1343 行

**关键代码：**
```java
// 【@Lazy 注解处理的关键点】
// 尝试获取懒加载代理，如果依赖注入点标注了 @Lazy，则返回代理对象
Object result = getAutowireCandidateResolver().getLazyResolutionProxyIfNecessary(
        descriptor, requestingBeanName);
if (result == null) {
    // 如果没有标注 @Lazy，则执行正常的依赖解析逻辑
    result = doResolveDependency(descriptor, requestingBeanName, autowiredBeanNames, typeConverter);
}
return result;
```

---

#### 2.2.3 懒加载代理创建

**文件：** `org.springframework.context.annotation.ContextAnnotationAutowireCandidateResolver`

**关键方法：**
1. `getLazyResolutionProxyIfNecessary(DependencyDescriptor descriptor, String beanName)`
2. `isLazy(DependencyDescriptor descriptor)`
3. `buildLazyResolutionProxy(DependencyDescriptor descriptor, String beanName)`

**位置：** 第 56-211 行

**核心逻辑：**

```java
// 1. 入口方法：判断是否需要创建懒加载代理
public Object getLazyResolutionProxyIfNecessary(DependencyDescriptor descriptor, String beanName) {
    return (isLazy(descriptor) ? buildLazyResolutionProxy(descriptor, beanName) : null);
}

// 2. 判断是否标注了 @Lazy
protected boolean isLazy(DependencyDescriptor descriptor) {
    // 检查字段或参数上的 @Lazy 注解
    for (Annotation ann : descriptor.getAnnotations()) {
        Lazy lazy = AnnotationUtils.getAnnotation(ann, Lazy.class);
        if (lazy != null && lazy.value()) {
            return true;
        }
    }
    return false;
}

// 3. 构建懒加载代理对象（核心实现）
protected Object buildLazyResolutionProxy(DependencyDescriptor descriptor, String beanName) {
    // 创建 TargetSource，用于延迟获取真实对象
    TargetSource ts = new TargetSource() {
        @Override
        public Object getTarget() {
            // 【关键】只有在代理对象的方法首次被调用时，这里才会执行
            // 此时才真正解析依赖，创建真实的 Bean 对象
            Object target = dlbf.doResolveDependency(descriptor, beanName, autowiredBeanNames, null);
            return target;
        }
    };
    
    // 使用 ProxyFactory 创建代理对象
    ProxyFactory pf = new ProxyFactory();
    pf.setTargetSource(ts);
    if (dependencyType.isInterface()) {
        pf.addInterface(dependencyType);  // JDK 动态代理
    }
    return pf.getProxy(dlbf.getBeanClassLoader());  // 或 CGLIB 代理
}
```

---

#### 2.2.4 实际依赖解析

**文件：** `org.springframework.beans.factory.support.DefaultListableBeanFactory`

**关键方法：** `doResolveDependency(DependencyDescriptor descriptor, String beanName, ...)`

**作用：** 执行真正的依赖解析逻辑，查找并创建 Bean 实例

**位置：** 第 1365-1400+ 行

**执行时机：**
- 没有 @Lazy：在 Bean 创建过程中立即执行
- 有 @Lazy：在代理对象首次被调用时执行（通过 TargetSource.getTarget()）

---

#### 2.2.5 早期单例暴露（对比）

**文件：** `org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory`

**关键方法：** `doCreateBean(String beanName, RootBeanDefinition mbd, Object[] args)`

**位置：** 第 604-629 行

**作用：** Spring 解决循环依赖的另一种机制（三级缓存）

```java
// 【早期单例暴露 - Spring 解决循环依赖的传统机制】
boolean earlySingletonExposure = (mbd.isSingleton() && this.allowCircularReferences &&
        isSingletonCurrentlyInCreation(beanName));
if (earlySingletonExposure) {
    // 将当前 Bean 的 ObjectFactory 加入三级缓存
    // 当其他 Bean 需要依赖该 Bean 时，会调用该 ObjectFactory 获取早期引用
    addSingletonFactory(beanName, () -> getEarlyBeanReference(beanName, mbd, bean));
}
```

---

## 三、源码阅读步骤建议

### 3.1 第一遍：理解配置和入口

1. **阅读 `AnnotationConfigUtils.registerAnnotationConfigProcessors()`**
   - 理解 `ContextAnnotationAutowireCandidateResolver` 是如何被配置的
   - 位置：`spring-context/src/main/java/org/springframework/context/annotation/AnnotationConfigUtils.java:156-159`

2. **阅读 `DefaultListableBeanFactory.resolveDependency()`**
   - 理解依赖解析的入口逻辑
   - 重点关注 `getLazyResolutionProxyIfNecessary()` 的调用
   - 位置：`spring-beans/src/main/java/org/springframework/beans/factory/support/DefaultListableBeanFactory.java:1317-1343`

### 3.2 第二遍：深入懒加载代理创建

3. **阅读 `ContextAnnotationAutowireCandidateResolver` 的三个核心方法**
   - `getLazyResolutionProxyIfNecessary()`：入口方法
   - `isLazy()`：判断是否需要懒加载
   - `buildLazyResolutionProxy()`：创建代理对象
   - 位置：`spring-context/src/main/java/org/springframework/context/annotation/ContextAnnotationAutowireCandidateResolver.java:56-211`

4. **重点理解 `buildLazyResolutionProxy()` 中的 TargetSource**
   - 理解 `getTarget()` 方法的延迟执行机制
   - 理解代理对象如何通过 `ProxyFactory` 创建

### 3.3 第三遍：对比两种循环依赖解决方案

5. **阅读 `AbstractAutowireCapableBeanFactory.doCreateBean()`**
   - 理解早期单例暴露的机制
   - 对比 @Lazy 和早期单例暴露的区别
   - 位置：`spring-beans/src/main/java/org/springframework/beans/factory/support/AbstractAutowireCapableBeanFactory.java:604-629`

6. **阅读 `DefaultListableBeanFactory.doResolveDependency()`**
   - 理解正常的依赖解析流程
   - 理解在 @Lazy 场景下，该方法何时被调用
   - 位置：`spring-beans/src/main/java/org/springframework/beans/factory/support/DefaultListableBeanFactory.java:1365-1400+`

### 3.4 第四遍：调试验证

7. **创建测试用例**
   - 创建循环依赖的 Bean（一个标注 @Lazy，一个不标注）
   - 在关键方法上打断点：
     - `ContextAnnotationAutowireCandidateResolver.getLazyResolutionProxyIfNecessary()`
     - `ContextAnnotationAutowireCandidateResolver.buildLazyResolutionProxy()`
     - `TargetSource.getTarget()`
   - 观察代理对象的创建和真实对象的延迟加载

8. **对比测试**
   - 测试有 @Lazy 和没有 @Lazy 的区别
   - 测试构造器注入循环依赖（必须使用 @Lazy）
   - 测试属性注入循环依赖（可以使用早期单例暴露）

---

## 四、调试断点建议

### 4.1 关键断点位置

1. **配置阶段**
   - `AnnotationConfigUtils.registerAnnotationConfigProcessors()` 第 158 行
   - 观察 `ContextAnnotationAutowireCandidateResolver` 的注册

2. **依赖解析入口**
   - `DefaultListableBeanFactory.resolveDependency()` 第 1335 行
   - 观察 `getLazyResolutionProxyIfNecessary()` 的调用和返回值

3. **懒加载判断**
   - `ContextAnnotationAutowireCandidateResolver.isLazy()` 第 95 行
   - 观察 @Lazy 注解的检测逻辑

4. **代理创建**
   - `ContextAnnotationAutowireCandidateResolver.buildLazyResolutionProxy()` 第 148 行
   - 观察 TargetSource 和 ProxyFactory 的创建

5. **延迟加载触发**
   - `TargetSource.getTarget()` 第 170 行（在 buildLazyResolutionProxy 方法内）
   - 观察真实对象的创建时机

### 4.2 调试技巧

1. **条件断点**
   - 在 `resolveDependency()` 中设置条件断点：`descriptor.getDependencyName().contains("你的Bean名称")`
   - 只观察特定 Bean 的依赖解析过程

2. **表达式求值**
   - 在断点处求值：`descriptor.getAnnotations()`
   - 查看依赖注入点上的所有注解

3. **调用栈分析**
   - 在 `getTarget()` 方法处暂停时，查看完整的调用栈
   - 理解从代理方法调用到真实对象创建的完整流程

---

## 五、常见问题解答

### 5.1 @Lazy 能解决所有循环依赖吗？

**答：** 不能。@Lazy 主要解决以下场景的循环依赖：
- ✅ 构造器注入的循环依赖（必须使用 @Lazy）
- ✅ 属性注入的循环依赖（可选，也可以用早期单例暴露）
- ❌ 原型（Prototype）作用域的循环依赖（Spring 无法解决）

### 5.2 @Lazy 代理对象的性能影响？

**答：** 
- **首次调用**：有一定性能开销，因为需要创建真实对象
- **后续调用**：性能接近直接调用，代理开销很小
- **建议**：仅在必要时使用 @Lazy，不要滥用

### 5.3 @Lazy 代理对象的类型是什么？

**答：**
- 如果依赖类型是**接口**：使用 **JDK 动态代理**
- 如果依赖类型是**类**：使用 **CGLIB 代理**
- 代理对象实现了与目标对象相同的接口或继承了目标类

### 5.4 为什么构造器注入循环依赖必须用 @Lazy？

**答：** 因为构造器注入发生在对象实例化阶段，此时对象还未创建，无法使用早期单例暴露机制。而 @Lazy 可以在构造器参数上标注，注入代理对象，从而打破循环依赖。

### 5.5 @Lazy 和 @Scope("prototype") 能一起用吗？

**答：** 可以一起使用，但要注意：
- 每次调用代理对象的方法时，都会创建一个新的原型实例
- 这可能不是你想要的行为，需要谨慎使用

---

## 六、总结

### 6.1 @Lazy 解决循环依赖的核心要点

1. **延迟创建**：真实对象的创建被延迟到首次调用时
2. **代理注入**：注入的是代理对象，不是真实对象
3. **打破循环**：代理对象的创建不依赖于真实对象，从而打破循环依赖链
4. **透明使用**：对使用者来说，代理对象和真实对象的使用方式完全相同

### 6.2 源码阅读的关键类

| 类名 | 作用 | 关键方法 |
|------|------|---------|
| `AnnotationConfigUtils` | 配置 @Lazy 支持 | `registerAnnotationConfigProcessors()` |
| `ContextAnnotationAutowireCandidateResolver` | @Lazy 核心实现 | `getLazyResolutionProxyIfNecessary()`<br>`buildLazyResolutionProxy()` |
| `DefaultListableBeanFactory` | 依赖解析入口 | `resolveDependency()`<br>`doResolveDependency()` |
| `AbstractAutowireCapableBeanFactory` | Bean 创建流程 | `doCreateBean()` |

### 6.3 学习建议

1. **先理解原理**：在阅读源码前，先理解 @Lazy 解决循环依赖的基本原理
2. **循序渐进**：按照本文档的阅读步骤，从配置到执行，逐步深入
3. **动手调试**：创建测试用例，打断点调试，观察实际执行流程
4. **对比学习**：对比 @Lazy 和早期单例暴露两种机制的区别
5. **总结归纳**：阅读完源码后，用自己的话总结核心逻辑

---

## 七、参考资源

- Spring Framework 官方文档：https://docs.spring.io/spring-framework/reference/
- Spring 源码仓库：https://github.com/spring-projects/spring-framework
- 相关源码文件：
  - `spring-context/src/main/java/org/springframework/context/annotation/ContextAnnotationAutowireCandidateResolver.java`
  - `spring-beans/src/main/java/org/springframework/beans/factory/support/DefaultListableBeanFactory.java`
  - `spring-beans/src/main/java/org/springframework/beans/factory/support/AbstractAutowireCapableBeanFactory.java`
  - `spring-context/src/main/java/org/springframework/context/annotation/AnnotationConfigUtils.java`

---

**文档版本：** 1.0  
**创建日期：** 2025-11-21  
**适用 Spring 版本：** 5.x / 6.x
