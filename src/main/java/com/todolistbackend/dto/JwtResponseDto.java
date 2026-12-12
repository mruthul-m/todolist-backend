package com.todolistbackend.dto;

public class JwtResponseDto {
	
	private long user_id;
	private final String access_token = "stored in cookies";
	private final String token_type = "Bearer";
	private long expires_in;
	private String refreshToken;
	
	public String getAccess_token() {
		return access_token;
	}
	public String getToken_type() {
		return token_type;
	}

	public long getExpires_in() {
		return expires_in;
	}
	public void setExpires_in(long l) {
		this.expires_in = l;
	}
	public long getUser_id() {
		return user_id;
	}
	public void setUser_id(long user_id) {
		this.user_id = user_id;
	}
	public String getRefreshToken() {
		return refreshToken;
	}
	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}
	
	

}
