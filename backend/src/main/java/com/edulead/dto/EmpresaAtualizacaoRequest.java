package com.edulead.dto;

/** Dados parciais permitidos na manutenção de empresas pela administração da plataforma. */
public record EmpresaAtualizacaoRequest(String nome, String plano, Boolean ativo) {
}
