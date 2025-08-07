/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modeli;

import domen.Zvanje;
import java.util.ArrayList;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Ari
 */
public class ModelTabeleZvanja extends AbstractTableModel {

    ArrayList<Zvanje> lista;
    String[] kolone = {"Zvanje", "Broj profesora"};

    public ModelTabeleZvanja() {
        lista = new ArrayList<>();
    }

    @Override
    public int getRowCount() {
        return lista.size();
    }

    @Override
    public int getColumnCount() {
        return kolone.length;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return kolone[columnIndex];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Zvanje z = lista.get(rowIndex);

        switch (columnIndex) {
            case 0:
                return z.getZvanje();
            case 1:
                return z.getBrojProfesora();

            default:
                return "return!";
        }
    }

    public void dodajZvanja(ArrayList<Zvanje> listaZvanja) {
        lista = listaZvanja;
        fireTableDataChanged();
    }

}
