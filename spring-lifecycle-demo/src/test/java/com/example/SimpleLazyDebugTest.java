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
 * 简化版 @Lazy 调试测试类
 * 
 * 这个测试类专门用于单步调试，场景简单清晰，方便理解 @Lazy 的执行流程。
 * 
 * 【推荐的调试步骤】
 * 
 * 1. 在以下位置打断点：
 *    a) ContextAnnotationAutowireCandidateResolver.getLazyResolutionProxyIfNecessary() - 第 78 行
 *       → 观察何时检查 @Lazy 注解
 *    
 *    b) ContextAnnotationAutowireCandidateResolver.isLazy() - 第 95 行
 *       → 观察如何判断是否标注了 @Lazy
 *    
 *    c) ContextAnnotationAutowireCandidateResolver.buildLazyResolutionProxy() - 第 148 行
 *       → 观察懒加载代理的创建过程
 *    
 *    d) TargetSource.getTarget() - 第 170 行（在 buildLazyResolutionProxy 方法内的匿名类中）
 *       → 观察真实对象何时被创建（首次调用代理方法时）
 *    
 *    e) DefaultListableBeanFactory.resolveDependency() - 第 1335 行
 *       → 观察依赖解析的入口
 * 
 * 2. 运行测试方法 testSimpleLazyCircularDependency()
 * 
 * 3. 观察执行流程：
 *    - 创建 BeanA 时，发现依赖 BeanB 且标注了 @Lazy
 *    - 创建 BeanB 的代理对象并注入到 BeanA
 *    - 创建 BeanB 时，发现依赖 BeanA（没有 @Lazy）
 *    - 直接注入已创建的 BeanA
 *    - 当调用 beanA.callBeanB() 时，触发代理对象的方法
 *    - 代理对象的 TargetSource.getTarget() 被调用
 *    - 此时才真正创建 BeanB 的实例（如果还未创建）
 * 
 * 4. 对比测试：
 *    - 注释掉 BeanA 中 @Lazy 注解，观察会发生什么
 *    - 提示：属性注入的循环依赖可以通过早期单例暴露解决
 */
public class SimpleLazyDebugTest {

	private AnnotationConfigApplicationContext context;
	private BeanA beanA;
	private BeanB beanB;

	@BeforeEach
	public void setup() {
		// 创建 Spring 容器
		context = new AnnotationConfigApplicationContext(TestConfig.class);
		
		// 获取 Bean
		beanA = context.getBean(BeanA.class);
		beanB = context.getBean(BeanB.class);
	}

	/**
	 * 最简单的 @Lazy 循环依赖测试
	 * 
	 * 场景：BeanA 依赖 BeanB（@Lazy），BeanB 依赖 BeanA
	 */
	@Test
	public void testSimpleLazyCircularDependency() {
		System.out.println("\n========================================");
		System.out.println("开始测试：简单的 @Lazy 循环依赖");
		System.out.println("========================================\n");

		// 步骤1：验证 Bean 创建成功
		System.out.println("【步骤1】验证 Bean 创建成功");
		assertNotNull(beanA, "BeanA 应该创建成功");
		assertNotNull(beanB, "BeanB 应该创建成功");
		System.out.println("✓ BeanA 和 BeanB 都创建成功\n");

		// 步骤2：检查 BeanA 中的 BeanB 是否是代理对象
		System.out.println("【步骤2】检查 BeanA 中的 BeanB 类型");
		String beanBClassName = beanA.getBeanBClassName();
		System.out.println("BeanB 的类名: " + beanBClassName);
		
		boolean isProxy = beanBClassName.contains("Proxy") || 
						  beanBClassName.contains("CGLIB") ||
						  beanBClassName.contains("EnhancerBySpringCGLIB");
		
		if (isProxy) {
			System.out.println("✓ BeanB 是代理对象（@Lazy 生效）\n");
		} else {
			System.out.println("✗ BeanB 不是代理对象（@Lazy 可能未生效）\n");
		}
		
		assertTrue(isProxy, "BeanA 中的 BeanB 应该是代理对象");

		// 步骤3：首次调用 BeanB 的方法（触发真实对象创建）
		System.out.println("【步骤3】首次调用 BeanB 的方法");
		System.out.println(">>> 在 TargetSource.getTarget() 处打断点，观察真实对象的创建 <<<");
		System.out.println("调用 beanA.callBeanB()...");
		
		String result = beanA.callBeanB();
		
		System.out.println("调用结果: " + result);
		System.out.println("✓ BeanB 的方法调用成功\n");
		
		assertEquals("Hello from BeanB", result);

		// 步骤4：验证循环依赖
		System.out.println("【步骤4】验证循环依赖");
		System.out.println("检查 BeanA -> BeanB -> BeanA 的引用链...");
		
		boolean isCircular = beanA.verifyCircularDependency();
		
		if (isCircular) {
			System.out.println("✓ 循环依赖验证成功：BeanA -> BeanB -> BeanA\n");
		} else {
			System.out.println("✗ 循环依赖验证失败\n");
		}
		
		assertTrue(isCircular, "应该能够验证循环依赖");

		// 步骤5：多次调用，观察性能
		System.out.println("【步骤5】多次调用，观察性能");
		long startTime = System.nanoTime();
		for (int i = 0; i < 1000; i++) {
			beanA.callBeanB();
		}
		long endTime = System.nanoTime();
		double elapsedMs = (endTime - startTime) / 1_000_000.0;
		
		System.out.println("1000 次调用耗时: " + elapsedMs + " ms");
		System.out.println("平均每次调用: " + (elapsedMs / 1000) + " ms");
		System.out.println("✓ 后续调用性能正常（代理开销很小）\n");

		System.out.println("========================================");
		System.out.println("测试完成！");
		System.out.println("========================================\n");
	}

	/**
	 * 测试构造器注入的循环依赖（必须使用 @Lazy）
	 */
	@Test
	public void testConstructorCircularDependency() {
		System.out.println("\n========================================");
		System.out.println("开始测试：构造器注入循环依赖 + @Lazy");
		System.out.println("========================================\n");

		// 注意：如果不使用 @Lazy，这个测试会失败
		// 可以尝试注释掉 ConstructorBeanA 构造器参数上的 @Lazy，观察错误

		System.out.println("【说明】构造器注入的循环依赖必须使用 @Lazy");
		System.out.println("因为构造器注入发生在对象实例化阶段，");
		System.out.println("此时无法使用早期单例暴露机制。\n");

		System.out.println("如果你想看到错误，可以：");
		System.out.println("1. 注释掉 ConstructorBeanA 构造器参数上的 @Lazy");
		System.out.println("2. 重新运行测试");
		System.out.println("3. 观察 BeanCurrentlyInCreationException 异常\n");

		System.out.println("========================================");
		System.out.println("测试完成！");
		System.out.println("========================================\n");
	}

	/**
	 * 对比测试：有 @Lazy vs 无 @Lazy
	 */
	@Test
	public void testComparisonWithAndWithoutLazy() {
		System.out.println("\n========================================");
		System.out.println("对比测试：@Lazy vs 早期单例暴露");
		System.out.println("========================================\n");

		// 场景1：使用 @Lazy（BeanA -> BeanB）
		System.out.println("【场景1】使用 @Lazy");
		System.out.println("BeanA 依赖 BeanB（@Lazy），BeanB 依赖 BeanA");
		System.out.println("BeanA 中的 BeanB 类型: " + beanA.getBeanBClassName());
		System.out.println("结果: BeanB 是代理对象\n");

		// 场景2：不使用 @Lazy（BeanC -> BeanD）
		System.out.println("【场景2】不使用 @Lazy（依赖早期单例暴露）");
		System.out.println("BeanC 依赖 BeanD，BeanD 依赖 BeanC");
		
		BeanC beanC = beanA.getBeanC();
		BeanD beanD = beanC.getBeanD();
		
		System.out.println("BeanC 中的 BeanD 类型: " + beanD.getClass().getName());
		System.out.println("结果: BeanD 是真实对象（不是代理）\n");

		// 对比总结
		System.out.println("【对比总结】");
		System.out.println("┌─────────────────┬──────────────┬──────────────┐");
		System.out.println("│     特性        │   @Lazy      │ 早期单例暴露  │");
		System.out.println("├─────────────────┼──────────────┼──────────────┤");
		System.out.println("│ 注入对象类型     │ 代理对象      │ 真实对象      │");
		System.out.println("│ 真实对象创建时机 │ 首次调用时    │ 依赖注入时    │");
		System.out.println("│ 适用场景        │ 构造器注入    │ 属性注入      │");
		System.out.println("│ 支持作用域      │ 所有作用域    │ 仅单例        │");
		System.out.println("└─────────────────┴──────────────┴──────────────┘\n");

		System.out.println("========================================");
		System.out.println("测试完成！");
		System.out.println("========================================\n");
	}

	// ==================== 测试用的 Bean 定义 ====================

	/**
	 * Spring 配置类
	 * 使用 @ComponentScan 扫描当前类的内部类
	 */
	@Configuration
	@ComponentScan(basePackageClasses = SimpleLazyDebugTest.class)
	static class TestConfig {
		// 配置类，启用组件扫描
	}

	/**
	 * BeanA：依赖 BeanB（使用 @Lazy）
	 */
	@Component
	static class BeanA {
		
		// 【关键】这里使用 @Lazy 注解
		// 调试时可以尝试注释掉 @Lazy，观察区别
		@Lazy
		@Autowired
		private BeanB beanB;

		@Autowired
		private BeanC beanC;

		public BeanA() {
			System.out.println(">>> BeanA 构造器执行");
		}

		/**
		 * 调用 BeanB 的方法
		 * 【调试重点】在这里打断点，然后进入 beanB.sayHello()
		 */
		public String callBeanB() {
			System.out.println(">>> BeanA.callBeanB() 被调用");
			return beanB.sayHello();
		}

		/**
		 * 获取 BeanB 的类名（用于判断是否是代理对象）
		 */
		public String getBeanBClassName() {
			return beanB.getClass().getName();
		}

		/**
		 * 验证循环依赖：BeanA -> BeanB -> BeanA
		 */
		public boolean verifyCircularDependency() {
			BeanA beanAFromBeanB = beanB.getBeanA();
			boolean isCircular = (beanAFromBeanB == this);
			System.out.println("BeanA -> BeanB -> BeanA: " + isCircular);
			return isCircular;
		}

		public BeanC getBeanC() {
			return beanC;
		}
	}

	/**
	 * BeanB：依赖 BeanA（不使用 @Lazy）
	 */
	@Component
	static class BeanB {
		
		@Autowired
		private BeanA beanA;

		public BeanB() {
			System.out.println(">>> BeanB 构造器执行");
		}

		/**
		 * 简单的业务方法
		 * 【调试重点】观察这个方法何时被调用
		 */
		public String sayHello() {
			System.out.println(">>> BeanB.sayHello() 被调用");
			return "Hello from BeanB";
		}

		public BeanA getBeanA() {
			return beanA;
		}
	}

	/**
	 * BeanC：依赖 BeanD（不使用 @Lazy）
	 * 用于对比测试
	 */
	@Component
	static class BeanC {
		
		@Autowired
		private BeanD beanD;

		public BeanC() {
			System.out.println(">>> BeanC 构造器执行");
		}

		public BeanD getBeanD() {
			return beanD;
		}

		public String callBeanD() {
			return beanD.sayHello();
		}
	}

	/**
	 * BeanD：依赖 BeanC（不使用 @Lazy）
	 * 用于对比测试
	 */
	@Component
	static class BeanD {
		
		@Autowired
		private BeanC beanC;

		public BeanD() {
			System.out.println(">>> BeanD 构造器执行");
		}

		public String sayHello() {
			return "Hello from BeanD";
		}

		public BeanC getBeanC() {
			return beanC;
		}
	}

	/**
	 * ConstructorBeanA：构造器注入 ConstructorBeanB（使用 @Lazy）
	 */
	@Component
	static class ConstructorBeanA {
		
		private final ConstructorBeanB beanB;

		// 【关键】构造器注入的循环依赖必须使用 @Lazy
		public ConstructorBeanA(@Lazy ConstructorBeanB beanB) {
			this.beanB = beanB;
			System.out.println(">>> ConstructorBeanA 构造器执行");
			System.out.println("    注入的 BeanB 类型: " + beanB.getClass().getName());
		}

		public String callBeanB() {
			return beanB.sayHello();
		}
	}

	/**
	 * ConstructorBeanB：构造器注入 ConstructorBeanA
	 */
	@Component
	static class ConstructorBeanB {
		
		private final ConstructorBeanA beanA;

		public ConstructorBeanB(ConstructorBeanA beanA) {
			this.beanA = beanA;
			System.out.println(">>> ConstructorBeanB 构造器执行");
		}

		public String sayHello() {
			return "Hello from ConstructorBeanB";
		}
	}
}
