package com.example.container;

import org.springframework.context.ApplicationEvent;

/**
 * 自定义应用事件
 * Custom application event
 */
public class CustomApplicationEvent extends ApplicationEvent {

	private final String message;

	public CustomApplicationEvent(Object source, String message) {
		super(source);
		this.message = message;
	}

	public String getMessage() {
		return message;
	}
}
