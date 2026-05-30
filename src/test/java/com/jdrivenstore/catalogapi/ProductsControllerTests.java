package com.jdrivenstore.catalogapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

class ProductsControllerTests {

	@Test
	void returnsProducts() {
		var productRepository = mock(ProductRepository.class);
		var productSyncService = mock(ProductSyncService.class);
		var product = new Product(new LinkedHashMap<>(Map.of(
				"name", "Wireless Mouse",
				"description", "Ergonomic wireless mouse",
				"price", "29.99"
		)));
		var pageable = PageRequest.of(0, 20);
		var page = new PageImpl<>(java.util.List.of(product), pageable, 1);

		when(productRepository.findByDeletedFalse(pageable)).thenReturn(page);

		var products = new ProductsController(productRepository, productSyncService).getProducts(null, pageable);

		assertThat(products.getContent()).containsExactly(product);
	}

	@Test
	void searchesProducts() {
		var productRepository = mock(ProductRepository.class);
		var productSyncService = mock(ProductSyncService.class);
		var product = new Product(new LinkedHashMap<>(Map.of(
				"name", "Wireless Mouse",
				"description", "Ergonomic wireless mouse",
				"price", "29.99"
		)));
		var pageable = PageRequest.of(0, 10);
		var page = new PageImpl<>(java.util.List.of(product), pageable, 1);

		when(productRepository.searchByBody("ergonomic mouse", pageable)).thenReturn(page);

		var products = new ProductsController(productRepository, productSyncService).getProducts("ergonomic mouse", pageable);

		assertThat(products.getContent()).containsExactly(product);
	}

	@Test
	void createsProduct() {
		var productRepository = mock(ProductRepository.class);
		var productSyncService = mock(ProductSyncService.class);
		var body = new LinkedHashMap<String, Object>(Map.of(
				"name", "Wireless Mouse",
				"description", "Ergonomic wireless mouse",
				"price", "29.99"
		));
		var savedProduct = new Product(body);

		when(productRepository.save(org.mockito.ArgumentMatchers.any(Product.class))).thenReturn(savedProduct);

		var product = new ProductsController(productRepository, productSyncService).createProduct(body);

		assertThat(product).isSameAs(savedProduct);
		verify(productRepository).save(org.mockito.ArgumentMatchers.argThat(candidate -> candidate.getBody().equals(body)));
	}

	@Test
	void syncsProductsInUpdatedIdOrder() {
		var productRepository = mock(ProductRepository.class);
		var productSyncService = mock(ProductSyncService.class);
		var product = new Product(new LinkedHashMap<>(Map.of("name", "Wireless Mouse")));
		var requestPageable = PageRequest.of(1, 25, Sort.by(Sort.Order.desc("created")));
		var syncPageable = PageRequest.of(1, 25, Sort.by(Sort.Order.asc("updated"), Sort.Order.asc("id")));
		var page = new PageImpl<>(java.util.List.of(product), syncPageable, 1);

		when(productRepository.findAll(syncPageable)).thenReturn(page);

		var products = new ProductsController(productRepository, productSyncService).syncProducts(null, requestPageable);

		assertThat(products.getContent()).containsExactly(product);
		verify(productRepository).findAll(syncPageable);
	}

	@Test
	void syncsProductsUpdatedAfterInUpdatedIdOrder() {
		var productRepository = mock(ProductRepository.class);
		var productSyncService = mock(ProductSyncService.class);
		var updatedAfter = Instant.parse("2026-05-31T10:15:30Z");
		var product = new Product(new LinkedHashMap<>(Map.of("name", "Wireless Mouse")));
		var requestPageable = PageRequest.of(0, 10);
		var syncPageable = PageRequest.of(0, 10, Sort.by(Sort.Order.asc("updated"), Sort.Order.asc("id")));
		var page = new PageImpl<>(java.util.List.of(product), syncPageable, 1);

		when(productRepository.findByUpdatedAfter(updatedAfter, syncPageable)).thenReturn(page);

		var products = new ProductsController(productRepository, productSyncService).syncProducts(updatedAfter, requestPageable);

		assertThat(products.getContent()).containsExactly(product);
		verify(productRepository).findByUpdatedAfter(updatedAfter, syncPageable);
	}

	@Test
	void startsSync() {
		var productRepository = mock(ProductRepository.class);
		var productSyncService = mock(ProductSyncService.class);
		var syncResult = new ProductSyncService.SyncResult(
				"http://app2:8080",
				Instant.parse("2026-05-31T10:15:30Z"),
				Instant.parse("2026-05-31T10:20:30Z"),
				12
		);

		when(productSyncService.syncProducts()).thenReturn(syncResult);

		var result = new ProductsController(productRepository, productSyncService).startSync();

		assertThat(result).isSameAs(syncResult);
	}
}
