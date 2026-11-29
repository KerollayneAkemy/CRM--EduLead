package com.edulead.controller;

import com.edulead.dto.EmpresaAtualizacaoRequest;
import com.edulead.dto.EmpresaCadastroRequest;
import com.edulead.model.Empresa;
import com.edulead.service.EmpresaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {
    private final EmpresaService empresas;

    public EmpresaController(EmpresaService empresas) {
        this.empresas = empresas;
    }

    @GetMapping
    public List<Empresa> all() {
        return empresas.all();
    }

    @PostMapping
    public Empresa create(@RequestBody EmpresaCadastroRequest request) {
        return empresas.create(request);
    }

    @PutMapping("/{id}")
    public Empresa update(@PathVariable Long id, @RequestBody EmpresaAtualizacaoRequest request) {
        return empresas.update(id, request);
    }
}
