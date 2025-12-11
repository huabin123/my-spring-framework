package com.example.lifecycle.lifecyclebean;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.*;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

/**
 * 演示Spring Bean的完整生命周期
 * Demonstrates the complete lifecycle of a Spring Bean
 */
@Component
public class LifecycleBean implements BeanNameAware, BeanFactoryAware,
		ApplicationContextAware, InitializingBean, DisposableBean {

	private String beanName;
	private BeanFactory beanFactory;
	private ApplicationContext applicationContext;

	public LifecycleBean() {
		System.out.println("1. 构造器执行 - Constructor called");
	}

	@Override
	public void setBeanName(String name) {
		this.beanName = name;
		System.out.println("2. BeanNameAware.setBeanName() - Bean名称: " + name);
	}

	@Override
	public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
		this.beanFactory = beanFactory;
		System.out.println("3. BeanFactoryAware.setBeanFactory() - BeanFactory注入");
	}

	@Override
	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		this.applicationContext = applicationContext;
		System.out.println("4. ApplicationContextAware.setApplicationContext() - ApplicationContext注入");
	}

	@PostConstruct
	public void postConstruct() {
		System.out.println("5. @PostConstruct注解方法执行 - @PostConstruct method called");
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		System.out.println("6. InitializingBean.afterPropertiesSet() - 属性设置完成后执行");
	}

	public void customInit() {
		System.out.println("7. 自定义初始化方法 - Custom init method called");
	}

	public void doSomething() {
		System.out.println("\n>>> Bean正在工作中... - Bean is working...\n");
	}

	@PreDestroy
	public void preDestroy() {
		System.out.println("8. @PreDestroy注解方法执行 - @PreDestroy method called");
	}

	@Override
	public void destroy() throws Exception {
		System.out.println("9. DisposableBean.destroy() - 销毁方法执行");
	}

	public void customDestroy() {
		System.out.println("10. 自定义销毁方法 - Custom destroy method called");
	}
}
