package com.restaurante.funcionarios.infrastructure.repository;

import com.restaurante.funcionarios.domain.entity.Funcionario;
import com.restaurante.funcionarios.domain.repository.FuncionarioRepository;
import com.restaurante.funcionarios.domain.valueobject.Cpf;
import com.restaurante.funcionarios.domain.valueobject.Email;
import com.restaurante.funcionarios.domain.valueobject.Salario;
import com.restaurante.funcionarios.infrastructure.database.InMemoryDatabase;
import com.restaurante.funcionarios.infrastructure.database.model.FuncionarioData;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class InMemoryFuncionarioRepository implements FuncionarioRepository {
    private static InMemoryFuncionarioRepository instance;
    private static final String TABLE_NAME = "funcionarios";
    private final InMemoryDatabase database;

    private InMemoryFuncionarioRepository() {
        this.database = InMemoryDatabase.getInstance();
    }

    public static synchronized InMemoryFuncionarioRepository getInstance() {
        if (instance == null) {
            instance = new InMemoryFuncionarioRepository();
        }
        return instance;
    }

    @Override
    public void salvar(Funcionario funcionario) {
        FuncionarioData data = toData(funcionario);
        database.put(TABLE_NAME, funcionario.getId(), data);
    }

    @Override
    public void atualizar(Funcionario funcionario) {
        FuncionarioData data = toData(funcionario);
        database.put(TABLE_NAME, funcionario.getId(), data);
    }

    @Override
    public void deletar(String id) {
        database.remove(TABLE_NAME, id);
    }

    @Override
    public Optional<Funcionario> buscarPorId(String id) {
        FuncionarioData data = (FuncionarioData) database.get(TABLE_NAME, id);
        return data != null ? Optional.of(toEntity(data)) : Optional.empty();
    }

    @Override
    public Optional<Funcionario> buscarPorCpf(Cpf cpf) {
        return getAllData().stream()
            .filter(data -> cpf.getValor().equals(data.getCpf()))
            .findFirst()
            .map(this::toEntity);
    }

    @Override
    public List<Funcionario> buscarPorDepartamento(String departamentoId) {
        return getAllData().stream()
            .filter(data -> departamentoId.equals(data.getDepartamentoId()))
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public List<Funcionario> buscarPorCargo(String cargo) {
        return getAllData().stream()
            .filter(data -> cargo.equalsIgnoreCase(data.getCargo()))
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public List<Funcionario> buscarAtivos() {
        return getAllData().stream()
            .filter(FuncionarioData::isAtivo)
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public List<Funcionario> buscarInativos() {
        return getAllData().stream()
            .filter(data -> !data.isAtivo())
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public List<Funcionario> buscarTodos() {
        return getAllData().stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public List<Funcionario> buscarPorNome(String nome) {
        return getAllData().stream()
            .filter(data -> data.getNome().toLowerCase().contains(nome.toLowerCase()))
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    @Override
    public boolean existePorCpf(Cpf cpf) {
        return getAllData().stream()
            .anyMatch(data -> cpf.getValor().equals(data.getCpf()));
    }

    @Override
    public long contarPorDepartamento(String departamentoId) {
        return getAllData().stream()
            .filter(data -> departamentoId.equals(data.getDepartamentoId()) && data.isAtivo())
            .count();
    }

    @SuppressWarnings("unchecked")
    private List<FuncionarioData> getAllData() {
        Map<String, Object> table = database.getTable(TABLE_NAME);
        return table.values().stream()
            .map(obj -> (FuncionarioData) obj)
            .collect(Collectors.toList());
    }

    private FuncionarioData toData(Funcionario funcionario) {
        return new FuncionarioData(
            funcionario.getId(),
            funcionario.getNome(),
            funcionario.getCpf().getValor(),
            funcionario.getEmail().getEndereco(),
            funcionario.getSalario().getValor(),
            funcionario.getCargo(),
            funcionario.getDepartamentoId(),
            funcionario.getDataAdmissao(),
            funcionario.getDataDemissao(),
            funcionario.isAtivo(),
            funcionario.getCriadoEm(),
            funcionario.getAtualizadoEm()
        );
    }

    private Funcionario toEntity(FuncionarioData data) {
        return new Funcionario(
            data.getId(),
            data.getNome(),
            new Cpf(data.getCpf()),
            new Email(data.getEmail()),
            new Salario(data.getSalario()),
            data.getCargo(),
            data.getDepartamentoId(),
            data.getDataAdmissao(),
            data.getDataDemissao(),
            data.isAtivo(),
            data.getCriadoEm(),
            data.getAtualizadoEm()
        );
    }
}