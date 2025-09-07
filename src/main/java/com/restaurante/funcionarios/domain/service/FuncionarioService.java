package com.restaurante.funcionarios.domain.service;

import com.restaurante.funcionarios.domain.entity.Funcionario;
import com.restaurante.funcionarios.domain.exception.FuncionarioException;
import com.restaurante.funcionarios.domain.repository.DepartamentoRepository;
import com.restaurante.funcionarios.domain.repository.FuncionarioRepository;
import com.restaurante.funcionarios.domain.valueobject.Cpf;
import com.restaurante.funcionarios.domain.valueobject.Email;
import com.restaurante.funcionarios.domain.valueobject.Salario;

import java.util.List;

public class FuncionarioService {
    private static FuncionarioService instance;
    private final FuncionarioRepository funcionarioRepository;
    private final DepartamentoRepository departamentoRepository;

    private FuncionarioService(FuncionarioRepository funcionarioRepository, 
                              DepartamentoRepository departamentoRepository) {
        this.funcionarioRepository = funcionarioRepository;
        this.departamentoRepository = departamentoRepository;
    }

    public static synchronized FuncionarioService getInstance(FuncionarioRepository funcionarioRepository, 
                                                             DepartamentoRepository departamentoRepository) {
        if (instance == null) {
            instance = new FuncionarioService(funcionarioRepository, departamentoRepository);
        }
        return instance;
    }

    public Funcionario cadastrarFuncionario(String nome, Cpf cpf, Email email, 
                                           Salario salario, String cargo, String departamentoId) {
        try {
            if (funcionarioRepository.existePorCpf(cpf)) {
                throw new FuncionarioException.FuncionarioJaExisteException(cpf.getValorFormatado());
            }

            var departamento = departamentoRepository.buscarPorId(departamentoId)
                .orElseThrow(() -> new FuncionarioException.DepartamentoNaoEncontradoException(departamentoId));

            if (!departamento.isAtivo()) {
                throw new FuncionarioException.OperacaoInvalidaException(
                    "Não é possível cadastrar funcionário em departamento inativo");
            }

            var funcionario = new Funcionario(nome, cpf, email, salario, cargo, departamentoId);
            funcionarioRepository.salvar(funcionario);
            
            return funcionario;
        } catch (IllegalArgumentException e) {
            throw new FuncionarioException.DadosInvalidosException(e.getMessage());
        }
    }

    public Funcionario buscarFuncionarioPorId(String id) {
        return funcionarioRepository.buscarPorId(id)
            .orElseThrow(() -> new FuncionarioException.FuncionarioNaoEncontradoException(id));
    }

    public Funcionario buscarFuncionarioPorCpf(Cpf cpf) {
        return funcionarioRepository.buscarPorCpf(cpf)
            .orElseThrow(() -> new FuncionarioException.FuncionarioNaoEncontradoException("CPF", cpf.getValorFormatado()));
    }

    public List<Funcionario> listarFuncionariosAtivos() {
        return funcionarioRepository.buscarAtivos();
    }

    public List<Funcionario> listarFuncionariosPorDepartamento(String departamentoId) {
        var departamento = departamentoRepository.buscarPorId(departamentoId)
            .orElseThrow(() -> new FuncionarioException.DepartamentoNaoEncontradoException(departamentoId));
        
        return funcionarioRepository.buscarPorDepartamento(departamentoId);
    }

    public Funcionario atualizarDadosFuncionario(String funcionarioId, String novoNome, 
                                               Email novoEmail, String novoCargo) {
        try {
            var funcionario = buscarFuncionarioPorId(funcionarioId);
            
            if (!funcionario.isAtivo()) {
                throw new FuncionarioException.OperacaoInvalidaException(
                    "Não é possível atualizar dados de funcionário inativo");
            }

            if (novoNome != null && !novoNome.trim().isEmpty()) {
                funcionario.atualizarNome(novoNome);
            }
            
            if (novoEmail != null) {
                funcionario.atualizarEmail(novoEmail);
            }
            
            funcionarioRepository.atualizar(funcionario);
            
            return funcionario;
        } catch (IllegalArgumentException e) {
            throw new FuncionarioException.DadosInvalidosException(e.getMessage());
        }
    }

    public Funcionario promoverFuncionario(String funcionarioId, String novoCargo, Salario novoSalario) {
        try {
            var funcionario = buscarFuncionarioPorId(funcionarioId);
            
            if (!funcionario.isAtivo()) {
                throw new FuncionarioException.OperacaoInvalidaException(
                    "Não é possível promover funcionário inativo");
            }

            funcionario.promover(novoCargo, novoSalario);
            funcionarioRepository.atualizar(funcionario);
            
            return funcionario;
        } catch (IllegalArgumentException e) {
            throw new FuncionarioException.DadosInvalidosException(e.getMessage());
        }
    }

    public Funcionario transferirFuncionario(String funcionarioId, String novoDepartamentoId) {
        var funcionario = buscarFuncionarioPorId(funcionarioId);
        
        if (!funcionario.isAtivo()) {
            throw new FuncionarioException.OperacaoInvalidaException(
                "Não é possível transferir funcionário inativo");
        }
        
        var novoDepartamento = departamentoRepository.buscarPorId(novoDepartamentoId)
            .orElseThrow(() -> new FuncionarioException.DepartamentoNaoEncontradoException(novoDepartamentoId));
        
        if (!novoDepartamento.isAtivo()) {
            throw new FuncionarioException.OperacaoInvalidaException(
                "Não é possível transferir funcionário para departamento inativo");
        }

        funcionario.transferir(novoDepartamentoId);
        funcionarioRepository.atualizar(funcionario);
        
        return funcionario;
    }

    public void demitirFuncionario(String funcionarioId) {
        var funcionario = buscarFuncionarioPorId(funcionarioId);
        
        try {
            funcionario.demitir();
            funcionarioRepository.atualizar(funcionario);
        } catch (IllegalStateException e) {
            throw new FuncionarioException.OperacaoInvalidaException(e.getMessage());
        }
    }

    public void reativarFuncionario(String funcionarioId) {
        var funcionario = buscarFuncionarioPorId(funcionarioId);
        
        try {
            funcionario.reativar();
            funcionarioRepository.atualizar(funcionario);
        } catch (IllegalStateException e) {
            throw new FuncionarioException.OperacaoInvalidaException(e.getMessage());
        }
    }
}