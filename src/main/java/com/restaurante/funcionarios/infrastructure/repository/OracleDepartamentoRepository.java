package com.restaurante.funcionarios.infrastructure.repository;

import com.restaurante.funcionarios.domain.entity.Departamento;
import com.restaurante.funcionarios.domain.repository.DepartamentoRepository;
import com.restaurante.funcionarios.infrastructure.database.OracleConnectionManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OracleDepartamentoRepository implements DepartamentoRepository {
    private static OracleDepartamentoRepository instance;
    private final OracleConnectionManager connectionManager;

    private OracleDepartamentoRepository() {
        this.connectionManager = OracleConnectionManager.getInstance();
    }

    public static synchronized OracleDepartamentoRepository getInstance() {
        if (instance == null) {
            instance = new OracleDepartamentoRepository();
        }
        return instance;
    }

    @Override
    public void salvar(Departamento departamento) {
        String sql = """
            INSERT INTO DEPARTAMENTOS 
            (ID, NOME, DESCRICAO, ATIVO, CRIADO_EM, ATUALIZADO_EM)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            
            statement.setString(1, departamento.getId());
            statement.setString(2, departamento.getNome());
            statement.setString(3, departamento.getDescricao());
            statement.setString(4, departamento.isAtivo() ? "1" : "0");
            statement.setTimestamp(5, Timestamp.valueOf(departamento.getCriadoEm()));
            statement.setTimestamp(6, Timestamp.valueOf(departamento.getAtualizadoEm()));

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar departamento: " + e.getMessage(), e);
        } finally {
            closeResources(statement, connection);
        }
    }

    @Override
    public void atualizar(Departamento departamento) {
        String sql = """
            UPDATE DEPARTAMENTOS SET 
                NOME = ?, DESCRICAO = ?, ATIVO = ?, ATUALIZADO_EM = ?
            WHERE ID = ?
            """;

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            
            statement.setString(1, departamento.getNome());
            statement.setString(2, departamento.getDescricao());
            statement.setString(3, departamento.isAtivo() ? "1" : "0");
            statement.setTimestamp(4, Timestamp.valueOf(departamento.getAtualizadoEm()));
            statement.setString(5, departamento.getId());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new RuntimeException("Departamento não encontrado para atualização: " + departamento.getId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar departamento: " + e.getMessage(), e);
        } finally {
            closeResources(statement, connection);
        }
    }

    @Override
    public void deletar(String id) {
        String sql = "DELETE FROM DEPARTAMENTOS WHERE ID = ?";

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, id);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new RuntimeException("Departamento não encontrado para exclusão: " + id);
            }

        } catch (SQLException e) {
            // Se houver funcionários vinculados, capturar erro de constraint
            if (e.getErrorCode() == 2292) { // ORA-02292: integrity constraint violated
                throw new RuntimeException("Não é possível excluir departamento com funcionários vinculados", e);
            }
            throw new RuntimeException("Erro ao deletar departamento: " + e.getMessage(), e);
        } finally {
            closeResources(statement, connection);
        }
    }

    @Override
    public Optional<Departamento> buscarPorId(String id) {
        String sql = "SELECT * FROM DEPARTAMENTOS WHERE ID = ?";
        
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, id);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return Optional.of(mapResultSetToDepartamento(resultSet));
            }
            
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar departamento por ID: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<Departamento> buscarPorNome(String nome) {
        String sql = "SELECT * FROM DEPARTAMENTOS WHERE UPPER(NOME) = UPPER(?)";
        
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, nome);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return Optional.of(mapResultSetToDepartamento(resultSet));
            }
            
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar departamento por nome: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<Departamento> buscarAtivos() {
        String sql = "SELECT * FROM DEPARTAMENTOS WHERE ATIVO = '1' ORDER BY NOME";
        return executeQuery(sql);
    }

    @Override
    public List<Departamento> buscarInativos() {
        String sql = "SELECT * FROM DEPARTAMENTOS WHERE ATIVO = '0' ORDER BY NOME";
        return executeQuery(sql);
    }

    @Override
    public List<Departamento> buscarTodos() {
        String sql = "SELECT * FROM DEPARTAMENTOS ORDER BY NOME";
        return executeQuery(sql);
    }

    @Override
    public boolean existePorNome(String nome) {
        String sql = "SELECT COUNT(*) FROM DEPARTAMENTOS WHERE UPPER(NOME) = UPPER(?)";
        
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setString(1, nome);
            
            resultSet = statement.executeQuery();
            resultSet.next();
            
            return resultSet.getInt(1) > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar existência por nome: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    private List<Departamento> executeQuery(String sql, Object... parameters) {
        List<Departamento> departamentos = new ArrayList<>();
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
                departamentos.add(mapResultSetToDepartamento(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao executar consulta: " + e.getMessage(), e);
        } finally {
            closeResources(resultSet, statement, connection);
        }

        return departamentos;
    }

    private Departamento mapResultSetToDepartamento(ResultSet rs) throws SQLException {
        LocalDateTime criadoEm = rs.getTimestamp("CRIADO_EM").toLocalDateTime();
        LocalDateTime atualizadoEm = rs.getTimestamp("ATUALIZADO_EM").toLocalDateTime();
        boolean ativo = "1".equals(rs.getString("ATIVO"));

        return new Departamento(
            rs.getString("ID"),
            rs.getString("NOME"),
            rs.getString("DESCRICAO"),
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