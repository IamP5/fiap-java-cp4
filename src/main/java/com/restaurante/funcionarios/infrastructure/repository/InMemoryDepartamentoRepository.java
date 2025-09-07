package com.restaurante.funcionarios.infrastructure.repository;

import com.restaurante.funcionarios.domain.entity.Departamento;
import com.restaurante.funcionarios.domain.repository.DepartamentoRepository;
import com.restaurante.funcionarios.infrastructure.database.InMemoryDatabase;
import com.restaurante.funcionarios.infrastructure.database.model.DepartamentoData;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class InMemoryDepartamentoRepository implements DepartamentoRepository {
    private static InMemoryDepartamentoRepository instance;
    private static final String TABLE_NAME = "departamentos";
    private final InMemoryDatabase database;

    private InMemoryDepartamentoRepository() {
        this.database = InMemoryDatabase.getInstance();
    }

    public static synchronized InMemoryDepartamentoRepository getInstance() {
        if (instance == null) {
            instance = new InMemoryDepartamentoRepository();
        }
        return instance;
    }

    @Override
    public void salvar(Departamento departamento) {
        DepartamentoData data = toData(departamento);
        database.put(TABLE_NAME, departamento.getId(), data);
    }

    @Override
    public void atualizar(Departamento departamento) {
        DepartamentoData data = toData(departamento);
        database.put(TABLE_NAME, departamento.getId(), data);
    }

    @Override
    public void deletar(String id) {
        database.remove(TABLE_NAME, id);
    }

    @Override
    public Optional<Departamento> buscarPorId(String id) {
        DepartamentoData data = (DepartamentoData) database.get(TABLE_NAME, id);
        return data != null ? Optional.of(toEntity(data)) : Optional.empty();
    }

    @Override
    public Optional<Departamento> buscarPorNome(String nome) {
        return getAllData().stream()
            .filter(data -> nome.equalsIgnoreCase(data.getNome()))
            .findFirst()
            .map(this::toEntity);
    }

    @Override
    public List<Departamento> buscarAtivos() {
        return getAllData().stream()
            .filter(DepartamentoData::isAtivo)
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public List<Departamento> buscarInativos() {
        return getAllData().stream()
            .filter(data -> !data.isAtivo())
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public List<Departamento> buscarTodos() {
        return getAllData().stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public boolean existePorNome(String nome) {
        return getAllData().stream()
            .anyMatch(data -> nome.equalsIgnoreCase(data.getNome()));
    }

    @SuppressWarnings("unchecked")
    private List<DepartamentoData> getAllData() {
        Map<String, Object> table = database.getTable(TABLE_NAME);
        return table.values().stream()
            .map(obj -> (DepartamentoData) obj)
            .collect(Collectors.toList());
    }

    private DepartamentoData toData(Departamento departamento) {
        return new DepartamentoData(
            departamento.getId(),
            departamento.getNome(),
            departamento.getDescricao(),
            departamento.isAtivo(),
            departamento.getCriadoEm(),
            departamento.getAtualizadoEm()
        );
    }

    private Departamento toEntity(DepartamentoData data) {
        return new Departamento(
            data.getId(),
            data.getNome(),
            data.getDescricao(),
            data.isAtivo(),
            data.getCriadoEm(),
            data.getAtualizadoEm()
        );
    }
}