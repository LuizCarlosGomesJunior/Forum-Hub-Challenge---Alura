package com.forum_hub_alura.dto;

import jakarta.validation.constraints.NotBlank;

public class AtualizacaoTopicoDTO {

    @NotBlank
    private String titulo;

    @NotBlank
    private String mensagem;

    // Getters e Setters
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
}
