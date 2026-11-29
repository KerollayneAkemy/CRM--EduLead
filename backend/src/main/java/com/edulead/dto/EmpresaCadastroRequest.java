package com.edulead.dto;

/** Dados recebidos somente pela área administrativa da plataforma. */
public record EmpresaCadastroRequest(
        String nome,
        String plano,
        String nomeGestor,
        String emailGestor,
        String senhaGestor) {
}
