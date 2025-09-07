package com.restaurante.funcionarios.domain.exception;

public class FuncionarioException extends RuntimeException {
    
    public FuncionarioException(String mensagem) {
        super(mensagem);
    }
    
    public FuncionarioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
    
    public static class FuncionarioNaoEncontradoException extends FuncionarioException {
        public FuncionarioNaoEncontradoException(String id) {
            super("Funcionário não encontrado com ID: " + id);
        }
        
        public FuncionarioNaoEncontradoException(String campo, String valor) {
            super(String.format("Funcionário não encontrado com %s: %s", campo, valor));
        }
    }
    
    public static class FuncionarioJaExisteException extends FuncionarioException {
        public FuncionarioJaExisteException(String cpf) {
            super("Já existe um funcionário cadastrado com o CPF: " + cpf);
        }
    }
    
    public static class DepartamentoNaoEncontradoException extends FuncionarioException {
        public DepartamentoNaoEncontradoException(String id) {
            super("Departamento não encontrado com ID: " + id);
        }
        
        public DepartamentoNaoEncontradoException(String campo, String valor) {
            super(String.format("Departamento não encontrado com %s: %s", campo, valor));
        }
    }
    
    public static class DepartamentoJaExisteException extends FuncionarioException {
        public DepartamentoJaExisteException(String nome) {
            super("Já existe um departamento com o nome: " + nome);
        }
    }
    
    public static class DepartamentoComFuncionariosException extends FuncionarioException {
        public DepartamentoComFuncionariosException(String departamentoId) {
            super("Não é possível excluir o departamento pois existem funcionários vinculados: " + departamentoId);
        }
    }
    
    public static class OperacaoInvalidaException extends FuncionarioException {
        public OperacaoInvalidaException(String mensagem) {
            super("Operação inválida: " + mensagem);
        }
    }
    
    public static class DadosInvalidosException extends FuncionarioException {
        public DadosInvalidosException(String mensagem) {
            super("Dados inválidos: " + mensagem);
        }
    }
}