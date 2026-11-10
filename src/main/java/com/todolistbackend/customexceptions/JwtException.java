package com.todolistbackend.customexceptions;

import com.todolistbackend.dto.JwtResponseDto;

public class JwtException extends Exception {

	private static final long serialVersionUID = 1L;
	private JwtResponseDto jwtDto;
	public JwtException(String message, JwtResponseDto dto) {
		super(message);
		this.setJwtDto(dto);
	}
	public JwtResponseDto getJwtDto() {
		return jwtDto;
	}
	public void setJwtDto(JwtResponseDto jwtDto) {
		this.jwtDto = jwtDto;
	}

}
