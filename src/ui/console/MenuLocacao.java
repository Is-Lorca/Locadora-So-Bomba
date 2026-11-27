package ui.console;

import DAO.DAOCarro;
import DAO.DAOCliente;
import DAO.DAOContrato;
import DAO.DAOLocacao;
import carros.Carro;
import clientes.Cliente;
import documentos.Contrato;
import exceptions.TipoSeguroInvalidoException;
import exportacao.GerarPdf;
import funcionarios.Funcionario;
import java.util.List;
import java.util.Scanner;
import locacoes.Locacao;

public class MenuLocacao {
    private final Scanner sc = new Scanner(System.in);

    private DAOCliente daoCliente;
    private DAOCarro daoCarro;
    private DAOLocacao daoLocacao;
    private DAOContrato daoContrato;
    private Funcionario funcionarioLogado;

    public MenuLocacao(Funcionario funcionarioLogado) {
        this.daoCliente = new DAOCliente();
        this.daoCarro = new DAOCarro();
        this.daoLocacao = new DAOLocacao();
        this.daoContrato = new DAOContrato();
        this.funcionarioLogado = funcionarioLogado;
    }

    public void cadastrar() throws TipoSeguroInvalidoException {
        System.out.println("""
                ==============================
                    NOVA LOCAÇÃO
                ==============================
                """);

        Cliente cliente = escolherCliente();
        if (cliente == null) {
            return;
        }

        Carro carro = escolherCarro();
        if (carro == null) {
            return;
        }

        System.out.print("Data retirada (dd/MM/yyyy): ");
        String retirada = sc.nextLine();

        System.out.print("Data prevista devolução (dd/MM/yyyy): ");
        String devolucao = sc.nextLine();

        System.out.println("""
                    Seguro:

                    1 - Básico | R$""" + carro.calcularSeguro("Básico") + "\n" +
                "2 - Intermediário | R$" + carro.calcularSeguro("Intermediário") + "\n" +
                "3 - Premium | R$" + carro.calcularSeguro("Premium") + "\n");

        String seguro;
        int opcaoSeguro = Integer.parseInt(sc.nextLine().trim());

        switch (opcaoSeguro) {
            case 1 -> seguro = "Basico";
            case 2 -> seguro = "Intermediário";
            case 3 -> seguro = "Premium";
            default -> seguro = "Basico";
        }

        Locacao locacao = new Locacao(0, cliente, carro, funcionarioLogado, retirada, devolucao, seguro);

        try {
            locacao.aceiteLocacao();
        } catch (Exception e) {
            System.out.println("Não foi possível realizar a locação: " + e.getMessage());
            return;
        }

        if (!daoLocacao.salvar(locacao)) {
            System.out.println("Erro ao registrar a locação no banco de dados.");
            return;
        }

        Contrato contrato = new Contrato(0, locacao);
        contrato.marcarComoAssinado();
        contrato.setTermos();

        if (!daoContrato.salvar(contrato)) {
            System.out.println("Locação salva, mas houve erro ao registrar o contrato no banco.");
        }

        System.out.println();
        System.out.println("Locação realizada com sucesso!");
        System.out.println("ID da Locação: " + locacao.getIdLocacao());
        System.out.println("Total a pagar inicialmente: R$ " + locacao.getValorTotal());
        System.out.println("Contrato número: " + contrato.getNumeroContrato());

        System.out.println("Gerando PDF do contrato...");

        GerarPdf pdfContrato = new GerarPdf();
        pdfContrato.gerar(contrato);

        System.out.println();
    }

    private Cliente escolherCliente() {
        List<Cliente> clientes = daoCliente.buscarTodos();

        if (clientes.isEmpty()) {
            System.out.println("Não existem clientes cadastrados.");
            return null;
        }

        System.out.println("Clientes:");

        for (Cliente cliente : clientes) {
            System.out.println(cliente.getIdCliente() + " - " + cliente.getNome());
        }

        while (true) {
            try {
                System.out.print("Escolha o cliente: ");
                int id = Integer.parseInt(sc.nextLine().trim());

                for (Cliente cliente : clientes) {
                    if (cliente.getIdCliente() == id) {
                        return cliente;
                    }
                }

                System.out.println("Cliente não encontrado.");
            } catch (NumberFormatException e) {
                System.out.println("Digite um número.");
            }
        }
    }

    private Carro escolherCarro() {
        List<Carro> carros = daoCarro.buscarTodos();

        System.out.println();
        System.out.println("Carros disponíveis:");

        boolean existeCarro = false;

        for (Carro carro : carros) {
            if (carro.getDisp()) {
                existeCarro = true;
                System.out.println(carro.getIdCarro() + " - " + carro.getMarca().getMarca() + " " + carro.getModelo()
                        + " | " + carro.getPlaca());
            }
        }

        if (!existeCarro) {
            System.out.println("Não existem carros disponíveis no momento.");
            return null;
        }

        while (true) {
            try {
                System.out.print("Escolha o carro: ");
                int id = Integer.parseInt(sc.nextLine().trim());

                for (Carro carro : carros) {
                    if (carro.getIdCarro() == id && carro.getDisp()) {
                        return carro;
                    }
                }

                System.out.println("Carro inválido.");
            } catch (NumberFormatException e) {
                System.out.println("Digite um número.");
            }
        }
    }
}
