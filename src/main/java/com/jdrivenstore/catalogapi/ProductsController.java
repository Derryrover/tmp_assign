package com.jdrivenstore.catalogapi;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductsController {

	@GetMapping("/products")
	public List<Product> getProducts() {
		return List.of(
				new Product(1L, "Wireless Mouse", "Ergonomic wireless mouse", new BigDecimal("29.99")),
				new Product(2L, "Mechanical Keyboard", "Compact keyboard with tactile switches", new BigDecimal("89.95")),
				new Product(3L, "USB-C Dock", "Multi-port USB-C docking station", new BigDecimal("119.00"))
		);
	}
}
