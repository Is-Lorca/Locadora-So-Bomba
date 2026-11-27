package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

import conexaoBD.GestorDeConexao;
import funcionarios.Funcionario;
import funcionarios.Login;

public class DAOFuncionario extends DAO<Funcionario> {
    public static Funcionario buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Funcionario f = null;
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_funcionario, nome, cpf, telefone, usuario, senha FROM Funcionario " +
                            "where id_funcionario = ?;"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Login login = new Login(rs.getInt(5), rs.getInt(6));
                f = new Funcionario(
                        rs.getInt(1), login, rs.getString(2), rs.getString(3), rs.getString(4)
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return f;
    }

    @Override
    public boolean salvar(Funcionario obj) {
        if (obj.getFuncLogin() == null || obj.getFuncLogin().getUsuario() == null) {
            System.err.println("Erro: Funcionário precisa ter um Login válido para ser salvo.");
            return false;
        }
        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();
        try {
            PreparedStatement ps;
            boolean ehNovo = (obj.getIdFuncionario() == -1 || obj.getIdFuncionario() == 0);
            if (ehNovo) {
                ps = cn.prepareStatement(
                        "INSERT INTO Funcionario(nome, cpf, telefone, usuario, senha) " +
                                "values(?,?,?,?,?);"
                );
            } else {
                ps = cn.prepareStatement(
                        "UPDATE Funcionario SET nome = ?, cpf = ?, telefone = ?, usuario = ?, senha = ? " +
                                "where id_funcionario = ?;"
                );
                ps.setInt(6, obj.getIdFuncionario());
            }
            ps.setString(1, obj.getNome());
            ps.setString(2, obj.getCpf());
            ps.setString(3, obj.getTelefone());
            ps.setInt(4, obj.getFuncLogin().getUsuario());
            ps.setInt(5, obj.getFuncLogin().getSenha());
            ps.execute();
            if (ehNovo) {
                int idSalvo = this.buscarId(obj);
                obj.setIdFunc(idSalvo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public int buscarId(Funcionario obj) {
        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_funcionario from Funcionario " +
                            "where cpf = ? " +
                            "ORDER BY id_funcionario DESC;"
            );
            ps.setString(1, obj.getCpf());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar ID do banco!");
        }
        return -1;
    }

    @Override
    public boolean excluir(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "DELETE FROM Funcionario WHERE id_funcionario = ?;"
            );
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static LinkedList<Funcionario> buscarTodos() {
        LinkedList<Funcionario> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_funcionario, nome, cpf, telefone, usuario, senha FROM Funcionario;"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Login login = new Login(rs.getInt(5), rs.getInt(6));
                Funcionario f = new Funcionario(
                        rs.getInt(1),
                        login,
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4)
                );
                retCol.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }

    public static LinkedList<Funcionario> buscarPorNome(String nome) {
        LinkedList<Funcionario> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_funcionario, nome, cpf, telefone, usuario, senha FROM Funcionario " +
                            "where nome like ?;"
            );
            ps.setString(1, "%" + nome + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Login login = new Login(rs.getInt(5), rs.getInt(6));
                Funcionario f = new Funcionario(
                        rs.getInt(1),
                        login,
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4)
                );
                retCol.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
    public static Funcionario buscarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            return null;
        }

        String sql = "SELECT * FROM Funcionario WHERE LOWER(nome) LIKE LOWER(?) LIMIT 1";
        Connection conn = GestorDeConexao.pegaGestor().getCon();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + nome.trim() + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Login login = new Login(rs.getInt("usuario"), rs.getInt("senha"));
                    return new Funcionario(
                            rs.getInt("id_funcionario"),
                            login,
                            rs.getString("nome"),
                            rs.getString("cpf"),
                            rs.getString("telefone")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar funcionário por nome: " + e.getMessage());
        }
        return null;
    }

    public static Funcionario autenticar(int usuario, int senha) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Funcionario f = null;
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_funcionario, nome, cpf, telefone, usuario, senha FROM Funcionario " +
                            "where usuario = ? and senha = ?;"
            );
            ps.setInt(1, usuario);
            ps.setInt(2, senha);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Login login = new Login(rs.getInt(5), rs.getInt(6));
                f = new Funcionario(
                        rs.getInt(1),
                        login,
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4)
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return f;
    }

}