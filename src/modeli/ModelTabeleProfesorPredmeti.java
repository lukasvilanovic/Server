/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modeli;

import domen.ProfesorPredmeti;
import java.util.ArrayList;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Ari
 */
public class ModelTabeleProfesorPredmeti extends AbstractTableModel {

    ArrayList<ProfesorPredmeti> lista;
    String[] kolone = {"Profesor", "Zvanje", "Broj predmeta"};

    public ModelTabeleProfesorPredmeti() {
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
        ProfesorPredmeti pa = lista.get(rowIndex);

        switch (columnIndex) {
            case 0:
                return pa.getProfesor();
            case 1:
                return pa.getZvanje();
            case 2:
                return pa.getBrojPredmeta();

            default:
                return "return!";
        }
    }

    public void dodajProfesorPredmete(ArrayList<ProfesorPredmeti> listaProfesorPredmeta) {
        lista = listaProfesorPredmeta;
        fireTableDataChanged();
    }

}
