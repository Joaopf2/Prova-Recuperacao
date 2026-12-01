package com.exemplo.filmesapi.service;

import com.exemplo.filmesapi.model.Filme;
import com.exemplo.filmesapi.model.Midia;
import com.exemplo.filmesapi.repository.FilmeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Service
public class FilmeService {

    private final FilmeRepository filmeRepository;

    public FilmeService(FilmeRepository filmeRepository) {
        this.filmeRepository = filmeRepository;
    }

    @Transactional
    public Filme cadastrar(Filme novoFilme) {
        novoFilme.setId(null);
        return filmeRepository.save(novoFilme);
    }

    @Transactional(readOnly = true)
    public List<Filme> listarCatalogo() {
        return filmeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Filme obterPorId(Long codigoFilme) {
        return filmeRepository.findById(codigoFilme)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Registro de filme nao localizado para o codigo: " + codigoFilme));
    }

    @Transactional
    public Filme atualizarCadastro(Long codigoFilme, Filme dadosAtualizados) {
        Filme existente = obterPorId(codigoFilme);
        existente.setNome(dadosAtualizados.getNome());
        existente.setProdutor(dadosAtualizados.getProdutor());
        existente.setDuracao(dadosAtualizados.getDuracao());
        existente.setMidia(dadosAtualizados.getMidia());
        return filmeRepository.save(existente);
    }

    @Transactional
    public void removerCadastro(Long codigoFilme) {
        Filme existente = obterPorId(codigoFilme);
        filmeRepository.delete(existente);
    }

    public List<Midia> listarTiposMidia() {
        return Arrays.asList(Midia.values());
    }
}
