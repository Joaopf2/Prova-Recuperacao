package com.exemplo.filmesapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI especificacaoCatalogoFilmes() {
        Server servidorLocal = new Server()
                .url("http://localhost:8080")
                .description("Ambiente local de desenvolvimento");

        Info metadados = new Info()
                .title("API REST - Sistema de Cadastro de Filmes")
                .version("1.0.0")
                .description("Serviço RESTful responsável pelo CRUD de filmes e listagem de tipos de mídia física, consumido pela aplicação JSF (filmes-web).");

        return new OpenAPI()
                .info(metadados)
                .servers(List.of(servidorLocal));
    }
}
