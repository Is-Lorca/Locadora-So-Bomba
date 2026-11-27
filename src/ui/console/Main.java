package ui.console;

import DAO.*;
import carros.Marca;
import exceptions.TipoSeguroInvalidoException;
import funcionarios.Funcionario;
import funcionarios.Login;

public class Main {

    public static void main(String[] args) throws TipoSeguroInvalidoException {
        // Instancia os DAOs que substituem a antiga classe Persistencia
        DAOMarca daoMarca = new DAOMarca();
        DAOFuncionario daoFuncionario = new DAOFuncionario();

        // 1. Garante que as marcas padrão existam no banco (apenas na 1ª execução)
        if (daoMarca.buscarTodos().isEmpty()) {
            String[] marcasPadrao = {"Toyota", "Honda", "Ford", "Chevrolet", "Volkswagen", "Hyundai", "Fiat", "Jeep"};
            for (String nomeMarca : marcasPadrao) {
                daoMarca.salvar(new Marca(0, nomeMarca));
            }
        }

        // 2. Caso seja a primeira execução do programa, cria o funcionário administrador no banco
        if (daoFuncionario.buscarTodos().isEmpty()) {
            Login adminLog = new Login(12345, 12345678);
            Funcionario admin = new Funcionario(
                    0, // O MySQL gera o ID automaticamente (AUTO_INCREMENT)
                    adminLog,
                    "Isis Lorca",
                    "111.111.111-11",
                    "(00) 00000-0000"
            );

            if (daoFuncionario.salvar(admin)) {
                System.out.println("Administrador padrão criado.");
                System.out.println("Usuário: 12345");
                System.out.println("Senha: 12345678");
                System.out.println();
            }
        }

        // 3. Chama o MenuLogin (agora usando DAOFuncionario em vez de DadosSistema)
        MenuLogin menuLogin = new MenuLogin();
        Funcionario funcionarioLogado = menuLogin.entrarLogin();

        if (funcionarioLogado != null) {
            MenuPrincipal menuPrincipal = new MenuPrincipal(funcionarioLogado);
            menuPrincipal.abrir();
        }

        System.out.println("Sistema encerrado.");
    }
}