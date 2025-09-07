package com.restaurante.funcionarios.domain.service;

import com.restaurante.funcionarios.domain.entity.Departamento;
import com.restaurante.funcionarios.domain.exception.FuncionarioException;
import com.restaurante.funcionarios.domain.repository.DepartamentoRepository;
import com.restaurante.funcionarios.domain.repository.FuncionarioRepository;

import java.util.List;

public class DepartamentoService {
    private static DepartamentoService instance;
    private final DepartamentoRepository departamentoRepository;
    private final FuncionarioRepository funcionarioRepository;

    private DepartamentoService(DepartamentoRepository departamentoRepository,
                               FuncionarioRepository funcionarioRepository) {
        this.departamentoRepository = departamentoRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    public static synchronized DepartamentoService getInstance(DepartamentoRepository departamentoRepository,
                                                              FuncionarioRepository funcionarioRepository) {
        if (instance == null) {
            instance = new DepartamentoService(departamentoRepository, funcionarioRepository);
        }
        return instance;
    }

    public Departamento criarDepartamento(String nome, String descricao) {
        try {
            if (departamentoRepository.existePorNome(nome)) {
                throw new FuncionarioException.DepartamentoJaExisteException(nome);
            }

            var departamento = new Departamento(nome, descricao);
            departamentoRepository.salvar(departamento);
            
            return departamento;
        } catch (IllegalArgumentException e) {
            throw new FuncionarioException.DadosInvalidosException(e.getMessage());
        }
    }

    public Departamento buscarDepartamentoPorId(String id) {
        return departamentoRepository.buscarPorId(id)
            .orElseThrow(() -> new FuncionarioException.DepartamentoNaoEncontradoException(id));
    }

    public Departamento buscarDepartamentoPorNome(String nome) {
        return departamentoRepository.buscarPorNome(nome)
            .orElseThrow(() -> new FuncionarioException.DepartamentoNaoEncontradoException("nome", nome));
    }

    public List<Departamento> listarDepartamentosAtivos() {
        return departamentoRepository.buscarAtivos();
    }

    public List<Departamento> listarTodosDepartamentos() {
        return departamentoRepository.buscarTodos();
    }

    public Departamento atualizarDepartamento(String departamentoId, String novoNome, String novaDescricao) {
        try {
            var departamento = buscarDepartamentoPorId(departamentoId);

            if (novoNome != null && !novoNome.trim().isEmpty() && !novoNome.equals(departamento.getNome())) {
                if (departamentoRepository.existePorNome(novoNome)) {
                    throw new FuncionarioException.DepartamentoJaExisteException(novoNome);
                }
                departamento.atualizarNome(novoNome);
            }

            if (novaDescricao != null) {
                departamento.atualizarDescricao(novaDescricao);
            }

            departamentoRepository.atualizar(departamento);
            
            return departamento;
        } catch (IllegalArgumentException e) {
            throw new FuncionarioException.DadosInvalidosException(e.getMessage());
        }
    }

    public void ativarDepartamento(String departamentoId) {
        var departamento = buscarDepartamentoPorId(departamentoId);
        
        try {
            departamento.ativar();
            departamentoRepository.atualizar(departamento);
        } catch (IllegalStateException e) {
            throw new FuncionarioException.OperacaoInvalidaException(e.getMessage());
        }
    }

    public void desativarDepartamento(String departamentoId) {
        var departamento = buscarDepartamentoPorId(departamentoId);
        
        long quantidadeFuncionarios = funcionarioRepository.contarPorDepartamento(departamentoId);
        if (quantidadeFuncionarios > 0) {
            throw new FuncionarioException.DepartamentoComFuncionariosException(departamentoId);
        }
        
        try {
            departamento.desativar();
            departamentoRepository.atualizar(departamento);
        } catch (IllegalStateException e) {
            throw new FuncionarioException.OperacaoInvalidaException(e.getMessage());
        }
    }

    public void excluirDepartamento(String departamentoId) {
        var departamento = buscarDepartamentoPorId(departamentoId);
        
        long quantidadeFuncionarios = funcionarioRepository.contarPorDepartamento(departamentoId);
        if (quantidadeFuncionarios > 0) {
            throw new FuncionarioException.DepartamentoComFuncionariosException(departamentoId);
        }
        
        departamentoRepository.deletar(departamentoId);
    }
}