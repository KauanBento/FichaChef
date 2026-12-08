package br.com.fichachef.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@SpringBootApplication
@EntityScan("br.com.fichachef.model")
public class FichachefApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(FichachefApiApplication.class, args);
	}

}
