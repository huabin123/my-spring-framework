package com.example;

import com.example.lifecycle.aop.UserService;
import com.example.lifecycle.config.AppConfig;
import com.example.lifecycle.container.ApplicationEventPublisherDemo;
import com.example.lifecycle.lifecyclebean.LifecycleBean;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * 主应用程序，演示Spring Framework核心功能
 * Main application demonstrating Spring Framework core features:
 * 1. Bean生命周期 (Bean Lifecycle)
 * 2. 容器启动流程 (Container Startup Process)
 * 3. AOP实现 (AOP Implementation)
 */
public class DemoApplication {

	public static void main(String[] args) {
		System.out.println("========================================");
		System.out.println("Spring Framework 核心功能演示");
		System.out.println("Spring Framework Core Features Demo");
		System.out.println("========================================\n");

		// 创建Spring容器
		System.out.println(">>> 开始创建Spring容器...\n");
		AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

		System.out.println("\n========================================");
		System.out.println("1. Bean生命周期演示 (Bean Lifecycle Demo)");
		System.out.println("========================================");

		// 获取并使用LifecycleBean
		LifecycleBean lifecycleBean = context.getBean(LifecycleBean.class);
		lifecycleBean.doSomething();

		System.out.println("\n========================================");
		System.out.println("2. 容器事件发布演示 (Event Publishing Demo)");
		System.out.println("========================================");

		// 演示事件发布
		ApplicationEventPublisherDemo eventPublisher = context.getBean(ApplicationEventPublisherDemo.class);
		eventPublisher.publishCustomEvent("测试事件消息 - Test Event Message");

		System.out.println("\n========================================");
		System.out.println("3. AOP功能演示 (AOP Demo)");
		System.out.println("========================================");

		// 演示AOP
		UserService userService = context.getBean(UserService.class);

		System.out.println("\n--- 测试1: 正常方法调用 (带@LogExecutionTime注解) ---");
		String userInfo = userService.getUserInfo("12345");
		System.out.println("返回结果: " + userInfo);

		System.out.println("\n--- 测试2: void方法调用 (带@LogExecutionTime注解) ---");
		userService.updateUser("12345", "张三");

		System.out.println("\n--- 测试3: 异常处理演示 ---");
		try {
			userService.deleteUser("error");
		} catch (Exception e) {
			System.out.println("捕获到异常: " + e.getMessage());
		}

		System.out.println("\n========================================");
		System.out.println("4. 容器关闭与Bean销毁 (Container Shutdown)");
		System.out.println("========================================\n");

		// 关闭容器，触发Bean销毁
		context.close();

		System.out.println("\n========================================");
		System.out.println("演示完成！");
		System.out.println("Demo Completed!");
		System.out.println("========================================");
	}
}
