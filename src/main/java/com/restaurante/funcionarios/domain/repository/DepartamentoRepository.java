package com.restaurante.funcionarios.domain.repository;

import com.restaurante.funcionarios.domain.entity.Departamento;

import java.util.List;
import java.util.Optional;

public interface DepartamentoRepository {
    
    void salvar(Departamento departamento);
    
    void atualizar(Departamento departamento);
    
    void deletar(String id);
    
    Optional<Departamento> buscarPorId(String id);
    
    Optional<Departamento> buscarPorNome(String nome);
    
    List<Departamento> buscarAtivos();
    
    List<Departamento> buscarInativos();
    
    List<Departamento> buscarTodos();
    
    boolean existePorNome(String nome);
}