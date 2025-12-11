package com.example.lifecycle.aop;

import org.springframework.stereotype.Service;

/**
 * 业务服务类，用于演示AOP
 * Business service class for AOP demonstration
 */
@Service
public class UserService {

	@LogExecutionTime
	public String getUserInfo(String userId) {
		System.out.println("   [UserService] 执行getUserInfo方法，参数: " + userId);
		// 模拟业务处理
		try {
			Thread.sleep(100);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		return "User-" + userId;
	}

	@LogExecutionTime
	public void updateUser(String userId, String name) {
		System.out.println("   [UserService] 执行updateUser方法，参数: userId=" + userId + ", name=" + name);
		// 模拟业务处理
		try {
			Thread.sleep(50);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	public void deleteUser(String userId) {
		System.out.println("   [UserService] 执行deleteUser方法，参数: " + userId);
		if ("error".equals(userId)) {
			throw new RuntimeException("模拟异常 - Simulated exception");
		}
	}
}
