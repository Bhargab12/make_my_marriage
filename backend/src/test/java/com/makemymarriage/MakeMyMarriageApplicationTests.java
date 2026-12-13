package com.makemymarriage;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// No MongoDB needed: seeding and index creation are switched off, and nothing
// else talks to the database while the context starts.
@SpringBootTest(properties = { "app.seed.enabled=false", "spring.data.mongodb.auto-index-creation=false" })
class MakeMyMarriageApplicationTests {

	@Test
	void contextLoads() {
	}

}
