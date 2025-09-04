package com.oi.documenter.visor.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oi.documenter.visor.entities.Branch;

public interface BranchRepo extends JpaRepository<Branch, Long> {
	List<Branch> findByDescriptionContaining(String value);
	List<Branch> findByOffice(String value);

}
