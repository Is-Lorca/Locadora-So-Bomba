package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;

public class TelaPrincipal extends JFrame {
    private JPanel telaPrincipal;
    private JLabel titulo;
    private JButton buttonCl;
    private JButton buttonCa;
    private JButton buttonLo;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    TelaPrincipal frame = new TelaPrincipal();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public TelaPrincipal() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        telaPrincipal = new JPanel();
        setContentPane(telaPrincipal);
        buttonCl = new JButton("Cliente");
        buttonCa = new JButton("Carro");
        buttonLo = new JButton("Locação");
        titulo = new JLabel("Locadora Só Bomba");

        telaPrincipal.add(titulo);
        telaPrincipal.add(Box.createVerticalStrut(30));
        telaPrincipal.add(buttonCl);
        telaPrincipal.add(Box.createVerticalStrut(20));
        telaPrincipal.add(buttonCa);
        telaPrincipal.add(Box.createVerticalStrut(20));
        telaPrincipal.add(buttonLo);

        Dimension tamanho = new Dimension(200, 70);

        telaPrincipal.setLayout(new BoxLayout(telaPrincipal, BoxLayout.Y_AXIS));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        buttonCl.setMaximumSize(tamanho);
        buttonCa.setMaximumSize(tamanho);
        buttonLo.setMaximumSize(tamanho);
        buttonCl.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonCa.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonLo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JDesktopPane desktopPane = new JDesktopPane();
        telaPrincipal.add(desktopPane);

        buttonCl.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jif = null;
                try {
                    jif = new TelaCliente();
                } catch (ParseException ex) {
                    throw new RuntimeException(ex);
                }
                desktopPane.add(jif);
                jif.setVisible(true);
            }
        });
        buttonCa.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jif = null;
                try {
                    jif = new TelaCarro();
                } catch (ParseException ex) {
                    throw new RuntimeException(ex);
                }
                desktopPane.add(jif);
                jif.setVisible(true);
            }
        });
        buttonLo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jif = null;
                try {
                    jif = new TelaLocacao();
                } catch (ParseException ex) {
                    throw new RuntimeException(ex);
                }
                desktopPane.add(jif);
                jif.setVisible(true);
            }
        });
    }

}