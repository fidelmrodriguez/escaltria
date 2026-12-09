package br.com.duxusdesafio;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:hsqldb:mem:escaltria-context",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.hsqldb.jdbc.JDBCDriver"
})
class DuxusdesafioApplicationTests {

	@Test
	void contextLoads() {
	}

}
