package com.seguro.polizas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class PolizasApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolizasApplication.class, args);
    }

    /**
     * Bean de RestTemplate para que el CoreAdapter pueda hacer llamadas HTTP
     * al servicio mock del CORE transaccional.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
