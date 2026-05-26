package com.jdrivenstore.catalogapi;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class ProductsControllerTests {

	@Test
	void returnsProducts() {
		var products = new ProductsController().getProducts();

		assertThat(products).hasSize(3);
		assertThat(products.getFirst())
				.extracting(Product::id, Product::name, Product::description, Product::price)
				.containsExactly(1L, "Wireless Mouse", "Ergonomic wireless mouse", new BigDecimal("29.99"));
	}
}
