package com.jdrivenstore.catalogapi;

import java.util.List;
import java.util.Map;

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
	public List<Product> getProducts(@RequestParam(required = false) String query) {
		if (query != null && !query.isBlank()) {
			return productRepository.searchByBody(query);
		}

		return productRepository.findByDeletedFalse();
	}

	@PostMapping("/products")
	public Product createProduct(@RequestBody Map<String, Object> body) {
		return productRepository.save(new Product(body));
	}
}
