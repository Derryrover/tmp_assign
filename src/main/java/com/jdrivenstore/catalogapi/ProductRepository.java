package com.jdrivenstore.catalogapi;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

	Page<Product> findByDeletedFalse(Pageable pageable);

	Page<Product> findByUpdatedAfter(Instant updatedAfter, Pageable pageable);

	@Query(
			value = """
			select *
			from products
			where deleted = false
			  and body_search @@ websearch_to_tsquery('english', :query)
			""",
			countQuery = """
			select count(*)
			from products
			where deleted = false
			  and body_search @@ websearch_to_tsquery('english', :query)
			""",
			nativeQuery = true
	)
	Page<Product> searchByBody(@Param("query") String query, Pageable pageable);
}
