package com.edulead.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Organização cliente isolada dentro da plataforma EduLead. */
@Entity
@Table(name = "empresa")
public class Empresa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    public PlanoEmpresa plano = PlanoEmpresa.ESSENCIAL;

    @Column(nullable = false)
    public boolean ativo = true;

    @Column(nullable = false)
    public LocalDateTime criadoEm = LocalDateTime.now();
}
