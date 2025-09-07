package com.restaurante.funcionarios.infrastructure.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class OracleConnectionManager {
    private static OracleConnectionManager instance;
    
    private final String url;
    private final String user;
    private final String password;
    
    private OracleConnectionManager() {
        // URL é fixa para o ambiente FIAP
        this.url = "jdbc:oracle:thin:@oracle.fiap.com.br:1521:ORCL";
        
        // Ler credenciais das variáveis de ambiente
        this.user = getEnvironmentVariable("ORACLE_USER", "");
        this.password = getEnvironmentVariable("ORACLE_PASSWORD", "");
        
        // Informar sobre a configuração
        System.out.println("🔧 Oracle Connection Manager - Configuração:");
        System.out.println("   URL: " + url);
        System.out.println("   User: " + (user.isEmpty() ? "⚠️  NÃO CONFIGURADO" : user));
        System.out.println("   Password: " + (password.isEmpty() ? "⚠️  NÃO CONFIGURADO" : "✅ CONFIGURADO"));
        
        if (user.isEmpty() || password.isEmpty()) {
            System.out.println("\n💡 Configure as variáveis de ambiente:");
            System.out.println("   ORACLE_USER=[SEU_RM]  (ex: RM555359)");
            System.out.println("   ORACLE_PASSWORD=[SUA_SENHA]  (data nascimento: ddmmaa)");
        }
        
        try {
            // Carregar o driver Oracle (opcional no Java 6+, mas boa prática)
            Class.forName("oracle.jdbc.driver.OracleDriver");
            
            // Inicializar tabelas na primeira conexão
            initializeTables();
            
        } catch (ClassNotFoundException e) {
            System.out.println("⚠️  AVISO: Driver Oracle JDBC não encontrado no classpath");
            System.out.println("   Baixe ojdbc.jar e adicione ao classpath para usar Oracle Database");
            // Não falhar aqui, permitir que a aplicação continue
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inicializar as tabelas do banco", e);
        }
    }
    
    public static synchronized OracleConnectionManager getInstance() {
        if (instance == null) {
            instance = new OracleConnectionManager();
        }
        return instance;
    }
    
    public Connection getConnection() throws SQLException {
        if (user.isEmpty() || password.isEmpty()) {
            throw new SQLException("Credenciais do Oracle não configuradas. " +
                "Por favor, configure as variáveis de ambiente ORACLE_USER e ORACLE_PASSWORD.");
        }
        return DriverManager.getConnection(url, user, password);
    }
    
    private void initializeTables() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            
            // Criar tabela DEPARTAMENTOS se não existir
            createDepartamentosTable(statement);
            
            // Criar tabela FUNCIONARIOS se não existir
            createFuncionariosTable(statement);
            
            System.out.println("Tabelas do banco de dados inicializadas com sucesso.");
            
        } catch (SQLException e) {
            // Se for erro de credenciais, não falhar na inicialização
            if (user.isEmpty() || password.isEmpty()) {
                System.out.println("AVISO: Credenciais Oracle não configuradas. " +
                    "Tabelas não foram verificadas/criadas.");
                return;
            }
            throw e;
        }
    }
    
    private void createDepartamentosTable(Statement statement) throws SQLException {
        String createTableSQL = """
            CREATE TABLE DEPARTAMENTOS (
                ID VARCHAR2(50) PRIMARY KEY,
                NOME VARCHAR2(100) NOT NULL UNIQUE,
                DESCRICAO VARCHAR2(500),
                ATIVO CHAR(1) DEFAULT '1' CHECK (ATIVO IN ('0','1')),
                CRIADO_EM TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                ATUALIZADO_EM TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;
        
        try {
            statement.executeUpdate(createTableSQL);
            System.out.println("Tabela DEPARTAMENTOS criada com sucesso.");
        } catch (SQLException e) {
            // Se a tabela já existir, ignorar o erro
            if (e.getErrorCode() == 955) { // ORA-00955: name is already used by an existing object
                System.out.println("Tabela DEPARTAMENTOS já existe.");
            } else {
                throw e;
            }
        }
    }
    
    private void createFuncionariosTable(Statement statement) throws SQLException {
        String createTableSQL = """
            CREATE TABLE FUNCIONARIOS (
                ID VARCHAR2(50) PRIMARY KEY,
                NOME VARCHAR2(200) NOT NULL,
                CPF VARCHAR2(11) NOT NULL UNIQUE,
                EMAIL VARCHAR2(100) NOT NULL,
                SALARIO NUMBER(10,2) NOT NULL,
                CARGO VARCHAR2(100) NOT NULL,
                DEPARTAMENTO_ID VARCHAR2(50) NOT NULL,
                DATA_ADMISSAO DATE DEFAULT SYSDATE,
                DATA_DEMISSAO DATE,
                ATIVO CHAR(1) DEFAULT '1' CHECK (ATIVO IN ('0','1')),
                CRIADO_EM TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                ATUALIZADO_EM TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT FK_FUNC_DEPTO FOREIGN KEY (DEPARTAMENTO_ID) REFERENCES DEPARTAMENTOS(ID)
            )
            """;
        
        try {
            statement.executeUpdate(createTableSQL);
            System.out.println("Tabela FUNCIONARIOS criada com sucesso.");
        } catch (SQLException e) {
            // Se a tabela já existir, ignorar o erro
            if (e.getErrorCode() == 955) { // ORA-00955: name is already used by an existing object
                System.out.println("Tabela FUNCIONARIOS já existe.");
            } else {
                throw e;
            }
        }
    }
    
    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Erro ao fechar conexão: " + e.getMessage());
            }
        }
    }
    
    private String getEnvironmentVariable(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
    
    public String getCurrentUser() {
        return user;
    }
    
    public String getCurrentUrl() {
        return url;
    }
}