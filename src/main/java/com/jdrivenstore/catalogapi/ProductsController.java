package com.jdrivenstore.catalogapi;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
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
}
