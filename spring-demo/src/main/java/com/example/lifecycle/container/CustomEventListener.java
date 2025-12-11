package com.example.lifecycle.container;

import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 自定义事件监听器
 * Custom event listener
 */
@Component
public class CustomEventListener implements ApplicationListener<CustomApplicationEvent> {

	@Override
	public void onApplicationEvent(CustomApplicationEvent event) {
		System.out.println("   [EventListener] 接收到自定义事件: " + event.getMessage());
	}
}
