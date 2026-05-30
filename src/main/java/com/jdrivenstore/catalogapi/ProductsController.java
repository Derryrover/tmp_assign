package com.jdrivenstore.catalogapi;

import java.time.Instant;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductsController {

	private final ProductRepository productRepository;
	private final ProductSyncService productSyncService;

	public ProductsController(ProductRepository productRepository, ProductSyncService productSyncService) {
		this.productRepository = productRepository;
		this.productSyncService = productSyncService;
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

	@GetMapping("/syncproducts")
	public Page<Product> syncProducts(
			@RequestParam(name = "updated_after", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant updatedAfter,
			Pageable pageable) {
		var syncPageable = PageRequest.of(
				pageable.getPageNumber(),
				pageable.getPageSize(),
				Sort.by(Sort.Order.asc("updated"), Sort.Order.asc("id"))
		);

		if (updatedAfter != null) {
			return productRepository.findByUpdatedAfter(updatedAfter, syncPageable);
		}

		return productRepository.findAll(syncPageable);
	}

	@PostMapping("/startsync")
	public ProductSyncService.SyncResult startSync() {
		return productSyncService.syncProducts();
	}
}
