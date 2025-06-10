package totolotek.system;

import java.util.List;
import totolotek.generator_liczb.*;
import totolotek.wyjątki.LiczbaPozaZakresemException;
import totolotek.wyjątki.NieprawidłowaKwotaException;
import java.util.ArrayList;

public class CentralaTotolotka {
    // Stosujemy tutaj metodę projektową singleton, aby
    // -- zapewnić, że istnieje tylko jedna instancja Centrali Totolotka
    // -- umożliwić globalny dostęp do tej instancji
    public static CentralaTotolotka instancjaCentrali = null; 

    public InterfejsLosujący generatorLiczb;
    private Kwota środkiCentrali;
    private BudżetPaństwa budżetPaństwa;
    private Kwota kumulacja;
    private List<Losowanie> historiaLosowań;
    private List<Kolektura> kolektury;
    private Broker broker;
    private int idKuponu = 0; // Id ostatnio sprzedanego kuponu
    private int nrOstatniegoLosowania = 0; // Numer ostatnio zrealizowanego losowania

    public CentralaTotolotka(Kwota początkoweŚrodki, BudżetPaństwa budżetPaństwa) {
        if (początkoweŚrodki == null || początkoweŚrodki.znak() == -1) {
            throw new NieprawidłowaKwotaException("Początkowe środki nie mogą być null.");
        }
        // defaultowy generator liczb jest pseudolosowy
        this.generatorLiczb = new MaszynaLosująca();
        this.środkiCentrali = początkoweŚrodki;
        this.kumulacja = new Kwota(0); // Pula I jest początkowo zerowa
        this.historiaLosowań = new ArrayList<>();
        this.kolektury = new ArrayList<>();
        this.budżetPaństwa = budżetPaństwa;
        instancjaCentrali = this; // Ustawiamy singleton
    }

    public CentralaTotolotka(Kwota początkoweŚrodki, BudżetPaństwa budżetPaństwa, InterfejsLosujący generatorLiczb) {
        this(początkoweŚrodki, budżetPaństwa);
        this.generatorLiczb = generatorLiczb; // Ustawiamy niestandardowy generator liczb
    }

    public void podpiszUmowęZBrokerem(Broker broker) {
        this.broker = broker;
    }

    // Zwraca liczbę kolektur
    public int dajLiczbęKolektur() {
        return kolektury.size(); 
    }

    // Zwraca kolekturę o podanym ID (indeksujemy je od 1)
    public Kolektura dajKolekturę(int idKolektury) {
        return kolektury.get(idKolektury - 1); 
    }

    // Zwraca unikalne ID kuponu, widoczność pakietowa, aby nikt nie mógł zabierać ID bez kupowania kuponu
    int dajIdKolejnegoKuponu() {
        idKuponu++;
        return idKuponu; 
    }

    void przekażWpłatęDoBudżetu(Kwota kwota) {
        if (kwota == null || kwota.znak() == -1) {
            throw new NieprawidłowaKwotaException("Kwota nie może być null lub ujemna.");
        }
        budżetPaństwa.zarejestrujPodatek(kwota); // Rejestrujemy podatek w budżecie państwa
    }

    // Jeśli padła szóstka, to środki z puli I są przekazywane do kumulacji.
    Kwota oddajKumulację(){
        if (kumulacja == null || kumulacja.znak() == -1) {
            throw new NieprawidłowaKwotaException("Pula I jest pusta lub nie została zainicjalizowana.");
        }
        Kwota zwrot = kumulacja;
        kumulacja = new Kwota(0); // Resetujemy pulę I po oddaniu
        return zwrot.kopia(); // Zwracamy środki z puli I
    }

    int dajNumerOstatniegoLosowania() {
        return nrOstatniegoLosowania; // Zwraca numer ostatniego losowania, które się odbyło
        // jeśli nie było żadnego losowania, to zwraca 0
    }   

    public int dajNumerKolejnegoLosowania() {
        return historiaLosowań.size() + 1; // Numer kolejnego losowania to rozmiar listy + 1
    }

    Losowanie dajLosowanie(int numerLosowania) {
        if (numerLosowania < 1 || numerLosowania > historiaLosowań.size()) {
            throw new LiczbaPozaZakresemException("Numer losowania musi być w zakresie od 1 do " + historiaLosowań.size() + ".");
        }
        return historiaLosowań.get(numerLosowania - 1); 
    }

    public void dodajKolekturę(Kolektura kolektura) {
        kolektury.add(kolektura);
    }

    // Wywołanie tej metody ogłasza nowe losowanie i dodaje je do historii 
    // możliwych losowań. 
    public Losowanie utwórzLosowanie() {
        int obecnyNrLosowania = historiaLosowań.size() + 1;
        Losowanie noweLosowanie = new Losowanie(obecnyNrLosowania);
        historiaLosowań.add(noweLosowanie);
        return noweLosowanie;   
    }

    // Metoda przeprowadza losowanie, które najdalej zostało ogłoszone, ale nie zostało zrealizowane:
    // - losowanych jest 6 zwycięskich liczb
    // - sprawdzane są zakłady oraz przeliczane zostają wielkości pul wygranych
    public void przeprowadźLosowanie() {
        Losowanie losowanie = historiaLosowań.get(nrOstatniegoLosowania);
        nrOstatniegoLosowania++;
        losowanie.zróbLosowanie();
        broker.powiadomOWynikachLosowania(nrOstatniegoLosowania);
    }

    void zabierzŚrodkiCentrali(Kwota środki) {
        if (środki == null || środki.znak() == -1) {
            throw new NieprawidłowaKwotaException("Środki nie mogą być null lub ujemne.");
        }
        if (środkiCentrali.compareTo(środki) >= 0){
            środkiCentrali.odejmij(środki);
        } else {
            budżetPaństwa.przekażSubwencję(środki.różnica(środkiCentrali));
            środkiCentrali = new Kwota(0);
        }
    }

    public Kwota podajŚrodkiCentrali() {
        return środkiCentrali.kopia();
    }

    void uzupełnijKumulację(Kwota kwota){
        if (kwota == null || kwota.znak() == -1) {
            throw new NieprawidłowaKwotaException("Kwota do uzupełnienia kumulacji nie może być null lub ujemna.");
        }
        kumulacja.dodaj(kwota); 
    }

    public void dajŚrodkiCentrali(Kwota środki) {
        if (środki == null || środki.znak() == -1) {
            throw new NieprawidłowaKwotaException("Środki nie mogą być null lub ujemne.");
        }
        środkiCentrali.dodaj(środki);
    }

    @Override 
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("Centrala Totolotka:\n");
        sb.append("Zaplanowanych jest ").append(String.valueOf(historiaLosowań.size()));
        sb.append(" losowań.\n");
        sb.append("Odbyło się ").append(String.valueOf(nrOstatniegoLosowania));
        sb.append(" losowań.\n");
        for (Losowanie losowanie : historiaLosowań) {
            sb.append(losowanie.toString()).append("\n");
        }
        sb.append("Środki centrali: ").append(środkiCentrali).append("\n");
        sb.append("Obecnie kumulacja wynosi ").append(kumulacja).append("\n");
        return sb.toString();
    }

    public String podajWynikiLosowania(int numerLosowania) {
        if (numerLosowania < 1 || numerLosowania > historiaLosowań.size()) {
            throw new LiczbaPozaZakresemException("Numer losowania musi być w zakresie od 1 do " + historiaLosowań.size() + ".");
        }
        Losowanie losowanie = historiaLosowań.get(numerLosowania - 1);
        return losowanie.toString();
    }
}

