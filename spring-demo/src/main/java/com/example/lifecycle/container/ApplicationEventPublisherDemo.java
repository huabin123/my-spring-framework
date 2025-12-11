package com.example.lifecycle.container;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.stereotype.Component;

/**
 * 演示事件发布机制
 * Demonstrates event publishing mechanism
 */
@Component
public class ApplicationEventPublisherDemo implements ApplicationEventPublisherAware {

	private ApplicationEventPublisher eventPublisher;

	@Override
	public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
		this.eventPublisher = applicationEventPublisher;
		System.out.println("   [Container] ApplicationEventPublisher注入完成");
	}

	public void publishCustomEvent(String message) {
		System.out.println("\n>>> 发布自定义事件: " + message);
		eventPublisher.publishEvent(new CustomApplicationEvent(this, message));
	}
}
