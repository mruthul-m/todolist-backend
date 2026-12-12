package com.todolistbackend.service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.todolistbackend.Model.RefreshToken;
import com.todolistbackend.Model.User;
import com.todolistbackend.repo.LoginRepository;
import com.todolistbackend.repo.RefreshTokenRepository;

@Service
public class RefreshTokenService {
	
	@Value("${jwt.refreshExpirationMs}")
	private Long refreshTokenDuration;
	
	private final LoginRepository loginRepository;
	private final RefreshTokenRepository refreshTokenRepository;
	
	public RefreshTokenService(RefreshTokenRepository refreshRepo, LoginRepository logRepo) {
		this.refreshTokenRepository = refreshRepo;
		this.loginRepository = logRepo;
	}
	
	public RefreshToken createRefreshToken(Long userId) {
		
		User  user = loginRepository.findById(userId).orElse(null);
		if (user != null) {
			RefreshToken refreshToken = new RefreshToken();
			refreshToken.setUser(user);
			refreshToken.setToken(UUID.randomUUID().toString());
			refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDuration));
			return refreshTokenRepository.save(refreshToken);			
		}
		
		throw new Error("User id is invalid");
	}
	
	public boolean isTokenExpired(RefreshToken token) {
		return token.getExpiryDate().isBefore(Instant.now());
	}
	
	public Optional<RefreshToken> isTokenPresent(String token) {		
		return refreshTokenRepository.findByToken(token);
	}
	
	public void deleteToken(RefreshToken token) {
		refreshTokenRepository.delete(token);
	}

}
