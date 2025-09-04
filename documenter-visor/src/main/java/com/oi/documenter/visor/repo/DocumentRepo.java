package com.oi.documenter.visor.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oi.documenter.visor.entities.Document;

public interface DocumentRepo extends JpaRepository<Document, Long> {
	Optional<Document> findByName(String name);
	List<Document> findByRouteContaining(String value);
	List<Document> findByRouteStartingWith(String value);
	List<Document> findByNameContaining(String value);
	List<Document> findByTypeContaining(String value);
	List<Document> findByMethodPaymentContaining(String value);
}
