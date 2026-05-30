package com.jdrivenstore.catalogapi;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findByDeletedFalse();

	@Query(value = """
			select *
			from products
			where deleted = false
			  and body_search @@ websearch_to_tsquery('english', :query)
			""", nativeQuery = true)
	List<Product> searchByBody(@Param("query") String query);
}
