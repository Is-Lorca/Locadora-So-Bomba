package ui.console;

import DAO.DAOCarro;
import DAO.DAOLocacao;
import carros.Carro;
import documentos.RelatorioFinanceiro;
import documentos.RelatorioFrota;
import documentos.RelatorioLocacao;
import exportacao.GerarPdf;
import locacoes.Locacao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class MenuRelatorios {
    private Scanner sc;
    private DAOLocacao daoLocacao;
    private DAOCarro daoCarro;

    public MenuRelatorios() {
        this.daoLocacao = new DAOLocacao();
        this.daoCarro = new DAOCarro();
        this.sc = new Scanner(System.in);
    }

    public void abrir() {
        int escolha = -1;

        while (escolha != 0) {
            System.out.println("""
                    
                    ==============================
                            RELATÓRIOS
                    ==============================
                    
                    1 - Relatório Financeiro
                    2 - Relatório Frota
                    3 - Relatório Locações
                    
                    0 - Voltar
                    
                    """);

            try {
                escolha = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                escolha = -1;
            }

            switch (escolha) {
                case 1:
                    relatorioFinanceiro();
                    break;

                case 2:
                    relatorioFrota();
                    break;

                case 3:
                    relatorioLocacoes();
                    break;

                case 0:
                    System.out.println("Voltando...");
                    break;

                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private void relatorioFinanceiro() {
        System.out.println("""
                
                Gerando relatório financeiro...
                
                """);

        RelatorioFinanceiro relatorio = new RelatorioFinanceiro(LocalDate.now(), daoLocacao.buscarTodos(),
                String.valueOf(LocalDate.now().getYear())
        );

        finalizarRelatorio(relatorio);
    }

    private void relatorioFrota() {
        System.out.println("""
                
                Gerando relatório da frota...
                
                """);

        RelatorioFrota relatorio = new RelatorioFrota(LocalDate.now(), daoCarro.buscarTodos());

        finalizarRelatorio(relatorio);
    }

    private void relatorioLocacoes() {
        System.out.println("""
                Informe o período
                """);

        System.out.print("Data inicial (dd/MM/yyyy): ");
        String inicial = sc.nextLine();

        System.out.print("Data final (dd/MM/yyyy): ");
        String finalData = sc.nextLine();

        RelatorioLocacao relatorio = new RelatorioLocacao(LocalDate.now(), inicial, finalData, daoLocacao.buscarTodos());

        finalizarRelatorio(relatorio);
    }

    private void finalizarRelatorio(documentos.Impressao relatorio) {
        System.out.println("""  
                ==============================
                      RELATÓRIO GERADO
                ==============================

                """);

        System.out.println(relatorio.gerarConteudo());

        System.out.println("""
                
                -------------------------------
                        Criando PDF...
                -------------------------------
                
                """);

        GerarPdf pdf = new GerarPdf();
        pdf.gerar(relatorio);

        System.out.println("PDF criado com sucesso!");
    }
}