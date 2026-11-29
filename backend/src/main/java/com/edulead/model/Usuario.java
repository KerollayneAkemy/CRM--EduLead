package com.edulead.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String nome;

    @Column(unique = true, nullable = false)
    public String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String senha;

    @ManyToOne(optional = false)
    @JsonIgnore
    public Empresa empresa;

    /** Permissão da dona da plataforma; não substitui GESTOR ou ATENDENTE. */
    @Column(nullable = false)
    @JsonIgnore
    public boolean administradorPlataforma = false;

    public String cargo = "ATENDENTE";
    public boolean ativo = true;
}
