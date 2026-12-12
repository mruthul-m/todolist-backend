package com.todolistbackend.repo;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.todolistbackend.Model.RefreshToken;

public interface RefreshTokenRepository extends CrudRepository<RefreshToken, Long>{
	Optional<RefreshToken> findByToken(String token);
}
