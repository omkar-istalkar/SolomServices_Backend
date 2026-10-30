package com.example.demo.dto;

public class LoginUserResponse 
{
	private String fullName;
	private String email;
	private String roleName;
	private Long userId;
	private String message;
	private String token;
	
	public LoginUserResponse
	(
			String fullName,
			String email,
			String roleName,
			Long userId,
			String message,
			String token
	){
		this.fullName = fullName;
		this.email = email;
		this.roleName = roleName;
		this.userId = userId;
		this.message = message;
		this.token = token;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
	
	public String getToken() {
		return token;
	}
	
	public void setToken(String token) {
		this.token = token;
	}
}
