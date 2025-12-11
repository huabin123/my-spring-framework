package com.example.lifecycle.lifecyclebean;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

/**
 * 自定义BeanPostProcessor，在Bean初始化前后执行
 * Custom BeanPostProcessor that executes before and after bean initialization
 */
@Component
public class CustomBeanPostProcessor implements BeanPostProcessor {

	@Override
	public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
		if (bean instanceof LifecycleBean) {
			System.out.println("   [BeanPostProcessor] postProcessBeforeInitialization - 初始化前处理: " + beanName);
		}
		return bean;
	}

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
		if (bean instanceof LifecycleBean) {
			System.out.println("   [BeanPostProcessor] postProcessAfterInitialization - 初始化后处理: " + beanName);
		}
		return bean;
	}
}
