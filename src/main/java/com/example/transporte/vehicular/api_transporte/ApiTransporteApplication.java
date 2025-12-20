package com.example.transporte.vehicular.api_transporte;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableScheduling // Ejecutar tareas en segundo plano
public class ApiTransporteApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiTransporteApplication.class, args);
	}

	// --- AGREGA ESTE BLOQUE ---
	// Esto crea el objeto que PersonaService necesita para llamar a RENIEC
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}
