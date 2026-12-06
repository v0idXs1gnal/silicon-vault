package com.siliconvault.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.siliconvault.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	Optional<Category> findByNameIgnoreCase(String name);
}
