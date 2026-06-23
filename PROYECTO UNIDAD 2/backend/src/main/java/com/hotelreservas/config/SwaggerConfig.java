package com.hotelreservas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HotelReservas API")
                        .version("1.0.0")
                        .description("API REST para el Sistema de Gestión Hotelera HotelReservas. " +
                                "Permite administrar clientes, habitaciones y reservas del hotel.")
                        .contact(new Contact()
                                .name("Lanche Sebastian")
                                .email("admin@hotelreservas.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
