package com.restaurante.funcionarios.domain.entity;

import com.restaurante.funcionarios.domain.valueobject.Cpf;
import com.restaurante.funcionarios.domain.valueobject.Email;
import com.restaurante.funcionarios.domain.valueobject.Salario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Funcionario {
    private final String id;
    private String nome;
    private final Cpf cpf;
    private Email email;
    private Salario salario;
    private String cargo;
    private String departamentoId;
    private LocalDate dataAdmissao;
    private LocalDate dataDemissao;
    private boolean ativo;
    private final LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    public Funcionario(String nome, Cpf cpf, Email email, Salario salario, 
                      String cargo, String departamentoId) {
        this.id = UUID.randomUUID().toString();
        this.cpf = cpf;
        this.dataAdmissao = LocalDate.now();
        this.ativo = true;
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = LocalDateTime.now();
        
        setNome(nome);
        setEmail(email);
        setSalario(salario);
        setCargo(cargo);
        setDepartamentoId(departamentoId);
    }

    public Funcionario(String id, String nome, Cpf cpf, Email email, Salario salario,
                      String cargo, String departamentoId, LocalDate dataAdmissao,
                      LocalDate dataDemissao, boolean ativo, LocalDateTime criadoEm,
                      LocalDateTime atualizadoEm) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.salario = salario;
        this.cargo = cargo;
        this.departamentoId = departamentoId;
        this.dataAdmissao = dataAdmissao;
        this.dataDemissao = dataDemissao;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public void atualizarNome(String novoNome) {
        setNome(novoNome);
        this.atualizadoEm = LocalDateTime.now();
    }

    public void atualizarEmail(Email novoEmail) {
        setEmail(novoEmail);
        this.atualizadoEm = LocalDateTime.now();
    }

    public void atualizarSalario(Salario novoSalario) {
        setSalario(novoSalario);
        this.atualizadoEm = LocalDateTime.now();
    }

    public void promover(String novoCargo, Salario novoSalario) {
        if (novoSalario.isMenorQue(this.salario)) {
            throw new IllegalArgumentException("Novo salário não pode ser menor que o atual em uma promoção");
        }
        setCargo(novoCargo);
        setSalario(novoSalario);
        this.atualizadoEm = LocalDateTime.now();
    }

    public void transferir(String novoDepartamentoId) {
        setDepartamentoId(novoDepartamentoId);
        this.atualizadoEm = LocalDateTime.now();
    }

    public void demitir() {
        if (!this.ativo) {
            throw new IllegalStateException("Funcionário já foi demitido");
        }
        this.ativo = false;
        this.dataDemissao = LocalDate.now();
        this.atualizadoEm = LocalDateTime.now();
    }

    public void reativar() {
        if (this.ativo) {
            throw new IllegalStateException("Funcionário já está ativo");
        }
        this.ativo = true;
        this.dataDemissao = null;
        this.atualizadoEm = LocalDateTime.now();
    }

    public boolean isElegivel(Salario salarioMinimo) {
        return this.salario.isMaiorQue(salarioMinimo) || this.salario.equals(salarioMinimo);
    }

    private void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser nulo ou vazio");
        }
        
        if (nome.trim().length() > 200) {
            throw new IllegalArgumentException("Nome não pode exceder 200 caracteres");
        }
        
        this.nome = nome.trim();
    }

    private void setEmail(Email email) {
        if (email == null) {
            throw new IllegalArgumentException("Email não pode ser nulo");
        }
        this.email = email;
    }

    private void setSalario(Salario salario) {
        if (salario == null) {
            throw new IllegalArgumentException("Salário não pode ser nulo");
        }
        this.salario = salario;
    }

    private void setCargo(String cargo) {
        if (cargo == null || cargo.trim().isEmpty()) {
            throw new IllegalArgumentException("Cargo não pode ser nulo ou vazio");
        }
        
        if (cargo.trim().length() > 100) {
            throw new IllegalArgumentException("Cargo não pode exceder 100 caracteres");
        }
        
        this.cargo = cargo.trim();
    }

    private void setDepartamentoId(String departamentoId) {
        if (departamentoId == null || departamentoId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID do departamento não pode ser nulo ou vazio");
        }
        this.departamentoId = departamentoId.trim();
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Cpf getCpf() {
        return cpf;
    }

    public Email getEmail() {
        return email;
    }

    public Salario getSalario() {
        return salario;
    }

    public String getCargo() {
        return cargo;
    }

    public String getDepartamentoId() {
        return departamentoId;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    public LocalDate getDataDemissao() {
        return dataDemissao;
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
        Funcionario that = (Funcionario) obj;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Funcionario{id='%s', nome='%s', cargo='%s', ativo=%s}", 
                           id, nome, cargo, ativo);
    }
}