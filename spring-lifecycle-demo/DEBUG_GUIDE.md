# @Lazy 注解循环依赖调试指南

## 一、测试类说明

我们创建了两个测试类，用于不同的调试场景：

### 1. `SimpleLazyDebugTest.java` - 简化版调试测试（推荐新手）

**特点：**
- 场景简单清晰，只有 2 个 Bean 的循环依赖
- 代码注释详细，每个步骤都有说明
- 适合第一次调试，理解基本流程

**测试方法：**
- `testSimpleLazyCircularDependency()` - 最简单的 @Lazy 循环依赖
- `testConstructorCircularDependency()` - 构造器注入循环依赖
- `testComparisonWithAndWithoutLazy()` - 对比 @Lazy 和早期单例暴露

### 2. `CircularDependencyTest.java` - 完整版测试（推荐进阶）

**特点：**
- 包含 5 种不同的循环依赖场景
- 覆盖属性注入、构造器注入、混合注入
- 包含性能测试

**测试场景：**
1. 属性注入循环依赖 + @Lazy
2. 属性注入循环依赖（无 @Lazy，依赖早期单例暴露）
3. 构造器注入循环依赖 + @Lazy（必须）
4. 混合注入循环依赖
5. 三个 Bean 的循环依赖链

---

## 二、推荐的调试流程

### 第一步：准备工作

1. **确保已添加源码注释**
   - 检查 `ContextAnnotationAutowireCandidateResolver.java` 是否有中文注释
   - 检查 `DefaultListableBeanFactory.java` 是否有中文注释
   - 检查 `AbstractAutowireCapableBeanFactory.java` 是否有中文注释

2. **打开测试类**
   - 推荐先打开 `SimpleLazyDebugTest.java`
   - 阅读类注释和方法注释

### 第二步：设置断点

在以下位置设置断点（按执行顺序）：

#### 断点 1：依赖解析入口
**文件：** `DefaultListableBeanFactory.java`  
**位置：** 第 1335 行  
**方法：** `resolveDependency()`  
**代码：**
```java
Object result = getAutowireCandidateResolver().getLazyResolutionProxyIfNecessary(
        descriptor, requestingBeanName);
```
**观察点：**
- 查看 `descriptor` 的内容，确认是哪个依赖
- 查看 `requestingBeanName`，确认是哪个 Bean 在请求依赖

#### 断点 2：检查 @Lazy 注解
**文件：** `ContextAnnotationAutowireCandidateResolver.java`  
**位置：** 第 78 行  
**方法：** `getLazyResolutionProxyIfNecessary()`  
**代码：**
```java
return (isLazy(descriptor) ? buildLazyResolutionProxy(descriptor, beanName) : null);
```
**观察点：**
- 进入 `isLazy()` 方法，查看如何检测 @Lazy 注解
- 查看返回值，确认是否创建代理

#### 断点 3：判断是否懒加载
**文件：** `ContextAnnotationAutowireCandidateResolver.java`  
**位置：** 第 95 行  
**方法：** `isLazy()`  
**代码：**
```java
for (Annotation ann : descriptor.getAnnotations()) {
    Lazy lazy = AnnotationUtils.getAnnotation(ann, Lazy.class);
    if (lazy != null && lazy.value()) {
        return true;
    }
}
```
**观察点：**
- 查看 `descriptor.getAnnotations()` 的内容
- 确认是否找到了 @Lazy 注解

#### 断点 4：创建懒加载代理
**文件：** `ContextAnnotationAutowireCandidateResolver.java`  
**位置：** 第 148 行  
**方法：** `buildLazyResolutionProxy()`  
**代码：**
```java
protected Object buildLazyResolutionProxy(final DependencyDescriptor descriptor, final @Nullable String beanName) {
```
**观察点：**
- 查看 `descriptor.getDependencyType()`，确认依赖类型
- 观察 TargetSource 的创建
- 观察 ProxyFactory 的创建

#### 断点 5：延迟加载触发点（关键！）
**文件：** `ContextAnnotationAutowireCandidateResolver.java`  
**位置：** 第 170 行（在 `buildLazyResolutionProxy` 方法内的 TargetSource 匿名类中）  
**方法：** `TargetSource.getTarget()`  
**代码：**
```java
public Object getTarget() {
    // 【关键】只有在代理对象的方法首次被调用时，这里才会执行
    Object target = dlbf.doResolveDependency(descriptor, beanName, autowiredBeanNames, null);
    return target;
}
```
**观察点：**
- 这个断点只有在首次调用代理对象的方法时才会触发
- 查看调用栈，确认是从哪里调用的
- 观察真实对象的创建过程

#### 断点 6：早期单例暴露（对比）
**文件：** `AbstractAutowireCapableBeanFactory.java`  
**位置：** 第 619 行  
**方法：** `doCreateBean()`  
**代码：**
```java
boolean earlySingletonExposure = (mbd.isSingleton() && this.allowCircularReferences &&
        isSingletonCurrentlyInCreation(beanName));
if (earlySingletonExposure) {
    addSingletonFactory(beanName, () -> getEarlyBeanReference(beanName, mbd, bean));
}
```
**观察点：**
- 观察哪些 Bean 使用了早期单例暴露
- 对比 @Lazy 和早期单例暴露的区别

### 第三步：开始调试

#### 调试场景 1：简单的 @Lazy 循环依赖

1. **运行测试**
   ```
   右键点击 SimpleLazyDebugTest.testSimpleLazyCircularDependency()
   选择 "Debug 'testSimpleLazyCircularDependency()'"
   ```

2. **观察执行流程**
   
   **阶段 1：创建 BeanA**
   - 程序会在断点 1（`resolveDependency`）暂停
   - 查看 `requestingBeanName` = "beanA"
   - 查看 `descriptor` 的依赖类型 = BeanB
   - 按 F8（Step Over）或 F7（Step Into）继续

   **阶段 2：检查 @Lazy**
   - 程序会在断点 2（`getLazyResolutionProxyIfNecessary`）暂停
   - 按 F7 进入 `isLazy()` 方法
   - 程序会在断点 3（`isLazy`）暂停
   - 观察如何检测 @Lazy 注解
   - 返回 true，表示需要创建代理

   **阶段 3：创建代理对象**
   - 程序会在断点 4（`buildLazyResolutionProxy`）暂停
   - 观察 TargetSource 的创建
   - 观察 ProxyFactory 的创建
   - 按 F8 继续，代理对象创建完成并注入到 BeanA

   **阶段 4：创建 BeanB**
   - BeanB 依赖 BeanA，但没有 @Lazy
   - 程序会再次在断点 1 暂停
   - 这次 `requestingBeanName` = "beanB"
   - 依赖类型 = BeanA
   - 由于没有 @Lazy，会调用 `doResolveDependency()`
   - BeanA 已经创建完成，可以直接注入

   **阶段 5：首次调用代理方法**
   - 测试代码调用 `beanA.callBeanB()`
   - 这会触发代理对象的方法
   - 程序会在断点 5（`TargetSource.getTarget()`）暂停
   - **这是关键时刻！** 真实的 BeanB 对象此时才被创建
   - 查看调用栈，理解整个调用链

3. **验证结果**
   - BeanA 中注入的是 BeanB 的代理对象
   - 首次调用时才创建真实的 BeanB
   - 循环依赖被成功解决

#### 调试场景 2：对比无 @Lazy 的情况

1. **修改代码**
   - 打开 `SimpleLazyDebugTest.java`
   - 找到 `BeanA` 类
   - 注释掉 `@Lazy` 注解：
     ```java
     // @Lazy  // 注释掉这行
     @Autowired
     private BeanB beanB;
     ```

2. **重新运行测试**
   - 观察执行流程的变化
   - 注意：断点 5（`TargetSource.getTarget()`）不会被触发
   - 因为没有创建代理对象

3. **观察早期单例暴露**
   - 程序会在断点 6（`doCreateBean`）暂停
   - 观察 `earlySingletonExposure` 的值
   - 观察 `addSingletonFactory()` 的调用

4. **对比总结**
   - 有 @Lazy：注入代理对象，延迟创建
   - 无 @Lazy：注入真实对象（未完全初始化），早期暴露

#### 调试场景 3：构造器注入循环依赖

1. **运行测试**
   ```
   右键点击 SimpleLazyDebugTest.testConstructorCircularDependency()
   选择 "Debug"
   ```

2. **观察关键点**
   - 构造器注入发生在对象实例化阶段
   - 无法使用早期单例暴露机制
   - 必须使用 @Lazy 创建代理对象

3. **尝试移除 @Lazy**
   - 注释掉 `ConstructorBeanA` 构造器参数上的 @Lazy
   - 重新运行测试
   - 观察 `BeanCurrentlyInCreationException` 异常

---

## 三、调试技巧

### 1. 条件断点

在 `resolveDependency()` 方法中设置条件断点，只观察特定 Bean：

```java
// 断点条件
requestingBeanName != null && requestingBeanName.equals("beanA")
```

### 2. 表达式求值

在断点处暂停时，可以在 "Evaluate Expression" 窗口中输入表达式：

```java
// 查看依赖描述符的所有注解
descriptor.getAnnotations()

// 查看依赖类型
descriptor.getDependencyType()

// 查看是否是代理对象
result.getClass().getName()
```

### 3. 调用栈分析

在断点 5（`TargetSource.getTarget()`）处暂停时，查看完整的调用栈：

```
TargetSource.getTarget()
  ↑
ProxyFactory 生成的代理对象的方法
  ↑
BeanA.callBeanB()
  ↑
SimpleLazyDebugTest.testSimpleLazyCircularDependency()
```

### 4. 变量监视

添加以下变量到 "Watches" 窗口：

- `descriptor.getDependencyType()` - 依赖类型
- `descriptor.getAnnotations()` - 注解列表
- `beanName` - Bean 名称
- `result.getClass().getName()` - 结果对象的类型

---

## 四、常见问题排查

### 问题 1：断点没有触发

**可能原因：**
- 测试类没有正确配置 Spring Boot 测试环境
- Bean 没有被 Spring 容器管理

**解决方法：**
- 确保测试类上有 `@SpringBootTest` 注解
- 确保 Bean 类上有 `@Component` 注解
- 检查包扫描路径是否正确

### 问题 2：代理对象没有创建

**可能原因：**
- @Lazy 注解没有生效
- ContextAnnotationAutowireCandidateResolver 没有配置

**解决方法：**
- 检查 @Lazy 注解是否正确标注
- 在 `AnnotationConfigUtils.registerAnnotationConfigProcessors()` 处打断点
- 确认 ContextAnnotationAutowireCandidateResolver 是否被注册

### 问题 3：循环依赖异常

**可能原因：**
- 构造器注入循环依赖没有使用 @Lazy
- 原型作用域的循环依赖（Spring 无法解决）

**解决方法：**
- 构造器注入必须在至少一个依赖上使用 @Lazy
- 原型作用域的循环依赖需要重构代码

---

## 五、进阶调试

### 1. 源码修改调试

如果你想更深入地理解源码，可以尝试：

1. **添加日志输出**
   ```java
   // 在 buildLazyResolutionProxy() 方法中添加
   System.out.println("创建懒加载代理: " + descriptor.getDependencyType());
   ```

2. **修改逻辑测试**
   ```java
   // 临时修改 isLazy() 方法，强制返回 true
   protected boolean isLazy(DependencyDescriptor descriptor) {
       return true;  // 强制所有依赖都使用懒加载
   }
   ```

### 2. 性能分析

使用 JProfiler 或 VisualVM 分析：

- 代理对象的创建开销
- 首次调用的性能影响
- 后续调用的性能

### 3. 字节码分析

使用 javap 或 IDEA 的 "Show Bytecode" 功能：

- 查看代理对象的字节码
- 理解 CGLIB 或 JDK 动态代理的实现

---

## 六、学习路径建议

### 第一天：基础理解

1. 阅读 `LAZY_ANNOTATION_SOURCE_CODE_GUIDE.md`
2. 运行 `SimpleLazyDebugTest.testSimpleLazyCircularDependency()`
3. 在关键断点处暂停，观察执行流程
4. 理解代理对象的创建和延迟加载

### 第二天：深入源码

1. 阅读 `ContextAnnotationAutowireCandidateResolver` 的源码和注释
2. 阅读 `DefaultListableBeanFactory.resolveDependency()` 的源码和注释
3. 对比 @Lazy 和早期单例暴露的实现
4. 运行 `SimpleLazyDebugTest.testComparisonWithAndWithoutLazy()`

### 第三天：进阶场景

1. 运行 `CircularDependencyTest` 的所有测试方法
2. 理解构造器注入循环依赖为什么必须用 @Lazy
3. 理解三个 Bean 的循环依赖链
4. 尝试自己创建更复杂的循环依赖场景

### 第四天：总结归纳

1. 用自己的话总结 @Lazy 解决循环依赖的原理
2. 画出完整的调用链路图
3. 对比不同循环依赖解决方案的优缺点
4. 思考在实际项目中如何应用

---

## 七、快速参考

### 核心断点位置

| 序号 | 文件 | 行号 | 方法 | 说明 |
|------|------|------|------|------|
| 1 | DefaultListableBeanFactory | 1335 | resolveDependency | 依赖解析入口 |
| 2 | ContextAnnotationAutowireCandidateResolver | 78 | getLazyResolutionProxyIfNecessary | 检查 @Lazy |
| 3 | ContextAnnotationAutowireCandidateResolver | 95 | isLazy | 判断是否懒加载 |
| 4 | ContextAnnotationAutowireCandidateResolver | 148 | buildLazyResolutionProxy | 创建代理 |
| 5 | ContextAnnotationAutowireCandidateResolver | 170 | TargetSource.getTarget | 延迟加载触发 |
| 6 | AbstractAutowireCapableBeanFactory | 619 | doCreateBean | 早期单例暴露 |

### 测试类快速启动

```bash
# 简单测试
右键 SimpleLazyDebugTest.testSimpleLazyCircularDependency() -> Debug

# 完整测试
右键 CircularDependencyTest -> Debug 'CircularDependencyTest'

# 单个场景
右键 CircularDependencyTest.testFieldInjectionWithLazy() -> Debug
```

### 关键观察点

1. **代理对象类型**：包含 "Proxy" 或 "CGLIB" 或 "EnhancerBySpringCGLIB"
2. **真实对象创建时机**：在 `TargetSource.getTarget()` 中
3. **循环依赖验证**：`beanA -> beanB -> beanA` 引用链
4. **性能影响**：首次调用有延迟，后续调用开销很小

---

**祝你调试顺利！如果遇到问题，请参考本文档的"常见问题排查"部分。**
