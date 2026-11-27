package ui.console;

import DAO.DAOLocacao;
import java.util.List;
import java.util.Scanner;
import locacoes.Locacao;

public class MenuHistorico {
    private final Scanner sc = new Scanner(System.in);
    private DAOLocacao daoLocacao;

    public MenuHistorico() {
        this.daoLocacao = new DAOLocacao();
    }

    public void mostrar() {
        System.out.println("""
                ==============================
                    HISTÓRICO DE LOCAÇÕES
                ==============================
                """);

        List<Locacao> locacoes = daoLocacao.buscarTodos();
        boolean encontrou = false;

        for (Locacao locacao : locacoes) {
            if (isFinalizada(locacao.getStatus())) {
                encontrou = true;
                System.out.println("""
                        
                        ------------------------------
                                    LOCAÇÃO
                        ------------------------------
                        """);

                System.out.println("Número: " + locacao.getIdLocacao());
                System.out.println("Cliente: " + locacao.getCliente().getNome());
                System.out.println("CNH: " + (locacao.getCliente().getCnh() != null
                        ? locacao.getCliente().getCnh().getCnhRegist()
                        : "Não cadastrada"));
                System.out.println("Carro: " + locacao.getCarro().getModelo());
                System.out.println("Placa: " + locacao.getCarro().getPlaca());
                System.out.println("Funcionário: " + locacao.getFuncionario().getNome());
                System.out.println("Valor pago: R$ " + locacao.getValorTotal());
            }
        }

        if (!encontrou) {
            System.out.println("Nenhuma locação finalizada encontrada.");
        }

        System.out.println();
        System.out.println("Pressione ENTER para voltar.");
        sc.nextLine();
    }

    private boolean isFinalizada(String status) {
        return status != null && (status.equalsIgnoreCase("FINALIZADA") || status.equalsIgnoreCase("Finalizado"));
    }
}