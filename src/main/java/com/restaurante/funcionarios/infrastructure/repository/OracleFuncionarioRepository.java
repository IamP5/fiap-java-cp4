package com.restaurante.funcionarios.infrastructure.repository;

import com.restaurante.funcionarios.domain.entity.Funcionario;
import com.restaurante.funcionarios.domain.repository.FuncionarioRepository;
import com.restaurante.funcionarios.domain.valueobject.Cpf;
import com.restaurante.funcionarios.domain.valueobject.Email;
import com.restaurante.funcionarios.domain.valueobject.Salario;
import com.restaurante.funcionarios.infrastructure.database.OracleConnectionManager;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OracleFuncionarioRepository implements FuncionarioRepository {
    private static OracleFuncionarioRepository instance;
    private final OracleConnectionManager connectionManager;

    private OracleFuncionarioRepository() {
        this.connectionManager = OracleConnectionManager.getInstance();
    }

    public static synchronized OracleFuncionarioRepository getInstance() {
        if (instance == null) {
            instance = new OracleFuncionarioRepository();
        }
        return instance;
    }

    @Override
    public void salvar(Funcionario funcionario) {
        String sql = """
            INSERT INTO FUNCIONARIOS 
            (ID, NOME, CPF, EMAIL, SALARIO, CARGO, DEPARTAMENTO_ID, DATA_ADMISSAO, DATA_DEMISSAO, ATIVO, CRIADO_EM, ATUALIZADO_EM)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            
            statement.setString(1, funcionario.getId());
            statement.setString(2, funcionario.getNome());
            statement.setString(3, funcionario.getCpf().getValor());
            statement.setString(4, funcionario.getEmail().getEndereco());
            statement.setBigDecimal(5, funcionario.getSalario().getValor());
            statement.setString(6, funcionario.getCargo());
            statement.setString(7, funcionario.getDepartamentoId());
            statement.setDate(8, Date.valueOf(funcionario.getDataAdmissao()));
            statement.setDate(9, funcionario.getDataDemissao() != null ? Date.valueOf(funcionario.getDataDemissao()) : null);
            statement.setString(10, funcionario.isAtivo() ? "1" : "0");
            statement.setTimestamp(11, Timestamp.valueOf(funcionario.getCriadoEm()));
            statement.setTimestamp(12, Timestamp.valueOf(funcionario.getAtualizadoEm()));

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar funcionário: " + e.getMessage(), e);
        } finally {
            closeResources(statement, connection);
        }
    }

    @Override
    public void atualizar(Funcionario funcionario) {
        String sql = """
            UPDATE FUNCIONARIOS SET 
                NOME = ?, EMAIL = ?, SALARIO = ?, CARGO = ?, DEPARTAMENTO_ID = ?,
                DATA_DEMISSAO = ?, ATIVO = ?, ATUALIZADO_EM = ?
            WHERE ID = ?
            """;

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            
            statement.setString(1, funcionario.getNome());
            statement.setString(2, funcionario.getEmail().getEndereco());
            statement.setBigDecimal(3, funcionario.getSalario().getValor());
            statement.setString(4, funcionario.getCargo());
            statement.setString(5, funcionario.getDepartamentoId());
            statement.setDate(6, funcionario.getDataDemissao() != null ? Date.valueOf(funcionario.getDataDemissao()) : null);
            statement.setString(7, funcionario.isAtivo() ? "1" : "0");
            statement.setTimestamp(8, Timestamp.valueOf(funcionario.getAtualizadoEm()));
            statement.setString(9, funcionario.getId());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new RuntimeException("Funcionário não encontrado para atualização: " + funcionario.getId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar funcionário: " + e.getMessage(), e);
        } finally {
            closeResources(statement, connection);
        }
    }

    @Override
    public void deletar(String id) {
        String sql = "DELETE FROM FUNCIONARIOS WHERE ID = ?";

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, id);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new RuntimeException("Funcionário não encontrado para exclusão: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar funcionário: " + e.getMessage(), e);
        } finally {
            closeResources(statement, connection);
        }
    }

    @Override
    public Optional<Funcionario> buscarPorId(String id) {
        String sql = "SELECT * FROM FUNCIONARIOS WHERE ID = ?";
        
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, id);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return Optional.of(mapResultSetToFuncionario(resultSet));
            }
            
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar funcionário por ID: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<Funcionario> buscarPorCpf(Cpf cpf) {
        String sql = "SELECT * FROM FUNCIONARIOS WHERE CPF = ?";
        
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, cpf.getValor());
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return Optional.of(mapResultSetToFuncionario(resultSet));
            }
            
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar funcionário por CPF: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<Funcionario> buscarPorDepartamento(String departamentoId) {
        String sql = "SELECT * FROM FUNCIONARIOS WHERE DEPARTAMENTO_ID = ? ORDER BY NOME";
        return executeQuery(sql, departamentoId);
    }

    @Override
    public List<Funcionario> buscarPorCargo(String cargo) {
        String sql = "SELECT * FROM FUNCIONARIOS WHERE UPPER(CARGO) = UPPER(?) ORDER BY NOME";
        return executeQuery(sql, cargo);
    }

    @Override
    public List<Funcionario> buscarAtivos() {
        String sql = "SELECT * FROM FUNCIONARIOS WHERE ATIVO = '1' ORDER BY NOME";
        return executeQuery(sql);
    }

    @Override
    public List<Funcionario> buscarInativos() {
        String sql = "SELECT * FROM FUNCIONARIOS WHERE ATIVO = '0' ORDER BY NOME";
        return executeQuery(sql);
    }

    @Override
    public List<Funcionario> buscarTodos() {
        String sql = "SELECT * FROM FUNCIONARIOS ORDER BY NOME";
        return executeQuery(sql);
    }

    @Override
    public List<Funcionario> buscarPorNome(String nome) {
        String sql = "SELECT * FROM FUNCIONARIOS WHERE UPPER(NOME) LIKE UPPER(?) ORDER BY NOME";
        return executeQuery(sql, "%" + nome + "%");
    }

    @Override
    public boolean existePorCpf(Cpf cpf) {
        String sql = "SELECT COUNT(*) FROM FUNCIONARIOS WHERE CPF = ?";
        
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, cpf.getValor());
            
            resultSet = statement.executeQuery();
            resultSet.next();
            
            return resultSet.getInt(1) > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar existência por CPF: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public long contarPorDepartamento(String departamentoId) {
        String sql = "SELECT COUNT(*) FROM FUNCIONARIOS WHERE DEPARTAMENTO_ID = ? AND ATIVO = '1'";
        
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, departamentoId);
            
            resultSet = statement.executeQuery();
            resultSet.next();
            
            return resultSet.getLong(1);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao contar funcionários por departamento: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    private List<Funcionario> executeQuery(String sql, Object... parameters) {
        List<Funcionario> funcionarios = new ArrayList<>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                funcionarios.add(mapResultSetToFuncionario(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao executar consulta: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }

        return funcionarios;
    }

    private Funcionario mapResultSetToFuncionario(ResultSet rs) throws SQLException {
        LocalDate dataAdmissao = rs.getDate("DATA_ADMISSAO").toLocalDate();
        LocalDate dataDemissao = rs.getDate("DATA_DEMISSAO") != null ? rs.getDate("DATA_DEMISSAO").toLocalDate() : null;
        LocalDateTime criadoEm = rs.getTimestamp("CRIADO_EM").toLocalDateTime();
        LocalDateTime atualizadoEm = rs.getTimestamp("ATUALIZADO_EM").toLocalDateTime();
        boolean ativo = "1".equals(rs.getString("ATIVO"));

        return new Funcionario(
            rs.getString("ID"),
            rs.getString("NOME"),
            new Cpf(rs.getString("CPF")),
            new Email(rs.getString("EMAIL")),
            new Salario(rs.getBigDecimal("SALARIO")),
            rs.getString("CARGO"),
            rs.getString("DEPARTAMENTO_ID"),
            dataAdmissao,
            dataDemissao,
            ativo,
            criadoEm,
            atualizadoEm
        );
    }

    private void closeResources(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    System.err.println("Erro ao fechar recurso: " + e.getMessage());
                }
            }
        }
    }
}