package ui.console;

import DAO.DAOLocacao;
import java.util.List;
import java.util.Scanner;
import locacoes.Locacao;

public class MenuFinalizarLocacao {
    private final Scanner sc = new Scanner(System.in);
    private DAOLocacao daoLocacao;

    public MenuFinalizarLocacao() {
        this.daoLocacao = new DAOLocacao();
    }

    public void finalizar() {
        System.out.println("""
                ==============================
                      FINALIZAR LOCAÇÃO
                ==============================
                """);

        Locacao locacaoEscolhida = escolherLocacao();

        if (locacaoEscolhida == null) {
            return;
        }

        System.out.println();
        System.out.println("Cliente: " + locacaoEscolhida.getCliente().getNome());
        System.out.println("Carro: " + locacaoEscolhida.getCarro().getModelo()
                + " - " + locacaoEscolhida.getCarro().getPlaca());

        int kmDevolucao;

        while (true) {
            try {
                System.out.print("Quilometragem atual: ");
                kmDevolucao = Integer.parseInt(sc.nextLine().trim());
                if (kmDevolucao < locacaoEscolhida.getKmRetirada()) {
                    System.out.println("A quilometragem de devolução não pode ser menor que a de retirada ("
                            + locacaoEscolhida.getKmRetirada() + " km).");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }

        System.out.print("Data devolução (dd/MM/yyyy): ");
        String dataDevolucao = sc.nextLine();

        System.out.print("Abasteceu o veículo? (S/N): ");
        boolean abasteceu = sc.nextLine().equalsIgnoreCase("S");

        System.out.print("Cidade de entrega: ");
        String cidade = sc.nextLine();

        boolean atraso = !dataDevolucao.equals(locacaoEscolhida.getStringDataPrevista());

        locacaoEscolhida.finalizarLocacao(kmDevolucao, atraso, dataDevolucao, abasteceu, cidade);
        locacaoEscolhida.getCarro().setCidadeAt(cidade);

        if (daoLocacao.salvar(locacaoEscolhida)) {
            System.out.println();
            System.out.println("Locação finalizada com sucesso!");
            System.out.println("Valor final: R$ " + locacaoEscolhida.getValorTotal());
        } else {
            System.out.println();
            System.out.println("Erro ao salvar a finalização no banco de dados.");
        }
    }

    private Locacao escolherLocacao() {
        List<Locacao> locacoes = daoLocacao.buscarTodos();
        boolean encontrou = false;

        System.out.println("Locações em andamento:");

        for (Locacao locacao : locacoes) {
            if (isEmVigor(locacao.getStatus())) {
                encontrou = true;
                System.out.println(locacao.getIdLocacao() + " - " + locacao.getCliente().getNome()
                        + " | " + locacao.getCarro().getModelo());
            }
        }

        if (!encontrou) {
            System.out.println("Não existem locações abertas.");
            return null;
        }

        while (true) {
            try {
                System.out.print("Número da locação: ");
                int id = Integer.parseInt(sc.nextLine().trim());

                for (Locacao locacao : locacoes) {
                    if (locacao.getIdLocacao() == id && isEmVigor(locacao.getStatus())) {
                        return locacao;
                    }
                }
                System.out.println("Locação inválida.");
            } catch (NumberFormatException e) {
                System.out.println("Digite um número.");
            }
        }
    }

    private boolean isEmVigor(String status) {
        return status != null && (status.equalsIgnoreCase("EM_VIGOR") || status.equalsIgnoreCase("Em Vigor"));
    }
}
