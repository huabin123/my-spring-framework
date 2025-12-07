/*
 * Copyright 2002-2020 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.context.annotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.aop.TargetSource;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.QualifierAnnotationAutowireCandidateResolver;
import org.springframework.beans.factory.config.DependencyDescriptor;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

/**
 * Complete implementation of the
 * {@link org.springframework.beans.factory.support.AutowireCandidateResolver} strategy
 * interface, providing support for qualifier annotations as well as for lazy resolution
 * driven by the {@link Lazy} annotation in the {@code context.annotation} package.
 *
 * 【@Lazy 解决循环依赖的核心类】
 * 该类是 Spring 处理 @Lazy 注解的核心实现，通过创建懒加载代理来解决循环依赖问题。
 * 当依赖注入点标注了 @Lazy 注解时，Spring 不会立即创建真实的 Bean 实例，
 * 而是注入一个代理对象，只有在首次调用该代理对象的方法时才会触发真实 Bean 的创建。
 *
 * @author Juergen Hoeller
 * @since 4.0
 */
public class ContextAnnotationAutowireCandidateResolver extends QualifierAnnotationAutowireCandidateResolver {

	/**
	 * 【@Lazy 解决循环依赖的入口方法】
	 * 该方法在依赖解析时被调用，判断是否需要为标注了 @Lazy 的依赖创建懒加载代理。
	 * 
	 * 工作流程：
	 * 1. 检查依赖描述符（字段或方法参数）上是否标注了 @Lazy 注解
	 * 2. 如果标注了 @Lazy，则创建并返回一个懒加载代理对象
	 * 3. 如果没有标注 @Lazy，返回 null，由后续流程正常解析依赖
	 * 
	 * 循环依赖解决原理：
	 * 当 A 依赖 B，B 依赖 A 时，如果 A 对 B 的依赖标注了 @Lazy：
	 * - A 创建时，注入的不是真实的 B 对象，而是 B 的代理对象
	 * - 此时 B 还未创建，但 A 已经完成了依赖注入
	 * - B 创建时可以正常注入已完成的 A 对象
	 * - 当 A 首次调用 B 的代理对象时，才真正触发 B 的创建
	 * 
	 * @param descriptor 依赖描述符，包含注入点的元数据信息
	 * @param beanName 请求依赖的 Bean 名称
	 * @return 如果需要懒加载则返回代理对象，否则返回 null
	 */
	@Override
	@Nullable
	public Object getLazyResolutionProxyIfNecessary(DependencyDescriptor descriptor, @Nullable String beanName) {
		return (isLazy(descriptor) ? buildLazyResolutionProxy(descriptor, beanName) : null);
	}

	/**
	 * 【判断依赖是否需要懒加载】
	 * 检查依赖注入点（字段、方法参数、构造器参数）上是否标注了 @Lazy(true) 注解。
	 * 
	 * 检查顺序：
	 * 1. 首先检查依赖描述符上的直接注解（如字段上的 @Lazy）
	 * 2. 然后检查方法参数或构造器参数上的 @Lazy 注解
	 * 
	 * @param descriptor 依赖描述符
	 * @return 如果标注了 @Lazy(true) 则返回 true，否则返回 false
	 */
	protected boolean isLazy(DependencyDescriptor descriptor) {
		// 检查字段或参数上的 @Lazy 注解
		for (Annotation ann : descriptor.getAnnotations()) {
			Lazy lazy = AnnotationUtils.getAnnotation(ann, Lazy.class);
			if (lazy != null && lazy.value()) {
				return true;
			}
		}
		// 检查方法参数上的 @Lazy 注解
		MethodParameter methodParam = descriptor.getMethodParameter();
		if (methodParam != null) {
			Method method = methodParam.getMethod();
			if (method == null || void.class == method.getReturnType()) {
				Lazy lazy = AnnotationUtils.getAnnotation(methodParam.getAnnotatedElement(), Lazy.class);
				if (lazy != null && lazy.value()) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * 【构建懒加载代理对象 - @Lazy 的核心实现】
	 * 该方法创建一个 AOP 代理对象，代理对象在首次被调用时才会触发真实 Bean 的解析和创建。
	 * 
	 * 实现原理：
	 * 1. 使用 Spring AOP 的 ProxyFactory 创建代理对象
	 * 2. 代理对象持有一个 TargetSource，用于延迟获取真实的目标对象
	 * 3. 当代理对象的方法被调用时，TargetSource.getTarget() 才会被执行
	 * 4. getTarget() 方法内部调用 doResolveDependency 来解析并创建真实的 Bean
	 * 
	 * 循环依赖解决的关键：
	 * - 代理对象的创建不依赖于真实 Bean 的存在
	 * - 真实 Bean 的创建被延迟到代理对象首次被调用时
	 * - 这样就打破了循环依赖中的"创建时依赖"链条
	 * 
	 * 示例场景：
	 * <pre>
	 * class A {
	 *     @Lazy
	 *     @Autowired
	 *     private B b;  // 注入的是 B 的代理对象
	 * }
	 * 
	 * class B {
	 *     @Autowired
	 *     private A a;  // 注入的是真实的 A 对象
	 * }
	 * </pre>
	 * 
	 * @param descriptor 依赖描述符
	 * @param beanName 请求依赖的 Bean 名称
	 * @return 懒加载代理对象
	 */
	protected Object buildLazyResolutionProxy(final DependencyDescriptor descriptor, final @Nullable String beanName) {
		BeanFactory beanFactory = getBeanFactory();
		Assert.state(beanFactory instanceof DefaultListableBeanFactory,
				"BeanFactory needs to be a DefaultListableBeanFactory");
		final DefaultListableBeanFactory dlbf = (DefaultListableBeanFactory) beanFactory;

		// 创建 TargetSource，用于延迟获取真实的目标对象
		TargetSource ts = new TargetSource() {
			@Override
			public Class<?> getTargetClass() {
				return descriptor.getDependencyType();
			}
			@Override
			public boolean isStatic() {
				// 返回 false 表示目标对象不是静态的，每次调用都可能获取不同的实例
				return false;
			}
			@Override
			public Object getTarget() {
				// 【关键】只有在代理对象的方法首次被调用时，这里才会执行
				// 此时才真正解析依赖，创建真实的 Bean 对象
				Set<String> autowiredBeanNames = (beanName != null ? new LinkedHashSet<>(1) : null);
				Object target = dlbf.doResolveDependency(descriptor, beanName, autowiredBeanNames, null);
				if (target == null) {
					// 处理集合类型的空依赖
					Class<?> type = getTargetClass();
					if (Map.class == type) {
						return Collections.emptyMap();
					}
					else if (List.class == type) {
						return Collections.emptyList();
					}
					else if (Set.class == type || Collection.class == type) {
						return Collections.emptySet();
					}
					throw new NoSuchBeanDefinitionException(descriptor.getResolvableType(),
							"Optional dependency not present for lazy injection point");
				}
				// 注册依赖关系
				if (autowiredBeanNames != null) {
					for (String autowiredBeanName : autowiredBeanNames) {
						if (dlbf.containsBean(autowiredBeanName)) {
							dlbf.registerDependentBean(autowiredBeanName, beanName);
						}
					}
				}
				return target;
			}
			@Override
			public void releaseTarget(Object target) {
			}
		};

		// 使用 ProxyFactory 创建代理对象
		ProxyFactory pf = new ProxyFactory();
		pf.setTargetSource(ts);
		Class<?> dependencyType = descriptor.getDependencyType();
		if (dependencyType.isInterface()) {
			// 如果依赖类型是接口，使用 JDK 动态代理
			pf.addInterface(dependencyType);
		}
		// 如果依赖类型是类，ProxyFactory 会自动使用 CGLIB 代理
		return pf.getProxy(dlbf.getBeanClassLoader());
	}

}
