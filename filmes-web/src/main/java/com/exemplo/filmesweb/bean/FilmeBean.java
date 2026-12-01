package com.exemplo.filmesweb.bean;

import com.exemplo.filmesweb.dto.FilmeDTO;
import com.exemplo.filmesweb.dto.Midia;
import com.exemplo.filmesweb.service.FilmeApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("filmeBean")
@ViewScoped
public class FilmeBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private FilmeApiClient apiClient;

    private FilmeDTO filme = new FilmeDTO();
    private List<FilmeDTO> filmes = new ArrayList<>();
    private List<Midia> tiposMidia = new ArrayList<>();

    @PostConstruct
    public void inicializar() {
        tiposMidia = apiClient.buscarMidias();
        atualizarListagem();
    }

    public void atualizarListagem() {
        try {
            filmes = apiClient.buscarTodos();
        } catch (Exception ex) {
            filmes = new ArrayList<>();
            registrarMensagem(FacesMessage.SEVERITY_WARN,
                    "Não foi possível conectar à API em http://localhost:8080/api/filmes. Verifique se o backend está em execução.");
        }
    }

    public void salvar() {
        try {
            if (filme.getId() == null) {
                apiClient.enviarNovo(filme);
                registrarMensagem(FacesMessage.SEVERITY_INFO, "Filme cadastrado com sucesso!");
            } else {
                apiClient.enviarAtualizacao(filme.getId(), filme);
                registrarMensagem(FacesMessage.SEVERITY_INFO, "Filme atualizado com sucesso!");
            }
            filme = new FilmeDTO();
            atualizarListagem();
        } catch (Exception ex) {
            registrarMensagem(FacesMessage.SEVERITY_ERROR,
                    "Falha ao gravar filme na API: " + ex.getMessage());
        }
    }

    public void carregarParaEdicao(FilmeDTO selecionado) {
        this.filme = new FilmeDTO(
                selecionado.getId(),
                selecionado.getNome(),
                selecionado.getProdutor(),
                selecionado.getDuracao(),
                selecionado.getMidia()
        );
    }

    public void cancelarEdicao() {
        this.filme = new FilmeDTO();
    }

    public void excluir(Long codigo) {
        try {
            apiClient.solicitarExclusao(codigo);
            if (filme.getId() != null && filme.getId().equals(codigo)) {
                filme = new FilmeDTO();
            }
            registrarMensagem(FacesMessage.SEVERITY_INFO, "Filme removido com sucesso!");
            atualizarListagem();
        } catch (Exception ex) {
            registrarMensagem(FacesMessage.SEVERITY_ERROR,
                    "Falha ao excluir filme na API: " + ex.getMessage());
        }
    }

    public boolean isModoEdicao() {
        return filme != null && filme.getId() != null;
    }

    private void registrarMensagem(FacesMessage.Severity nivel, String texto) {
        FacesContext contexto = FacesContext.getCurrentInstance();
        if (contexto != null) {
            contexto.addMessage(null, new FacesMessage(nivel, texto, null));
        }
    }

    public FilmeDTO getFilme() {
        return filme;
    }

    public void setFilme(FilmeDTO filme) {
        this.filme = filme;
    }

    public List<FilmeDTO> getFilmes() {
        return filmes;
    }

    public List<Midia> getTiposMidia() {
        return tiposMidia;
    }
}
