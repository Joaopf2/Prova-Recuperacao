package com.exemplo.filmesapi;

import com.exemplo.filmesapi.model.Filme;
import com.exemplo.filmesapi.model.Midia;
import com.exemplo.filmesapi.service.FilmeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class FilmesApiCrudTest {

    @Autowired
    private FilmeService servico;

    @Test
    void fluxoCompletoDeCrudParaFilmes() {
        Filme item = new Filme(null, "A Viagem Espacial", "Produtora Horizonte", 125.5f, Midia.DVD);
        Filme salvo = servico.cadastrar(item);
        assertNotNull(salvo.getId());

        List<Filme> lista = servico.listarCatalogo();
        assertFalse(lista.isEmpty());

        Filme editado = new Filme(null, "A Viagem Espacial - Edicao Especial", "Produtora Horizonte", 142.0f, Midia.FITA_MAGNETICA);
        Filme resultadoEdicao = servico.atualizarCadastro(salvo.getId(), editado);
        assertEquals(Midia.FITA_MAGNETICA, resultadoEdicao.getMidia());
        assertEquals(142.0f, resultadoEdicao.getDuracao());

        assertEquals(3, servico.listarTiposMidia().size());

        servico.removerCadastro(salvo.getId());
        assertTrue(servico.listarCatalogo().stream().noneMatch(f -> f.getId().equals(salvo.getId())));
    }
}
