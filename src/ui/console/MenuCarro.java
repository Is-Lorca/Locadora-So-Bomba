package ui.console;

import DAO.DAOCarro;
import DAO.DAOMarca;
import carros.Carro;
import carros.Marca;
import carros.Popular;
import carros.Sedan;
import carros.Suv;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class MenuCarro {

    private final Scanner sc = new Scanner(System.in);
    private DAOMarca daoMarca;
    private DAOCarro daoCarro;

    public MenuCarro() {
        this.daoMarca = new DAOMarca();
        this.daoCarro = new DAOCarro();
    }

    public void cadastrar() {

        List<Marca> marcas = daoMarca.buscarTodos();

        if (marcas.isEmpty()) {
            System.out.println("Não existem marcas cadastradas.");
            return;
        }

        System.out.println("""
                ==============================
                    CADASTRO DE CARRO
                ==============================
                """);

        System.out.println("Marcas cadastradas:");

        for (Marca marca : marcas) {
            System.out.println(marca.getIdMarca() + " - " + marca.getMarca());
        }

        Marca marcaEscolhida = null;

        while (marcaEscolhida == null) {
            try {
                System.out.print("ID da marca: ");
                int idMarca = Integer.parseInt(sc.nextLine().trim());

                for (Marca marca : marcas) {
                    if (marca.getIdMarca() == idMarca) {
                        marcaEscolhida = marca;
                        break;
                    }
                }

                if (marcaEscolhida == null) {
                    System.out.println("Marca inexistente.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Digite apenas números.");
            }
        }

        System.out.print("Placa: ");
        String placa = sc.nextLine();

        System.out.print("Modelo: ");
        String modelo = sc.nextLine();

        int ano;
        while (true) {
            try {
                System.out.print("Ano: ");
                ano = Integer.parseInt(sc.nextLine().trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Ano inválido.");
            }
        }

        System.out.print("Cor: ");
        String cor = sc.nextLine();

        int km;
        while (true) {
            try {
                System.out.print("Quilometragem: ");
                km = Integer.parseInt(sc.nextLine().trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido.");
            }
        }

        System.out.print("Cidade atual: ");
        String cidade = sc.nextLine();

        int tipo;
        while (true) {
            try {
                System.out.println();
                System.out.println("Tipo");
                System.out.println("1 - Popular");
                System.out.println("2 - Sedan");
                System.out.println("3 - SUV");

                tipo = Integer.parseInt(sc.nextLine().trim());

                if (tipo >= 1 && tipo <= 3) {
                    break;
                }

                System.out.println("Tipo inválido.");
            } catch (NumberFormatException e) {
                System.out.println("Digite apenas números.");
            }
        }

        String dataHoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        Carro carro = switch (tipo) {
            case 1 -> new Popular(0, placa, marcaEscolhida, modelo, ano, cor, km, true, cidade, dataHoje, km);
            case 2 -> new Sedan(0, placa, marcaEscolhida, modelo, ano, cor, km, true, cidade, dataHoje, km);
            case 3 -> new Suv(0, placa, marcaEscolhida, modelo, ano, cor, km, true, cidade, dataHoje, km);
            default -> null;
        };

        if (carro != null && daoCarro.salvar(carro)) {
            System.out.println();
            System.out.println("Carro cadastrado com sucesso!");
            System.out.println("ID: " + carro.getIdCarro());
            System.out.println();
        } else {
            System.out.println();
            System.out.println("Erro ao cadastrar carro (verifique se a placa já está cadastrada).");
            System.out.println();
        }
    }
}
