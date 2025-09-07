package com.restaurante.funcionarios.domain.repository;

import com.restaurante.funcionarios.domain.entity.Funcionario;
import com.restaurante.funcionarios.domain.valueobject.Cpf;

import java.util.List;
import java.util.Optional;

public interface FuncionarioRepository {
    
    void salvar(Funcionario funcionario);
    
    void atualizar(Funcionario funcionario);
    
    void deletar(String id);
    
    Optional<Funcionario> buscarPorId(String id);
    
    Optional<Funcionario> buscarPorCpf(Cpf cpf);
    
    List<Funcionario> buscarPorDepartamento(String departamentoId);
    
    List<Funcionario> buscarPorCargo(String cargo);
    
    List<Funcionario> buscarAtivos();
    
    List<Funcionario> buscarInativos();
    
    List<Funcionario> buscarTodos();
    
    List<Funcionario> buscarPorNome(String nome);
    
    boolean existePorCpf(Cpf cpf);
    
    long contarPorDepartamento(String departamentoId);
}