// cria um CardLayout, para navegar entre as telas, sem abrir novas
package ui;

import DAO.DAOCarro;
import DAO.DAOMarca;
import carros.*;
import ui.tableModels.CarroTableModel;

import javax.swing.*;
import java.awt.*;

import net.miginfocom.swing.MigLayout;
import javax.swing.text.MaskFormatter;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.time.format.DateTimeParseException;
import java.util.LinkedList;

public class TelaCarro extends JInternalFrame{

    private Carro carroEmEdicao = null;
    private JComboBox<String> categorias;
    private JComboBox<Marca> marcas;
    private JTextField modelo;
    private JTextField placa;
    private JTextField ano;
    private JTextField cor;
    private JTextField km;
    private JTextField cidadAt;
    private JFormattedTextField ultManut;
    private JTextField kmUltRev;
    private JPanel telaPainel;
    private JLabel labelCarro;
    private JButton botaoCad;
    private JButton botaoLista;
    private CardLayout cardLayout;
    private JPanel painelContainer;
    private JTextField busca;
    private CarroTableModel listaCarro;
    private JTable table;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    TelaCarro frame = new TelaCarro();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public TelaCarro() throws ParseException {
        // titulo e outros atributos
        super("Gestão de Carros", true, true, true, true);
        setSize(450, 300);

        // configurando o cardLayout no painel principal do JInternalFrame
        cardLayout = new CardLayout();
        painelContainer= new JPanel(cardLayout);

        // cria as 3 telas que terao nessa parte
        painelContainer.add(criarPainelMenu(), "MENU");
        painelContainer.add(criarPainelCadastro(), "CADASTRO");
        painelContainer.add(criarPainelLista(), "LISTA");

        add(painelContainer);

        // garantindo que a primeira a ser mostrada seja o Menu
        cardLayout.show(painelContainer, "MENU");
    }

    public JPanel criarPainelMenu(){
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 450, 300);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(248, 80, 82, 245));
        getContentPane().add(telaPainel);

        labelCarro = new JLabel("Carro");
        labelCarro.setForeground(Color.white);
        telaPainel.add(labelCarro);
        telaPainel.add(Box.createVerticalStrut(30));
        botaoCad = new JButton("Cadastro");
        telaPainel.add(botaoCad);
        telaPainel.add(Box.createVerticalStrut(20));
        botaoLista = new JButton("Lista de Carros");
        telaPainel.add(botaoLista);

        Dimension tamanho = new Dimension(180, 40);

        telaPainel.setLayout(new BoxLayout(telaPainel, BoxLayout.Y_AXIS));
        labelCarro.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelCarro.setFont(new Font("Sans-Serif", Font.BOLD, 24));

        botaoCad.setMaximumSize(tamanho);
        botaoLista.setMaximumSize(tamanho);
        botaoCad.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoLista.setAlignmentX(Component.CENTER_ALIGNMENT);

        botaoCad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(painelContainer, "CADASTRO");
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
        setBounds(100, 100, 620, 420);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(248, 80, 82, 245));
        getContentPane().add(telaPainel);

        telaPainel.setLayout(new MigLayout("insets 15", "[grow]", "[]15[grow]15[]"));

        JButton voltar = new JButton("Voltar");
        voltar.addActionListener(e -> {
            limparCampos();
            cardLayout.show(painelContainer, "MENU");
        });
        telaPainel.add(voltar, "cell 0 0, alignx left");

        MaskFormatter maskData = new MaskFormatter("##/##/####");

        JPanel panelCad = new JPanel(new MigLayout("wrap 4, insets 15, gapy 12", "[right][grow, fill]20[right][grow, fill]"));
        panelCad.setBorder(BorderFactory.createTitledBorder("Dados do Veículo"));

        JLabel categoriaL = new JLabel("Categoria:");
        String[] listaCategoria = {"POPULAR", "SEDAN", "SUV"};
        categorias = new JComboBox<>(listaCategoria);

        JLabel marcaL = new JLabel("Marca:");
        LinkedList<Marca> listaMarcas = DAOMarca.buscarTodos();
        marcas = new JComboBox<>(listaMarcas.toArray(new Marca[0]));

        JLabel modeloL = new JLabel("Modelo:");
        modelo = new JTextField(10);

        JLabel placaL = new JLabel("Placa:");
        placa = new JTextField(8);

        JLabel anoL = new JLabel("Ano:");
        ano = new JTextField(5);

        JLabel corL = new JLabel("Cor:");
        cor = new JTextField(10);

        JLabel kmL = new JLabel("Quilometragem Atual:");
        km = new JTextField(6);

        JLabel cidadAtL = new JLabel("Cidade Atual:");
        cidadAt = new JTextField(10);

        JLabel ultManutL = new JLabel("Última Manutenção:");
        ultManut = new JFormattedTextField(maskData);
        ultManut.setColumns(8);

        JLabel kmUltRevL = new JLabel("KM da Última Revisão:");
        kmUltRev = new JTextField(6);

        panelCad.add(categoriaL);
        panelCad.add(categorias);
        panelCad.add(marcaL);
        panelCad.add(marcas);

        panelCad.add(modeloL);
        panelCad.add(modelo);
        panelCad.add(placaL);
        panelCad.add(placa);

        panelCad.add(anoL);
        panelCad.add(ano);
        panelCad.add(corL);
        panelCad.add(cor);

        panelCad.add(kmL);
        panelCad.add(km);
        panelCad.add(cidadAtL);
        panelCad.add(cidadAt);

        panelCad.add(ultManutL);
        panelCad.add(ultManut);
        panelCad.add(kmUltRevL);
        panelCad.add(kmUltRev);

        telaPainel.add(panelCad, "cell 0 1, grow");

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(e -> {
            try {
                String cat = (String) categorias.getSelectedItem();
                Marca marcaSelecionada = (Marca) marcas.getSelectedItem();
                String mod = modelo.getText().trim();
                String plc = placa.getText().trim().toUpperCase();
                int anoCarro = Integer.parseInt(ano.getText().trim());
                String corCarro = cor.getText().trim();
                int kmAtual = Integer.parseInt(km.getText().trim());
                String cidade = cidadAt.getText().trim();
                String dataManut = ultManut.getText();
                int kmRevisao = Integer.parseInt(kmUltRev.getText().trim());

                if (marcaSelecionada == null || mod.isEmpty() || plc.isEmpty() || corCarro.isEmpty() || cidade.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Preencha todos os campos obrigatórios.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int idParaSalvar = (carroEmEdicao != null) ? carroEmEdicao.getIdCarro() : 0;
                boolean disponivel = (carroEmEdicao != null) ? carroEmEdicao.getDisp() : true;

                Carro novoCarro = switch (cat) {
                    case "POPULAR" -> new Popular(idParaSalvar, plc, marcaSelecionada, mod, anoCarro, corCarro, kmAtual, disponivel, cidade, dataManut, kmRevisao);
                    case "SEDAN"   -> new Sedan(idParaSalvar, plc, marcaSelecionada, mod, anoCarro, corCarro, kmAtual, disponivel, cidade, dataManut, kmRevisao);
                    case "SUV"     -> new Suv(idParaSalvar, plc, marcaSelecionada, mod, anoCarro, corCarro, kmAtual, disponivel, cidade, dataManut, kmRevisao);
                    default -> null;
                };

                DAOCarro daoCarro = new DAOCarro();
                if (novoCarro != null && daoCarro.salvar(novoCarro)) {
                    String mensagem = (carroEmEdicao != null) ? "Veículo atualizado com sucesso!" : "Veículo cadastrado com sucesso!\nID: " + novoCarro.getIdCarro();
                    JOptionPane.showMessageDialog(this, mensagem);
                    limparCampos();
                    atualizarLista();
                    cardLayout.show(painelContainer, "MENU");
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao salvar veículo (verifique se a placa já está cadastrada).", "Erro", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ano, Quilometragem e KM da Revisão devem conter apenas números.", "Valor Inválido", JOptionPane.WARNING_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Data de manutenção inválida (use dd/MM/yyyy).", "Data Inválida", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao cadastrar veículo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        telaPainel.add(btnSalvar, "cell 0 2, alignx right");

        return telaPainel;
    }

    public void abrirEdicao(Carro c) {
        this.carroEmEdicao = c;

        categorias.setSelectedItem(c.getTipo().toUpperCase());
        for (int i = 0; i < marcas.getItemCount(); i++) {
            if (marcas.getItemAt(i).getIdMarca() == c.getIdMarca()) {
                marcas.setSelectedIndex(i);
                break;
            }
        }
        modelo.setText(c.getModelo());
        placa.setText(c.getPlaca());
        ano.setText(String.valueOf(c.getAno()));
        cor.setText(c.getCor());
        km.setText(String.valueOf(c.getQuilom()));
        cidadAt.setText(c.getCidadeAt());
        ultManut.setText(c.getStringUltManut());
        kmUltRev.setText(String.valueOf(c.getUltRevisao()));

        cardLayout.show(painelContainer, "CADASTRO");
    }

    private void limparCampos() {
        this.carroEmEdicao = null;
        if (categorias.getItemCount() > 0) categorias.setSelectedIndex(0);
        if (marcas.getItemCount() > 0) marcas.setSelectedIndex(0);
        modelo.setText("");
        placa.setText("");
        ano.setText("");
        cor.setText("");
        km.setText("");
        cidadAt.setText("");
        ultManut.setValue(null);
        kmUltRev.setText("");
    }

    public JPanel criarPainelLista() {
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 620, 440);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(248, 80, 82, 245));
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
                JOptionPane.showMessageDialog(this, "Selecione um veículo na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idCarro = (int) table.getValueAt(linha, 0);
            Carro selecionado = DAOCarro.buscarPorID(idCarro);

            if (selecionado != null) {
                abrirEdicao(selecionado);
            }
        });

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(e -> {
            int linha = table.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um veículo na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idCarro = (int) table.getValueAt(linha, 0);
            int confirmacao = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir o veículo selecionado?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);

            if (confirmacao == JOptionPane.YES_OPTION) {
                DAOCarro dao = new DAOCarro();
                if (dao.excluir(idCarro)) {
                    JOptionPane.showMessageDialog(this, "Veículo excluído com sucesso!");
                    atualizarLista();
                } else {
                    JOptionPane.showMessageDialog(this, "Não foi possível excluir (verifique se o veículo possui locações vinculadas).", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        telaPainel.add(btnEditar, "flowx, cell 0 3, alignx right");
        telaPainel.add(btnExcluir, "cell 0 3");

        return telaPainel;
    }


    public void atualizarLista(){
        LinkedList<Carro> ls = new LinkedList<>();;
        String textoBusca = busca.getText().trim();

        if(busca.getText().isBlank()){
            ls = (LinkedList<Carro>) DAOCarro.buscarTodos();
        }
        else {
            ls.addAll(DAOCarro.buscarPorTipo(textoBusca));

            for (Carro c : DAOCarro.buscarPorModelo(textoBusca)) {
                if (!ls.contains(c)) {
                    ls.add(c);
                }
            }
        }
        this.listaCarro = new CarroTableModel(ls);
        table.setModel(listaCarro);
    }
}
