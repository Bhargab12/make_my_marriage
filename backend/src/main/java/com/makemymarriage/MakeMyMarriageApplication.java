package com.makemymarriage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MakeMyMarriageApplication {

	public static void main(String[] args) {
		SpringApplication.run(MakeMyMarriageApplication.class, args);
	}

}
