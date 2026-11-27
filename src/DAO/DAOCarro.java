package DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;

import carros.Carro;
import carros.Marca;
import carros.Popular;
import carros.Sedan;
import carros.Suv;
import conexaoBD.GestorDeConexao;

public class DAOCarro extends DAO<Carro> {

    public static Carro buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Carro c = null;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT c.id_carro, c.placa, c.id_marca, m.nome, c.modelo, c.ano, c.cor, " +
                            "c.quilometragem, c.disponivel, c.cidade_atual, c.ultima_manutencao, " +
                            "c.ultima_revisao, c.precisa_revisao, c.tipo " +
                            "FROM Carro c " +
                            "INNER JOIN MARCA m ON c.id_marca = m.id_marca " +
                            "where c.id_carro = ?;"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Marca marca = new Marca(rs.getInt(3), rs.getString(4));
                String dataStr = rs.getDate(11).toLocalDate().format(fmt);
                String tipo = rs.getString(14);

                if (tipo.equals("POPULAR")) {
                    c = new Popular(
                            rs.getInt(1), rs.getString(2), marca, rs.getString(5), rs.getInt(6),
                            rs.getString(7), rs.getInt(8), rs.getBoolean(9), rs.getString(10), dataStr, rs.getInt(12)
                    );
                } else if (tipo.equals("SEDAN")) {
                    c = new Sedan(
                            rs.getInt(1), rs.getString(2), marca, rs.getString(5), rs.getInt(6),
                            rs.getString(7), rs.getInt(8), rs.getBoolean(9), rs.getString(10), dataStr, rs.getInt(12)
                    );
                } else if (tipo.equals("SUV")) {
                    c = new Suv(
                            rs.getInt(1), rs.getString(2), marca, rs.getString(5), rs.getInt(6),
                            rs.getString(7), rs.getInt(8), rs.getBoolean(9), rs.getString(10), dataStr, rs.getInt(12)
                    );
                }
                if (c != null) {
                    c.setPrecisaRevisao(rs.getBoolean(13));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return c;
    }

    @Override
    public boolean salvar(Carro obj) {
        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();
        try {
            PreparedStatement ps;
            boolean ehNovo = (obj.getIdCarro() == -1 || obj.getIdCarro() == 0);

            if (ehNovo) {
                ps = cn.prepareStatement(
                        "INSERT INTO Carro(placa, id_marca, modelo, ano, cor, quilometragem, " +
                                "disponivel, cidade_atual, ultima_manutencao, ultima_revisao, precisa_revisao, tipo) " +
                                "values(?,?,?,?,?,?,?,?,?,?,?,?);"
                );
            } else {
                ps = cn.prepareStatement(
                        "UPDATE Carro SET placa = ?, id_marca = ?, modelo = ?, ano = ?, cor = ?, " +
                                "quilometragem = ?, disponivel = ?, cidade_atual = ?, ultima_manutencao = ?, " +
                                "ultima_revisao = ?, precisa_revisao = ?, tipo = ? " +
                                "where id_carro = ?;"
                );
                ps.setInt(13, obj.getIdCarro());
            }

            int dispInt = Boolean.compare(obj.getDisp(), false);
            int revInt = Boolean.compare(obj.getPrecisaRevisao(), false);

            ps.setString(1, obj.getPlaca());
            ps.setInt(2, obj.getIdMarca());
            ps.setString(3, obj.getModelo());
            ps.setInt(4, obj.getAno());
            ps.setString(5, obj.getCor());
            ps.setInt(6, obj.getQuilom());
            ps.setInt(7, dispInt);
            ps.setString(8, obj.getCidadeAt());
            ps.setDate(9, Date.valueOf(obj.getUltManutencao()));
            ps.setInt(10, obj.getUltRevisao());
            ps.setInt(11, revInt);
            ps.setString(12, obj.getTipo());
            ps.execute();

            if (ehNovo) {
                int idSalvo = this.buscarId(obj);
                obj.setIdCarro(idSalvo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public int buscarId(Carro obj) {
        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_carro from Carro " +
                            "where placa = ? " +
                            "ORDER BY id_carro DESC;"
            );
            ps.setString(1, obj.getPlaca());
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
                    "DELETE FROM Carro WHERE id_carro = ?;"
            );
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static LinkedList<Carro> buscarTodos() {
        LinkedList<Carro> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT c.id_carro, c.placa, c.id_marca, m.nome, c.modelo, c.ano, c.cor, " +
                            "c.quilometragem, c.disponivel, c.cidade_atual, c.ultima_manutencao, " +
                            "c.ultima_revisao, c.precisa_revisao, c.tipo " +
                            "FROM Carro c " +
                            "INNER JOIN MARCA m ON c.id_marca = m.id_marca;"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Marca marca = new Marca(rs.getInt(3), rs.getString(4));
                String dataStr = rs.getDate(11).toLocalDate().format(fmt);
                String tipo = rs.getString(14);
                Carro c = null;

                if (tipo.equals("POPULAR")) {
                    c = new Popular(
                            rs.getInt(1),
                            rs.getString(2),
                            marca, rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                } else if (tipo.equals("SEDAN")) {
                    c = new Sedan(
                            rs.getInt(1),
                            rs.getString(2),
                            marca, rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                } else if (tipo.equals("SUV")) {
                    c = new Suv(
                            rs.getInt(1),
                            rs.getString(2),
                            marca,
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                }
                if (c != null) {
                    c.setPrecisaRevisao(rs.getBoolean(13));
                    retCol.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
    public static LinkedList<Carro> buscarPorModelo(String modelo) {
        LinkedList<Carro> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT c.id_carro, c.placa, c.id_marca, m.nome, c.modelo, c.ano, c.cor, " +
                            "c.quilometragem, c.disponivel, c.cidade_atual, c.ultima_manutencao, " +
                            "c.ultima_revisao, c.precisa_revisao, c.tipo " +
                            "FROM Carro c " +
                            "INNER JOIN MARCA m ON c.id_marca = m.id_marca " +
                            "where c.modelo like ?;"
            );
            ps.setString(1, "%" + modelo + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Marca marca = new Marca(rs.getInt(3), rs.getString(4));
                String dataStr = rs.getDate(11).toLocalDate().format(fmt);
                String tipo = rs.getString(14);
                Carro c = null;

                if (tipo.equals("POPULAR")) {
                    c = new Popular(
                            rs.getInt(1),
                            rs.getString(2),
                            marca,
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                } else if (tipo.equals("SEDAN")) {
                    c = new Sedan(
                            rs.getInt(1),
                            rs.getString(2),
                            marca,
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                } else if (tipo.equals("SUV")) {
                    c = new Suv(
                            rs.getInt(1),
                            rs.getString(2),
                            marca,
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                }
                if (c != null) {
                    c.setPrecisaRevisao(rs.getBoolean(13));
                    retCol.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
    public static LinkedList<Carro> buscarPorTipo(String tipo) {
        LinkedList<Carro> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT c.id_carro, c.placa, c.id_marca, m.nome, c.modelo, c.ano, c.cor, " +
                            "c.quilometragem, c.disponivel, c.cidade_atual, c.ultima_manutencao, " +
                            "c.ultima_revisao, c.precisa_revisao, c.tipo " +
                            "FROM Carro c " +
                            "INNER JOIN MARCA m ON c.id_marca = m.id_marca " +
                            "where c.tipo like ?;"
            );
            ps.setString(1, "%" + tipo + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Marca marca = new Marca(rs.getInt(3), rs.getString(4));
                String dataStr = rs.getDate(11).toLocalDate().format(fmt);
                String tipoBanco = rs.getString(14);
                Carro c = null;

                if (tipoBanco.equals("POPULAR")) {
                    c = new Popular(
                            rs.getInt(1),
                            rs.getString(2),
                            marca,
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                } else if (tipoBanco.equals("SEDAN")) {
                    c = new Sedan(
                            rs.getInt(1),
                            rs.getString(2),
                            marca,
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                } else if (tipoBanco.equals("SUV")) {
                    c = new Suv(
                            rs.getInt(1),
                            rs.getString(2),
                            marca,
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getInt(8),
                            rs.getBoolean(9),
                            rs.getString(10),
                            dataStr,
                            rs.getInt(12)
                    );
                }
                if (c != null) {
                    c.setPrecisaRevisao(rs.getBoolean(13));
                    retCol.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
}
