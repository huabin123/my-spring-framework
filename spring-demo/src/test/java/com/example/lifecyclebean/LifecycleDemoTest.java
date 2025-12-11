package com.example.lifecyclebean;

import com.example.lifecycle.aop.UserService;
import com.example.lifecycle.config.AppConfig;
import com.example.lifecycle.lifecyclebean.LifecycleBean;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试类，验证Spring核心功能
 * Test class to verify Spring core features
 */
class LifecycleDemoTest {

	@Test
	void testBeanLifecycle() {
		System.out.println("\n=== 测试Bean生命周期 ===");
		AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

		// 验证Bean已创建
		LifecycleBean bean = context.getBean(LifecycleBean.class);
		assertNotNull(bean, "LifecycleBean应该被创建");

		// 使用Bean
		bean.doSomething();

		// 关闭容器
		context.close();
	}

	@Test
	void testAopFunctionality() {
		System.out.println("\n=== 测试AOP功能 ===");
		AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

		// 获取UserService
		UserService userService = context.getBean(UserService.class);
		assertNotNull(userService, "UserService应该被创建");

		// 测试AOP拦截
		String result = userService.getUserInfo("test123");
		assertEquals("User-test123", result, "方法应该返回正确的结果");

		// 测试异常处理
		assertThrows(RuntimeException.class, () -> {
			userService.deleteUser("error");
		}, "应该抛出RuntimeException");

		context.close();
	}

	@Test
	void testContainerStartup() {
		System.out.println("\n=== 测试容器启动流程 ===");
		AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

		// 验证容器已启动
		assertTrue(context.isActive(), "容器应该处于活动状态");
		assertTrue(context.getBeanDefinitionCount() > 0, "容器应该包含Bean定义");

		System.out.println("容器中的Bean数量: " + context.getBeanDefinitionCount());

		context.close();
	}
}
