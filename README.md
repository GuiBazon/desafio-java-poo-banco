# Java Banking System

Sistema de gerenciamento bancário via console desenvolvido em Java. O projeto simula operações financeiras essenciais com foco em arquitetura de software, integridade de dados e robustez contra falhas de execução.

O sistema foi projetado seguindo princípios de Orientação a Objetos e separação de responsabilidades, garantindo um código modular e escalável.

## Funcionalidades

* **Gerenciamento de Contas:** Cadastro de contas Correntes e Poupanças com validação de unicidade de número.
* **Operações Financeiras:** Suporte a depósitos, saques e transferências entre contas cadastradas.
* **Auditoria de Transações:** Registro automático de logs (data, hora e descrição) para todas as operações financeiras, gerando um extrato detalhado.
* **Validação de Dados:** Mecanismo de entrada robusto que impede falhas de execução (runtime exceptions) causadas por tipos de dados inválidos ou entradas nulas.

## Arquitetura do Projeto

O software está estruturado em camadas lógicas para garantir a manutenibilidade e a clareza do código:

### 1. Camada de Domínio (Model)
Implementa as entidades principais e as regras de negócio fundamentais.
* **Abstração e Herança:** A classe base `Conta` define o contrato para operações financeiras, estendida por `ContaCorrente` (com regras de tarifação) e `ContaPoupanca`.
* **Composição:** Utilização de objetos `Cliente` associados às contas, separando dados cadastrais de dados financeiros.
* **Encapsulamento:** Proteção de atributos críticos (saldo e histórico), acessíveis apenas via métodos de transação controlados.

### 2. Camada de Serviço (Service)
A classe `BancoService` atua como gerenciador central do estado da aplicação. Ela é responsável por:
* Manter a lista de contas em memória.
* Validar regras de negócio (ex: impedir duplicidade de contas).
* Prover métodos de busca e recuperação de dados para a interface.

### 3. Tratamento de Exceções e Segurança
O sistema implementa uma estratégia defensiva de programação:
* **Custom Exceptions:** Uso de exceções verificadas para controlar fluxos de erro de negócio (Saldo Insuficiente, Conta Inexistente).
* **Sanitização de Input:** A classe utilitária `InputHelper` isola a complexidade da classe `Scanner`, tratando erros de formato e garantindo que apenas dados válidos cheguem às camadas de negócio.

## Estrutura de Arquivos

* `SistemaBancario.java`: Classe principal (View) responsável pela interação com o usuário via terminal.
* `BancoService`: Lógica de gerenciamento e persistência em memória.
* `InputHelper`: Utilitário estático para leitura e validação de dados.
* `Conta` / `ContaCorrente` / `ContaPoupanca` / `Cliente`: Modelos de domínio.

## Tecnologias

* Java JDK (Standard Edition)
* Java Time API (`LocalDateTime`) para registro de logs.

---
*Desenvolvido por Guilherme Bazon*