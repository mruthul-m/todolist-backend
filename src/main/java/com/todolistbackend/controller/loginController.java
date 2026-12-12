package com.todolistbackend.controller;


import java.nio.file.attribute.UserPrincipalNotFoundException;
import java.time.Duration;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.todolistbackend.Model.RefreshToken;
import com.todolistbackend.customexceptions.JwtException;
import com.todolistbackend.customexceptions.UserExistException;
import com.todolistbackend.dto.ApiResponse;
import com.todolistbackend.dto.JwtResponseDto;
import com.todolistbackend.dto.RefreshTokenResponseDto;
import com.todolistbackend.dto.UserLoginDto;
import com.todolistbackend.dto.UserRequestDto;
import com.todolistbackend.dto.UserResponseDto;
import com.todolistbackend.service.JwtService;
import com.todolistbackend.service.LoginService;
import com.todolistbackend.service.RefreshTokenService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
public class loginController {
	
	static final Logger loginLogs = Logger.getLogger("LOGIN");
	
	private final LoginService loginService;
	private final JwtService jwtService;
	private final AuthenticationManager authManager;
	private final RefreshTokenService refreshTokenService;
	
	public loginController(LoginService loginService, JwtService jwtService, AuthenticationManager authManager, RefreshTokenService refreshTservice) {
		this.loginService = loginService;
		this.jwtService = jwtService;
		this.authManager = authManager;
		this.refreshTokenService = refreshTservice;
	}
	

	@GetMapping("/")
	public String loginPage() {
		return "<h1>this is working</h1><h3>So this</h3>";
	}
	
	@GetMapping("/getUser")
	public ResponseEntity<UserResponseDto> getUser(@RequestParam("id") Long id) {
		UserResponseDto resUser = loginService.getSingleUser(id);
		if (!(resUser == null))
			return new ResponseEntity<UserResponseDto>(resUser, HttpStatus.CREATED);
		return new ResponseEntity<UserResponseDto>(HttpStatus.BAD_REQUEST);
	}
	
	@PostMapping("/createUser")
	public ResponseEntity<ApiResponse<UserResponseDto>> saveUser(@Valid @RequestBody UserRequestDto requestDto) throws UserExistException {
		
		UserResponseDto responseDTO = loginService.saveUser(requestDto);
		ApiResponse<UserResponseDto> response = new ApiResponse<>(true, "User created successfully", responseDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
				
	}
	
	
	@PostMapping("/auth")
	public ResponseEntity<ApiResponse<JwtResponseDto>> userAuth(@Valid @RequestBody UserLoginDto authReq, HttpServletResponse response) throws UserPrincipalNotFoundException, JwtException {
		
		Authentication authentication = 
		authManager.authenticate(new UsernamePasswordAuthenticationToken(authReq.getName(), authReq.getPassword()));
		
		if (authentication.isAuthenticated()) {
			
			long id = loginService.getUserId(authReq.getName());
			loginLogs.info("User authenticated");
			
			String jwtToken = jwtService.generateToken(authReq.getName());
			loginLogs.info("JWT Token: "+ jwtToken);
			
			RefreshToken refreshToken = refreshTokenService.createRefreshToken(id); 
			
			JwtResponseDto dto = new JwtResponseDto();
			dto.setExpires_in(18000L); // hard coded for now but will deal it later
			dto.setUser_id(id);
			dto.setRefreshToken(refreshToken.getToken());
			ResponseCookie jwtCookie = setCookie("jwt_token", jwtToken, Duration.ofMinutes(30));	
			HttpHeaders headers = new HttpHeaders();
			headers.add(HttpHeaders.SET_COOKIE, jwtCookie.toString());
			ApiResponse<JwtResponseDto> res = new ApiResponse<JwtResponseDto>(true, "authentication success", dto);
			return ResponseEntity.status(HttpStatus.OK).headers(headers).body(res);
		}
		
		
		loginLogs.log(Level.SEVERE, "Username not found");
		throw new JwtException("authentication failed", new JwtResponseDto());
		

	}
	
	
	@GetMapping("/auth/me")
    public ResponseEntity<?> getCurrentUser(
            Authentication authentication) {

        return ResponseEntity.ok(
            Map.of(
                "username", authentication.getName(),
                "authenticated", true
            )
        );
    }
	
	@PostMapping("/auth/logout")
	public ResponseEntity<Void> logout(@RequestBody Map<String, String> payload) {		
		if (payload.containsKey("refreshToken")) {
			refreshTokenService.deleteToken(refreshTokenService.isTokenPresent(payload.get("refreshToken")).get());
		}
		ResponseCookie jwtCookie = setCookie("jwt_token", null, Duration.ZERO);
		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.SET_COOKIE, jwtCookie.toString());
		return ResponseEntity.status(HttpStatus.OK).headers(headers).build();
	}
	
	private ResponseCookie setCookie(String key, String value, Duration maxAge) {
		return ResponseCookie.from(key, value)
				.httpOnly(true)
				.secure(false)
				.sameSite("Lax")
				.path("/")
				.maxAge(maxAge)
				.build();
	}
	
	@PostMapping("/auth/refresh")
	public ResponseEntity<RefreshTokenResponseDto> refreshToken(@RequestBody Map<String, String> payload){
		
			return refreshTokenService.isTokenPresent(payload.get("refreshToken")).map(
					token -> {
						if (refreshTokenService.isTokenExpired(token)) {
							refreshTokenService.deleteToken(token);
							return ResponseEntity.badRequest().body(new RefreshTokenResponseDto(false, "Refresh token expired. Please login again"));
						}else {
							String jwtToken = jwtService.generateToken(token.getUser().getName());
							ResponseCookie jwtCookie = setCookie("jwt_token", jwtToken, Duration.ofMinutes(30));	
							HttpHeaders headers = new HttpHeaders();
							headers.add(HttpHeaders.SET_COOKIE, jwtCookie.toString());
							return ResponseEntity.status(HttpStatus.OK).headers(headers).body(new RefreshTokenResponseDto(true, "new jwt assigned"));
						}
					}).orElse(ResponseEntity.badRequest().body(new RefreshTokenResponseDto(false, "Invalid refresh token.")));
	}
	
}
