package com.nelumbo.accesoCoworking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AccesoCoworkingEmpresarialApplication {

	public static void main(String[] args) {
		SpringApplication.run(AccesoCoworkingEmpresarialApplication.class, args);
	}

}
