package com.example.lifecycle.container;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * 监听容器刷新完成事件
 * Listens to container refresh completion event
 */
@Component
public class ContainerStartupListener implements ApplicationListener<ContextRefreshedEvent> {

	@Override
	public void onApplicationEvent(ContextRefreshedEvent event) {
		System.out.println("\n=== 容器启动完成事件 - Container Refresh Completed ===");
		System.out.println("ApplicationContext: " + event.getApplicationContext().getDisplayName());
		System.out.println("Bean定义数量: " + event.getApplicationContext().getBeanDefinitionCount());
	}
}
