# Spring Bean扫描源码分析

## Bean扫描入口

### 核心类：`ClassPathBeanDefinitionScanner`

**位置**：`spring-context/src/main/java/org/springframework/context/annotation/ClassPathBeanDefinitionScanner.java`

这是Spring组件扫描的核心类，负责扫描类路径并注册Bean定义。

## 调用链路

```
@ComponentScan 注解
    ↓
ConfigurationClassPostProcessor（配置类后置处理器）
    ↓
ComponentScanAnnotationParser（解析@ComponentScan注解）
    ↓
ClassPathBeanDefinitionScanner.scan()  ← 【入口方法】
    ↓
ClassPathBeanDefinitionScanner.doScan()  ← 【核心方法】
    ↓
ClassPathScanningCandidateComponentProvider.findCandidateComponents()
    ↓
扫描类文件并注册Bean定义
```

## 核心方法详解

### 1. scan() - 扫描入口方法

**位置**：`ClassPathBeanDefinitionScanner.java:258`

```java
public int scan(String... basePackages) {
    // 记录扫描开始前的Bean数量
    int beanCountAtScanStart = this.registry.getBeanDefinitionCount();

    // 执行实际的扫描工作（核心方法）
    doScan(basePackages);

    // 如果需要，注册注解配置处理器（如@Autowired、@Value等注解的处理器）
    if (this.includeAnnotationConfig) {
        AnnotationConfigUtils.registerAnnotationConfigProcessors(this.registry);
    }

    // 返回本次扫描新注册的Bean数量
    return (this.registry.getBeanDefinitionCount() - beanCountAtScanStart);
}
```

**作用**：
- Bean扫描的入口方法
- 当使用`@ComponentScan`或调用`context.scan()`时，最终会调用到这个方法
- 返回本次扫描注册的Bean数量

### 2. doScan() - 核心扫描方法

**位置**：`ClassPathBeanDefinitionScanner.java:297`

```java
protected Set<BeanDefinitionHolder> doScan(String... basePackages) {
    Assert.notEmpty(basePackages, "At least one base package must be specified");
    Set<BeanDefinitionHolder> beanDefinitions = new LinkedHashSet<>();
    
    // 遍历每个基础包
    for (String basePackage : basePackages) {
        // 【步骤1】查找候选组件
        Set<BeanDefinition> candidates = findCandidateComponents(basePackage);
        
        for (BeanDefinition candidate : candidates) {
            // 【步骤2】解析作用域元数据
            ScopeMetadata scopeMetadata = this.scopeMetadataResolver.resolveScopeMetadata(candidate);
            candidate.setScope(scopeMetadata.getScopeName());
            
            // 【步骤3】生成Bean名称
            String beanName = this.beanNameGenerator.generateBeanName(candidate, this.registry);
            
            // 【步骤4】后处理Bean定义
            if (candidate instanceof AbstractBeanDefinition) {
                postProcessBeanDefinition((AbstractBeanDefinition) candidate, beanName);
            }
            
            // 【步骤5】处理通用注解
            if (candidate instanceof AnnotatedBeanDefinition) {
                AnnotationConfigUtils.processCommonDefinitionAnnotations((AnnotatedBeanDefinition) candidate);
            }
            
            // 【步骤6】检查候选Bean
            if (checkCandidate(beanName, candidate)) {
                BeanDefinitionHolder definitionHolder = new BeanDefinitionHolder(candidate, beanName);
                
                // 【步骤7】应用作用域代理模式
                definitionHolder = AnnotationConfigUtils.applyScopedProxyMode(
                    scopeMetadata, definitionHolder, this.registry);
                
                beanDefinitions.add(definitionHolder);
                
                // 【步骤8】注册Bean定义
                registerBeanDefinition(definitionHolder, this.registry);
            }
        }
    }
    return beanDefinitions;
}
```

## 扫描流程详解

### 步骤1：查找候选组件

**方法**：`findCandidateComponents(basePackage)`

**作用**：
- 扫描指定包路径下的所有类文件
- 通过类型过滤器识别候选Bean
- 默认识别带有`@Component`、`@Service`、`@Repository`、`@Controller`等注解的类

**实现**：
```java
// 将包名转换为资源路径：com.example -> classpath*:com/example/**/*.class
String packageSearchPath = ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX +
    resolveBasePackage(basePackage) + '/' + this.resourcePattern;

// 扫描所有匹配的类文件
Resource[] resources = getResourcePatternResolver().getResources(packageSearchPath);

// 遍历每个类文件，检查是否符合过滤条件
for (Resource resource : resources) {
    MetadataReader metadataReader = getMetadataReaderFactory().getMetadataReader(resource);
    if (isCandidateComponent(metadataReader)) {
        // 创建Bean定义
        ScannedGenericBeanDefinition sbd = new ScannedGenericBeanDefinition(metadataReader);
        candidates.add(sbd);
    }
}
```

### 步骤2：解析作用域元数据

**方法**：`scopeMetadataResolver.resolveScopeMetadata(candidate)`

**作用**：
- 处理`@Scope`注解
- 确定Bean的作用域（singleton、prototype、request、session等）
- 默认作用域为singleton

### 步骤3：生成Bean名称

**方法**：`beanNameGenerator.generateBeanName(candidate, registry)`

**作用**：
- 根据类名生成Bean的名称
- 默认规则：类名首字母小写
- 例如：`UserService` → `userService`
- 可以通过`@Component("customName")`自定义Bean名称

### 步骤4：后处理Bean定义

**方法**：`postProcessBeanDefinition(candidate, beanName)`

**作用**：
- 设置Bean定义的默认值
- 包括：autowire模式、依赖检查、初始化方法、销毁方法等

### 步骤5：处理通用注解

**方法**：`AnnotationConfigUtils.processCommonDefinitionAnnotations(candidate)`

**作用**：
处理以下注解：
- `@Lazy` - 延迟初始化
- `@Primary` - 优先注入
- `@DependsOn` - 依赖关系
- `@Role` - Bean角色
- `@Description` - Bean描述

### 步骤6：检查候选Bean

**方法**：`checkCandidate(beanName, candidate)`

**作用**：
- 检查Bean名称是否已存在
- 检查是否可以覆盖已有的Bean定义
- 避免Bean名称冲突

### 步骤7：应用作用域代理模式

**方法**：`AnnotationConfigUtils.applyScopedProxyMode(scopeMetadata, definitionHolder, registry)`

**作用**：
- 为特定作用域的Bean创建代理
- 主要用于request、session等作用域
- 确保在singleton Bean中注入prototype Bean时的正确性

### 步骤8：注册Bean定义

**方法**：`registerBeanDefinition(definitionHolder, registry)`

**作用**：
- 将Bean定义注册到BeanFactory中
- 存储在BeanDefinitionRegistry中
- 后续容器启动时会根据这些定义创建Bean实例

## 类型过滤器

### 默认过滤器

Spring默认会识别以下注解：

1. **@Component** - 通用组件
2. **@Repository** - 数据访问层组件
3. **@Service** - 业务逻辑层组件
4. **@Controller** - 控制层组件
5. **@Configuration** - 配置类
6. **@ManagedBean** - Java EE托管Bean
7. **@Named** - JSR-330命名组件

### 自定义过滤器

可以通过`@ComponentScan`的`includeFilters`和`excludeFilters`属性自定义过滤规则：

```java
@ComponentScan(
    basePackages = "com.example",
    includeFilters = @Filter(type = FilterType.ANNOTATION, classes = MyCustomAnnotation.class),
    excludeFilters = @Filter(type = FilterType.REGEX, pattern = ".*Test.*")
)
```

## 使用示例

### 示例1：使用@ComponentScan

```java
@Configuration
@ComponentScan("com.example")
public class AppConfig {
    // Spring会自动扫描com.example包及其子包下的所有组件
}
```

### 示例2：编程式扫描

```java
AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
context.scan("com.example");
context.refresh();
```

### 示例3：自定义扫描器

```java
ClassPathBeanDefinitionScanner scanner = new ClassPathBeanDefinitionScanner(registry);
scanner.addIncludeFilter(new AnnotationTypeFilter(MyAnnotation.class));
int beanCount = scanner.scan("com.example");
System.out.println("扫描到 " + beanCount + " 个Bean");
```

## 性能优化建议

1. **精确指定扫描包路径**
   - 避免扫描过大的包路径（如只指定`com`）
   - 使用具体的包路径（如`com.example.service`）

2. **使用过滤器减少扫描范围**
   - 使用`excludeFilters`排除不需要的类
   - 使用`includeFilters`只包含特定的类

3. **避免重复扫描**
   - 多个配置类不要扫描相同的包路径
   - 使用`@Import`导入配置类而不是重复扫描

## 调试技巧

### 1. 查看扫描到的Bean

```java
@Configuration
@ComponentScan("com.example")
public class AppConfig {
    
    @Bean
    public BeanFactoryPostProcessor beanScanner() {
        return beanFactory -> {
            String[] beanNames = beanFactory.getBeanDefinitionNames();
            System.out.println("扫描到的Bean数量: " + beanNames.length);
            for (String beanName : beanNames) {
                System.out.println("  - " + beanName);
            }
        };
    }
}
```

### 2. 启用DEBUG日志

在`application.properties`中添加：
```properties
logging.level.org.springframework.context.annotation=DEBUG
```

### 3. 断点调试

在以下位置设置断点：
- `ClassPathBeanDefinitionScanner.scan()` - 扫描入口
- `ClassPathBeanDefinitionScanner.doScan()` - 核心逻辑
- `ClassPathScanningCandidateComponentProvider.findCandidateComponents()` - 查找候选组件

## 总结

### 关键要点

1. **入口方法**：`ClassPathBeanDefinitionScanner.scan()`
2. **核心方法**：`ClassPathBeanDefinitionScanner.doScan()`
3. **扫描流程**：查找 → 解析 → 生成名称 → 处理注解 → 检查 → 注册
4. **默认识别**：`@Component`及其派生注解
5. **可扩展性**：支持自定义过滤器和Bean名称生成器

### 源码位置

- **核心类**：`org.springframework.context.annotation.ClassPathBeanDefinitionScanner`
- **父类**：`org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider`
- **配置解析**：`org.springframework.context.annotation.ComponentScanAnnotationParser`

### 相关类

- `AnnotationConfigApplicationContext` - 注解配置应用上下文
- `ConfigurationClassPostProcessor` - 配置类后置处理器
- `AnnotationBeanNameGenerator` - Bean名称生成器
- `AnnotationScopeMetadataResolver` - 作用域元数据解析器

---

**已添加中文注释的源码文件**：
- `spring-context/src/main/java/org/springframework/context/annotation/ClassPathBeanDefinitionScanner.java`

**注释位置**：
- 类注释：第38-84行
- `scan()`方法：第246-273行
- `doScan()`方法：第275-344行
