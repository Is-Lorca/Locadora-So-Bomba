// cria um CardLayout, para navegar entre as telas, sem abrir novas
package ui;

import DAO.DAOCliente;
import clientes.Cliente;
import clientes.Cnh;
import ui.tableModels.ClienteTableModel;

import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.time.format.DateTimeParseException;
import java.util.LinkedList;

public class TelaCliente extends JInternalFrame{
    private Cliente clienteEmEdicao = null;
    private JPanel telaPainel;
    private JLabel labelCliente;
    private JButton botaoCad;
    private JButton botaoLista;
    private CardLayout cardLayout;
    private JPanel painelContainer;
    private JTextField busca;
    private ClienteTableModel listaCliente;
    private JTable table;
    private JTextField nome;
    private JFormattedTextField cpf;
    private JFormattedTextField telefone;
    private JTextField email;
    private JTextField ender;
    private JTextField idade;
    private JTextField numeroReg;
    private JComboBox<String> categoria;
    private JFormattedTextField dataPrimHab;
    private JFormattedTextField dataUltRenov;
    private JCheckBox nuncRenov;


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

    public TelaCliente() throws ParseException {
        // titulo e outros atributos
        super("Gestão de Clientes", true, true, true, true);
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
        setBounds(100, 100, 750, 600);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(0, 204, 204));
        getContentPane().add(telaPainel);

        labelCliente = new JLabel("Cliente");
        telaPainel.add(labelCliente);
        telaPainel.add(Box.createVerticalStrut(30));
        botaoCad = new JButton("Cadastro");
        telaPainel.add(botaoCad);
        telaPainel.add(Box.createVerticalStrut(20));
        botaoLista = new JButton("Lista de Clientes");
        telaPainel.add(botaoLista);

        Dimension tamanho = new Dimension(180, 40);

        telaPainel.setLayout(new BoxLayout(telaPainel, BoxLayout.Y_AXIS));
        labelCliente.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelCliente.setFont(new Font("Sans-Serif", Font.BOLD, 24));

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
        setBounds(100, 100, 750, 600);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(0, 204, 204));
        telaPainel.setLayout(new MigLayout("", "[grow]", "[][grow][grow][]"));

        JButton voltar = new JButton("Voltar");
        voltar.addActionListener(e -> {
            limparCampos();
            cardLayout.show(painelContainer, "MENU");
        });
        telaPainel.add(voltar, "cell 0 0, alignx left");

        MaskFormatter maskCpf = new MaskFormatter("###.###.###-##");
        MaskFormatter maskTel = new MaskFormatter("(##) ####-####");
        MaskFormatter maskData = new MaskFormatter("##/##/####");

        JPanel cliente = new JPanel();
        cliente.setBorder(BorderFactory.createTitledBorder("Dados Cliente"));

        JLabel nomeL = new JLabel("Nome Completo:");
        nome = new JTextField();
        nome.setColumns(55);

        JLabel cpfL = new JLabel("CPF:");
        cpf = new JFormattedTextField(maskCpf);
        cpf.setColumns(9);

        JLabel telefL = new JLabel("Telefone:");
        telefone = new JFormattedTextField(maskTel);
        telefone.setColumns(9);

        JLabel emailL = new JLabel("Email:");
        email = new JTextField();
        email.setColumns(20);

        JLabel enderL = new JLabel("Endereço:");
        ender = new JTextField();
        ender.setColumns(40);

        JLabel idadeL = new JLabel("Idade:");
        idade = new JTextField();
        idade.setColumns(2);

        cliente.add(nomeL);
        cliente.add(nome);
        cliente.add(cpfL);
        cliente.add(cpf);
        cliente.add(telefL);
        cliente.add(telefone);
        cliente.add(emailL);
        cliente.add(email);
        cliente.add(enderL);
        cliente.add(ender);
        cliente.add(idadeL);
        cliente.add(idade);

        JPanel cnh = new JPanel();
        cnh.setBorder(BorderFactory.createTitledBorder("Dados CNH"));

        JLabel numeroRegL = new JLabel("Numero de Registro:");
        numeroReg = new JTextField();
        numeroReg.setColumns(8);

        JLabel categoriaL = new JLabel("Categoria:");
        String[] opcoes = {"A", "B", "AB", "C", "D", "E"};
        categoria = new JComboBox<>(opcoes);

        JLabel dataPrimHabL = new JLabel("Data Primeira Habilitação:");
        dataPrimHab = new JFormattedTextField(maskData);
        dataPrimHab.setColumns(8);

        JLabel dataUltRenL = new JLabel("Data Última Renovação:");
        dataUltRenov = new JFormattedTextField(maskData);
        dataUltRenov.setColumns(8);

        nuncRenov = new JCheckBox("Nunca Renovada", false);
        nuncRenov.addItemListener(e -> {
            boolean marcado = nuncRenov.isSelected();
            dataUltRenov.setEnabled(!marcado);
            dataUltRenL.setEnabled(!marcado);
            if (marcado) {
                dataUltRenov.setValue(null);
            }
        });

        cnh.add(numeroRegL);
        cnh.add(numeroReg);
        cnh.add(categoriaL);
        cnh.add(categoria);
        cnh.add(dataPrimHabL);
        cnh.add(dataPrimHab);
        cnh.add(dataUltRenL);
        cnh.add(dataUltRenov);
        cnh.add(nuncRenov);

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(e -> {
            try {
                String nomeCli = nome.getText().trim();
                String cpfCli = cpf.getText();
                String telCli = telefone.getText();
                String emailCli = email.getText().trim();
                String enderCli = ender.getText().trim();
                int idadeCli = Integer.parseInt(idade.getText().trim());

                String regCnh = numeroReg.getText().trim();
                String catCnh = (String) categoria.getSelectedItem();
                String primHab = dataPrimHab.getText();
                String ultRenov = nuncRenov.isSelected() ? null : dataUltRenov.getText();

                if (nomeCli.isEmpty() || enderCli.isEmpty() || regCnh.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Preencha todos os campos obrigatórios.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int idParaSalvar = (clienteEmEdicao != null) ? clienteEmEdicao.getIdCliente() : 0;

                Cliente clienteObj = new Cliente(idParaSalvar, nomeCli, cpfCli, telCli, emailCli, enderCli, idadeCli, null);
                Cnh cnhObj = new Cnh(regCnh, catCnh, primHab, ultRenov);
                clienteObj.setCnh(cnhObj);

                if (clienteObj.getCpf() == null || clienteObj.getTelefone() == null || cnhObj.getCnhRegist() == null) {
                    JOptionPane.showMessageDialog(this, "Verifique o tamanho do CPF (11 dígitos), Telefone (10 ou 11) ou Registro da CNH (9 dígitos).", "Dados Inválidos", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                DAOCliente daoCliente = new DAOCliente();
                if (daoCliente.salvar(clienteObj)) {
                    String msg = (clienteEmEdicao != null) ? "Cliente atualizado com sucesso!" : "Cliente cadastrado com sucesso!\nID: " + clienteObj.getIdCliente();
                    JOptionPane.showMessageDialog(this, msg);
                    limparCampos();
                    atualizarLista();
                    cardLayout.show(painelContainer, "MENU");
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao salvar cliente (verifique se o CPF ou a CNH já estão cadastrados).", "Erro", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "A idade deve ser um número válido.", "Valor Inválido", JOptionPane.WARNING_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Data inválida! Use o formato dd/MM/yyyy.", "Data Inválida", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados Inválidos", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao cadastrar cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        telaPainel.add(cliente, "cell 0 1, grow");
        telaPainel.add(cnh, "cell 0 2, grow");
        telaPainel.add(btnSalvar, "cell 0 3, alignx right");

        return telaPainel;
    }

    public void abrirEdicao(Cliente c) {
        this.clienteEmEdicao = c;

        nome.setText(c.getNome());
        cpf.setText(c.getCpf());
        telefone.setText(c.getTelefone());
        email.setText(c.getEmail());
        ender.setText(c.getEndereco());
        idade.setText(String.valueOf(c.getIdade()));

        if (c.getCnh() != null) {
            numeroReg.setText(c.getCnh().getCnhRegist());
            categoria.setSelectedItem(c.getCnh().getCnhCategoria());
            dataPrimHab.setText(c.getCnh().getStringPrimeirHabil());

            if (c.getCnh().getUltRenovacao() != null) {
                nuncRenov.setSelected(false);
                dataUltRenov.setText(c.getCnh().getStringUltRenov());
            } else {
                nuncRenov.setSelected(true);
                dataUltRenov.setValue(null);
            }
        }

        cardLayout.show(painelContainer, "CADASTRO");
    }

    private void limparCampos() {
        this.clienteEmEdicao = null;
        nome.setText("");
        cpf.setValue(null);
        telefone.setValue(null);
        email.setText("");
        ender.setText("");
        idade.setText("");
        numeroReg.setText("");
        if (categoria.getItemCount() > 0) categoria.setSelectedIndex(0);
        dataPrimHab.setValue(null);
        nuncRenov.setSelected(false);
        dataUltRenov.setValue(null);
    }

    public JPanel criarPainelLista() {
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 750, 600);

        telaPainel = new JPanel();
        telaPainel.setBackground(new Color(0, 204, 204));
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
                JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idCliente = (int) table.getValueAt(linha, 0);
            Cliente selecionado = null;
            for (Cliente c : DAOCliente.buscarTodos()) {
                if (c.getIdCliente() == idCliente) {
                    selecionado = c;
                    break;
                }
            }

            if (selecionado != null) {
                abrirEdicao(selecionado);
            }
        });

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(e -> {
            int linha = table.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idCliente = (int) table.getValueAt(linha, 0);
            int confirmacao = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir o cliente selecionado?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);

            if (confirmacao == JOptionPane.YES_OPTION) {
                DAOCliente dao = new DAOCliente();
                if (dao.excluir(idCliente)) {
                    JOptionPane.showMessageDialog(this, "Cliente excluído com sucesso!");
                    atualizarLista();
                } else {
                    JOptionPane.showMessageDialog(this, "Não foi possível excluir (verifique se o cliente possui locações vinculadas).", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        telaPainel.add(btnEditar, "flowx, cell 0 3, alignx right");
        telaPainel.add(btnExcluir, "cell 0 3");

        return telaPainel;
    }

    public void atualizarLista(){
        LinkedList<Cliente> ls;

        if(busca.getText().isBlank()){
            ls = (LinkedList<Cliente>) DAOCliente.buscarTodos();
        }
        else {
            ls = DAOCliente.buscarPorNome(busca.getText());
        }
        this.listaCliente = new ClienteTableModel(ls);
        table.setModel(listaCliente);
    }
}
