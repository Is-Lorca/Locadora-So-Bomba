package DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;

import clientes.Cliente;
import clientes.Cnh;
import conexaoBD.GestorDeConexao;

public class DAOCliente extends DAO<Cliente> {

    public static Cliente buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Cliente c = null;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cnh.registro, cnh.categoria, cnh.data_primeira_habilitacao, cnh.data_ultima_renovacao " +
                            "FROM Cliente cl " +
                            "LEFT JOIN CNH cnh ON cl.id_cliente = cnh.id_cliente " +
                            "WHERE cl.id_cliente = ?;"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Cnh cnh = null;
                String registro = rs.getString(8);
                if (registro != null) {
                    String cat = rs.getString(9);
                    String primHabil = rs.getDate(10).toLocalDate().format(fmt);
                    Date ultRenovSql = rs.getDate(11);
                    String ultRenov = (ultRenovSql != null) ? ultRenovSql.toLocalDate().format(fmt) : null;
                    cnh = new Cnh(registro, cat, primHabil, ultRenov);
                }
                c = new Cliente(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getInt(7),
                        cnh
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return c;
    }

    @Override
    public boolean salvar(Cliente obj) {
        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();
        try {
            PreparedStatement ps;
            boolean ehNovo = (obj.getIdCliente() == -1 || obj.getIdCliente() == 0);

            if (ehNovo) {
                ps = cn.prepareStatement(
                        "INSERT INTO Cliente(nome, cpf, telefone, email, endereco, idade) " +
                                "values(?,?,?,?,?,?);"
                );
            } else {
                ps = cn.prepareStatement(
                        "UPDATE Cliente SET nome = ?, cpf = ?, telefone = ?, email = ?, endereco = ?, idade = ? " +
                                "where id_cliente = ?;"
                );
                ps.setInt(7, obj.getIdCliente());
            }

            ps.setString(1, obj.getNome());
            ps.setString(2, obj.getCpf());
            ps.setString(3, obj.getTelefone());
            ps.setString(4, obj.getEmail());
            ps.setString(5, obj.getEndereco());
            ps.setInt(6, obj.getIdade());
            ps.execute();

            if (ehNovo) {
                int idSalvo = this.buscarId(obj);
                obj.setIdCliente(idSalvo);
            }

            if (obj.getCnh() != null) {
                Cnh cnh = obj.getCnh();
                PreparedStatement psCnh;
                if (ehNovo) {
                    psCnh = cn.prepareStatement(
                            "INSERT INTO CNH(id_cliente, registro, categoria, data_primeira_habilitacao, data_ultima_renovacao, validade) " +
                                    "values(?,?,?,?,?,?);"
                    );
                    psCnh.setInt(1, obj.getIdCliente());
                    psCnh.setString(2, cnh.getCnhRegist());
                    psCnh.setString(3, cnh.getCnhCategoria());
                    psCnh.setDate(4, Date.valueOf(cnh.getPrimeiraHabil()));

                    if (cnh.getUltRenovacao() != null) {
                        psCnh.setDate(5, Date.valueOf(cnh.getUltRenovacao()));
                    } else {
                        psCnh.setNull(5, Types.DATE);
                    }

                    LocalDate dataBase = (cnh.getUltRenovacao() != null) ? cnh.getUltRenovacao() : cnh.getPrimeiraHabil();
                    LocalDate dataValidade = dataBase.plusYears(cnh.getCnhValidade());
                    psCnh.setDate(6, Date.valueOf(dataValidade));
                } else {
                    psCnh = cn.prepareStatement(
                            "UPDATE CNH SET registro = ?, categoria = ?, data_primeira_habilitacao = ?, data_ultima_renovacao = ?, validade = ? " +
                                    "where id_cliente = ?;"
                    );
                    psCnh.setString(1, cnh.getCnhRegist());
                    psCnh.setString(2, cnh.getCnhCategoria());
                    psCnh.setDate(3, Date.valueOf(cnh.getPrimeiraHabil()));

                    if (cnh.getUltRenovacao() != null) {
                        psCnh.setDate(4, Date.valueOf(cnh.getUltRenovacao()));
                    } else {
                        psCnh.setNull(4, Types.DATE);
                    }

                    LocalDate dataBase = (cnh.getUltRenovacao() != null) ? cnh.getUltRenovacao() : cnh.getPrimeiraHabil();
                    LocalDate dataValidade = dataBase.plusYears(cnh.getCnhValidade());
                    psCnh.setDate(5, Date.valueOf(dataValidade));
                    psCnh.setInt(6, obj.getIdCliente());
                }
                psCnh.execute();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public int buscarId(Cliente obj) {
        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_cliente from Cliente " +
                            "where cpf = ? " +
                            "ORDER BY id_cliente DESC;"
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
                    "DELETE FROM Cliente WHERE id_cliente = ?;"
            );
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static LinkedList<Cliente> buscarTodos() {
        LinkedList<Cliente> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cnh.registro, cnh.categoria, cnh.data_primeira_habilitacao, cnh.data_ultima_renovacao " +
                            "FROM Cliente cl " +
                            "LEFT JOIN CNH cnh ON cl.id_cliente = cnh.id_cliente;"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cnh cnh = null;
                String registro = rs.getString(8);
                if (registro != null) {
                    String cat = rs.getString(9);
                    String primHabil = rs.getDate(10).toLocalDate().format(fmt);
                    Date ultRenovSql = rs.getDate(11);
                    String ultRenov = (ultRenovSql != null) ? ultRenovSql.toLocalDate().format(fmt) : null;
                    cnh = new Cnh(registro, cat, primHabil, ultRenov);
                }
                Cliente c = new Cliente(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getInt(7),
                        cnh
                );
                retCol.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }

    public static LinkedList<Cliente> buscarPorNome(String nome) {
        LinkedList<Cliente> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cnh.registro, cnh.categoria, cnh.data_primeira_habilitacao, cnh.data_ultima_renovacao " +
                            "FROM Cliente cl " +
                            "LEFT JOIN CNH cnh ON cl.id_cliente = cnh.id_cliente " +
                            "where cl.nome like ?;"
            );
            ps.setString(1, "%" + nome + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cnh cnh = null;
                String registro = rs.getString(8);
                if (registro != null) {
                    String cat = rs.getString(9);
                    String primHabil = rs.getDate(10).toLocalDate().format(fmt);
                    Date ultRenovSql = rs.getDate(11);
                    String ultRenov = (ultRenovSql != null) ? ultRenovSql.toLocalDate().format(fmt) : null;
                    cnh = new Cnh(registro, cat, primHabil, ultRenov);
                }
                Cliente c = new Cliente(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getInt(7),
                        cnh
                );
                retCol.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }

}
