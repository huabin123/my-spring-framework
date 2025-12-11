package com.example.lifecycle.advanced;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 高级特性演示
 * Advanced features demonstration
 *
 * 演示内容：
 * 1. @Lazy 延迟初始化
 * 2. @Scope 作用域配置
 * 3. @Value 属性注入
 * 4. @Autowired 依赖注入
 */
@Component
@Lazy  // 延迟初始化，只有在第一次使用时才创建
@Scope("prototype")  // 原型作用域，每次获取都创建新实例
public class AdvancedFeaturesDemo {

	@Value("${demo.name:Spring Framework Demo}")
	private String demoName;

	@Value("${demo.version:1.0.0}")
	private String version;

	private final DependencyService dependencyService;

	/**
	 * 构造器注入（推荐方式）
	 * Constructor injection (recommended approach)
	 */
	@Autowired
	public AdvancedFeaturesDemo(DependencyService dependencyService) {
		System.out.println("   [Advanced] 构造器注入 - Constructor injection");
		this.dependencyService = dependencyService;
	}

	@PostConstruct
	public void init() {
		System.out.println("   [Advanced] 初始化完成 - Initialization completed");
		System.out.println("   [Advanced] Demo名称: " + demoName);
		System.out.println("   [Advanced] 版本: " + version);
	}

	public void demonstrate() {
		System.out.println("\n=== 高级特性演示 ===");
		System.out.println("1. 延迟初始化 (@Lazy): 只在首次使用时创建Bean");
		System.out.println("2. 原型作用域 (@Scope): 每次获取都是新实例");
		System.out.println("3. 属性注入 (@Value): " + demoName + " v" + version);
		System.out.println("4. 依赖注入 (@Autowired): " + dependencyService.getServiceInfo());
	}
}

/**
 * 依赖服务类
 * Dependency service class
 */
@Component
class DependencyService {

	public DependencyService() {
		System.out.println("   [DependencyService] 创建 - Created");
	}

	public String getServiceInfo() {
		return "依赖服务已注入 - Dependency service injected";
	}
}
