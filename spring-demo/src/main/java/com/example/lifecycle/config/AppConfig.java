package com.example.lifecycle.config;

import com.example.lifecycle.lifecyclebean.LifecycleBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring配置类
 * Spring configuration class
 */
@Configuration
@ComponentScan(basePackages = {"com.example"})
@EnableAspectJAutoProxy  // 启用AspectJ自动代理
public class AppConfig {

	/**
	 * 通过@Bean注解配置LifecycleBean，指定初始化和销毁方法
	 * Configure LifecycleBean via @Bean annotation with init and destroy methods
	 */
	@Bean(initMethod = "customInit", destroyMethod = "customDestroy")
	public LifecycleBean lifecycleBean() {
		return new LifecycleBean();
	}
}
