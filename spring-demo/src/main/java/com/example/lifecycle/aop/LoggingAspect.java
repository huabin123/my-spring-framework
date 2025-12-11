package com.example.lifecycle.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * AOP切面类，演示各种通知类型
 * AOP Aspect class demonstrating various advice types
 */
@Aspect
@Component
public class LoggingAspect {

	/**
	 * 定义切点：匹配UserService中的所有方法
	 * Define pointcut: match all methods in UserService
	 */
	@Pointcut("execution(* com.example.lifecycle.aop.UserService.*(..))")
	public void userServiceMethods() {
	}

	/**
	 * 前置通知：在目标方法执行前执行
	 * Before advice: executes before target method
	 */
	@Before("userServiceMethods()")
	public void beforeAdvice(JoinPoint joinPoint) {
		System.out.println("\n[AOP-Before] 方法执行前 - 方法: " + joinPoint.getSignature().getName()
				+ ", 参数: " + Arrays.toString(joinPoint.getArgs()));
	}

	/**
	 * 后置通知：在目标方法正常返回后执行
	 * After returning advice: executes after target method returns normally
	 */
	@AfterReturning(pointcut = "userServiceMethods()", returning = "result")
	public void afterReturningAdvice(JoinPoint joinPoint, Object result) {
		System.out.println("[AOP-AfterReturning] 方法正常返回 - 方法: " + joinPoint.getSignature().getName()
				+ ", 返回值: " + result);
	}

	/**
	 * 异常通知：在目标方法抛出异常后执行
	 * After throwing advice: executes after target method throws exception
	 */
	@AfterThrowing(pointcut = "userServiceMethods()", throwing = "ex")
	public void afterThrowingAdvice(JoinPoint joinPoint, Exception ex) {
		System.out.println("[AOP-AfterThrowing] 方法抛出异常 - 方法: " + joinPoint.getSignature().getName()
				+ ", 异常: " + ex.getMessage());
	}

	/**
	 * 最终通知：无论目标方法是否抛出异常都会执行
	 * After (finally) advice: executes regardless of method outcome
	 */
	@After("userServiceMethods()")
	public void afterAdvice(JoinPoint joinPoint) {
		System.out.println("[AOP-After] 方法执行完成（finally） - 方法: " + joinPoint.getSignature().getName() + "\n");
	}

	/**
	 * 环绕通知：完全控制目标方法的执行
	 * Around advice: complete control over target method execution
	 */
	@Around("@annotation(com.example.lifecycle.aop.LogExecutionTime)")
	public Object aroundAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
		long startTime = System.currentTimeMillis();

		System.out.println("[AOP-Around] 开始执行 - 方法: " + joinPoint.getSignature().getName());

		Object result = null;
		try {
			// 执行目标方法
			result = joinPoint.proceed();
		} finally {
			long endTime = System.currentTimeMillis();
			System.out.println("[AOP-Around] 执行完成 - 方法: " + joinPoint.getSignature().getName()
					+ ", 耗时: " + (endTime - startTime) + "ms");
		}

		return result;
	}
}
