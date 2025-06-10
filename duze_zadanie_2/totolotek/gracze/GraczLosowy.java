package totolotek.gracze;

import java.util.List;
import totolotek.system.*;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;

public class GraczLosowy extends Gracz {
    private static int MAX_KWOTA_GRACZA_LOSOWEGO = 1_000_000_00; // Maksymalna kwota, jaką może mieć gracz losowy
    private static int MAX_LICZBA_KUPONÓW = 100; // Maksymalna liczba kuponów, które gracz losowy może kupić na raz

    public GraczLosowy(String imię, String nazwisko, String pesel) {
        super(imię, nazwisko, pesel, new Kwota(0));
        // Gracz losowy zaczyna z losową kwotą pieniędzy mniejszą niż 1 mln zł
        dodajŚrodki(new Kwota(instancjaCentrali.generatorLiczb.losujLiczbę(0, MAX_KWOTA_GRACZA_LOSOWEGO)));
    }

    @Override
    public String toString() {
        return "Gracz losowy: " + super.toString();
    }

    public List<Kupon> kupKupony() {
        int liczbaKuponów = instancjaCentrali.generatorLiczb.losujLiczbę(1, MAX_LICZBA_KUPONÓW);
        for (int i = 0; i < liczbaKuponów; i++) {
            Kupon kupon = kupKupon();
            if (kupon != null) {
                kupony.add(kupKupon());
            }
        }
        return kupony;
    }

    @Override
    public Kupon kupKupon() {
        // Losujemy kolekturę
        int liczbaKolektur = instancjaCentrali.dajLiczbęKolektur();
        int idKolektury = instancjaCentrali.generatorLiczb.losujLiczbę(1, liczbaKolektur);
        Kolektura kolektura = instancjaCentrali.dajKolekturę(idKolektury);
        int liczbaLosowań = instancjaCentrali.generatorLiczb.losujLiczbę(1, Blankiet.MAX_LICZBA_LOSOWAŃ); // Losujemy liczbę losowań od 1 do 10
        int liczbaZakładów = instancjaCentrali.generatorLiczb.losujLiczbę(1, Blankiet.MAX_ZAKŁADY); // Losujemy liczbę zakładów od 1 do 8
        Kupon kupon = kolektura.sprzedajKupon(this, liczbaZakładów, liczbaLosowań);
        return kupon;
    } 
}