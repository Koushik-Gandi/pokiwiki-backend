package com.dev.pokiwiki.backend;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
		title = "Pokiwiki Backend API",
		version = "v1",
		description = "API for browsing Pokemon, generations, and types."))
public class PokiwikiBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(PokiwikiBackendApplication.class, args);
	}

}
