package com.jdrivenstore.catalogapi;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductsController {

	private final ProductRepository productRepository;

	public ProductsController(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@GetMapping("/products")
	public Page<Product> getProducts(@RequestParam(required = false) String query, Pageable pageable) {
		if (query != null && !query.isBlank()) {
			return productRepository.searchByBody(query, pageable);
		}

		return productRepository.findByDeletedFalse(pageable);
	}

	@PostMapping("/products")
	public Product createProduct(@RequestBody Map<String, Object> body) {
		return productRepository.save(new Product(body));
	}
}
