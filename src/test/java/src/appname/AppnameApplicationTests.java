package src.appname;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
class AppnameApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void testFailing(){
        fail();
	}

}
