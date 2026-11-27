// cria um CardLayout, para navegar entre as telas, sem abrir novas
package ui;

import javax.swing.*;

import DAO.*;
import carros.Carro;
import clientes.Cliente;
import documentos.Contrato;
import exportacao.GerarPdf;
import funcionarios.Funcionario;
import locacoes.Locacao;
import net.miginfocom.swing.MigLayout;
import ui.tableModels.LocacaoTableModel;

import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.LinkedList;

public class TelaLocacao extends JInternalFrame{
    private Locacao locacaoEmEdicao = null;
    private JPanel telaPainel;
    private JLabel labelLocacao;
    private JButton botaoCad;
    private JButton botaoLista;
    private CardLayout cardLayout;
    private JPanel painelContainer;
    private JTextField busca;
    private LocacaoTableModel listaLocacao;
    private JTable table;
    private JComboBox<Cliente> cliente;
    private JComboBox<Carro> carro;
    private JFormattedTextField dtRet;
    private JFormattedTextField dtDev;
    private JComboBox<String> seguro;
    private JTextField funcionario;
    private JTextField txtKmRetirada;
    private JTextField txtDias;
    private JTextField txtValorSeguro;
    private JTextField txtTaxaJovem;
    private JTextField txtValorTotal;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    TelaLocacao frame = new TelaLocacao();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public TelaLocacao() throws ParseException {
        // titulo e outros atributos
        super("Gestão de Locações", true, true, true, true);
        setSize(450, 300);

        // configurando o cardLayout no painel principal do JInternalFrame
        cardLayout = new CardLayout();
        painelContainer= new JPanel(cardLayout);

        // cria as 3 telas que terao nessa parte
        painelContainer.add(criarPainelMenu(), "MENU");
        painelContainer.add(criarPainelCadastro(), "CADASTRO");
        painelContainer.add(criarPainelDevolucao(), "DEVOLUCAO");
        painelContainer.add(criarPainelLista(), "LISTA");


        add(painelContainer);

        // garantindo que a primeira a ser mostrada seja o Menu
        cardLayout.show(painelContainer, "MENU");
    }

    public JPanel criarPainelMenu(){
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 450, 500);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(253, 135, 194, 255));
        getContentPane().add(telaPainel);

        labelLocacao = new JLabel("Locação");
        labelLocacao.setForeground(Color.white);
        telaPainel.add(labelLocacao);
        telaPainel.add(Box.createVerticalStrut(30));
        botaoCad = new JButton("Cadastro");
        telaPainel.add(botaoCad);
        telaPainel.add(Box.createVerticalStrut(30));
        JButton botaoDev = new JButton("Devolução");
        telaPainel.add(botaoDev);
        telaPainel.add(Box.createVerticalStrut(20));
        botaoLista = new JButton("Lista de Locações");
        telaPainel.add(botaoLista);

        Dimension tamanho = new Dimension(180, 40);

        telaPainel.setLayout(new BoxLayout(telaPainel, BoxLayout.Y_AXIS));
        labelLocacao.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelLocacao.setFont(new Font("Sans-Serif", Font.BOLD, 24));

        botaoCad.setMaximumSize(tamanho);
        botaoDev.setMaximumSize(tamanho);
        botaoLista.setMaximumSize(tamanho);
        botaoCad.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoDev.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoLista.setAlignmentX(Component.CENTER_ALIGNMENT);

        botaoCad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(painelContainer, "CADASTRO");
            }
        });
        botaoDev.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(painelContainer, "DEVOLUCAO");
            }
        });
        botaoLista.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(painelContainer, "LISTA");
            }
        });

        return telaPainel;
    }

    public JPanel criarPainelCadastro() throws ParseException {
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 550, 560);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(253, 135, 194, 255));
        getContentPane().add(telaPainel);

        telaPainel.setLayout(new MigLayout("insets 15", "[grow]", "[]15[]15[]15[]"));

        JButton voltar = new JButton("Voltar");
        voltar.addActionListener(e -> {
            cardLayout.show(painelContainer, "MENU");
        });
        telaPainel.add(voltar, "alignx left, wrap");

        // mascaras para entradas
        MaskFormatter maskData = new MaskFormatter("##/##/####");

        // painel dos dados
        JPanel panelCad = new JPanel(new MigLayout("wrap 4, insets 15, gapy 12", "[right][grow, fill]20[right][grow, fill]"));
        panelCad.setBorder(BorderFactory.createTitledBorder("Dados Locação"));

        JButton btnCalcular = new JButton("Calcular Simulação");

        JLabel clienteL = new JLabel("Cliente:");
        LinkedList<Cliente> listaClientes = DAOCliente.buscarTodos();
        cliente = new JComboBox<>(listaClientes.toArray(new Cliente[0]));
        JLabel carroL = new JLabel("Carro:");
        LinkedList<Carro> listaCarros = DAOCarro.buscarTodos();
        carro = new JComboBox<>(listaCarros.toArray(new Carro[0]));
        JLabel dtRetL = new JLabel("Data de Retirada:");
        dtRet = new JFormattedTextField(maskData);
        dtRet.setColumns(8);
        JLabel dtDevL = new JLabel("Data de Devolução:");
        dtDev = new JFormattedTextField(maskData);
        dtDev.setColumns(8);
        JLabel seguroL = new JLabel("Seguro:");
        String[] listaSeguro = {"BASICO", "INTERMEDIARIO", "PREMIUM"};
        seguro = new JComboBox<>(listaSeguro);

        cliente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cliente c) {
                    setText(c.getNome());
                }
                return this;
            }
        });

        carro.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Carro c) {
                    setText(c.getModelo() + " - " + c.getPlaca());
                }
                return this;
            }
        });

        panelCad.add(clienteL);
        panelCad.add(cliente);
        panelCad.add(carroL);
        panelCad.add(carro);
        panelCad.add(dtRetL);
        panelCad.add(dtRet);
        panelCad.add(dtDevL);
        panelCad.add(dtDev);
        panelCad.add(seguroL);
        panelCad.add(seguro);
        panelCad.add(btnCalcular, "span 2, alignx right");

        telaPainel.add(panelCad, "growx, wrap");

        // painel informativo
        JPanel panelInf = new JPanel(new MigLayout("wrap 4, insets 15, gapy 10", "[right][grow, fill]20[right][grow, fill]"));
        panelInf.setBorder(BorderFactory.createTitledBorder("Resultado da Locação"));

        JLabel funcionarioL = new JLabel("Funcionario:");
        funcionario = new JTextField();

        txtKmRetirada = new JTextField();
        txtKmRetirada.setEditable(false);

        txtDias = new JTextField("0");
        txtDias.setEditable(false);

        txtValorSeguro = new JTextField("R$ 0,00");
        txtValorSeguro.setEditable(false);

        txtTaxaJovem = new JTextField("R$ 0,00");
        txtTaxaJovem.setEditable(false);

        txtValorTotal = new JTextField("R$ 0,00");
        txtValorTotal.setEditable(false);
        txtValorTotal.setFont(txtValorTotal.getFont().deriveFont(Font.BOLD));

        panelInf.add(funcionarioL);
        panelInf.add(funcionario);
        panelInf.add(new JLabel("KM Retirada:"));
        panelInf.add(txtKmRetirada);

        panelInf.add(new JLabel("Qtd. Diárias:"));
        panelInf.add(txtDias);
        panelInf.add(new JLabel("Valor Seguro:"));
        panelInf.add(txtValorSeguro);

        panelInf.add(new JLabel("Taxa Jovem Cond.:"));
        panelInf.add(txtTaxaJovem);
        panelInf.add(new JLabel("Total Previsto:"));
        panelInf.add(txtValorTotal);

        telaPainel.add(panelInf, "growx, wrap");

        Runnable atualizarKm = () -> {
            Carro selecionado = (Carro) carro.getSelectedItem();
            if (selecionado != null) {
                txtKmRetirada.setText(selecionado.getQuilom() + " km");
            } else {
                txtKmRetirada.setText("");
            }
        };
        atualizarKm.run();
        carro.addActionListener(e -> atualizarKm.run());

        Runnable simularValores = () -> {
            try {
                Cliente cli = (Cliente) cliente.getSelectedItem();
                Carro car = (Carro) carro.getSelectedItem();
                String seg = (String) seguro.getSelectedItem();

                if (cli == null || car == null) return;

                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate dataRet = LocalDate.parse(dtRet.getText(), fmt);
                LocalDate dataPrev = LocalDate.parse(dtDev.getText(), fmt);

                int dias = (int) ChronoUnit.DAYS.between(dataRet, dataPrev);
                if (dias <= 0) {
                    JOptionPane.showMessageDialog(this, "A data de devolução deve ser posterior à data de retirada.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                double valorDiarias = car.calcularDiaria(dias);
                double valorSeg = car.calcularSeguro(seg);
                double taxaJovem = 0.0;

                if (cli.getIdade() <= 25 || (cli.getCnh() != null && cli.getCnh().tempoDeHabilitacao() < 2)) {
                    taxaJovem = 95.00;
                }

                double total = valorDiarias + valorSeg + taxaJovem;

                txtDias.setText(dias + " dia(s)");
                txtValorSeguro.setText(String.format("R$ %.2f", valorSeg));
                txtTaxaJovem.setText(String.format("R$ %.2f", taxaJovem));
                txtValorTotal.setText(String.format("R$ %.2f", total));

            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Preencha as datas corretamente (dd/MM/yyyy).", "Data Inválida", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao calcular: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        };

        btnCalcular.addActionListener(e -> simularValores.run());

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(e -> {
            try {
                Cliente cli = (Cliente) cliente.getSelectedItem();
                Carro car = (Carro) carro.getSelectedItem();
                String seg = (String) seguro.getSelectedItem();
                Funcionario func = DAOFuncionario.buscarNome(funcionario.getText());

                if (cli == null || car == null) {
                    JOptionPane.showMessageDialog(this, "Selecione um cliente e um carro disponível.");
                    return;
                }

                if (func == null) {
                    JOptionPane.showMessageDialog(this, "Funcionário não encontrado no banco de dados.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int idParaSalvar = (locacaoEmEdicao != null) ? locacaoEmEdicao.getIdLocacao() : 0;
                Locacao locacao = new Locacao(idParaSalvar, cli, car, func, dtRet.getText(), dtDev.getText(), seg);

                if (locacaoEmEdicao == null) {
                    locacao.aceiteLocacao();
                } else {
                    locacao.setKmRetirada(locacaoEmEdicao.getKmRetirada());
                    locacao.setStatus(locacaoEmEdicao.getStatus());
                    locacao.calcularValorTotal();
                }

                DAOLocacao daoLoc = new DAOLocacao();
                if (daoLoc.salvar(locacao)) {
                    if (locacaoEmEdicao == null) {
                        Contrato contrato = new Contrato(0, locacao);
                        contrato.marcarComoAssinado();
                        contrato.setTermos();

                        DAOContrato daoCont = new DAOContrato();
                        daoCont.salvar(contrato);

                        new GerarPdf().gerar(contrato);

                        JOptionPane.showMessageDialog(this,
                                "Locação registrada com sucesso!\nContrato Nº: " + contrato.getNumeroContrato()
                                        + "\nTotal Previsto: R$ " + String.format("%.2f", locacao.getValorTotal()));
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Locação atualizada com sucesso!\nNovo Total Previsto: R$ " + String.format("%.2f", locacao.getValorTotal()));
                    }

                    limparCampos();
                    atualizarLista();
                    cardLayout.show(painelContainer, "MENU");
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao salvar locação no banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Não foi possível realizar a locação:\n" + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        });
        telaPainel.add(btnSalvar, "alignx right");

        return telaPainel;
    }
    public void abrirEdicao(Locacao loc) {
        this.locacaoEmEdicao = loc;

        for (int i = 0; i < cliente.getItemCount(); i++) {
            if (cliente.getItemAt(i).getIdCliente() == loc.getIdCliente()) {
                cliente.setSelectedIndex(i);
                break;
            }
        }

        boolean carroEncontrado = false;
        for (int i = 0; i < carro.getItemCount(); i++) {
            if (carro.getItemAt(i).getIdCarro() == loc.getIdCarro()) {
                carro.setSelectedIndex(i);
                carroEncontrado = true;
                break;
            }
        }
        if (!carroEncontrado && loc.getCarro() != null) {
            carro.addItem(loc.getCarro());
            carro.setSelectedItem(loc.getCarro());
        }

        dtRet.setText(loc.getStringDataRetirada());
        dtDev.setText(loc.getStringDataPrevista());
        seguro.setSelectedItem(loc.getSeguro().toUpperCase());

        if (loc.getFuncionario() != null) {
            funcionario.setText(loc.getFuncionario().getNome());
        }

        txtKmRetirada.setText(loc.getKmRetirada() + " km");
        txtValorTotal.setText(String.format("R$ %.2f", loc.getValorTotal()));

        cardLayout.show(painelContainer, "CADASTRO");
    }

    private void limparCampos() {
        this.locacaoEmEdicao = null;
        if (cliente.getItemCount() > 0) cliente.setSelectedIndex(0);
        if (carro.getItemCount() > 0) carro.setSelectedIndex(0);
        dtRet.setValue(null);
        dtDev.setValue(null);
        if (seguro.getItemCount() > 0) seguro.setSelectedIndex(0);
        funcionario.setText("");
        txtDias.setText("0");
        txtValorSeguro.setText("R$ 0,00");
        txtTaxaJovem.setText("R$ 0,00");
        txtValorTotal.setText("R$ 0,00");
    }
    public JPanel criarPainelDevolucao() throws ParseException {
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 620, 580);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(253, 135, 194, 255));
        telaPainel.setLayout(new MigLayout("insets 15", "[grow]", "[]15[]15[]15[]"));

        JButton voltar = new JButton("Voltar");
        voltar.addActionListener(e -> {
            cardLayout.show(painelContainer, "MENU");
        });
        telaPainel.add(voltar, "alignx left, wrap");

        MaskFormatter maskData = new MaskFormatter("##/##/####");

        JPanel panelSel = new JPanel(new MigLayout("wrap 4, insets 15, gapy 10", "[right][grow, fill]20[right][grow, fill]"));
        panelSel.setBorder(BorderFactory.createTitledBorder("Locação em Vigor"));

        LinkedList<Locacao> todasLocacoes = DAOLocacao.buscarTodos();
        Locacao[] locacoesEmVigor = todasLocacoes.stream()
                .filter(l -> l.getStatus() != null && (l.getStatus().equalsIgnoreCase("EM_VIGOR") || l.getStatus().equalsIgnoreCase("Em Vigor")))
                .toArray(Locacao[]::new);

        JComboBox<Locacao> comboLocacao = new JComboBox<>(locacoesEmVigor);
        comboLocacao.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Locacao l) {
                    setText("#" + l.getIdLocacao() + " - " + l.getCliente().getNome() + " | " + l.getCarro().getModelo() + " (" + l.getCarro().getPlaca() + ")");
                }
                return this;
            }
        });

        JTextField txtCliente = new JTextField();
        txtCliente.setEditable(false);

        JTextField txtCarro = new JTextField();
        txtCarro.setEditable(false);

        JTextField txtDataPrevista = new JTextField();
        txtDataPrevista.setEditable(false);

        JTextField txtKmRetirada = new JTextField();
        txtKmRetirada.setEditable(false);

        JTextField txtValorInicial = new JTextField();
        txtValorInicial.setEditable(false);

        panelSel.add(new JLabel("Locação:"));
        panelSel.add(comboLocacao, "span 3, growx");

        panelSel.add(new JLabel("Cliente:"));
        panelSel.add(txtCliente);
        panelSel.add(new JLabel("Carro:"));
        panelSel.add(txtCarro);

        panelSel.add(new JLabel("Data Prevista:"));
        panelSel.add(txtDataPrevista);
        panelSel.add(new JLabel("KM Retirada:"));
        panelSel.add(txtKmRetirada);

        panelSel.add(new JLabel("Valor Inicial:"));
        panelSel.add(txtValorInicial);

        telaPainel.add(panelSel, "growx, wrap");

        JPanel panelDev = new JPanel(new MigLayout("wrap 4, insets 15, gapy 12", "[right][grow, fill]20[right][grow, fill]"));
        panelDev.setBorder(BorderFactory.createTitledBorder("Dados da Devolução"));

        JTextField txtKmDevolucao = new JTextField();

        JFormattedTextField dtDevolucao = new JFormattedTextField(maskData);
        dtDevolucao.setColumns(8);
        dtDevolucao.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        JTextField txtCidadeEntrega = new JTextField();

        JCheckBox chkAbasteceu = new JCheckBox("Veículo devolvido abastecido", true);

        JTextField txtValorFinal = new JTextField("R$ 0,00");
        txtValorFinal.setEditable(false);
        txtValorFinal.setFont(txtValorFinal.getFont().deriveFont(Font.BOLD));

        JButton btnCalcular = new JButton("Calcular Devolução");

        panelDev.add(new JLabel("KM Devolução:"));
        panelDev.add(txtKmDevolucao);
        panelDev.add(new JLabel("Data Devolução:"));
        panelDev.add(dtDevolucao);

        panelDev.add(new JLabel("Cidade Entrega:"));
        panelDev.add(txtCidadeEntrega);
        panelDev.add(chkAbasteceu, "span 2");

        panelDev.add(new JLabel("Valor Final:"));
        panelDev.add(txtValorFinal);
        panelDev.add(btnCalcular, "span 2, alignx right");

        telaPainel.add(panelDev, "growx, wrap");

        Runnable preencherDadosLocacao = () -> {
            Locacao sel = (Locacao) comboLocacao.getSelectedItem();
            if (sel != null) {
                txtCliente.setText(sel.getCliente().getNome());
                txtCarro.setText(sel.getCarro().getModelo() + " - " + sel.getCarro().getPlaca());
                txtDataPrevista.setText(sel.getStringDataPrevista());
                txtKmRetirada.setText(sel.getKmRetirada() + " km");
                txtValorInicial.setText(String.format("R$ %.2f", sel.getValorTotal()));
                txtCidadeEntrega.setText(sel.getCarro().getCidadeAt());
                txtValorFinal.setText(String.format("R$ %.2f", sel.getValorTotal()));
            } else {
                txtCliente.setText("");
                txtCarro.setText("");
                txtDataPrevista.setText("");
                txtKmRetirada.setText("");
                txtValorInicial.setText("");
                txtCidadeEntrega.setText("");
                txtValorFinal.setText("R$ 0,00");
            }
        };
        preencherDadosLocacao.run();
        comboLocacao.addActionListener(e -> preencherDadosLocacao.run());

        btnCalcular.addActionListener(e -> {
            try {
                Locacao sel = (Locacao) comboLocacao.getSelectedItem();
                if (sel == null) return;

                double totalSimulado = sel.simularValorFinal(
                        dtDevolucao.getText(),
                        chkAbasteceu.isSelected(),
                        txtCidadeEntrega.getText()
                );

                txtValorFinal.setText(String.format("R$ %.2f", totalSimulado));
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Data de devolução inválida (use dd/MM/yyyy).", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton btnFinalizar = new JButton("Finalizar Locação");
        btnFinalizar.addActionListener(e -> {
            try {
                Locacao sel = (Locacao) comboLocacao.getSelectedItem();
                if (sel == null) {
                    JOptionPane.showMessageDialog(this, "Não há locação selecionada.");
                    return;
                }

                int kmDev = Integer.parseInt(txtKmDevolucao.getText().trim());
                if (kmDev < sel.getKmRetirada()) {
                    JOptionPane.showMessageDialog(this, "O KM de devolução não pode ser menor que o KM de retirada (" + sel.getKmRetirada() + " km).", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String dataDevStr = dtDevolucao.getText();
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate dataDev = LocalDate.parse(dataDevStr, fmt);
                boolean atraso = dataDev.isAfter(sel.getDataPrevista());
                boolean abasteceu = chkAbasteceu.isSelected();
                String cidadeEntrega = txtCidadeEntrega.getText().trim();

                if (cidadeEntrega.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Informe a cidade de entrega.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                sel.finalizarLocacao(kmDev, atraso, dataDevStr, abasteceu, cidadeEntrega);
                sel.getCarro().setCidadeAt(cidadeEntrega);

                DAOLocacao daoLoc = new DAOLocacao();
                if (daoLoc.salvar(sel)) {
                    DAOContrato daoCont = new DAOContrato();
                    Contrato contratoVinculado = null;

                    for (Contrato c : daoCont.buscarTodos()) {
                        if (c.getIdLocacao() == sel.getIdLocacao()) {
                            contratoVinculado = c;
                            break;
                        }
                    }

                    if (contratoVinculado == null) {
                        contratoVinculado = new Contrato(0, sel);
                        contratoVinculado.marcarComoAssinado();
                        contratoVinculado.setTermos();
                        daoCont.salvar(contratoVinculado);
                    }

                    String resumo = """
                            RESUMO DE ENCERRAMENTO DA LOCAÇÃO
                            ----------------------------------------
                            Contrato Nº: %d
                            Locação Nº: %d
                            Cliente: %s
                            Veículo: %s (%s)
                            Data Retirada: %s | Devolução: %s
                            KM Inicial: %d km | KM Final: %d km
                            Valor Final Pago: R$ %.2f
                            """.formatted(
                            contratoVinculado.getNumeroContrato(),
                            sel.getIdLocacao(),
                            sel.getCliente().getNome(),
                            sel.getCarro().getModelo(),
                            sel.getCarro().getPlaca(),
                            sel.getStringDataRetirada(),
                            sel.getStringDataDevolucao(),
                            sel.getKmRetirada(),
                            sel.getKmDevolucao(),
                            sel.getValorTotal()
                    );

                    JTextArea areaResumo = new JTextArea(resumo);
                    areaResumo.setEditable(false);
                    areaResumo.setFont(new Font("Monospaced", Font.PLAIN, 12));
                    JOptionPane.showMessageDialog(this, new JScrollPane(areaResumo), "Resumo do Contrato e Encerramento", JOptionPane.INFORMATION_MESSAGE);

                    new GerarPdf().gerar(contratoVinculado);
                    JOptionPane.showMessageDialog(this, "Relatório/Contrato de encerramento emitido em PDF com sucesso!");

                    cardLayout.show(painelContainer, "MENU");
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao atualizar devolução no banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Informe uma quilometragem válida.", "Valor Inválido", JOptionPane.WARNING_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Data de devolução inválida (use dd/MM/yyyy).", "Data Inválida", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao finalizar locação: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        telaPainel.add(btnFinalizar, "alignx right");

        return telaPainel;
    }

    public JPanel criarPainelLista() {
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 620, 440);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(253, 135, 194, 255));
        telaPainel.setLayout(new MigLayout("", "[grow]", "[][][grow][]"));

        JButton voltar = new JButton("Voltar");
        voltar.addActionListener(e -> {
            cardLayout.show(painelContainer, "MENU");
        });
        telaPainel.add(voltar, "cell 0 0, alignx left");

        busca = new JTextField();
        busca.setColumns(10);
        telaPainel.add(busca, "flowx, cell 0 1, growx");

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> atualizarLista());
        telaPainel.add(btnBuscar, "cell 0 1");

        JScrollPane scrollPane = new JScrollPane();
        telaPainel.add(scrollPane, "cell 0 2, grow");

        table = new JTable();
        scrollPane.setViewportView(table);
        atualizarLista();

        JButton btnEditar = new JButton("Editar");
        btnEditar.addActionListener(e -> {
            int linha = table.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma locação na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idLocacao = (int) table.getValueAt(linha, 0);
            Locacao selecionada = DAOLocacao.buscarPorID(idLocacao);

            if (selecionada != null) {
                abrirEdicao(selecionada);
            }
        });

        JButton btnCancelar = new JButton("Cancelar Locação");
        btnCancelar.addActionListener(e -> {
            int linha = table.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma locação na tabela para cancelar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idLocacao = (int) table.getValueAt(linha, 0);
            Locacao selecionada = DAOLocacao.buscarPorID(idLocacao);

            if (selecionada != null) {
                if (!selecionada.getStatus().equalsIgnoreCase("EM_VIGOR") && !selecionada.getStatus().equalsIgnoreCase("Em Vigor")) {
                    JOptionPane.showMessageDialog(this, "Apenas locações em vigor podem ser canceladas.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirmacao = JOptionPane.showConfirmDialog(this, "Deseja realmente cancelar esta locação e liberar o veículo?", "Confirmar Cancelamento", JOptionPane.YES_NO_OPTION);
                if (confirmacao == JOptionPane.YES_OPTION) {
                    selecionada.cancelarLocacao();
                    DAOLocacao dao = new DAOLocacao();
                    if (dao.salvar(selecionada)) {
                        JOptionPane.showMessageDialog(this, "Locação cancelada e veículo liberado!");
                        atualizarLista();
                    } else {
                        JOptionPane.showMessageDialog(this, "Erro ao cancelar locação.", "Erro", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(e -> {
            int linha = table.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma locação na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idLocacao = (int) table.getValueAt(linha, 0);
            int confirmacao = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir o registro desta locação?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);

            if (confirmacao == JOptionPane.YES_OPTION) {
                DAOLocacao dao = new DAOLocacao();
                if (dao.excluir(idLocacao)) {
                    JOptionPane.showMessageDialog(this, "Locação excluída com sucesso!");
                    atualizarLista();
                } else {
                    JOptionPane.showMessageDialog(this, "Não foi possível excluir a locação.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        telaPainel.add(btnEditar, "flowx, cell 0 3, alignx right");
        telaPainel.add(btnCancelar, "cell 0 3");
        telaPainel.add(btnExcluir, "cell 0 3");

        return telaPainel;
    }

    public void atualizarLista(){
        LinkedList<Locacao> ls = new LinkedList<>();;
        String textoBusca = busca.getText().trim();

        if(busca.getText().isBlank()){
            ls = (LinkedList<Locacao>) DAOLocacao.buscarTodos();
        }
        else {
            ls = DAOLocacao.buscarPorStatus(textoBusca);
        }
        this.listaLocacao = new LocacaoTableModel(ls);
        table.setModel(listaLocacao);
    }
}
