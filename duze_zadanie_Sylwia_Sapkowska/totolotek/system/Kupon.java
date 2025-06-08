package totolotek.system;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import totolotek.gracze.*;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;

public class Kupon {
    private static final int ROZMIAR_ZNACZNIKA = 9;
    private final String identyfikator;
    private final int idKuponu;
    private final int numerKolektury;
    private Kolektura kolektura;
    private Blankiet blankiet;
    private Kwota cenaBrutto;
    private int numerPierwszegoLosowania;

    // Konstruktor dla kuponu wypisywany na podstawie blankietu, 
    // posiada widoczność pakietową, aby niemożliwe było tworzenie kuponu inaczej
    // niż przez pójście do kolektury.
    Kupon(int idKuponu, Kolektura kolektura, Blankiet blankiet, int nrKolejnegoLosowania, Gracz gracz) {
        this.idKuponu = idKuponu;
        this.kolektura = kolektura;
        this.numerKolektury = kolektura.dajIdKolektury();
        this.blankiet = blankiet;
        this.identyfikator = stwórzIdentyfikator(idKuponu, numerKolektury);
        this.numerPierwszegoLosowania = nrKolejnegoLosowania;
        this.cenaBrutto = blankiet.cenaBlankietu();
    }

    public String dajIdentyfikator() {
        return identyfikator;
    }

    private String stwórzIdentyfikator(int idKuponu, int nrKolektury) {
        StringBuilder sb = new StringBuilder();
        int sumaKontrolna = idKuponu + nrKolektury;
        sb.append(String.valueOf(idKuponu));
        sb.append("-");
        sb.append(String.valueOf(nrKolektury));
        sb.append("-");
        // dodajemy losowy znacznik
        for (int x : instancjaCentrali.generatorLiczb.losujPodzbiór(0, 9, 
                                        ROZMIAR_ZNACZNIKA, true)) {
            sb.append(String.valueOf(x));
            sumaKontrolna += x;
        }
        sb.append("-");
        sumaKontrolna %= 100;
        sb.append(String.format("%2d ", sumaKontrolna));
        return sb.toString();
    }

    // Zwraca listę numerów losowań, na które jest kupon.
    public List<Integer> dajListęLosowań() {
        ArrayList<Integer> listaLosowań = new ArrayList<>();
        for (int i = 0; i < blankiet.dajLiczbęLosowań(); i++) {
            listaLosowań.add(numerPierwszegoLosowania + i);
        }
        return listaLosowań;
    }

    public Kolektura dajKolekturę(){
        return kolektura;
    }

    // Metoda zwraca numer ostatniego losowania, w którym bierze udział dany kupon.
    public int dajNumerOstatniegoLosowania() {
        return numerPierwszegoLosowania + blankiet.dajLiczbęLosowań() - 1;
    }

    @Override 
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("KUPON NR ");
        sb.append(identyfikator).append("\n");
        List<Zakład> obecneZakłady = blankiet.dajZakłady();
        for (int i = 0; i < obecneZakłady.size(); i++) {
            sb.append(String.valueOf(i + 1)).append(": ");
            sb.append(obecneZakłady.get(i).toString());
            sb.append("\n");
        }
        sb.append("LICZBA LOSOWAŃ: ");
        sb.append(blankiet.dajLiczbęLosowań()).append("\n");
        for (int i = 0; i < blankiet.dajLiczbęLosowań(); i++) {
            sb.append(" ");
            sb.append(String.valueOf(numerPierwszegoLosowania + i));
        }
        sb.append("\n");
        sb.append("CENA: ");
        sb.append(cenaBrutto.toString()).append("\n");
        sb.append("PODATEK: ");
        sb.append(blankiet.podatekBlankietu().toString()).append("\n");
        return sb.toString();
    }

    // Zwracamy zakłady z blankietu
    public List<Zakład> dajZakłady() {
        return List.copyOf(blankiet.dajZakłady());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Kupon)) return false;
        Kupon other = (Kupon) obj;
        // referencje do kuponu muszą się zgadzać przede wszystkim
        return this == other && this.idKuponu == other.idKuponu &&
               this.numerKolektury == other.numerKolektury &&
               this.identyfikator.equals(other.identyfikator) &&
               this.kolektura.equals(other.kolektura) &&
               this.blankiet.equals(other.blankiet) &&
               this.cenaBrutto.equals(other.cenaBrutto) &&
               this.numerPierwszegoLosowania == other.numerPierwszegoLosowania;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idKuponu, numerKolektury, identyfikator, kolektura, 
                blankiet, cenaBrutto, numerPierwszegoLosowania);
    }

    // Całkowita cena kuponu brutto
    public Kwota cenaKuponu(){
        return Zakład.CENA_ZAKŁADU.iloczyn(blankiet.dajLiczbęLosowań() * blankiet.dajLiczbęZakładów());
    }

    // Kwota, która zostaje przekazana do budżetu państwa z tytułu podatku od zakładów
    public Kwota podatekKuponu() {
        return Zakład.PODATEK_ZAKŁADU.iloczyn(blankiet.dajLiczbęLosowań() * blankiet.dajLiczbęZakładów());
    }

    // Kwota, która zostaje przekazana do pojedynczego losowania
    public Kwota cenaUdziałuWLosowaniu() {
        return Zakład.CENA_ZAKŁADU.różnica(Zakład.PODATEK_ZAKŁADU).iloczyn(blankiet.dajLiczbęZakładów());
    }
}