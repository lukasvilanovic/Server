/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package baza;

import domen.Angazovanje;
import domen.Predmet;
import domen.Profesor;
import domen.ProfesorPredmeti;
import domen.Zvanje;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Ari
 */
public class DBBroker {

    public ArrayList<Object> vrati() {
        ArrayList<Object> lista = new ArrayList<>();
        String upit = "";
        try {
            Statement st = Konekcija.getInstance().getConnection().createStatement();
            ResultSet rs = st.executeQuery(upit);
            while (rs.next()) {

            }
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }

        return lista;
    }

    public boolean cuvajIzmeniBrisi() throws Exception {
        String upit = "";
        try {
            PreparedStatement ps = Konekcija.getInstance().getConnection().prepareStatement(upit);

            ps.executeUpdate();
            Konekcija.getInstance().getConnection().commit();

            return true;

        } catch (SQLException ex) {
            Konekcija.getInstance().getConnection().rollback();
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public boolean sacuvajProfesora(Profesor profesor) throws SQLException {
        String upit = "INSERT INTO PROFESOR (Ime, Prezime, Zvanje, EmailKorisnika) "
                + "VALUES (?,?,?,?)";
        try {
            PreparedStatement ps = Konekcija.getInstance().getConnection().prepareStatement(upit);

            ps.setString(1, profesor.getIme());
            ps.setString(2, profesor.getPrezime());
            ps.setString(3, profesor.getZvanje());
            ps.setString(4, profesor.getEmailKorisnika());

            ps.executeUpdate();
            Konekcija.getInstance().getConnection().commit();

            return true;

        } catch (SQLException ex) {
            Konekcija.getInstance().getConnection().rollback();
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public ArrayList<Profesor> vratiProfesore() {
        ArrayList<Profesor> lista = new ArrayList<>();
        String upit = "SELECT * FROM PROFESOR";
        try {
            Statement st = Konekcija.getInstance().getConnection().createStatement();
            ResultSet rs = st.executeQuery(upit);
            while (rs.next()) {

                Profesor profesor = new Profesor(rs.getLong(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5));
                lista.add(profesor);

            }
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }

        return lista;
    }

    public String sacuvajPredmet(Predmet predmet) throws SQLException {
        String upit = "INSERT INTO PREDMET (Naziv, Kod, ESPB) VALUES (?,?,?)";
        try {
            PreparedStatement ps = Konekcija.getInstance().getConnection()
                    .prepareStatement(upit, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, predmet.getNazivPredmeta());
            ps.setString(2, predmet.getKodPredmeta());
            ps.setInt(3, predmet.getESPB());

            ps.executeUpdate();

            ResultSet tableKeys = ps.getGeneratedKeys();
            tableKeys.next();
            long predmetID = tableKeys.getLong(1);

            predmet.setPredmetID(predmetID);

            if (sacuvajAngazovanja(predmet).equals("Uspesno sacuvan predmet i njegova angazovanja!")) {
                Konekcija.getInstance().getConnection().commit();
                return "Uspesno sacuvan predmet i njegova angazovanja!";
            } else {
                Konekcija.getInstance().getConnection().rollback();
                return sacuvajAngazovanja(predmet);
            }

        } catch (SQLException ex) {
            Konekcija.getInstance().getConnection().rollback();
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }

        return "2Desila se greska prilikom cuvanja predmeta i angazovanja...";
    }

    private String sacuvajAngazovanja(Predmet predmet) throws SQLException {
        String upit = "INSERT INTO ANGAZOVANJE (DatumAngazovanja, EmailKorisnika, "
                + "ProfesorID, PredmetID) VALUES (?,?,?,?)";
        try {
            PreparedStatement ps = Konekcija.getInstance().getConnection().prepareStatement(upit);

            for (Angazovanje angazovanje : predmet.getAngazovanja()) {

                if (proveriDaLiJeAngazovanNaTriIliVisePredmeta(angazovanje.getProfesor())) {
                    Konekcija.getInstance().getConnection().rollback();
                    return "Profesor " + angazovanje.getProfesor().toString() + " je "
                            + "vec angazovan na vise od 3 predmeta!";
                }

                angazovanje.setPredmet(predmet);
                ps.setDate(1, new Date(angazovanje.getDatumAngazovanja().getTime()));
                ps.setString(2, angazovanje.getEmailKorisnika());
                ps.setLong(3, angazovanje.getProfesor().getProfesorID());
                ps.setLong(4, angazovanje.getPredmet().getPredmetID());

                ps.addBatch();
            }

            ps.executeBatch();
            Konekcija.getInstance().getConnection().commit();

            return "Uspesno sacuvan predmet i njegova angazovanja!";

        } catch (SQLException ex) {
            Konekcija.getInstance().getConnection().rollback();
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return "Desila se greska prilikom cuvanja predmeta i angazovanja...";
    }

    public ArrayList<Angazovanje> vratiAngazovanja(Profesor profesorAngazovanje) {
        ArrayList<Angazovanje> lista = new ArrayList<>();
        String upit = "SELECT * FROM ANGAZOVANJE A "
                + "JOIN PREDMET P ON (A.PREDMETID = P.PREDMETID) "
                + "WHERE PROFESORID = "
                + profesorAngazovanje.getProfesorID();
        try {
            Statement st = Konekcija.getInstance().getConnection().createStatement();
            ResultSet rs = st.executeQuery(upit);
            while (rs.next()) {

                Predmet predmet = new Predmet(rs.getLong(1), rs.getString("Naziv"),
                        rs.getString("Kod"), rs.getInt("ESPB"), null);

                Angazovanje a = new Angazovanje(rs.getLong(1), rs.getDate(2),
                        rs.getString(3), profesorAngazovanje, predmet);

                lista.add(a);

            }
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }

        return lista;
    }

    public boolean obrisiAngazovanje(Angazovanje angazovanjeZaBrisanje) throws SQLException {
        String upit = "DELETE FROM ANGAZOVANJE WHERE ANGAZOVANJEID = ?";
        try {
            PreparedStatement ps = Konekcija.getInstance().getConnection().prepareStatement(upit);

            ps.setLong(1, angazovanjeZaBrisanje.getAngazovanjeID());

            ps.executeUpdate();
            Konekcija.getInstance().getConnection().commit();
            return true;

        } catch (SQLException ex) {
            Konekcija.getInstance().getConnection().rollback();
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public boolean dodajAngazovanje(Angazovanje angazovanjeZaDodavanje) throws SQLException {
        String upit = "INSERT INTO ANGAZOVANJE (DatumAngazovanja, EmailKorisnika, "
                + "ProfesorID, PredmetID) VALUES (?,?,?,?)";
        try {
            PreparedStatement ps = Konekcija.getInstance().getConnection().prepareStatement(upit);

            ps.setDate(1, new Date(angazovanjeZaDodavanje.getDatumAngazovanja().getTime()));
            ps.setString(2, angazovanjeZaDodavanje.getEmailKorisnika());
            ps.setLong(3, angazovanjeZaDodavanje.getProfesor().getProfesorID());
            ps.setLong(4, angazovanjeZaDodavanje.getPredmet().getPredmetID());

            ps.executeUpdate();
            Konekcija.getInstance().getConnection().commit();

            return true;

        } catch (SQLException ex) {
            Konekcija.getInstance().getConnection().rollback();
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public ArrayList<Predmet> vratiPredmete() {
        ArrayList<Predmet> lista = new ArrayList<>();
        String upit = "SELECT * FROM PREDMET";
        try {
            Statement st = Konekcija.getInstance().getConnection().createStatement();
            ResultSet rs = st.executeQuery(upit);
            while (rs.next()) {

                Predmet predmet = new Predmet(rs.getLong(1), rs.getString(2), rs.getString(3),
                        rs.getInt(4), null);
                lista.add(predmet);

            }
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }

        return lista;
    }

    public boolean izmeniAngazovanje(Angazovanje angazovanjeZaIzmenu) throws SQLException {
        String upit = "UPDATE ANGAZOVANJE SET DatumAngazovanja = ? WHERE ANGAZOVANJEID = ?";
        try {
            PreparedStatement ps = Konekcija.getInstance().getConnection().prepareStatement(upit);

            ps.setDate(1, new Date(angazovanjeZaIzmenu.getDatumAngazovanja().getTime()));
            ps.setLong(2, angazovanjeZaIzmenu.getAngazovanjeID());

            ps.executeUpdate();
            Konekcija.getInstance().getConnection().commit();

            return true;

        } catch (SQLException ex) {
            Konekcija.getInstance().getConnection().rollback();
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public ArrayList<ProfesorPredmeti> vratiProfesorPredmete() {
        ArrayList<ProfesorPredmeti> lista = new ArrayList<>();
        String upit = "SELECT CONCAT(P.IME, ' ', P.PREZIME) AS PROFESOR, P.ZVANJE, "
                + "COUNT(DISTINCT A.PREDMETID) AS BROJ_PREDMETA "
                + "FROM PROFESOR P JOIN ANGAZOVANJE A ON (A.PROFESORID = P.PROFESORID) "
                + "GROUP BY PROFESOR, P.ZVANJE";
        try {
            Statement st = Konekcija.getInstance().getConnection().createStatement();
            ResultSet rs = st.executeQuery(upit);
            while (rs.next()) {
                ProfesorPredmeti pp = new ProfesorPredmeti(rs.getString(1), rs.getString(2),
                        rs.getInt(3));
                lista.add(pp);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }

        return lista;
    }

    public ArrayList<Zvanje> vratiZvanja() {
        ArrayList<Zvanje> lista = new ArrayList<>();
        String upit = "SELECT ZVANJE AS Zvanje, COUNT(*) AS BrojProfesora "
                + "FROM PROFESOR "
                + "GROUP BY Zvanje";
        try {
            Statement st = Konekcija.getInstance().getConnection().createStatement();
            ResultSet rs = st.executeQuery(upit);
            while (rs.next()) {
                Zvanje z = new Zvanje(rs.getString(1), rs.getInt(2));
                lista.add(z);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return lista;
    }

    private boolean proveriDaLiJeAngazovanNaTriIliVisePredmeta(Profesor profesor) {
        String upit = "SELECT A.PROFESORID, COUNT(*) AS UkupanBrojAngazovanja "
                + "FROM ANGAZOVANJE A "
                + "WHERE A.PROFESORID =  " + profesor.getProfesorID()
                + " GROUP BY A.PROFESORID";
        try {
            Statement st = Konekcija.getInstance().getConnection().createStatement();
            ResultSet rs = st.executeQuery(upit);
            while (rs.next()) {

                if (rs.getInt(2) >= 3) {
                    return true;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

}
