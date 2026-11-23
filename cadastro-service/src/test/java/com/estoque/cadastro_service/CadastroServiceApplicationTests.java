package com.estoque.cadastro_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:estoque-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"cloudinary.url=cloudinary://test:test@test"
})
class CadastroServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
