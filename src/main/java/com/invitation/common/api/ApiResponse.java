package com.invitation.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiResponse<T> {
	private boolean success;
	private String message;
	private T data;

	public static <T> ApiResponse<T> ok(T data) {
		return new ApiResponse<T>(true, "Successfully", data);
	}

	public static <T> ApiResponse<T> error(String message) {
		return new ApiResponse<T>(false, message, null);
	}

	public static <T> ApiResponse<T> error(String message, T data) {
		return new ApiResponse<T>(false, message, data);
	}
}
