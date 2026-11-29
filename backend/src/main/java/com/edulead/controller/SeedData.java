package com.edulead.controller;

import com.edulead.model.Curso;
import com.edulead.model.Empresa;
import com.edulead.model.Interessado;
import com.edulead.model.Usuario;
import com.edulead.repository.CursoRepository;
import com.edulead.repository.EmpresaRepository;
import com.edulead.repository.InteressadoRepository;
import com.edulead.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Dados de demonstração estritamente opt-in no perfil de desenvolvimento. A
 * condição evita qualquer inserção automática em produção ou em banco já usado.
 */
@Configuration
@Profile("dev")
@ConditionalOnProperty(name = "edulead.seed.enabled", havingValue = "true")
public class SeedData {

    @Bean
    CommandLineRunner seed(CursoRepository cursos, UsuarioRepository usuarios, InteressadoRepository interessados,
            EmpresaRepository empresas, PasswordEncoder passwordEncoder) {

        return args -> {
            // Não sobrescreve dados existentes; a demonstração é criada apenas no primeiro uso.
            if (usuarios.count() > 0) {
                return;
            }

            Empresa empresa = new Empresa();
            empresa.nome = "EduLead Demonstração";
            empresa = empresas.save(empresa);

            Curso administracao = new Curso();
            administracao.nome = "Administração";
            administracao.descricao = "Formação em gestão e negócios";
            administracao.empresa = empresa;
            Curso informatica = new Curso();
            informatica.nome = "Informática";
            informatica.descricao = "Tecnologia e desenvolvimento";
            informatica.empresa = empresa;
            cursos.saveAll(List.of(administracao, informatica));

            Usuario ana = new Usuario();
            ana.nome = "Ana Martins";
            ana.email = "ana@edulead.com";
            ana.senha = passwordEncoder.encode("123456");
            ana.cargo = "GESTOR";
            ana.empresa = empresa;
            usuarios.save(ana);

            Interessado marina = new Interessado();
            marina.nome = "Marina Costa";
            marina.telefone = "(92) 99999-1234";
            marina.email = "marina@email.com";
            marina.origem = "Instagram";
            marina.etapa = "PRIMEIRO_CONTATO";
            marina.empresa = empresa;
            marina.curso = administracao;
            marina.responsavel = ana;
            marina.proximoContato = LocalDate.now().plusDays(1);
            interessados.save(marina);
        };
    }
}
