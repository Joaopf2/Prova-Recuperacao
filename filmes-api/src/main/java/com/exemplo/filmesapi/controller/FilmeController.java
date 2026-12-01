package com.exemplo.filmesapi.controller;

import com.exemplo.filmesapi.model.Filme;
import com.exemplo.filmesapi.model.Midia;
import com.exemplo.filmesapi.service.FilmeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/filmes")
@CrossOrigin(origins = "*")
@Tag(name = "Filmes", description = "Operações CRUD para gerenciamento do catálogo de filmes e mídias")
public class FilmeController {

    private final FilmeService servicoCatalogo;

    public FilmeController(FilmeService servicoCatalogo) {
        this.servicoCatalogo = servicoCatalogo;
    }

    @PostMapping
    @Operation(summary = "Cadastrar um novo filme", description = "Valida e grava um novo filme no banco de dados.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Filme cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos no corpo da requisição")
    })
    public ResponseEntity<Filme> criarNovoFilme(@Valid @RequestBody Filme payloadFilme) {
        Filme gravado = servicoCatalogo.cadastrar(payloadFilme);
        return ResponseEntity.status(HttpStatus.CREATED).body(gravado);
    }

    @GetMapping
    @Operation(summary = "Listar todos os filmes", description = "Retorna a lista completa de filmes cadastrados no acervo.")
    @ApiResponse(responseCode = "200", description = "Catálogo retornado com sucesso")
    public ResponseEntity<List<Filme>> consultarCatalogo() {
        return ResponseEntity.ok(servicoCatalogo.listarCatalogo());
    }

    @GetMapping("/midias")
    @Operation(summary = "Listar tipos de mídia disponíveis", description = "Retorna os valores aceitos pelo Enum Midia (CD, DVD, FITA_MAGNETICA).")
    @ApiResponse(responseCode = "200", description = "Lista de mídias retornada com sucesso")
    public ResponseEntity<List<Midia>> consultarOpcoesMidia() {
        return ResponseEntity.ok(servicoCatalogo.listarTiposMidia());
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Buscar filme por ID", description = "Consulta os dados detalhados de um único filme pelo seu código identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filme localizado"),
            @ApiResponse(responseCode = "404", description = "Nenhum filme encontrado para o ID informado")
    })
    public ResponseEntity<Filme> consultarFilmeUnico(
            @Parameter(description = "ID do filme", example = "1") @PathVariable("codigo") Long codigo) {
        return ResponseEntity.ok(servicoCatalogo.obterPorId(codigo));
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Atualizar um filme existente", description = "Substitui nome, produtor, duração e mídia de um filme previamente cadastrado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filme atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos enviados para atualização"),
            @ApiResponse(responseCode = "404", description = "Filme não encontrado para atualização")
    })
    public ResponseEntity<Filme> editarFilmeExistente(
            @Parameter(description = "ID do filme a ser atualizado", example = "1") @PathVariable("codigo") Long codigo,
            @Valid @RequestBody Filme payloadAtualizacao) {
        return ResponseEntity.ok(servicoCatalogo.atualizarCadastro(codigo, payloadAtualizacao));
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir um filme", description = "Remove permanentemente o cadastro de um filme pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Filme removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Filme não encontrado para exclusão")
    })
    public void excluirFilmePorCodigo(
            @Parameter(description = "ID do filme a ser removido", example = "1") @PathVariable("codigo") Long codigo) {
        servicoCatalogo.removerCadastro(codigo);
    }
}
