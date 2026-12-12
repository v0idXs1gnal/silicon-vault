package com.siliconvault.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.siliconvault.model.Category;
import com.siliconvault.model.Product;

import jakarta.persistence.LockModeType;

public interface ProductRepository extends JpaRepository<Product, Long> {

	// Fetch category data here because views are rendered after the persistence context closes.
	@EntityGraph(attributePaths = "category")
	List<Product> findAllByOrderByNameAsc();

	@EntityGraph(attributePaths = "category")
	List<Product> findByCategoryOrderByNameAsc(Category category);

	@EntityGraph(attributePaths = "category")
	List<Product> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

	@EntityGraph(attributePaths = "category")
	List<Product> findByCategoryAndNameContainingIgnoreCaseOrderByNameAsc(Category category, String name);

	@EntityGraph(attributePaths = "category")
	List<Product> findByStockGreaterThan(Integer minimumStock);

	@EntityGraph(attributePaths = "category")
	Optional<Product> findWithCategoryById(Long id);

    // Lock the product row until the transaction ends, so two checkouts can't both take the last unit in stock.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(Long id);
}