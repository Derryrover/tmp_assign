package com.jdrivenstore.catalogapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class ProductsControllerTests {

	@Test
	void returnsProducts() {
		var productRepository = mock(ProductRepository.class);
		var product = new Product(new LinkedHashMap<>(Map.of(
				"name", "Wireless Mouse",
				"description", "Ergonomic wireless mouse",
				"price", "29.99"
		)));
		var pageable = PageRequest.of(0, 20);
		var page = new PageImpl<>(java.util.List.of(product), pageable, 1);

		when(productRepository.findByDeletedFalse(pageable)).thenReturn(page);

		var products = new ProductsController(productRepository).getProducts(null, pageable);

		assertThat(products.getContent()).containsExactly(product);
	}

	@Test
	void searchesProducts() {
		var productRepository = mock(ProductRepository.class);
		var product = new Product(new LinkedHashMap<>(Map.of(
				"name", "Wireless Mouse",
				"description", "Ergonomic wireless mouse",
				"price", "29.99"
		)));
		var pageable = PageRequest.of(0, 10);
		var page = new PageImpl<>(java.util.List.of(product), pageable, 1);

		when(productRepository.searchByBody("ergonomic mouse", pageable)).thenReturn(page);

		var products = new ProductsController(productRepository).getProducts("ergonomic mouse", pageable);

		assertThat(products.getContent()).containsExactly(product);
	}

	@Test
	void createsProduct() {
		var productRepository = mock(ProductRepository.class);
		var body = new LinkedHashMap<String, Object>(Map.of(
				"name", "Wireless Mouse",
				"description", "Ergonomic wireless mouse",
				"price", "29.99"
		));
		var savedProduct = new Product(body);

		when(productRepository.save(org.mockito.ArgumentMatchers.any(Product.class))).thenReturn(savedProduct);

		var product = new ProductsController(productRepository).createProduct(body);

		assertThat(product).isSameAs(savedProduct);
		verify(productRepository).save(org.mockito.ArgumentMatchers.argThat(candidate -> candidate.getBody().equals(body)));
	}
}
