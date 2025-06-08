package totolotek.system;

import java.util.List;
import java.util.Objects;

import totolotek.wyjątki.LiczbaPozaZakresemException;

import java.util.ArrayList;

public class Blankiet {
    public static final int MAX_LICZBA_LOSOWAŃ = 10; // Maksymalna liczba losowań, w których bierze udział blankiet
    public static final int MAX_ZAKŁADY = 8; // Maksymalna liczba zakładów w blankiecie
    // Trzyma liczbę zakładów, które są poprawne i nie są anulowane (te są automatycznie pomijane)
    private List<Zakład> zakłady;
    private int liczbaLosowań;

    public Blankiet(List<Zakład> zakłady) {
        przetwórzZakłady(zakłady);
        this.liczbaLosowań = 1; // Domyślnie jedno losowanie
    }

    public Blankiet(List<Zakład> zakłady, int liczbaLosowań) {
        przetwórzZakłady(zakłady);
        if (liczbaLosowań < 1 || liczbaLosowań > MAX_LICZBA_LOSOWAŃ) {
            throw new LiczbaPozaZakresemException("Liczba losowań musi być z zakresu [1, " + MAX_LICZBA_LOSOWAŃ + "].");
        }
        this.liczbaLosowań = liczbaLosowań;
    }

    public Blankiet(List<Zakład> zakłady, List<Integer> numeryLosowań) {
        przetwórzZakłady(zakłady);
        if (numeryLosowań == null || numeryLosowań.isEmpty()) {
            this.liczbaLosowań = 1; // Domyślnie jedno losowanie
        } else {
            for (Integer numer : numeryLosowań) {
                if (numer < 1 || numer > MAX_ZAKŁADY) {
                    throw new LiczbaPozaZakresemException("Numer losowania musi być większy lub równy 1.");
                }
                this.liczbaLosowań = Math.max(this.liczbaLosowań, numer);
            }
        }
    }

    private void przetwórzZakłady(List<Zakład> zakłady) {
        this.zakłady = new ArrayList<>();
        for (Zakład zakład : zakłady) {
            if (zakład.jestPoprawny()) {
                this.zakłady.add(zakład);
            }
        }
    }

    public List<Zakład> dajZakłady() {
        List<Zakład> kopiaZakładów = new ArrayList<>();
        for (Zakład zakład : zakłady) {
            kopiaZakładów.add(zakład.kopia()); 
        }
        return kopiaZakładów;
    }

    public int dajLiczbęLosowań() {
        return liczbaLosowań;
    }

    public int dajLiczbęZakładów() {
        return zakłady.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Wypełniony blankiet:\n");
        sb.append("Liczba losowań: ").append(liczbaLosowań).append("\n");
        sb.append("Poprawne zakłady:\n");
        for (int i = 0; i < zakłady.size(); i++) {
            Zakład zakład = zakłady.get(i);
            sb.append("Zakład ").append(i + 1).append(": ");
            sb.append(zakład.toString()).append("\n");
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Blankiet)) return false;
        Blankiet other = (Blankiet) obj;
        return this.zakłady.equals(other.zakłady) && this.liczbaLosowań == other.liczbaLosowań;
    }

    @Override
    public int hashCode() {
        return Objects.hash(zakłady, liczbaLosowań);
    }

    // Całkowita cena blankietu brutto (gdyby został kupiony)
    public Kwota cenaBlankietu(){
        return Zakład.CENA_ZAKŁADU.iloczyn(dajLiczbęLosowań() * dajLiczbęZakładów());
    }

    // Kwota, która zostaje przekazana do budżetu państwa z tytułu podatku od zakładów
    public Kwota podatekBlankietu() {
        return Zakład.PODATEK_ZAKŁADU.iloczyn(dajLiczbęLosowań() * dajLiczbęZakładów());
    }

    // Kwota, która zostaje przekazana do pojedynczego losowania, w przypadku wymiany blankietu na taki kupon
    public Kwota cenaUdziałuWLosowaniu() {
        return Zakład.CENA_ZAKŁADU.różnica(Zakład.PODATEK_ZAKŁADU).iloczyn(dajLiczbęZakładów());
    }
}