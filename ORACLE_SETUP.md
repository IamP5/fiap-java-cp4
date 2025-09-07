# Oracle Database Setup - Sistema de Funcionários Restaurante

## Pré-requisitos

### 1. Software Necessário
- **IntelliJ IDEA** (Community ou Ultimate)
- **Java 17+** configurado no IntelliJ
- **Acesso à internet** para download do driver Oracle

### 2. Driver JDBC Oracle
Baixe o driver Oracle JDBC (ojdbc.jar)

**Download oficial**: https://www.oracle.com/database/technologies/appdev/jdbc-downloads.html

## Configuração no IntelliJ IDEA

### Passo 1: Abrir o Projeto
1. **Abrir IntelliJ IDEA**
2. **File → Open**
3. **Selecionar a pasta `restaurante`**
4. **Aguardar indexação completa do projeto**

### Passo 2: Configurar Java SDK
1. **File → Project Structure** (Ctrl+Alt+Shift+S)
2. **Project → Project SDK → Selecionar Java 17+**
3. **Project → Project language level → 17 ou superior**
4. **Apply → OK**

### Passo 3: Adicionar Driver Oracle
1. **File → Project Structure** (Ctrl+Alt+Shift+S)
2. **Modules → restaurante**
3. **Dependencies → + → JARs or directories**
4. **Selecionar o arquivo `ojdbc11.jar` baixado**
5. **Apply → OK**

### Passo 4: Configurar Credenciais Oracle via Variáveis de Ambiente

#### Opção A: Configurar no IntelliJ IDEA (Recomendado)

**Passo a passo detalhado:**

1. **Executar pela primeira vez:**
   - Navegar até `RestauranteFuncionariosApp.java`
   - **Botão direito → Run 'RestauranteFuncionariosApp.main()'**
   - Escolher opção "2. Oracle Database" no menu inicial

2. **Abrir configurações de execução:**
   - **Run → Edit Configurations...** (ou Ctrl+Alt+R)
   - Na lista à esquerda, expandir **Application**
   - Selecionar `RestauranteFuncionariosApp`

3. **Configurar variáveis de ambiente:**
   - Na seção **Environment variables**, clicar no ícone de pasta (📁)
   - Clicar em **+** para adicionar nova variável
   - **Name**: `ORACLE_USER` **Value**: `[SEU_RM]` (ex: RM555359)
   - Clicar em **+** novamente
   - **Name**: `ORACLE_PASSWORD` **Value**: `[SUA_SENHA (data nascimento: ddmmaa)]`
   - Clicar **OK** na janela de Environment Variables

4. **Finalizar:**
   - **Apply → OK**
   - As variáveis ficam salvas para execuções futuras

**Executar novamente:**
- **Run → Run 'RestauranteFuncionariosApp'** (Shift+F10)
- Ou clicar no botão ▶️ verde na barra superior
- Escolher "2. Oracle Database" no menu de seleção

#### Opção B: Configurar no Sistema Operacional

**Windows (Command Prompt):**
```cmd
set ORACLE_USER=[SEU_RM]
set ORACLE_PASSWORD=[SUA_SENHA]
```

**Windows (PowerShell):**
```powershell
$env:ORACLE_USER="[SEU_RM]"
$env:ORACLE_PASSWORD="[SUA_SENHA]"
```

**macOS/Linux:**
```bash
export ORACLE_USER=[SEU_RM]
export ORACLE_PASSWORD=[SUA_SENHA]
```

**Exemplo de senha**: Para alguém nascido em 01/02/2006, a senha seria `010206`

### Informações de Conexão FIAP
- **URL**: `jdbc:oracle:thin:@oracle.fiap.com.br:1521:ORCL` (hardcoded no sistema)
- **Host**: oracle.fiap.com.br  
- **Porta**: 1521
- **SID**: ORCL
- **Usuário**: Configurado via `ORACLE_USER` (formato: RM + matrícula)
- **Senha**: Configurada via `ORACLE_PASSWORD` (data nascimento: ddmmaa)

### Verificação da Configuração

Ao executar o sistema, você verá:

```
🔧 Oracle Connection Manager - Configuração:
   URL: jdbc:oracle:thin:@oracle.fiap.com.br:1521:ORCL
   User: [SEU_RM]
   Password: ✅ CONFIGURADO
```

Se as credenciais não estiverem configuradas:
```
🔧 Oracle Connection Manager - Configuração:
   URL: jdbc:oracle:thin:@oracle.fiap.com.br:1521:ORCL
   User: ⚠️  NÃO CONFIGURADO
   Password: ⚠️  NÃO CONFIGURADO

💡 Configure as variáveis de ambiente:
   ORACLE_USER=[SEU_RM]
   ORACLE_PASSWORD=[SUA_SENHA]
```

## Estrutura das Tabelas

O sistema criará automaticamente estas tabelas no Oracle:

### DEPARTAMENTOS
```sql
CREATE TABLE DEPARTAMENTOS (
    ID VARCHAR2(50) PRIMARY KEY,
    NOME VARCHAR2(100) NOT NULL UNIQUE,
    DESCRICAO VARCHAR2(500),
    ATIVO CHAR(1) DEFAULT '1' CHECK (ATIVO IN ('0','1')),
    CRIADO_EM TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ATUALIZADO_EM TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### FUNCIONARIOS
```sql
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
);
```

## Executar o Sistema com Oracle

### No IntelliJ IDEA (Recomendado)

1. **Executar aplicação principal:**
   - Navegar até `src/main/java/com/restaurante/funcionarios/presentation/RestauranteFuncionariosApp.java`
   - **Botão direito → Run 'RestauranteFuncionariosApp.main()'**
   - **Escolher opção "2. Oracle Database"** no menu inicial
   - Ou usar **Ctrl+Shift+F10** com o arquivo aberto

2. **Executar testes Oracle:**
   - Navegar até `src/test/java/com/restaurante/funcionarios/OracleTest.java`
   - **Botão direito → Run 'OracleTest.main()'**

### Verificar se Está Funcionando

Se tudo estiver configurado corretamente, você verá:

```
=== Sistema de Administração de Funcionários - Oracle Database ===
ATENÇÃO: Configure suas credenciais Oracle no OracleConnectionManager antes de usar!

✅ Repositórios Oracle criados com sucesso!
   • OracleFuncionarioRepository: OracleFuncionarioRepository
   • OracleDepartamentoRepository: OracleDepartamentoRepository
Tabelas do banco de dados inicializadas com sucesso.
```
