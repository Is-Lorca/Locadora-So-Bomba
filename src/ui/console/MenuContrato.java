package ui.console;

import DAO.DAOContrato;
import documentos.Contrato;
import exportacao.GerarPdf;
import java.util.List;
import java.util.Scanner;

public class MenuContrato {
    private final Scanner sc = new Scanner(System.in);
    private DAOContrato daoContrato;

    public MenuContrato() {
        this.daoContrato = new DAOContrato();
    }

    public void reimprimirContrato() {
        System.out.println("""
                ==============================
                    REIMPRIMIR CONTRATO
                ==============================
                """);
        System.out.print("Número do contrato: ");

        int numero;

        try {
            numero = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Número inválido.");
            return;
        }

        List<Contrato> contratos = daoContrato.buscarTodos();
        Contrato encontrado = null;

        for (Contrato contrato : contratos) {
            if (contrato.getNumeroContrato() == numero) {
                encontrado = contrato;
                break;
            }
        }

        if (encontrado == null) {
            System.out.println("Contrato não encontrado.");
            return;
        }

        System.out.println("\nContrato encontrado:");
        System.out.println(encontrado);

        System.out.println("""
                Deseja gerar novamente o PDF?
                1 - Sim
                0 - Voltar

                """);

        try {
            int opcao = Integer.parseInt(sc.nextLine().trim());

            if (opcao == 1) {
                GerarPdf pdf = new GerarPdf();
                pdf.gerar(encontrado);
                System.out.println("Contrato reimpresso!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Opção inválida.");
        }
    }
}
