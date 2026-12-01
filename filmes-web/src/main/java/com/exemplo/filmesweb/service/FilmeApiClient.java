package com.exemplo.filmesweb.service;

import com.exemplo.filmesweb.dto.FilmeDTO;
import com.exemplo.filmesweb.dto.Midia;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.io.Serializable;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class FilmeApiClient implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String ENDPOINT_PADRAO = "http://localhost:8080/api/filmes";

    private final transient HttpClient clienteHttp;
    private final transient ObjectMapper conversorJson;
    private final String urlBase;

    public FilmeApiClient() {
        this.clienteHttp = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.conversorJson = new ObjectMapper();
        String urlConfigurada = System.getProperty("filmes.api.url", System.getenv("FILMES_API_URL"));
        this.urlBase = (urlConfigurada != null && !urlConfigurada.isBlank()) ? urlConfigurada : ENDPOINT_PADRAO;
    }

    private HttpClient obterCliente() {
        return clienteHttp != null ? clienteHttp : HttpClient.newHttpClient();
    }

    private ObjectMapper obterConversor() {
        return conversorJson != null ? conversorJson : new ObjectMapper();
    }

    public List<FilmeDTO> buscarTodos() throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(urlBase))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> resp = obterCliente().send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        validarCodigoSucesso(resp);
        return obterConversor().readValue(resp.body(), new TypeReference<List<FilmeDTO>>() {});
    }

    public List<Midia> buscarMidias() {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(urlBase + "/midias"))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> resp = obterCliente().send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() == 200) {
                return obterConversor().readValue(resp.body(), new TypeReference<List<Midia>>() {});
            }
        } catch (Exception ignorado) {
            // Usa os valores locais do Enum caso o backend ainda esteja iniciando
        }
        return Arrays.asList(Midia.values());
    }

    public FilmeDTO enviarNovo(FilmeDTO dados) throws IOException, InterruptedException {
        String corpoJson = obterConversor().writeValueAsString(dados);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(urlBase))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpoJson, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> resp = obterCliente().send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        validarCodigoSucesso(resp);
        return obterConversor().readValue(resp.body(), FilmeDTO.class);
    }

    public FilmeDTO enviarAtualizacao(Long codigo, FilmeDTO dados) throws IOException, InterruptedException {
        String corpoJson = obterConversor().writeValueAsString(dados);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(urlBase + "/" + codigo))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(corpoJson, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> resp = obterCliente().send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        validarCodigoSucesso(resp);
        return obterConversor().readValue(resp.body(), FilmeDTO.class);
    }

    public void solicitarExclusao(Long codigo) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(urlBase + "/" + codigo))
                .DELETE()
                .build();

        HttpResponse<String> resp = obterCliente().send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        validarCodigoSucesso(resp);
    }

    private void validarCodigoSucesso(HttpResponse<String> resposta) throws IOException {
        int codigo = resposta.statusCode();
        if (codigo < 200 || codigo >= 300) {
            throw new IOException("Resposta inesperada da API (HTTP " + codigo + "): " + resposta.body());
        }
    }
}
