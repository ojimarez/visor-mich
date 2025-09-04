package com.oi.documenter.visor.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.oi.documenter.visor.entities.User;
import com.oi.documenter.visor.repo.UserRepo;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
	
	private final UserRepo userRepo;
	
	public UserDetailsServiceImpl(UserRepo userRepo) {
		this.userRepo = userRepo;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepo.findByUserName(username).orElseThrow( () -> new UsernameNotFoundException("usuario no encontrado") );
		return org.springframework.security.core.userdetails.User
                .withUsername(user.getUserName())
                .password(user.getPassword())
                .build();
	}

}
