package ui.console;

import DAO.DAOCliente;
import clientes.Cliente;
import clientes.Cnh;

import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class MenuCliente {

    private final Scanner sc = new Scanner(System.in);
    private DAOCliente daoCliente;

    public MenuCliente() {
        this.daoCliente = new DAOCliente();
    }

    public void cadastrar() {

        System.out.println("""
                ==============================
                    CADASTRO DE CLIENTE
                ==============================
                """);

        System.out.print("Nome: ");
        String nome = sc.nextLine();

        System.out.print("CPF: ");
        String cpf = sc.nextLine();

        System.out.print("Telefone: ");
        String telefone = sc.nextLine();

        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Endereço: ");
        String endereco = sc.nextLine();

        int idade;

        while (true) {
            try {
                System.out.print("Idade: ");
                idade = Integer.parseInt(sc.nextLine().trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Idade inválida.");
            }
        }

        System.out.println();
        System.out.println("===== CNH =====");

        System.out.print("Número de registro: ");
        String registro = sc.nextLine();

        System.out.print("Categoria: ");
        String categoria = sc.nextLine();

        System.out.print("Primeira habilitação (dd/MM/yyyy): ");
        String primeiraHab = sc.nextLine();

        System.out.print("Última renovação (ENTER caso nunca): ");
        String renovacao = sc.nextLine();

        if (renovacao.isBlank()) {
            renovacao = null;
        }

        try {
            // Passa 0 como ID, banco gerará automaticamente (AUTO_INCREMENT)
            Cliente cliente = new Cliente(0, nome, cpf, telefone, email, endereco, idade, null);
            Cnh cnh = new Cnh(registro, categoria, primeiraHab, renovacao);
            cliente.setCnh(cnh);

            if (daoCliente.salvar(cliente)) {
                System.out.println();
                System.out.println("Cliente cadastrado com sucesso!");
                System.out.println("ID: " + cliente.getIdCliente());
                System.out.println();
            } else {
                System.out.println();
                System.out.println("Não foi possível cadastrar o cliente (verifique se o CPF ou CNH já existem).");
                System.out.println();
            }

        } catch (IllegalArgumentException e) {
            System.out.println("\nErro nos dados informados: " + e.getMessage() + "\n");
        } catch (DateTimeParseException e) {
            System.out.println("\nData inválida! Use o formato dd/MM/yyyy.\n");
        }
    }
}
