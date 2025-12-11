package com.example.lifecycle.lifecyclebean;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.stereotype.Component;

/**
 * 自定义BeanFactoryPostProcessor，在Bean定义加载后、实例化前执行
 * Custom BeanFactoryPostProcessor that executes after bean definitions are loaded but before instantiation
 */
@Component
public class CustomBeanFactoryPostProcessor implements BeanFactoryPostProcessor {

	@Override
	public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
		System.out.println("\n=== BeanFactoryPostProcessor执行 ===");
		System.out.println("容器中已注册的Bean定义数量: " + beanFactory.getBeanDefinitionCount());
		System.out.println("可以在此修改Bean定义信息\n");
	}
}
