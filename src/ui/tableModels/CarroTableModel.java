package ui.tableModels;

import carros.Carro;

import javax.swing.table.AbstractTableModel;
import java.util.LinkedList;

public class CarroTableModel extends AbstractTableModel {
    private String[] colunas = {"ID", "Placa", "Marca", "Modelo", "Ano", "Cor", "KM", "Tipo", "Cidade", "Disponível"};
    private LinkedList<Carro> itens;

    public CarroTableModel(LinkedList<Carro> ls) {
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
        Carro carro = this.itens.get(rowIndex);

        if (columnIndex == 0) {
            return carro.getIdCarro();
        }
        else if (columnIndex == 1) {
            return carro.getPlaca();
        }
        else if (columnIndex == 2) {
            if (carro.getMarca() != null) {
                return carro.getMarca().getMarca();
            }
            return "Sem Marca";
        }
        else if (columnIndex == 3) {
            return carro.getModelo();
        }
        else if (columnIndex == 4) {
            return carro.getAno();
        }
        else if (columnIndex == 5) {
            return carro.getCor();
        }
        else if (columnIndex == 6) {
            return carro.getQuilom();
        }
        else if (columnIndex == 7) {
            return carro.getTipo();
        }
        else if (columnIndex == 8) {
            return carro.getCidadeAt();
        }
        else if (columnIndex == 9) {
            return carro.getDisp() ? "Sim" : "Não";
        }
        return null;
    }

    @Override
    public String getColumnName(int column) {
        return this.colunas[column];
    }

    public int getIDFromSelectedRow(int rowSelected) {
        return this.itens.get(rowSelected).getIdCarro();
    }
}