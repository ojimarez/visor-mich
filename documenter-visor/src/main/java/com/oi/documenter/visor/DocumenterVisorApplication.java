package com.oi.documenter.visor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
public class DocumenterVisorApplication {

	public static void main(String[] args) {
		SpringApplication.run(DocumenterVisorApplication.class, args);
	}

}
