package com.restaurante.funcionarios.domain.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Departamento {
    private final String id;
    private String nome;
    private String descricao;
    private boolean ativo;
    private final LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    public Departamento(String nome, String descricao) {
        this.id = UUID.randomUUID().toString();
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = LocalDateTime.now();
        this.ativo = true;
        
        setNome(nome);
        setDescricao(descricao);
    }

    public Departamento(String id, String nome, String descricao, boolean ativo, 
                       LocalDateTime criadoEm, LocalDateTime atualizadoEm) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public void atualizarNome(String novoNome) {
        setNome(novoNome);
        this.atualizadoEm = LocalDateTime.now();
    }

    public void atualizarDescricao(String novaDescricao) {
        setDescricao(novaDescricao);
        this.atualizadoEm = LocalDateTime.now();
    }

    public void ativar() {
        if (this.ativo) {
            throw new IllegalStateException("Departamento já está ativo");
        }
        this.ativo = true;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void desativar() {
        if (!this.ativo) {
            throw new IllegalStateException("Departamento já está desativado");
        }
        this.ativo = false;
        this.atualizadoEm = LocalDateTime.now();
    }

    private void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do departamento não pode ser nulo ou vazio");
        }
        
        if (nome.trim().length() > 100) {
            throw new IllegalArgumentException("Nome do departamento não pode exceder 100 caracteres");
        }
        
        this.nome = nome.trim();
    }

    private void setDescricao(String descricao) {
        if (descricao != null && descricao.trim().length() > 500) {
            throw new IllegalArgumentException("Descrição do departamento não pode exceder 500 caracteres");
        }
        
        this.descricao = descricao != null ? descricao.trim() : "";
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Departamento that = (Departamento) obj;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Departamento{id='%s', nome='%s', ativo=%s}", id, nome, ativo);
    }
}