package com.jdrivenstore.catalogapi;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:catalogapi;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.flyway.enabled=false",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
class CatalogapiApplicationTests {

	@Test
	void contextLoads() {
	}

}
