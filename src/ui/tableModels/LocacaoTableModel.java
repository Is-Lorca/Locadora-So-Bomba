package ui.tableModels;

import locacoes.Locacao;

import javax.swing.table.AbstractTableModel;
import java.util.LinkedList;

public class LocacaoTableModel extends AbstractTableModel {
    private String[] colunas = {"ID", "Cliente", "Carro", "Retirada", "Previsão", "Devolução", "Seguro", "Status", "Valor Total"};
    private LinkedList<Locacao> itens;

    public LocacaoTableModel(LinkedList<Locacao> ls) {
        this.itens = ls;
    }

    @Override
    public int getRowCount() {
        return this.itens.size();
    }

    @Override
    public int getColumnCount() {
        return this.colunas.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Locacao loc = this.itens.get(rowIndex);

        if (columnIndex == 0) {
            return loc.getIdLocacao();
        }
        else if (columnIndex == 1) {
            if (loc.getCliente() != null) {
                return loc.getCliente().getNome();
            }
            return "ID: " + loc.getIdCliente();
        }
        else if (columnIndex == 2) {
            if (loc.getCarro() != null) {
                return loc.getCarro().getModelo() + " (" + loc.getCarro().getPlaca() + ")";
            }
            return "ID: " + loc.getIdCarro();
        }
        else if (columnIndex == 3) {
            return loc.getDataRetirada() != null ? loc.getStringDataRetirada() : "";
        }
        else if (columnIndex == 4) {
            return loc.getDataPrevista() != null ? loc.getStringDataPrevista() : "";
        }
        else if (columnIndex == 5) {
            return loc.getDataDevolucao() != null ? loc.getStringDataDevolucao() : "Em aberto";
        }
        else if (columnIndex == 6) {
            return loc.getSeguro();
        }
        else if (columnIndex == 7) {
            return loc.getStatus();
        }
        else if (columnIndex == 8) {
            return String.format("R$ %.2f", loc.getValorTotal());
        }
        return null;
    }

    @Override
    public String getColumnName(int column) {
        return this.colunas[column];
    }

    public int getIDFromSelectedRow(int rowSelected) {
        return this.itens.get(rowSelected).getIdLocacao();
    }
}