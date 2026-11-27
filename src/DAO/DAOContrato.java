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
import clientes.Cliente;
import clientes.Cnh;
import conexaoBD.GestorDeConexao;
import documentos.Contrato;
import funcionarios.Funcionario;
import funcionarios.Login;
import locacoes.Locacao;

public class DAOContrato extends DAO<Contrato> {
    public static Contrato buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Contrato ct = null;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT ct.id_contrato, ct.id_locacao, ct.data_emissao, ct.termos, ct.assinado, " +
                            "l.data_retirada, l.data_prevista, l.data_devolucao, l.km_retirada, " +
                            "l.km_devolucao, l.status, l.seguro, l.valor_total, l.adicional_atraso, " +
                            "cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cn.registro, cn.categoria, cn.data_primeira_habilitacao, cn.data_ultima_renovacao, " +
                            "ca.id_carro, ca.placa, ca.modelo, ca.ano, ca.cor, ca.quilometragem, ca.disponivel, " +
                            "ca.cidade_atual, ca.ultima_manutencao, ca.ultima_revisao, ca.precisa_revisao, ca.tipo, " +
                            "m.id_marca, m.nome, " +
                            "f.id_funcionario, f.nome, f.cpf, f.telefone, f.usuario, f.senha " +
                            "FROM Contrato ct " +
                            "INNER JOIN Locacao l ON ct.id_locacao = l.id_locacao " +
                            "INNER JOIN Cliente cl ON l.id_cliente = cl.id_cliente " +
                            "LEFT JOIN CNH cn ON cl.id_cliente = cn.id_cliente " +
                            "INNER JOIN Carro ca ON l.id_carro = ca.id_carro " +
                            "INNER JOIN MARCA m ON ca.id_marca = m.id_marca " +
                            "INNER JOIN Funcionario f ON l.id_funcionario = f.id_funcionario " +
                            "where ct.id_contrato = ?;"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Cnh cnh = null;
                if (rs.getString(22) != null) {
                    Date ultRenov = rs.getDate(25);
                    cnh = new Cnh(
                            rs.getString(22),
                            rs.getString(23),
                            rs.getDate(24).toLocalDate().format(fmt),
                            ultRenov != null ? ultRenov.toLocalDate().format(fmt) : null
                    );
                }
                Cliente cliente = new Cliente(
                        rs.getInt(15),
                        rs.getString(16),
                        rs.getString(17),
                        rs.getString(18),
                        rs.getString(19),
                        rs.getString(20),
                        rs.getInt(21),
                        cnh
                );

                Marca marca = new Marca(rs.getInt(38), rs.getString(39));
                String dataManut = rs.getDate(34).toLocalDate().format(fmt);
                String tipo = rs.getString(37);
                Carro carro = null;

                if (tipo.equals("POPULAR")) {
                    carro = new Popular(
                            rs.getInt(26),
                            rs.getString(27),
                            marca, rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                } else if (tipo.equals("SEDAN")) {
                    carro = new Sedan(
                            rs.getInt(26),
                            rs.getString(27),
                            marca,
                            rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                } else if (tipo.equals("SUV")) {
                    carro = new Suv(
                            rs.getInt(26),
                            rs.getString(27),
                            marca,
                            rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                }
                if (carro != null) {
                    carro.setPrecisaRevisao(rs.getBoolean(36));
                }

                Login login = new Login(rs.getInt(44), rs.getInt(45));
                Funcionario func = new Funcionario(
                        rs.getInt(40),
                        login,
                        rs.getString(41),
                        rs.getString(42),
                        rs.getString(43)
                );

                Locacao loc = new Locacao(
                        rs.getInt(2), cliente, carro, func,
                        rs.getDate(6).toLocalDate().format(fmt),
                        rs.getDate(7).toLocalDate().format(fmt),
                        rs.getString(12)
                );
                Date dataDev = rs.getDate(8);
                if (dataDev != null) {
                    loc.setDataDevolucao(dataDev.toLocalDate().format(fmt));
                }
                loc.setKmRetirada(rs.getInt(9));
                loc.setKmDevolucao(rs.getInt(10));
                loc.setStatus(rs.getString(11));
                loc.setValorTotal(rs.getDouble(13));
                loc.setAdAtraso(rs.getBoolean(14));

                ct = new Contrato(rs.getInt(1), loc);
                ct.setDataEmissao(rs.getDate(3).toLocalDate());
                ct.setTermos(rs.getString(4));
                ct.setAssinado(rs.getBoolean(5));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ct;
    }

    @Override
    public boolean salvar(Contrato obj) {
        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();
        try {
            PreparedStatement ps;
            boolean ehNovo = (obj.getNumeroContrato() == -1 || obj.getNumeroContrato() == 0);
            int assinadoInt = Boolean.compare(obj.getAssinado(), false);

            if (ehNovo) {
                ps = cn.prepareStatement(
                        "INSERT INTO Contrato(id_locacao, data_emissao, termos, assinado) " +
                                "values(?,?,?,?);"
                );
                ps.setInt(1, obj.getIdLocacao());
                ps.setDate(2, Date.valueOf(obj.getDataEmissao()));
                ps.setString(3, obj.getTermos());
                ps.setInt(4, assinadoInt);
            } else {
                ps = cn.prepareStatement(
                        "UPDATE Contrato SET termos = ?, assinado = ? " +
                                "where id_contrato = ?;"
                );
                ps.setString(1, obj.getTermos());
                ps.setInt(2, assinadoInt);
                ps.setInt(3, obj.getNumeroContrato());
            }
            ps.execute();

            if (ehNovo) {
                int idSalvo = this.buscarId(obj);
                obj.setNumeroContrato(idSalvo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public int buscarId(Contrato obj) {
        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_contrato from Contrato " +
                            "where id_locacao = ? " +
                            "ORDER BY id_contrato DESC;"
            );
            ps.setInt(1, obj.getIdLocacao());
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
                    "DELETE FROM Contrato WHERE id_contrato = ?;"
            );
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static LinkedList<Contrato> buscarTodos() {
        LinkedList<Contrato> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT ct.id_contrato, ct.id_locacao, ct.data_emissao, ct.termos, ct.assinado, " +
                            "l.data_retirada, l.data_prevista, l.data_devolucao, l.km_retirada, " +
                            "l.km_devolucao, l.status, l.seguro, l.valor_total, l.adicional_atraso, " +
                            "cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cn.registro, cn.categoria, cn.data_primeira_habilitacao, cn.data_ultima_renovacao, " +
                            "ca.id_carro, ca.placa, ca.modelo, ca.ano, ca.cor, ca.quilometragem, ca.disponivel, " +
                            "ca.cidade_atual, ca.ultima_manutencao, ca.ultima_revisao, ca.precisa_revisao, ca.tipo, " +
                            "m.id_marca, m.nome, " +
                            "f.id_funcionario, f.nome, f.cpf, f.telefone, f.usuario, f.senha " +
                            "FROM Contrato ct " +
                            "INNER JOIN Locacao l ON ct.id_locacao = l.id_locacao " +
                            "INNER JOIN Cliente cl ON l.id_cliente = cl.id_cliente " +
                            "LEFT JOIN CNH cn ON cl.id_cliente = cn.id_cliente " +
                            "INNER JOIN Carro ca ON l.id_carro = ca.id_carro " +
                            "INNER JOIN MARCA m ON ca.id_marca = m.id_marca " +
                            "INNER JOIN Funcionario f ON l.id_funcionario = f.id_funcionario;"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cnh cnh = null;
                if (rs.getString(22) != null) {
                    Date ultRenov = rs.getDate(25);
                    cnh = new Cnh(
                            rs.getString(22),
                            rs.getString(23),
                            rs.getDate(24).toLocalDate().format(fmt),
                            ultRenov != null ? ultRenov.toLocalDate().format(fmt) : null
                    );
                }
                Cliente cliente = new Cliente(
                        rs.getInt(15),
                        rs.getString(16),
                        rs.getString(17),
                        rs.getString(18),
                        rs.getString(19),
                        rs.getString(20),
                        rs.getInt(21),
                        cnh
                );

                Marca marca = new Marca(rs.getInt(38), rs.getString(39));
                String dataManut = rs.getDate(34).toLocalDate().format(fmt);
                String tipo = rs.getString(37);
                Carro carro = null;

                if (tipo.equals("POPULAR")) {
                    carro = new Popular(
                            rs.getInt(26),
                            rs.getString(27),
                            marca,
                            rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                } else if (tipo.equals("SEDAN")) {
                    carro = new Sedan(
                            rs.getInt(26),
                            rs.getString(27),
                            marca,
                            rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                } else if (tipo.equals("SUV")) {
                    carro = new Suv(
                            rs.getInt(26),
                            rs.getString(27),
                            marca,
                            rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                }
                if (carro != null) {
                    carro.setPrecisaRevisao(rs.getBoolean(36));
                }

                Login login = new Login(rs.getInt(44), rs.getInt(45));
                Funcionario func = new Funcionario(
                        rs.getInt(40),
                        login,
                        rs.getString(41),
                        rs.getString(42),
                        rs.getString(43)
                );

                Locacao loc = new Locacao(
                        rs.getInt(2),
                        cliente,
                        carro,
                        func,
                        rs.getDate(6).toLocalDate().format(fmt),
                        rs.getDate(7).toLocalDate().format(fmt),
                        rs.getString(12)
                );
                Date dataDev = rs.getDate(8);
                if (dataDev != null) {
                    loc.setDataDevolucao(dataDev.toLocalDate().format(fmt));
                }
                loc.setKmRetirada(rs.getInt(9));
                loc.setKmDevolucao(rs.getInt(10));
                loc.setStatus(rs.getString(11));
                loc.setValorTotal(rs.getDouble(13));
                loc.setAdAtraso(rs.getBoolean(14));
                Contrato contrato = new Contrato(rs.getInt(1), loc);
                contrato.setDataEmissao(rs.getDate(3).toLocalDate());
                contrato.setTermos(rs.getString(4));
                contrato.setAssinado(rs.getBoolean(5));
                retCol.add(contrato);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
    public static LinkedList buscarPorCliente(String nomeCliente) {
        LinkedList retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT ct.id_contrato, ct.id_locacao, ct.data_emissao, ct.termos, ct.assinado, " +
                            "l.data_retirada, l.data_prevista, l.data_devolucao, l.km_retirada, " +
                            "l.km_devolucao, l.status, l.seguro, l.valor_total, l.adicional_atraso, " +
                            "cl.id_cliente, cl.nome, cl.cpf, cl.telefone, cl.email, cl.endereco, cl.idade, " +
                            "cn.registro, cn.categoria, cn.data_primeira_habilitacao, cn.data_ultima_renovacao, " +
                            "ca.id_carro, ca.placa, ca.modelo, ca.ano, ca.cor, ca.quilometragem, ca.disponivel, " +
                            "ca.cidade_atual, ca.ultima_manutencao, ca.ultima_revisao, ca.precisa_revisao, ca.tipo, " +
                            "m.id_marca, m.nome, " +
                            "f.id_funcionario, f.nome, f.cpf, f.telefone, f.usuario, f.senha " +
                            "FROM Contrato ct " +
                            "INNER JOIN Locacao l ON ct.id_locacao = l.id_locacao " +
                            "INNER JOIN Cliente cl ON l.id_cliente = cl.id_cliente " +
                            "LEFT JOIN CNH cn ON cl.id_cliente = cn.id_cliente " +
                            "INNER JOIN Carro ca ON l.id_carro = ca.id_carro " +
                            "INNER JOIN MARCA m ON ca.id_marca = m.id_marca " +
                            "INNER JOIN Funcionario f ON l.id_funcionario = f.id_funcionario " +
                            "where cl.nome like ?;"
            );
            ps.setString(1, "%" + nomeCliente + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cnh cnh = null;
                if (rs.getString(22) != null) {
                    Date ultRenov = rs.getDate(25);
                    cnh = new Cnh(
                            rs.getString(22),
                            rs.getString(23),
                            rs.getDate(24).toLocalDate().format(fmt),
                            ultRenov != null ? ultRenov.toLocalDate().format(fmt) : null
                    );
                }
                Cliente cliente = new Cliente(
                        rs.getInt(15),
                        rs.getString(16),
                        rs.getString(17),
                        rs.getString(18),
                        rs.getString(19),
                        rs.getString(20),
                        rs.getInt(21),
                        cnh
                );
                Marca marca = new Marca(rs.getInt(38), rs.getString(39));
                String dataManut = rs.getDate(34).toLocalDate().format(fmt);
                String tipo = rs.getString(37);
                Carro carro = null;
                if (tipo.equals("POPULAR")) {
                    carro = new Popular(
                            rs.getInt(26),
                            rs.getString(27),
                            marca,
                            rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                } else if (tipo.equals("SEDAN")) {
                    carro = new Sedan(
                            rs.getInt(26),
                            rs.getString(27),
                            marca,
                            rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                } else if (tipo.equals("SUV")) {
                    carro = new Suv(
                            rs.getInt(26),
                            rs.getString(27),
                            marca,
                            rs.getString(28),
                            rs.getInt(29),
                            rs.getString(30),
                            rs.getInt(31),
                            rs.getBoolean(32),
                            rs.getString(33),
                            dataManut,
                            rs.getInt(35)
                    );
                }
                if (carro != null) {
                    carro.setPrecisaRevisao(rs.getBoolean(36));
                }
                Login login = new Login(rs.getInt(44), rs.getInt(45));
                Funcionario func = new Funcionario(
                        rs.getInt(40),
                        login,
                        rs.getString(41),
                        rs.getString(42),
                        rs.getString(43)
                );
                Locacao loc = new Locacao(
                        rs.getInt(2),
                        cliente,
                        carro,
                        func,
                        rs.getDate(6).toLocalDate().format(fmt),
                        rs.getDate(7).toLocalDate().format(fmt),
                        rs.getString(12)
                );
                Date dataDev = rs.getDate(8);
                if (dataDev != null) {
                    loc.setDataDevolucao(dataDev.toLocalDate().format(fmt));
                }
                loc.setKmRetirada(rs.getInt(9));
                loc.setKmDevolucao(rs.getInt(10));
                loc.setStatus(rs.getString(11));
                loc.setValorTotal(rs.getDouble(13));
                loc.setAdAtraso(rs.getBoolean(14));
                Contrato contrato = new Contrato(rs.getInt(1), loc);
                contrato.setDataEmissao(rs.getDate(3).toLocalDate());
                contrato.setTermos(rs.getString(4));
                contrato.setAssinado(rs.getBoolean(5));
                retCol.add(contrato);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
}