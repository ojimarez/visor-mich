package com.oi.documenter.visor.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oi.documenter.visor.entities.User;

public interface UserRepo extends JpaRepository<User, Long> {
	Optional<User> findByUserName(String userName);
}
