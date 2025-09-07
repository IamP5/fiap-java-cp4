package com.restaurante.funcionarios;

import com.restaurante.funcionarios.domain.entity.Departamento;
import com.restaurante.funcionarios.domain.entity.Funcionario;
import com.restaurante.funcionarios.domain.exception.FuncionarioException;
import com.restaurante.funcionarios.domain.service.DepartamentoService;
import com.restaurante.funcionarios.domain.service.FuncionarioService;
import com.restaurante.funcionarios.domain.valueobject.Cpf;
import com.restaurante.funcionarios.domain.valueobject.Email;
import com.restaurante.funcionarios.domain.valueobject.Salario;
import com.restaurante.funcionarios.infrastructure.repository.RepositoryFactory;

import java.util.Scanner;

public class RestauranteFuncionariosApp {
    private DepartamentoService departamentoService;
    private FuncionarioService funcionarioService;
    private final Scanner scanner;
    private RepositoryFactory.RepositoryType repositoryType;

    public RestauranteFuncionariosApp() {
        this.scanner = new Scanner(System.in);
    }

    private boolean isOracleMode() {
        return repositoryType == RepositoryFactory.RepositoryType.ORACLE;
    }

    public static void main(String[] args) {
        RestauranteFuncionariosApp app = new RestauranteFuncionariosApp();
        app.inicializar();
    }

    private void inicializar() {
        System.out.println("=== Sistema de Administração de Funcionários - Restaurante ===\n");
        
        try {
            selecionarTipoPersistencia();
            configurarServicos();
            executar();
        } catch (Exception e) {
            System.err.println("Erro inesperado: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private void selecionarTipoPersistencia() {
        System.out.println("🗄️  SELEÇÃO DO TIPO DE PERSISTÊNCIA");
        System.out.println("Escolha como deseja armazenar os dados:\n");
        
        System.out.println("1. 💾 Banco em Memória (In-Memory)");
        System.out.println("   • Rápido e ideal para testes");
        System.out.println("   • Dados perdidos ao sair da aplicação");
        System.out.println("   • Não requer configuração");
        
        System.out.println("\n2. 🏢 Oracle Database");
        System.out.println("   • Persistência permanente");
        System.out.println("   • Dados mantidos entre execuções");
        System.out.println("   • Requer configuração de credenciais");
        
        System.out.print("\nEscolha uma opção (1 ou 2): ");
        
        int opcao = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        switch (opcao) {
            case 1:
                repositoryType = RepositoryFactory.RepositoryType.IN_MEMORY;
                System.out.println("✅ Modo selecionado: Banco em Memória\n");
                break;
            case 2:
                repositoryType = RepositoryFactory.RepositoryType.ORACLE;
                System.out.println("✅ Modo selecionado: Oracle Database");
                System.out.println("⚠️  Certifique-se de ter configurado as variáveis de ambiente:");
                System.out.println("   ORACLE_USER=[SEU_RM]");
                System.out.println("   ORACLE_PASSWORD=[SUA_SENHA]\n");
                break;
            default:
                System.out.println("⚠️  Opção inválida. Usando Banco em Memória por padrão.\n");
                repositoryType = RepositoryFactory.RepositoryType.IN_MEMORY;
        }
    }

    private void configurarServicos() {
        try {
            var factory = RepositoryFactory.getInstance(repositoryType);
            var funcionarioRepository = factory.createFuncionarioRepository();
            var departamentoRepository = factory.createDepartamentoRepository();
            
            this.departamentoService = DepartamentoService.getInstance(departamentoRepository, funcionarioRepository);
            this.funcionarioService = FuncionarioService.getInstance(funcionarioRepository, departamentoRepository);
            
            if (isOracleMode()) {
                testarConexaoOracle();
            } else {
                criarDadosIniciais();
            }
            
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Credenciais")) {
                System.err.println("\n❌ ERRO DE CONFIGURAÇÃO ORACLE:");
                System.err.println("   Configure as variáveis de ambiente ORACLE_USER e ORACLE_PASSWORD");
                System.err.println("   Consulte ORACLE_SETUP.md para instruções detalhadas");
                System.err.println("\n🔄 Alternando para modo In-Memory...\n");
                
                // Fallback para In-Memory
                repositoryType = RepositoryFactory.RepositoryType.IN_MEMORY;
                configurarServicos();
            } else {
                throw e;
            }
        }
    }

    private void testarConexaoOracle() {
        try {
            System.out.println("🔄 Testando conexão com Oracle Database...");
            var departamentos = departamentoService.listarTodosDepartamentos();
            System.out.println("✅ Conexão com Oracle estabelecida com sucesso!");
            System.out.println("📊 Departamentos já cadastrados: " + departamentos.size());
            
            if (departamentos.isEmpty()) {
                System.out.println("💡 Criando departamentos iniciais no Oracle...");
                criarDadosIniciais();
            }
            
        } catch (RuntimeException e) {
            System.out.println("⚠️  Aviso: " + e.getMessage());
        }
    }

    private void criarDadosIniciais() {
        try {
            System.out.println("🏗️  Criando departamentos iniciais...");
            departamentoService.criarDepartamento("Cozinha", "Responsável pela preparação dos pratos");
            departamentoService.criarDepartamento("Atendimento", "Responsável pelo atendimento aos clientes");
            departamentoService.criarDepartamento("Administração", "Responsável pela gestão do restaurante");
            System.out.println("✅ Departamentos iniciais criados com sucesso!\n");
        } catch (FuncionarioException e) {
            System.out.println("ℹ️  Departamentos já existem no sistema.\n");
        }
    }

    private void executar() {
        while (true) {
            exibirMenu();
            int opcao = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            switch (opcao) {
                case 1:
                    cadastrarDepartamento();
                    break;
                case 2:
                    listarDepartamentos();
                    break;
                case 3:
                    cadastrarFuncionario();
                    break;
                case 4:
                    listarFuncionarios();
                    break;
                case 5:
                    buscarFuncionarioPorCpf();
                    break;
                case 6:
                    promoverFuncionario();
                    break;
                case 7:
                    transferirFuncionario();
                    break;
                case 8:
                    demitirFuncionario();
                    break;
                case 9:
                    demonstrarTratamentoExcecoes();
                    break;
                case 10:
                    if (isOracleMode()) {
                        demonstrarPersistencia();
                    } else {
                        System.out.println("⚠️  Demonstração de persistência disponível apenas no modo Oracle.");
                    }
                    break;
                case 0:
                    System.out.println("👋 Encerrando o sistema...");
                    if (isOracleMode()) {
                        System.out.println("💾 Dados salvos permanentemente no Oracle Database");
                    } else {
                        System.out.println("⚠️  Dados em memória serão perdidos");
                    }
                    return;
                default:
                    System.out.println("❌ Opção inválida! Tente novamente.\n");
            }
        }
    }

    private void exibirMenu() {
        String modoAtual = isOracleMode() ? "🏢 Oracle Database" : "💾 In-Memory";
        
        System.out.println("\n=== MENU PRINCIPAL (" + modoAtual + ") ===");
        System.out.println("1.  📁 Cadastrar Departamento");
        System.out.println("2.  📂 Listar Departamentos");
        System.out.println("3.  👤 Cadastrar Funcionário");
        System.out.println("4.  👥 Listar Funcionários");
        System.out.println("5.  🔍 Buscar Funcionário por CPF");
        System.out.println("6.  📈 Promover Funcionário");
        System.out.println("7.  🔄 Transferir Funcionário");
        System.out.println("8.  ❌ Demitir Funcionário");
        System.out.println("9.  🚨 Demonstrar Tratamento de Exceções");
        if (isOracleMode()) {
            System.out.println("10. 💾 Demonstrar Persistência no Banco");
        }
        System.out.println("0.  🚪 Sair");
        System.out.print("Escolha uma opção: ");
    }

    private void cadastrarDepartamento() {
        try {
            System.out.print("Nome do departamento: ");
            String nome = scanner.nextLine();
            
            System.out.print("Descrição do departamento: ");
            String descricao = scanner.nextLine();
            
            Departamento departamento = departamentoService.criarDepartamento(nome, descricao);
            String modo = isOracleMode() ? "Oracle" : "memória";
            System.out.println("✅ Departamento salvo em " + modo + ": " + departamento.getNome());
            if (isOracleMode()) {
                System.out.println("   ID no banco: " + departamento.getId());
            }
            
        } catch (FuncionarioException e) {
            System.err.println("❌ Erro: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Erro de persistência: " + e.getMessage());
        }
    }

    private void listarDepartamentos() {
        try {
            String titulo = isOracleMode() ? "DEPARTAMENTOS NO ORACLE" : "DEPARTAMENTOS EM MEMÓRIA";
            System.out.println("\n=== " + titulo + " ===");
            
            var departamentos = departamentoService.listarDepartamentosAtivos();
            
            if (departamentos.isEmpty()) {
                String local = isOracleMode() ? "banco Oracle" : "memória";
                System.out.println("Nenhum departamento encontrado em " + local + ".");
            } else {
                System.out.printf("%-36s | %-20s | %-30s | Status\n", "ID", "Nome", "Descrição");
                System.out.println("-".repeat(100));
                
                for (Departamento dept : departamentos) {
                    System.out.printf("%-36s | %-20s | %-30s | %s\n", 
                        dept.getId(), 
                        dept.getNome(), 
                        dept.getDescricao().length() > 30 ? dept.getDescricao().substring(0, 27) + "..." : dept.getDescricao(),
                        dept.isAtivo() ? "✅ Ativo" : "❌ Inativo");
                }
                System.out.println("\n📊 Total: " + departamentos.size() + " departamentos");
            }
        } catch (RuntimeException e) {
            System.err.println("❌ Erro ao listar: " + e.getMessage());
        }
    }

    private void cadastrarFuncionario() {
        try {
            System.out.print("Nome do funcionário: ");
            String nome = scanner.nextLine();
            
            System.out.print("CPF (apenas números): ");
            String cpf = scanner.nextLine();
            
            System.out.print("Email: ");
            String email = scanner.nextLine();
            
            System.out.print("Salário: ");
            double salario = scanner.nextDouble();
            scanner.nextLine();
            
            System.out.print("Cargo: ");
            String cargo = scanner.nextLine();
            
            listarDepartamentos();
            System.out.print("ID do departamento: ");
            String departamentoId = scanner.nextLine();
            
            Funcionario funcionario = funcionarioService.cadastrarFuncionario(
                nome, 
                new Cpf(cpf), 
                new Email(email), 
                new Salario(salario), 
                cargo, 
                departamentoId
            );
            
            String modo = isOracleMode() ? "Oracle" : "memória";
            System.out.println("✅ Funcionário salvo em " + modo + ": " + funcionario.getNome());
            if (isOracleMode()) {
                System.out.println("   ID no banco: " + funcionario.getId());
                System.out.println("   CPF: " + funcionario.getCpf().getValorFormatado());
            }
            
        } catch (FuncionarioException e) {
            System.err.println("❌ Erro: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Erro de persistência: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Erro: " + e.getMessage());
        }
    }

    private void listarFuncionarios() {
        try {
            String titulo = isOracleMode() ? "FUNCIONÁRIOS NO ORACLE" : "FUNCIONÁRIOS EM MEMÓRIA";
            System.out.println("\n=== " + titulo + " ===");
            
            var funcionarios = funcionarioService.listarFuncionariosAtivos();
            
            if (funcionarios.isEmpty()) {
                String local = isOracleMode() ? "banco Oracle" : "memória";
                System.out.println("Nenhum funcionário encontrado em " + local + ".");
            } else {
                System.out.printf("%-20s | %-15s | %-20s | %-12s | Status\n", "Nome", "CPF", "Cargo", "Salário");
                System.out.println("-".repeat(85));
                
                for (Funcionario func : funcionarios) {
                    System.out.printf("%-20s | %-15s | %-20s | %-12s | %s\n", 
                        func.getNome().length() > 20 ? func.getNome().substring(0, 17) + "..." : func.getNome(),
                        func.getCpf().getValorFormatado(), 
                        func.getCargo(),
                        func.getSalario(),
                        func.isAtivo() ? "✅ Ativo" : "❌ Inativo");
                }
                System.out.println("\n📊 Total: " + funcionarios.size() + " funcionários");
            }
        } catch (RuntimeException e) {
            System.err.println("❌ Erro ao listar: " + e.getMessage());
        }
    }

    private void buscarFuncionarioPorCpf() {
        try {
            System.out.print("Digite o CPF para busca: ");
            String cpf = scanner.nextLine();
            
            Funcionario funcionario = funcionarioService.buscarFuncionarioPorCpf(new Cpf(cpf));
            
            String local = isOracleMode() ? "Oracle" : "memória";
            System.out.println("\n✅ Funcionário encontrado em " + local + ":");
            System.out.println("   ID: " + funcionario.getId());
            System.out.println("   Nome: " + funcionario.getNome());
            System.out.println("   CPF: " + funcionario.getCpf().getValorFormatado());
            System.out.println("   Email: " + funcionario.getEmail());
            System.out.println("   Cargo: " + funcionario.getCargo());
            System.out.println("   Salário: " + funcionario.getSalario());
            System.out.println("   Status: " + (funcionario.isAtivo() ? "✅ Ativo" : "❌ Inativo"));
            System.out.println("   Data Admissão: " + funcionario.getDataAdmissao());
                
        } catch (FuncionarioException e) {
            System.err.println("❌ " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Erro de persistência: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ CPF inválido: " + e.getMessage());
        }
    }

    private void promoverFuncionario() {
        try {
            listarFuncionarios();
            System.out.print("CPF do funcionário para promoção: ");
            String cpf = scanner.nextLine();
            
            Funcionario funcionario = funcionarioService.buscarFuncionarioPorCpf(new Cpf(cpf));
            String funcionarioId = funcionario.getId();
            
            System.out.print("Novo cargo: ");
            String novoCargo = scanner.nextLine();
            
            System.out.print("Novo salário: ");
            double novoSalario = scanner.nextDouble();
            scanner.nextLine();
            
            funcionario = funcionarioService.promoverFuncionario(
                funcionarioId, novoCargo, new Salario(novoSalario));
            
            String modo = isOracleMode() ? "Oracle" : "memória";
            System.out.println("✅ Funcionário promovido em " + modo + "!");
            System.out.println("   Nome: " + funcionario.getNome());
            System.out.println("   Novo Cargo: " + funcionario.getCargo());
            System.out.println("   Novo Salário: " + funcionario.getSalario());
                
        } catch (FuncionarioException e) {
            System.err.println("❌ " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Erro de persistência: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Erro: " + e.getMessage());
        }
    }

    private void transferirFuncionario() {
        try {
            listarFuncionarios();
            System.out.print("CPF do funcionário para transferência: ");
            String cpf = scanner.nextLine();
            
            Funcionario funcionario = funcionarioService.buscarFuncionarioPorCpf(new Cpf(cpf));
            String funcionarioId = funcionario.getId();
            
            listarDepartamentos();
            System.out.print("ID do novo departamento: ");
            String novoDepartamentoId = scanner.nextLine();
            
            funcionario = funcionarioService.transferirFuncionario(funcionarioId, novoDepartamentoId);
            String modo = isOracleMode() ? "Oracle" : "memória";
            System.out.println("✅ Funcionário transferido em " + modo + ": " + funcionario.getNome());
            
        } catch (FuncionarioException e) {
            System.err.println("❌ " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Erro de persistência: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Erro: " + e.getMessage());
        }
    }

    private void demitirFuncionario() {
        try {
            listarFuncionarios();
            System.out.print("CPF do funcionário para demissão: ");
            String cpf = scanner.nextLine();
            
            Funcionario funcionario = funcionarioService.buscarFuncionarioPorCpf(new Cpf(cpf));
            String funcionarioId = funcionario.getId();
            
            funcionarioService.demitirFuncionario(funcionarioId);
            String modo = isOracleMode() ? "Oracle" : "memória";
            System.out.println("✅ Funcionário demitido em " + modo + ".");
            
        } catch (FuncionarioException e) {
            System.err.println("❌ " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Erro de persistência: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Erro: " + e.getMessage());
        }
    }

    private void demonstrarTratamentoExcecoes() {
        System.out.println("\n=== DEMONSTRAÇÃO DO TRATAMENTO DE EXCEÇÕES ===");
        
        System.out.println("\n1. 🔍 Tentativa de cadastrar funcionário com CPF inválido:");
        try {
            funcionarioService.cadastrarFuncionario(
                "Teste", 
                new Cpf("123456789"), 
                new Email("teste@test.com"), 
                new Salario(2000), 
                "Garçom", 
                "dept-inexistente"
            );
        } catch (Exception e) {
            System.out.println("   ❌ Exceção capturada: " + e.getMessage());
        }
        
        System.out.println("\n2. 🔍 Tentativa de buscar funcionário inexistente:");
        try {
            funcionarioService.buscarFuncionarioPorId("id-inexistente");
        } catch (FuncionarioException e) {
            System.out.println("   ❌ Exceção capturada: " + e.getMessage());
        }
        
        System.out.println("\n3. 🔍 Tentativa de criar departamento com nome duplicado:");
        try {
            departamentoService.criarDepartamento("Cozinha", "Teste duplicado");
        } catch (FuncionarioException e) {
            System.out.println("   ❌ Exceção capturada: " + e.getMessage());
        }
        
        System.out.println("\n4. 🔍 Tentativa de criar funcionário com salário inválido:");
        try {
            new Salario(-1000);
        } catch (Exception e) {
            System.out.println("   ❌ Exceção capturada: " + e.getMessage());
        }
        
        System.out.println("\n✅ Demonstração concluída! Todas as exceções foram tratadas corretamente.");
    }

    private void demonstrarPersistencia() {
        System.out.println("\n=== DEMONSTRAÇÃO DE PERSISTÊNCIA NO ORACLE ===");
        System.out.println("🔍 Esta demonstração mostra que os dados estão persistidos no Oracle");
        System.out.println("   e não são perdidos quando a aplicação é reiniciada.\n");
        
        try {
            var departamentos = departamentoService.listarTodosDepartamentos();
            var funcionarios = funcionarioService.listarFuncionariosAtivos();
            
            System.out.println("📊 Dados persistidos no Oracle Database:");
            System.out.println("   • Departamentos: " + departamentos.size());
            System.out.println("   • Funcionários ativos: " + funcionarios.size());
            
            if (!departamentos.isEmpty()) {
                System.out.println("\n📂 Departamentos no banco:");
                departamentos.forEach(dept -> 
                    System.out.println("   • " + dept.getNome() + " (ID: " + dept.getId() + ")"));
            }
            
            if (!funcionarios.isEmpty()) {
                System.out.println("\n👥 Funcionários no banco:");
                funcionarios.stream().limit(5).forEach(func -> 
                    System.out.println("   • " + func.getNome() + " - " + func.getCargo()));
                
                if (funcionarios.size() > 5) {
                    System.out.println("   • ... e mais " + (funcionarios.size() - 5) + " funcionários");
                }
            }
            
            System.out.println("\n💡 Todos esses dados estão armazenados permanentemente no Oracle!");
            System.out.println("   Reinicie a aplicação para verificar que os dados persistem.");
            
        } catch (RuntimeException e) {
            System.err.println("❌ Erro ao demonstrar persistência: " + e.getMessage());
        }
    }
}