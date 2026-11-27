package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

import carros.Marca;
import conexaoBD.GestorDeConexao;

public class DAOMarca extends DAO<Marca> {

    public static Marca buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Marca m = null;
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_marca, nome FROM MARCA " +
                            "where id_marca = ?;"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                m = new Marca(
                        rs.getInt(1), rs.getString(2)
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return m;
    }

    @Override
    public boolean salvar(Marca obj) {
        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();
        try {
            PreparedStatement ps;
            boolean ehNovo = (obj.getIdMarca() == -1 || obj.getIdMarca() == 0);
            if (ehNovo) {
                ps = cn.prepareStatement(
                        "INSERT INTO MARCA(nome) " +
                                "values(?);"
                );
            } else {
                ps = cn.prepareStatement(
                        "UPDATE MARCA SET nome = ? " +
                                "where id_marca = ?;"
                );
                ps.setInt(2, obj.getIdMarca());
            }
            ps.setString(1, obj.getMarca());
            ps.execute();
            if (ehNovo) {
                int idSalvo = this.buscarId(obj);
                obj.setIdMarca(idSalvo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public int buscarId(Marca obj) {
        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_marca from MARCA " +
                            "where nome = ? " +
                            "ORDER BY id_marca DESC;"
            );
            ps.setString(1, obj.getMarca());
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
                    "DELETE FROM MARCA WHERE id_marca = ?;"
            );
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static LinkedList<Marca> buscarTodos() {
        LinkedList<Marca> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_marca, nome FROM MARCA;"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Marca m = new Marca(
                        rs.getInt(1), rs.getString(2)
                );
                retCol.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }

    public static LinkedList<Marca> buscarPorNome(String nome) {
        LinkedList<Marca> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_marca, nome FROM MARCA " +
                            "where nome like ?;"
            );
            ps.setString(1, "%" + nome + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Marca m = new Marca(
                        rs.getInt(1), rs.getString(2)
                );
                retCol.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
}
