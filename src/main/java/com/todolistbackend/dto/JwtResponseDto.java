package com.todolistbackend.dto;

public class JwtResponseDto {
	
	private long user_id;
	private String access_token;
	private final String token_type = "Bearer";
	private long expires_in;
	
	public String getAccess_token() {
		return access_token;
	}
	public void setAccess_token(String access_token) {
		this.access_token = access_token;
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
	
	

}
