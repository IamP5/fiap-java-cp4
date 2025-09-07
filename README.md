# Sistema de Administração de Funcionários - Restaurante

## Descrição do Projeto

Este projeto implementa um módulo de administração de funcionários para um sistema de restaurante, desenvolvido em Java.

## Funcionalidades Implementadas

### Entidades Principais
- **Funcionário**: Gerencia informações dos funcionários do restaurante
- **Departamento**: Organiza funcionários por áreas de atuação

### Funcionalidades do Sistema

1. **Gestão de Departamentos**
   - Criar departamento
   - Listar departamentos ativos/inativos
   - Atualizar informações do departamento
   - Ativar/Desativar departamento

2. **Gestão de Funcionários**
   - Cadastrar funcionário
   - Buscar funcionário por ID ou CPF
   - Listar funcionários ativos/inativos
   - Atualizar dados do funcionário
   - Promover funcionário (cargo e salário)
   - Transferir funcionário entre departamentos
   - Demitir/Reativar funcionário

3. **Tratamento de Exceções Customizadas**
   - Funcionário não encontrado
   - Funcionário já existe (CPF duplicado)
   - Departamento não encontrado
   - Departamento já existe (nome duplicado)
   - Operações inválidas (ex: demitir funcionário já demitido)
   - Dados inválidos (validações de negócio)

## Padrões de Projeto Implementados

### Obrigatórios
- **DAO (Data Access Object)**: Separação entre lógica de negócio e acesso aos dados
- **Singleton**: Implementado em todas as classes de infraestrutura e serviços:
  - `InMemoryDatabase` - Banco de dados em memória
  - `OracleConnectionManager` - Gerenciador de conexões Oracle
  - `RepositoryFactory` - Factory para criação de repositórios
  - `FuncionarioService` e `DepartamentoService` - Serviços de domínio
  - Todas as implementações de repositório (In-Memory e Oracle)

### Opcionais
- **Factory**: `RepositoryFactory` para criação de repositórios (In-Memory vs Oracle)
- **Gateway**: Interfaces de repositório que desacoplam a camada de domínio da infraestrutura

## Arquitetura

O projeto segue os princípios de **Clean Architecture** e **DDD**:

```
src/main/java/com/restaurante/funcionarios/
├── domain/                     # Camada de Domínio
│   ├── entity/                # Entidades de negócio (Funcionario, Departamento)
│   ├── valueobject/           # Value Objects (CPF, Email, Salario)
│   ├── repository/            # Interfaces dos repositórios (Gateway pattern)
│   ├── service/              # Serviços de domínio
│   └── exception/            # Exceções customizadas
├── infrastructure/           # Camada de Infraestrutura
│   ├── database/            # Banco de dados In-Memory (Singleton)
│   │   └── model/           # Modelos de dados
│   └── repository/          # Implementações dos repositórios (DAO pattern)
└── presentation/            # Camada de Apresentação
    └── RestauranteFuncionariosApp.java
```

### Separação de Responsabilidades

- **Data Models**: Usados internamente pelos repositórios para persistência
- **Entities**: Contêm regras de negócio e são independentes da infraestrutura
- **Value Objects**: Encapsulam validações e comportamentos específicos

## Value Objects Implementados

- **CPF**: Validação e formatação de CPF
- **Email**: Validação de formato de email
- **Salário**: Validação de salário mínimo e operações monetárias

## Como Executar o Código

### Pré-requisitos
- Java 17 ou superior instalado
- IntelliJ IDEA (recomendado) ou terminal/prompt de comando

### Opção 1: Executar no IntelliJ IDEA

1. **Abrir o projeto:**
   - File → Open → Selecionar pasta `restaurante`
   - Aguardar o IntelliJ indexar o projeto

2. **Configurar o SDK:**
   - File → Project Structure → Project → Project SDK → Java 17+

3. **Executar a aplicação principal:**
   - Navegar até `RestauranteFuncionariosApp.java`
   - Clicar com botão direito → Run 'RestauranteFuncionariosApp.main()'
   - Escolher entre In-Memory ou Oracle Database no menu inicial

## Uso da Aplicação

### Seleção de Persistência

Na inicialização, o sistema permite escolher o tipo de armazenamento:

- **💾 Banco em Memória (In-Memory)**: Rápido, ideal para testes, dados perdidos ao sair
- **🏢 Oracle Database**: Persistência permanente, requer configuração de credenciais

### Menu Principal

A aplicação oferece um menu interativo com as seguintes opções:

1. **📁 Cadastrar Departamento** - Cria novos departamentos
2. **📂 Listar Departamentos** - Exibe departamentos ativos
3. **👤 Cadastrar Funcionário** - Adiciona novos funcionários
4. **👥 Listar Funcionários** - Exibe funcionários ativos
5. **🔍 Buscar Funcionário por CPF** - Localiza funcionário específico
6. **📈 Promover Funcionário** - Altera cargo e salário
7. **🔄 Transferir Funcionário** - Move entre departamentos
8. **❌ Demitir Funcionário** - Inativa funcionário
9. **🚨 Demonstrar Tratamento de Exceções** - Mostra as exceções customizadas
10. **💾 Demonstrar Persistência** - Apenas no modo Oracle
0. **🚪 Sair** - Encerra o programa

### Exemplos de Dados para Teste

**CPFs Válidos para Teste:**
- 12345678901
- 98765432100
- 11111111111

**Emails de Exemplo:**
- funcionario@restaurante.com
- chef@restaurante.com
- gerente@restaurante.com

## Características Técnicas

### Princípios Seguidos

- **SOLID**: Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, Dependency Inversion
- **Clean Code**: Nomes descritivos, métodos pequenos, tratamento adequado de exceções
- **DDD**: Entidades ricas, Value Objects, Aggregates, Repository Pattern

### Validações Implementadas

- **CPF**: Algoritmo completo de validação de CPF brasileiro
- **Email**: Validação por regex
- **Salário**: Não pode ser menor que salário mínimo (R$ 1.412,00)
- **Nomes**: Não podem ser vazios ou exceder limites de caracteres

### Tratamento de Exceções

O sistema implementa exceções específicas para cada tipo de erro, facilitando o diagnóstico e tratamento adequado dos problemas.

## Implementações de Persistência

O sistema oferece duas opções de persistência:

### 1. In-Memory Database (Padrão)
- Banco de dados em memória usando padrão Singleton
- Ideal para testes e desenvolvimento
- Dados perdidos ao encerrar a aplicação
- Performance muito alta

### 2. Oracle Database
- Implementação completa para Oracle Database
- Criação automática de tabelas
- Integridade referencial e constraints

## Como Usar Oracle Database

### No IntelliJ IDEA
1. **Baixe o driver** Oracle JDBC (ojdbc.jar) e adicione às dependências
2. **Configure variáveis de ambiente**:
   - `ORACLE_USER=[SEU_RM]` (formato: RM + matrícula)
   - `ORACLE_PASSWORD=[SUA_SENHA]` (data nascimento: ddmmaa)
3. **Execute** `RestauranteFuncionariosApp.java` e escolha "Oracle Database"

📋 **Consulte** `ORACLE_SETUP.md` para instruções detalhadas de configuração no IntelliJ IDEA.

## Observações

- **Entrada unificada**: Uma única aplicação permite escolher o tipo de persistência
- **Fallback automático**: Se Oracle falhar, o sistema volta automaticamente para In-Memory
- **Interface intuitiva**: Menu com ícones para melhor experiência do usuário
- **Validações consistentes**: Todas as validações aplicadas em ambos os modos
- O sistema permite apenas funcionários ativos em departamentos ativos