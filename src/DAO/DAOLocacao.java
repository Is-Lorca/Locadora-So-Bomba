package DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;

import carros.Carro;
import carros.Marca;
import carros.Popular;
import carros.Sedan;
import carros.Suv;
import clientes.Cliente;
import clientes.Cnh;
import conexaoBD.GestorDeConexao;
import funcionarios.Funcionario;
import funcionarios.Login;
import locacoes.Locacao;

public class DAOLocacao extends DAO<Locacao> {

    public static Locacao buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Locacao loc = null;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT l.id_locacao, l.data_retirada, l.data_prevista, l.data_devolucao, l.km_retirada, " +
                            "l.km_devolucao, l.status, l.seguro, l.valor_total, l.adicional_atraso, " +
                            "cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cn.registro, cn.categoria, cn.data_primeira_habilitacao, cn.data_ultima_renovacao, " +
                            "ca.id_carro, ca.placa, ca.modelo, ca.ano, ca.cor, ca.quilometragem, ca.disponivel, " +
                            "ca.cidade_atual, ca.ultima_manutencao, ca.ultima_revisao, ca.precisa_revisao, ca.tipo, " +
                            "m.id_marca, m.nome, " +
                            "f.id_funcionario, f.nome, f.cpf, f.telefone, f.usuario, f.senha " +
                            "FROM Locacao l " +
                            "INNER JOIN Cliente cl ON l.id_cliente = cl.id_cliente " +
                            "LEFT JOIN CNH cn ON cl.id_cliente = cn.id_cliente " +
                            "INNER JOIN Carro ca ON l.id_carro = ca.id_carro " +
                            "INNER JOIN MARCA m ON ca.id_marca = m.id_marca " +
                            "INNER JOIN Funcionario f ON l.id_funcionario = f.id_funcionario " +
                            "where l.id_locacao = ?;"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Cnh cnh = null;
                if (rs.getString(18) != null) {
                    Date ultRenov = rs.getDate(21);
                    cnh = new Cnh(
                            rs.getString(18),
                            rs.getString(19),
                            rs.getDate(20).toLocalDate().format(fmt),
                            ultRenov != null ? ultRenov.toLocalDate().format(fmt) : null
                    );
                }
                Cliente cliente = new Cliente(
                        rs.getInt(11), rs.getString(12), rs.getString(13),
                        rs.getString(14), rs.getString(15), rs.getString(16),
                        rs.getInt(17), cnh
                );

                Marca marca = new Marca(rs.getInt(34), rs.getString(35));
                String dataManut = rs.getDate(30).toLocalDate().format(fmt);
                String tipo = rs.getString(33);
                Carro carro = null;

                if (tipo.equals("POPULAR")) {
                    carro = new Popular(
                            rs.getInt(22), rs.getString(23), marca, rs.getString(24), rs.getInt(25),
                            rs.getString(26), rs.getInt(27), rs.getBoolean(28), rs.getString(29),
                            dataManut, rs.getInt(31)
                    );
                } else if (tipo.equals("SEDAN")) {
                    carro = new Sedan(
                            rs.getInt(22), rs.getString(23), marca, rs.getString(24), rs.getInt(25),
                            rs.getString(26), rs.getInt(27), rs.getBoolean(28), rs.getString(29),
                            dataManut, rs.getInt(31)
                    );
                } else if (tipo.equals("SUV")) {
                    carro = new Suv(
                            rs.getInt(22), rs.getString(23), marca, rs.getString(24), rs.getInt(25),
                            rs.getString(26), rs.getInt(27), rs.getBoolean(28), rs.getString(29),
                            dataManut, rs.getInt(31)
                    );
                }
                if (carro != null) {
                    carro.setPrecisaRevisao(rs.getBoolean(32));
                }

                Login login = new Login(rs.getInt(40), rs.getInt(41));
                Funcionario func = new Funcionario(
                        rs.getInt(36), login, rs.getString(37), rs.getString(38), rs.getString(39)
                );

                loc = new Locacao(
                        rs.getInt(1), cliente, carro, func,
                        rs.getDate(2).toLocalDate().format(fmt),
                        rs.getDate(3).toLocalDate().format(fmt),
                        rs.getString(8)
                );
                Date dataDev = rs.getDate(4);
                if (dataDev != null) {
                    loc.setDataDevolucao(dataDev.toLocalDate().format(fmt));
                }
                loc.setKmRetirada(rs.getInt(5));
                loc.setKmDevolucao(rs.getInt(6));
                loc.setStatus(rs.getString(7));
                loc.setValorTotal(rs.getDouble(9));
                loc.setAdAtraso(rs.getBoolean(10));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return loc;
    }

    @Override
    public boolean salvar(Locacao obj) {
        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();
        try {
            PreparedStatement ps;
            boolean ehNovo = (obj.getIdLocacao() == -1 || obj.getIdLocacao() == 0);
            int atrasoInt = Boolean.compare(obj.getAdAtraso(), false);

            if (ehNovo) {
                ps = cn.prepareStatement(
                        "INSERT INTO Locacao(id_cliente, id_carro, id_funcionario, data_retirada, " +
                                "data_prevista, data_devolucao, km_retirada, km_devolucao, status, seguro, valor_total, adicional_atraso) " +
                                "values(?,?,?,?,?,?,?,?,?,?,?,?);"
                );
                ps.setInt(1, obj.getIdCliente());
                ps.setInt(2, obj.getIdCarro());
                ps.setInt(3, obj.getIdFuncionario());
                ps.setDate(4, Date.valueOf(obj.getDataRetirada()));
                ps.setDate(5, Date.valueOf(obj.getDataPrevista()));

                if (obj.getDataDevolucao() != null) {
                    ps.setDate(6, Date.valueOf(obj.getDataDevolucao()));
                } else {
                    ps.setNull(6, Types.DATE);
                }

                ps.setInt(7, obj.getKmRetirada());

                if (obj.getKmDevolucao() > 0) {
                    ps.setInt(8, obj.getKmDevolucao());
                } else {
                    ps.setNull(8, Types.INTEGER);
                }

                ps.setString(9, formatarStatusParaBanco(obj.getStatus()));
                ps.setString(10, formatarEnum(obj.getSeguro()));
                ps.setDouble(11, obj.getValorTotal());
                ps.setInt(12, atrasoInt);
                ps.execute();

                int idSalvo = this.buscarId(obj);
                obj.setIdLocacao(idSalvo);

                if (obj.getCarro() != null) {
                    PreparedStatement psCarro = cn.prepareStatement(
                            "UPDATE Carro SET disponivel = ? where id_carro = ?;"
                    );
                    int dispInt = Boolean.compare(obj.getCarro().getDisp(), false);
                    psCarro.setInt(1, dispInt);
                    psCarro.setInt(2, obj.getIdCarro());
                    psCarro.execute();
                }
            } else {
                ps = cn.prepareStatement(
                        "UPDATE Locacao SET id_cliente = ?, id_carro = ?, id_funcionario = ?, " +
                                "data_retirada = ?, data_prevista = ?, seguro = ?, " +
                                "data_devolucao = ?, km_devolucao = ?, status = ?, " +
                                "valor_total = ?, adicional_atraso = ? " +
                                "where id_locacao = ?;"
                );
                ps.setInt(1, obj.getIdCliente());
                ps.setInt(2, obj.getIdCarro());
                ps.setInt(3, obj.getIdFuncionario());
                ps.setDate(4, Date.valueOf(obj.getDataRetirada()));
                ps.setDate(5, Date.valueOf(obj.getDataPrevista()));
                ps.setString(6, formatarEnum(obj.getSeguro()));

                if (obj.getDataDevolucao() != null) {
                    ps.setDate(7, Date.valueOf(obj.getDataDevolucao()));
                } else {
                    ps.setNull(7, Types.DATE);
                }

                if (obj.getKmDevolucao() > 0) {
                    ps.setInt(8, obj.getKmDevolucao());
                } else {
                    ps.setNull(8, Types.INTEGER);
                }

                ps.setString(9, formatarStatusParaBanco(obj.getStatus()));
                ps.setDouble(10, obj.getValorTotal());
                ps.setInt(11, atrasoInt);
                ps.setInt(12, obj.getIdLocacao());
                ps.execute();

                if (obj.getCarro() != null) {
                    PreparedStatement psCarro = cn.prepareStatement(
                            "UPDATE Carro SET quilometragem = ?, disponivel = ?, cidade_atual = ? " +
                                    "where id_carro = ?;"
                    );
                    int dispInt = Boolean.compare(obj.getCarro().getDisp(), false);
                    psCarro.setInt(1, obj.getCarro().getQuilom());
                    psCarro.setInt(2, dispInt);
                    psCarro.setString(3, obj.getCarro().getCidadeAt());
                    psCarro.setInt(4, obj.getIdCarro());
                    psCarro.execute();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public int buscarId(Locacao obj) {
        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_locacao from Locacao " +
                            "where id_cliente = ? and id_carro = ? and data_retirada = ? " +
                            "ORDER BY id_locacao DESC;"
            );
            ps.setInt(1, obj.getIdCliente());
            ps.setInt(2, obj.getIdCarro());
            ps.setDate(3, Date.valueOf(obj.getDataRetirada()));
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
                    "DELETE FROM Locacao WHERE id_locacao = ?;"
            );
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static LinkedList<Locacao> buscarTodos() {
        LinkedList<Locacao> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT l.id_locacao, l.data_retirada, l.data_prevista, l.data_devolucao, l.km_retirada, " +
                            "l.km_devolucao, l.status, l.seguro, l.valor_total, l.adicional_atraso, " +
                            "cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cn.registro, cn.categoria, cn.data_primeira_habilitacao, cn.data_ultima_renovacao, " +
                            "ca.id_carro, ca.placa, ca.modelo, ca.ano, ca.cor, ca.quilometragem, ca.disponivel, " +
                            "ca.cidade_atual, ca.ultima_manutencao, ca.ultima_revisao, ca.precisa_revisao, ca.tipo, " +
                            "m.id_marca, m.nome, " +
                            "f.id_funcionario, f.nome, f.cpf, f.telefone, f.usuario, f.senha " +
                            "FROM Locacao l " +
                            "INNER JOIN Cliente cl ON l.id_cliente = cl.id_cliente " +
                            "LEFT JOIN CNH cn ON cl.id_cliente = cn.id_cliente " +
                            "INNER JOIN Carro ca ON l.id_carro = ca.id_carro " +
                            "INNER JOIN MARCA m ON ca.id_marca = m.id_marca " +
                            "INNER JOIN Funcionario f ON l.id_funcionario = f.id_funcionario;"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cnh cnh = null;
                if (rs.getString(18) != null) {
                    Date ultRenov = rs.getDate(21);
                    cnh = new Cnh(
                            rs.getString(18),
                            rs.getString(19),
                            rs.getDate(20).toLocalDate().format(fmt),
                            ultRenov != null ? ultRenov.toLocalDate().format(fmt) : null
                    );
                }
                Cliente cliente = new Cliente(
                        rs.getInt(11),
                        rs.getString(12),
                        rs.getString(13),
                        rs.getString(14),
                        rs.getString(15),
                        rs.getString(16),
                        rs.getInt(17),
                        cnh
                );
                Marca marca = new Marca(rs.getInt(34), rs.getString(35));
                String dataManut = rs.getDate(30).toLocalDate().format(fmt);
                String tipo = rs.getString(33);
                Carro carro = null;
                if (tipo.equals("POPULAR")) {
                    carro = new Popular(
                            rs.getInt(22),
                            rs.getString(23),
                            marca,
                            rs.getString(24),
                            rs.getInt(25),
                            rs.getString(26),
                            rs.getInt(27),
                            rs.getBoolean(28),
                            rs.getString(29),
                            dataManut,
                            rs.getInt(31)
                    );
                } else if (tipo.equals("SEDAN")) {
                    carro = new Sedan(
                            rs.getInt(22),
                            rs.getString(23),
                            marca,
                            rs.getString(24),
                            rs.getInt(25),
                            rs.getString(26),
                            rs.getInt(27),
                            rs.getBoolean(28),
                            rs.getString(29),
                            dataManut,
                            rs.getInt(31)
                    );
                } else if (tipo.equals("SUV")) {
                    carro = new Suv(
                            rs.getInt(22),
                            rs.getString(23),
                            marca,
                            rs.getString(24),
                            rs.getInt(25),
                            rs.getString(26),
                            rs.getInt(27),
                            rs.getBoolean(28),
                            rs.getString(29),
                            dataManut,
                            rs.getInt(31)
                    );
                }
                if (carro != null) {
                    carro.setPrecisaRevisao(rs.getBoolean(32));
                }
                Login login = new Login(rs.getInt(40), rs.getInt(41));
                Funcionario func = new Funcionario(
                        rs.getInt(36),
                        login,
                        rs.getString(37),
                        rs.getString(38),
                        rs.getString(39)
                );
                Locacao loc = new Locacao(
                        rs.getInt(1),
                        cliente,
                        carro,
                        func,
                        rs.getDate(2).toLocalDate().format(fmt),
                        rs.getDate(3).toLocalDate().format(fmt),
                        rs.getString(8)
                );
                Date dataDev = rs.getDate(4);
                if (dataDev != null) {
                    loc.setDataDevolucao(dataDev.toLocalDate().format(fmt));
                }
                loc.setKmRetirada(rs.getInt(5));
                loc.setKmDevolucao(rs.getInt(6));
                loc.setStatus(rs.getString(7));
                loc.setValorTotal(rs.getDouble(9));
                loc.setAdAtraso(rs.getBoolean(10));
                retCol.add(loc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
    public static LinkedList buscarPorStatus(String status) {
        LinkedList retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT l.id_locacao, l.data_retirada, l.data_prevista, l.data_devolucao, l.km_retirada, " +
                            "l.km_devolucao, l.status, l.seguro, l.valor_total, l.adicional_atraso, " +
                            "cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cn.registro, cn.categoria, cn.data_primeira_habilitacao, cn.data_ultima_renovacao, " +
                            "ca.id_carro, ca.placa, ca.modelo, ca.ano, ca.cor, ca.quilometragem, ca.disponivel, " +
                            "ca.cidade_atual, ca.ultima_manutencao, ca.ultima_revisao, ca.precisa_revisao, ca.tipo, " +
                            "m.id_marca, m.nome, " +
                            "f.id_funcionario, f.nome, f.cpf, f.telefone, f.usuario, f.senha " +
                            "FROM Locacao l " +
                            "INNER JOIN Cliente cl ON l.id_cliente = cl.id_cliente " +
                            "LEFT JOIN CNH cn ON cl.id_cliente = cn.id_cliente " +
                            "INNER JOIN Carro ca ON l.id_carro = ca.id_carro " +
                            "INNER JOIN MARCA m ON ca.id_marca = m.id_marca " +
                            "INNER JOIN Funcionario f ON l.id_funcionario = f.id_funcionario " +
                            "where l.status like ?;"
            );
            ps.setString(1, "%" + status + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cnh cnh = null;
                if (rs.getString(18) != null) {
                    Date ultRenov = rs.getDate(21);
                    cnh = new Cnh(
                            rs.getString(18),
                            rs.getString(19),
                            rs.getDate(20).toLocalDate().format(fmt),
                            ultRenov != null ? ultRenov.toLocalDate().format(fmt) : null
                    );
                }
                Cliente cliente = new Cliente(
                        rs.getInt(11),
                        rs.getString(12),
                        rs.getString(13),
                        rs.getString(14),
                        rs.getString(15),
                        rs.getString(16),
                        rs.getInt(17),
                        cnh
                );
                Marca marca = new Marca(rs.getInt(34), rs.getString(35));
                String dataManut = rs.getDate(30).toLocalDate().format(fmt);
                String tipo = rs.getString(33);
                Carro carro = null;
                if (tipo.equals("POPULAR")) {
                    carro = new Popular(
                            rs.getInt(22),
                            rs.getString(23),
                            marca,
                            rs.getString(24),
                            rs.getInt(25),
                            rs.getString(26),
                            rs.getInt(27),
                            rs.getBoolean(28),
                            rs.getString(29),
                            dataManut,
                            rs.getInt(31)
                    );
                } else if (tipo.equals("SEDAN")) {
                    carro = new Sedan(
                            rs.getInt(22),
                            rs.getString(23),
                            marca,
                            rs.getString(24),
                            rs.getInt(25),
                            rs.getString(26),
                            rs.getInt(27),
                            rs.getBoolean(28),
                            rs.getString(29),
                            dataManut,
                            rs.getInt(31)
                    );
                } else if (tipo.equals("SUV")) {
                    carro = new Suv(
                            rs.getInt(22),
                            rs.getString(23),
                            marca,
                            rs.getString(24),
                            rs.getInt(25),
                            rs.getString(26),
                            rs.getInt(27),
                            rs.getBoolean(28),
                            rs.getString(29),
                            dataManut,
                            rs.getInt(31)
                    );
                }
                if (carro != null) {
                    carro.setPrecisaRevisao(rs.getBoolean(32));
                }
                Login login = new Login(rs.getInt(40), rs.getInt(41));
                Funcionario func = new Funcionario(
                        rs.getInt(36),
                        login,
                        rs.getString(37),
                        rs.getString(38),
                        rs.getString(39)
                );
                Locacao loc = new Locacao(
                        rs.getInt(1),
                        cliente,
                        carro,
                        func,
                        rs.getDate(2).toLocalDate().format(fmt),
                        rs.getDate(3).toLocalDate().format(fmt),
                        rs.getString(8)
                );
                Date dataDev = rs.getDate(4);
                if (dataDev != null) {
                    loc.setDataDevolucao(dataDev.toLocalDate().format(fmt));
                }
                loc.setKmRetirada(rs.getInt(5));
                loc.setKmDevolucao(rs.getInt(6));
                loc.setStatus(rs.getString(7));
                loc.setValorTotal(rs.getDouble(9));
                loc.setAdAtraso(rs.getBoolean(10));
                retCol.add(loc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
    private String formatarStatusParaBanco(String status) {
        if (status == null) return "EM_VIGOR";

        String s = formatarEnum(status);

        if (s.equals("EMVIGOR") || s.equals("EM_VIGOR")) return "EM_VIGOR";
        if (s.equals("FINALIZADO") || s.equals("FINALIZADA")) return "FINALIZADA";
        if (s.equals("CANCELADO") || s.equals("CANCELADA")) return "CANCELADA";

        return s;
    }
    private String formatarEnum(String valor) {
        if (valor == null) return "";
        String semAcento = java.text.Normalizer.normalize(valor, java.text.Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "");
        return semAcento.trim().toUpperCase().replaceAll("\\s+", "_");
    }
}