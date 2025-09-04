package com.oi.documenter.visor.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oi.documenter.visor.entities.UserBranch;

public interface UserBranchRepo extends JpaRepository<UserBranch, Long> {
	Optional<List<UserBranch>> findByIdUser(Long id);
}
