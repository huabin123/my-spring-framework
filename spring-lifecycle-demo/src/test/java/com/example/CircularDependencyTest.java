package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 循环依赖和 @Lazy 注解测试类
 * 
 * 测试场景：
 * 1. 属性注入循环依赖 + @Lazy（推荐）
 * 2. 属性注入循环依赖（无 @Lazy，依赖早期单例暴露）
 * 3. 构造器注入循环依赖 + @Lazy（必须）
 * 4. 混合注入循环依赖
 * 5. 三个 Bean 的循环依赖
 * 
 * 调试建议：
 * 在以下位置打断点：
 * 1. ContextAnnotationAutowireCandidateResolver.getLazyResolutionProxyIfNecessary() - 第 78 行
 * 2. ContextAnnotationAutowireCandidateResolver.buildLazyResolutionProxy() - 第 148 行
 * 3. TargetSource.getTarget() - 第 170 行（在 buildLazyResolutionProxy 方法内）
 * 4. DefaultListableBeanFactory.resolveDependency() - 第 1335 行
 * 5. AbstractAutowireCapableBeanFactory.doCreateBean() - 第 619 行（早期单例暴露）
 */
public class CircularDependencyTest {

	private AnnotationConfigApplicationContext context;
	private ServiceA serviceA;
	private ServiceB serviceB;
	private ConstructorA constructorA;
	private ConstructorB constructorB;
	private MixedA mixedA;
	private MixedB mixedB;
	private ChainA chainA;
	private ChainB chainB;
	private ChainC chainC;

	@BeforeEach
	public void setup() {
		// 创建 Spring 容器
		context = new AnnotationConfigApplicationContext(TestConfig.class);
		
		// 获取所有测试用的 Bean
		serviceA = context.getBean(ServiceA.class);
		serviceB = context.getBean(ServiceB.class);
		constructorA = context.getBean(ConstructorA.class);
		constructorB = context.getBean(ConstructorB.class);
		mixedA = context.getBean(MixedA.class);
		mixedB = context.getBean(MixedB.class);
		chainA = context.getBean(ChainA.class);
		chainB = context.getBean(ChainB.class);
		chainC = context.getBean(ChainC.class);
	}

	/**
	 * 场景1：属性注入循环依赖 + @Lazy
	 * A 依赖 B（@Lazy），B 依赖 A
	 * 
	 * 预期结果：
	 * - A 和 B 都能正常创建
	 * - A 中注入的是 B 的代理对象
	 * - 首次调用 B 的方法时，才创建真实的 B 对象
	 */
	@Test
	public void testFieldInjectionWithLazy() {
		System.out.println("\n========== 测试场景1：属性注入循环依赖 + @Lazy ==========");
		
		// 验证 Bean 创建成功
		assertNotNull(serviceA);
		assertNotNull(serviceB);
		
		System.out.println("ServiceA 创建成功: " + serviceA.getClass().getName());
		System.out.println("ServiceB 创建成功: " + serviceB.getClass().getName());
		
		// 验证 A 中的 B 是代理对象
		System.out.println("\nServiceA 中的 ServiceB 类型: " + serviceA.getServiceBClass());
		assertTrue(serviceA.getServiceBClass().contains("Proxy") || 
				   serviceA.getServiceBClass().contains("EnhancerBySpringCGLIB"),
				   "ServiceA 中的 ServiceB 应该是代理对象");
		
		// 首次调用 B 的方法（触发真实对象创建）
		System.out.println("\n【关键】首次调用 ServiceB 的方法，触发真实对象创建...");
		String result = serviceA.callServiceB();
		System.out.println("调用结果: " + result);
		
		assertEquals("ServiceB called by ServiceA", result);
		
		// 验证循环依赖
		System.out.println("\n验证循环依赖:");
		System.out.println("ServiceA -> ServiceB -> ServiceA: " + serviceA.testCircularDependency());
		assertTrue(serviceA.testCircularDependency());
	}

	/**
	 * 场景2：属性注入循环依赖（无 @Lazy）
	 * C 依赖 D，D 依赖 C（都不使用 @Lazy）
	 * 
	 * 预期结果：
	 * - 依赖早期单例暴露机制解决循环依赖
	 * - C 和 D 都是真实对象，不是代理
	 */
	@Test
	public void testFieldInjectionWithoutLazy() {
		System.out.println("\n========== 测试场景2：属性注入循环依赖（无 @Lazy） ==========");
		
		ServiceC serviceC = serviceA.getServiceC();
		ServiceD serviceD = serviceB.getServiceD();
		
		assertNotNull(serviceC);
		assertNotNull(serviceD);
		
		System.out.println("ServiceC 创建成功: " + serviceC.getClass().getName());
		System.out.println("ServiceD 创建成功: " + serviceD.getClass().getName());
		
		// 验证不是代理对象
		assertFalse(serviceC.getClass().getName().contains("Proxy"));
		assertFalse(serviceC.getClass().getName().contains("CGLIB"));
		
		System.out.println("\n验证循环依赖:");
		System.out.println("ServiceC -> ServiceD -> ServiceC: " + serviceC.testCircularDependency());
		assertTrue(serviceC.testCircularDependency());
	}

	/**
	 * 场景3：构造器注入循环依赖 + @Lazy（必须）
	 * ConstructorA 依赖 ConstructorB（@Lazy），ConstructorB 依赖 ConstructorA
	 * 
	 * 预期结果：
	 * - 必须使用 @Lazy，否则会抛出 BeanCurrentlyInCreationException
	 * - 构造器参数注入的是代理对象
	 */
	@Test
	public void testConstructorInjectionWithLazy() {
		System.out.println("\n========== 测试场景3：构造器注入循环依赖 + @Lazy ==========");
		
		assertNotNull(constructorA);
		assertNotNull(constructorB);
		
		System.out.println("ConstructorA 创建成功: " + constructorA.getClass().getName());
		System.out.println("ConstructorB 创建成功: " + constructorB.getClass().getName());
		
		// 验证 A 中的 B 是代理对象
		System.out.println("\nConstructorA 中的 ConstructorB 类型: " + constructorA.getConstructorBClass());
		assertTrue(constructorA.getConstructorBClass().contains("Proxy") || 
				   constructorA.getConstructorBClass().contains("CGLIB"),
				   "ConstructorA 中的 ConstructorB 应该是代理对象");
		
		// 调用方法
		System.out.println("\n调用 ConstructorB 的方法...");
		String result = constructorA.callConstructorB();
		System.out.println("调用结果: " + result);
		
		assertEquals("ConstructorB called by ConstructorA", result);
	}

	/**
	 * 场景4：混合注入循环依赖
	 * MixedA 使用构造器注入 MixedB（@Lazy），MixedB 使用属性注入 MixedA
	 * 
	 * 预期结果：
	 * - 构造器注入的 B 是代理对象
	 * - 属性注入的 A 是真实对象
	 */
	@Test
	public void testMixedInjectionCircularDependency() {
		System.out.println("\n========== 测试场景4：混合注入循环依赖 ==========");
		
		assertNotNull(mixedA);
		assertNotNull(mixedB);
		
		System.out.println("MixedA 创建成功: " + mixedA.getClass().getName());
		System.out.println("MixedB 创建成功: " + mixedB.getClass().getName());
		
		// 验证 A 中的 B 是代理对象
		System.out.println("\nMixedA 中的 MixedB 类型: " + mixedA.getMixedBClass());
		assertTrue(mixedA.getMixedBClass().contains("Proxy") || 
				   mixedA.getMixedBClass().contains("CGLIB"));
		
		// 验证 B 中的 A 是真实对象
		System.out.println("MixedB 中的 MixedA 类型: " + mixedB.getMixedAClass());
		assertFalse(mixedB.getMixedAClass().contains("Proxy"));
		
		System.out.println("\n验证循环依赖:");
		assertTrue(mixedA.testCircularDependency());
	}

	/**
	 * 场景5：三个 Bean 的循环依赖链
	 * ChainA -> ChainB -> ChainC -> ChainA
	 * 
	 * 预期结果：
	 * - 使用 @Lazy 打破循环依赖链
	 * - 至少一个依赖需要使用 @Lazy
	 */
	@Test
	public void testThreeBeansCircularDependency() {
		System.out.println("\n========== 测试场景5：三个 Bean 的循环依赖链 ==========");
		
		assertNotNull(chainA);
		assertNotNull(chainB);
		assertNotNull(chainC);
		
		System.out.println("ChainA 创建成功: " + chainA.getClass().getName());
		System.out.println("ChainB 创建成功: " + chainB.getClass().getName());
		System.out.println("ChainC 创建成功: " + chainC.getClass().getName());
		
		// 验证循环依赖链
		System.out.println("\n验证循环依赖链:");
		System.out.println("ChainA -> ChainB: " + (chainA.getChainB() != null));
		System.out.println("ChainB -> ChainC: " + (chainB.getChainC() != null));
		System.out.println("ChainC -> ChainA: " + (chainC.getChainA() != null));
		
		assertTrue(chainA.testCircularDependency());
	}

	/**
	 * 性能测试：对比 @Lazy 和非 @Lazy 的性能差异
	 */
	@Test
	public void testLazyPerformance() {
		System.out.println("\n========== 性能测试：@Lazy vs 非 @Lazy ==========");
		
		int iterations = 10000;
		
		// 测试 @Lazy 代理对象的调用性能
		long lazyStart = System.nanoTime();
		for (int i = 0; i < iterations; i++) {
			serviceA.callServiceB();
		}
		long lazyEnd = System.nanoTime();
		long lazyTime = lazyEnd - lazyStart;
		
		// 测试非 @Lazy 真实对象的调用性能
		ServiceC serviceC = serviceA.getServiceC();
		long normalStart = System.nanoTime();
		for (int i = 0; i < iterations; i++) {
			serviceC.callServiceD();
		}
		long normalEnd = System.nanoTime();
		long normalTime = normalEnd - normalStart;
		
		System.out.println("\n性能对比 (" + iterations + " 次调用):");
		System.out.println("@Lazy 代理对象: " + lazyTime / 1_000_000.0 + " ms");
		System.out.println("非 @Lazy 真实对象: " + normalTime / 1_000_000.0 + " ms");
		System.out.println("性能差异: " + (lazyTime * 100.0 / normalTime - 100) + "%");
	}

	// ==================== 测试用的 Bean 定义 ====================

	/**
	 * Spring 配置类
	 * 使用 @ComponentScan 扫描当前类的内部类
	 */
	@Configuration
	@ComponentScan(basePackageClasses = CircularDependencyTest.class)
	static class TestConfig {
		// 配置类，启用组件扫描
	}

	// ========== 场景1：属性注入 + @Lazy ==========

	@Component
	static class ServiceA {
		@Lazy
		@Autowired
		private ServiceB serviceB;

		@Autowired
		private ServiceC serviceC;

		public String callServiceB() {
			return serviceB.doSomething("ServiceA");
		}

		public String getServiceBClass() {
			return serviceB.getClass().getName();
		}

		public boolean testCircularDependency() {
			return serviceB.getServiceA() == this;
		}

		public ServiceC getServiceC() {
			return serviceC;
		}
	}

	@Component
	static class ServiceB {
		@Autowired
		private ServiceA serviceA;

		@Autowired
		private ServiceD serviceD;

		public String doSomething(String caller) {
			return "ServiceB called by " + caller;
		}

		public ServiceA getServiceA() {
			return serviceA;
		}

		public ServiceD getServiceD() {
			return serviceD;
		}
	}

	// ========== 场景2：属性注入（无 @Lazy） ==========

	@Component
	static class ServiceC {
		@Autowired
		private ServiceD serviceD;

		public String callServiceD() {
			return serviceD.doSomething("ServiceC");
		}

		public boolean testCircularDependency() {
			return serviceD.getServiceC() == this;
		}
	}

	@Component
	static class ServiceD {
		@Autowired
		private ServiceC serviceC;

		public String doSomething(String caller) {
			return "ServiceD called by " + caller;
		}

		public ServiceC getServiceC() {
			return serviceC;
		}
	}

	// ========== 场景3：构造器注入 + @Lazy ==========

	@Component
	static class ConstructorA {
		private final ConstructorB constructorB;

		public ConstructorA(@Lazy ConstructorB constructorB) {
			this.constructorB = constructorB;
			System.out.println("ConstructorA 构造器执行，注入 ConstructorB: " + 
							   constructorB.getClass().getName());
		}

		public String callConstructorB() {
			return constructorB.doSomething("ConstructorA");
		}

		public String getConstructorBClass() {
			return constructorB.getClass().getName();
		}
	}

	@Component
	static class ConstructorB {
		private final ConstructorA constructorA;

		public ConstructorB(ConstructorA constructorA) {
			this.constructorA = constructorA;
			System.out.println("ConstructorB 构造器执行，注入 ConstructorA: " + 
							   constructorA.getClass().getName());
		}

		public String doSomething(String caller) {
			return "ConstructorB called by " + caller;
		}

		public ConstructorA getConstructorA() {
			return constructorA;
		}
	}

	// ========== 场景4：混合注入 ==========

	@Component
	static class MixedA {
		private final MixedB mixedB;

		public MixedA(@Lazy MixedB mixedB) {
			this.mixedB = mixedB;
			System.out.println("MixedA 构造器执行，注入 MixedB: " + mixedB.getClass().getName());
		}

		public String getMixedBClass() {
			return mixedB.getClass().getName();
		}

		public boolean testCircularDependency() {
			return mixedB.getMixedA() == this;
		}
	}

	@Component
	static class MixedB {
		@Autowired
		private MixedA mixedA;

		public MixedA getMixedA() {
			return mixedA;
		}

		public String getMixedAClass() {
			return mixedA.getClass().getName();
		}
	}

	// ========== 场景5：三个 Bean 的循环依赖链 ==========

	@Component
	static class ChainA {
		@Lazy
		@Autowired
		private ChainB chainB;

		public ChainB getChainB() {
			return chainB;
		}

		public boolean testCircularDependency() {
			return chainB != null && 
				   chainB.getChainC() != null && 
				   chainB.getChainC().getChainA() == this;
		}
	}

	@Component
	static class ChainB {
		@Autowired
		private ChainC chainC;

		public ChainC getChainC() {
			return chainC;
		}
	}

	@Component
	static class ChainC {
		@Autowired
		private ChainA chainA;

		public ChainA getChainA() {
			return chainA;
		}
	}
}
