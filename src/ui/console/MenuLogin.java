package ui.console;

import DAO.DAOFuncionario;
import funcionarios.Funcionario;
import funcionarios.Login;
import java.util.Scanner;

public class MenuLogin {
    private DAOFuncionario daoFuncionario;
    private Scanner sc;

    public MenuLogin() {
        this.daoFuncionario = new DAOFuncionario();
        this.sc = new Scanner(System.in);
    }

    public Funcionario entrarLogin() {
        int tentativas = 0;

        while (tentativas < 3) {
            System.out.println("""
                    ==============================
                              LOGIN
                    ==============================
                    """);

            int usuario;
            int senha;

            try {
                System.out.print("Usuário: ");
                usuario = Integer.parseInt(sc.nextLine().trim());

                System.out.print("Senha: ");
                senha = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Usuário e senha devem conter apenas números.");
                System.out.println();
                continue;
            }

            Funcionario funcionario = daoFuncionario.autenticar(usuario, senha);

            if (funcionario != null) {
                System.out.println();
                System.out.println("Bem-vindo(a), " + funcionario.getNome() + "!");
                System.out.println();
                return funcionario;
            }

            tentativas++;
            System.out.println();
            System.out.println("Usuário ou senha incorretos.");
            System.out.println("Tentativa " + tentativas + " de 3.");
            System.out.println();
        }

        System.out.println("Número máximo de tentativas atingido.");
        System.out.println("Sistema encerrado.");
        return null;
    }

    public void esqueciSenha() {
        int tentativas = 0;

        while (tentativas < 3) {
            System.out.println("""
                    ==============================
                            RECUPERAR SENHA
                    ==============================
                    """);

            System.out.print("CPF: ");
            String cpfLimpo = sc.nextLine().replaceAll("[^0-9]", "");

            int usuario;
            try {
                System.out.print("Usuário: ");
                usuario = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Usuário inválido.");
                System.out.println();
                continue;
            }

            for (Funcionario funcionario : daoFuncionario.buscarTodos()) {
                Login login = funcionario.getFuncLogin();

                if (login == null) {
                    continue;
                }

                if (funcionario.getCpf().equals(cpfLimpo) && login.getUsuario() == usuario) {
                    System.out.print("Nova senha (mínimo 8 dígitos): ");
                    try {
                        int novaSenha = Integer.parseInt(sc.nextLine().trim());
                        int senhaAntiga = login.getSenha();

                        login.alterarSenha(novaSenha);

                        if (login.getSenha() != senhaAntiga) {
                            if (daoFuncionario.salvar(funcionario)) {
                                System.out.println();
                                System.out.println("Senha alterada com sucesso.");
                                System.out.println();
                            } else {
                                System.out.println("Erro ao atualizar senha no banco de dados.");
                            }
                        }
                        return;

                    } catch (NumberFormatException e) {
                        System.out.println("Senha inválida.");
                        System.out.println();
                        continue;
                    }
                }
            }

            tentativas++;
            System.out.println();
            System.out.println("Dados não encontrados.");
            System.out.println("Tentativa " + tentativas + " de 3.");
            System.out.println();
        }

        System.out.println("Número máximo de tentativas atingido.");
        System.out.println("Sistema encerrado.");
        System.exit(0);
    }
}
