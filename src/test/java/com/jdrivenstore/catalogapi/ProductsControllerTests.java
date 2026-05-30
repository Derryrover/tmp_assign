package com.jdrivenstore.catalogapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ProductsControllerTests {

	@Test
	void returnsProducts() {
		var productRepository = mock(ProductRepository.class);
		var product = new Product(new LinkedHashMap<>(Map.of(
				"name", "Wireless Mouse",
				"description", "Ergonomic wireless mouse",
				"price", "29.99"
		)));

		when(productRepository.findByDeletedFalse()).thenReturn(List.of(product));

		var products = new ProductsController(productRepository).getProducts(null);

		assertThat(products).containsExactly(product);
	}

	@Test
	void searchesProducts() {
		var productRepository = mock(ProductRepository.class);
		var product = new Product(new LinkedHashMap<>(Map.of(
				"name", "Wireless Mouse",
				"description", "Ergonomic wireless mouse",
				"price", "29.99"
		)));

		when(productRepository.searchByBody("ergonomic mouse")).thenReturn(List.of(product));

		var products = new ProductsController(productRepository).getProducts("ergonomic mouse");

		assertThat(products).containsExactly(product);
	}
}
