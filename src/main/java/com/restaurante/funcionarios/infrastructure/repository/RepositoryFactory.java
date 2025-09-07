package com.restaurante.funcionarios.infrastructure.repository;

import com.restaurante.funcionarios.domain.repository.DepartamentoRepository;
import com.restaurante.funcionarios.domain.repository.FuncionarioRepository;

public class RepositoryFactory {
    
    public enum RepositoryType {
        IN_MEMORY,
        ORACLE
    }
    
    private static RepositoryFactory instance;
    private final RepositoryType defaultType;

    private RepositoryFactory(RepositoryType defaultType) {
        this.defaultType = defaultType;
    }

    public static synchronized RepositoryFactory getInstance() {
        if (instance == null) {
            instance = new RepositoryFactory(RepositoryType.IN_MEMORY);
        }
        return instance;
    }

    public static synchronized RepositoryFactory getInstance(RepositoryType type) {
        if (instance == null) {
            instance = new RepositoryFactory(type);
        }
        return instance;
    }

    public FuncionarioRepository createFuncionarioRepository() {
        return createFuncionarioRepository(defaultType);
    }

    public FuncionarioRepository createFuncionarioRepository(RepositoryType type) {
        switch (type) {
            case IN_MEMORY:
                return InMemoryFuncionarioRepository.getInstance();
            case ORACLE:
                return OracleFuncionarioRepository.getInstance();
            default:
                throw new IllegalArgumentException("Tipo de repositório não suportado: " + type);
        }
    }

    public DepartamentoRepository createDepartamentoRepository() {
        return createDepartamentoRepository(defaultType);
    }

    public DepartamentoRepository createDepartamentoRepository(RepositoryType type) {
        switch (type) {
            case IN_MEMORY:
                return InMemoryDepartamentoRepository.getInstance();
            case ORACLE:
                return OracleDepartamentoRepository.getInstance();
            default:
                throw new IllegalArgumentException("Tipo de repositório não suportado: " + type);
        }
    }

    public RepositoryType getDefaultType() {
        return defaultType;
    }
}