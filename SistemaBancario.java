import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Classe utilitária para tratamento de entradas
class InputHelper {
    private static Scanner scanner = new Scanner(System.in);

    public static int lerInteiro(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                String input = scanner.nextLine();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Digite apenas números inteiros.");
            }
        }
    }

    public static double lerDouble(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                String input = scanner.nextLine();
                double valor = Double.parseDouble(input);
                if (valor < 0) {
                    System.out.println("Erro: O valor não pode ser negativo.");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: Digite um valor numérico válido (ex: 100.50).");
            }
        }
    }

    public static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }
}

class Cliente {
    private String nome;
    private String cpf;

    public Cliente(String nome, String cpf) {
        this.nome = nome;
        this.cpf = cpf;
    }
    public String getNome() { return nome; }
}

abstract class Conta {
    private int numero;
    private Cliente cliente;
    protected double saldo;
    private List<String> historico; 

    public Conta(int numero, Cliente cliente) {
        this.numero = numero;
        this.cliente = cliente;
        this.saldo = 0.0;
        this.historico = new ArrayList<>();
        adicionarHistorico("Conta criada.");
    }

    protected void adicionarHistorico(String msg) {
        LocalDateTime agora = LocalDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        historico.add(agora.format(fmt) + " - " + msg);
    }

    public void depositar(double valor) {
        this.saldo += valor;
        adicionarHistorico("Depósito: +R$ " + String.format("%.2f", valor));
        System.out.println("Depósito realizado com sucesso.");
    }

    public void sacar(double valor) throws Exception {
        if (valor > saldo) {
            throw new Exception("Saldo insuficiente. Disponível: R$ " + String.format("%.2f", saldo));
        }
        this.saldo -= valor;
        adicionarHistorico("Saque: -R$ " + String.format("%.2f", valor));
        System.out.println("Saque realizado com sucesso.");
    }

    public void transferir(double valor, Conta destino) throws Exception {
        this.sacar(valor); 
        destino.depositar(valor); 
        
        // Ajuste no histórico para ficar mais claro
        adicionarHistorico("Transferência enviada para Conta " + destino.getNumero());
        destino.adicionarHistorico("Transferência recebida da Conta " + this.numero);
        
        System.out.println("Transferência realizada com sucesso.");
    }

    public void imprimirExtrato() {
        System.out.println("\n--- Extrato da Conta " + numero + " ---");
        System.out.println("Titular: " + cliente.getNome());
        System.out.println("------------------------------------");
        for (String log : historico) {
            System.out.println(log);
        }
        System.out.println("------------------------------------");
        System.out.println("SALDO ATUAL: R$ " + String.format("%.2f", saldo));
        System.out.println("------------------------------------\n");
    }

    public int getNumero() { return numero; }
}

class ContaCorrente extends Conta {
    public ContaCorrente(int numero, Cliente cliente) {
        super(numero, cliente);
    }

    @Override
    public void sacar(double valor) throws Exception {
        double taxa = 0.50;
        // Valida se tem saldo para o valor + taxa antes de efetuar
        if (valor + taxa > saldo) {
             throw new Exception("Saldo insuficiente para saque + taxa.");
        }
        super.sacar(valor + taxa);
        adicionarHistorico("Taxa administrativa: -R$ " + taxa);
    }
}

class ContaPoupanca extends Conta {
    public ContaPoupanca(int numero, Cliente cliente) {
        super(numero, cliente);
    }
}

class BancoService {
    private List<Conta> contas = new ArrayList<>();

    public void criarConta(int numero, String nome, String cpf, int tipo) throws Exception {
        if (buscarConta(numero) != null) {
            throw new Exception("O número da conta " + numero + " já está em uso.");
        }

        Cliente cliente = new Cliente(nome, cpf);
        Conta novaConta;

        if (tipo == 1) {
            novaConta = new ContaCorrente(numero, cliente);
        } else {
            novaConta = new ContaPoupanca(numero, cliente);
        }
        
        contas.add(novaConta);
    }

    public Conta buscarConta(int numero) {
        for (Conta c : contas) {
            if (c.getNumero() == numero) return c;
        }
        return null;
    }
}

public class SistemaBancario {
    private static BancoService banco = new BancoService();

    public static void main(String[] args) {
        while (true) {
            exibirMenu();
            int opcao = InputHelper.lerInteiro("Opção: ");

            try {
                switch (opcao) {
                    case 1: telaCriarConta(); break;
                    case 2: telaDepositar(); break;
                    case 3: telaSacar(); break;
                    case 4: telaTransferir(); break;
                    case 5: telaExtrato(); break;
                    case 6: 
                        System.out.println("Encerrando sistema.");
                        return;
                    default: 
                        System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void exibirMenu() {
        System.out.println("\n--- SISTEMA BANCARIO ---");
        System.out.println("1. Criar Conta");
        System.out.println("2. Depositar");
        System.out.println("3. Sacar");
        System.out.println("4. Transferir");
        System.out.println("5. Extrato");
        System.out.println("6. Sair");
    }

    private static void telaCriarConta() throws Exception {
        System.out.println("\n[Nova Conta]");
        int numero = InputHelper.lerInteiro("Número: ");
        String nome = InputHelper.lerTexto("Titular: ");
        String cpf = InputHelper.lerTexto("CPF: ");
        int tipo = InputHelper.lerInteiro("Tipo (1-Corrente, 2-Poupança): ");

        banco.criarConta(numero, nome, cpf, tipo);
        System.out.println("Conta cadastrada com sucesso.");
    }

    private static void telaDepositar() throws Exception {
        int num = InputHelper.lerInteiro("Conta destino: ");
        Conta c = banco.buscarConta(num);
        if (c == null) throw new Exception("Conta não localizada.");

        double valor = InputHelper.lerDouble("Valor: ");
        c.depositar(valor);
    }

    private static void telaSacar() throws Exception {
        int num = InputHelper.lerInteiro("Conta origem: ");
        Conta c = banco.buscarConta(num);
        if (c == null) throw new Exception("Conta não localizada.");

        double valor = InputHelper.lerDouble("Valor: ");
        c.sacar(valor);
    }

    private static void telaTransferir() throws Exception {
        int numOrigem = InputHelper.lerInteiro("Conta Origem: ");
        Conta origem = banco.buscarConta(numOrigem);
        if (origem == null) throw new Exception("Conta origem não localizada.");

        int numDestino = InputHelper.lerInteiro("Conta Destino: ");
        Conta destino = banco.buscarConta(numDestino);
        if (destino == null) throw new Exception("Conta destino não localizada.");

        double valor = InputHelper.lerDouble("Valor: ");
        origem.transferir(valor, destino);
    }

    private static void telaExtrato() throws Exception {
        int num = InputHelper.lerInteiro("Número da conta: ");
        Conta c = banco.buscarConta(num);
        if (c == null) throw new Exception("Conta não localizada.");
        c.imprimirExtrato();
    }
}