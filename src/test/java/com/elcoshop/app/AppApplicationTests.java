package com.elcoshop.app;

import com.elcoshop.app.kafka.KafkaConnectionWorker;
import com.elcoshop.app.kafka.KafkaDemoRunner;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:context-loads")
@MockitoBean(types = {KafkaDemoRunner.class, KafkaConnectionWorker.class})
class AppApplicationTests {

	@Test
	void contextLoads() {
	}

}
