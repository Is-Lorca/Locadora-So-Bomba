package ui.tableModels;

import clientes.Cliente;

import javax.swing.table.AbstractTableModel;
import java.util.LinkedList;

public class ClienteTableModel extends AbstractTableModel {
    private String[] colunas = {"ID","Nome", "CNH", "Telefone", "Email", "Idade"};
    private LinkedList<Cliente> itens;

    public ClienteTableModel(LinkedList<Cliente> ls){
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
        if (columnIndex == 0) {
            return this.itens.get(rowIndex).getIdCliente();
        }
        else if (columnIndex == 1) {
            return this.itens.get(rowIndex).getNome();
        }
        else if (columnIndex == 2) {
            if (this.itens.get(rowIndex).getCnh() != null) {
                return this.itens.get(rowIndex).getCnh().getCnhRegist();
            }
            return "Sem CNH";
        }
        else if (columnIndex == 3) {
            return this.itens.get(rowIndex).getTelefone();
        }
        else if (columnIndex == 4) {
            return this.itens.get(rowIndex).getEmail();
        }
        else if (columnIndex == 5) {
            return this.itens.get(rowIndex).getIdade();
        }
        return null;
    }

    @Override public String getColumnName(int column) {
        return this.colunas[column];
    }
    public int getIDFromSelectedRow(int rowSelected) {
        return this.itens.get(rowSelected).getIdCliente();
    }
}
