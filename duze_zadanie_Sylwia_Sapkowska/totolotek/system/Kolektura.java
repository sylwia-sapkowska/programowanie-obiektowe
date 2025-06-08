package totolotek.system;

import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import totolotek.gracze.Gracz;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;

public class Kolektura {
    private final int idKolektury;
    private HashSet<Kupon> kupony;
    private HashSet<Kupon> zrealizowaneKupony; 

    public Kolektura() {
        this.idKolektury = instancjaCentrali.dajLiczbęKolektur() + 1;
        this.kupony = new HashSet<>();
        this.zrealizowaneKupony = new HashSet<>();
        instancjaCentrali.dodajKolekturę(this);
    }

    public int dajIdKolektury() {
        return idKolektury;
    }

    public Kupon sprzedajKupon(Blankiet blankiet, Gracz gracz){
        if (gracz.dajŚrodki().compareTo(blankiet.cenaBlankietu()) < 0) {
            return null; // Gracz nie ma wystarczających środków, nie sprzedajemy kuponu
        }
        // jeśli blankiet chce obstawić losowania, które jeszcze nie zostało ogłoszone, to kupon
        // nie może być sprzedany.
        if (instancjaCentrali.dajNumerOstatniegoLosowania() + blankiet.dajLiczbęLosowań() - 1 >= 
            instancjaCentrali.dajNumerKolejnegoLosowania()) {
            return null; // Blankiet dotyczy losowania, które jeszcze się nie odbyło
        }
        gracz.zabierzŚrodki(blankiet.cenaBlankietu()); // Zabieramy środki gracza
        instancjaCentrali.przekażWpłatęDoBudżetu(blankiet.podatekBlankietu());
        instancjaCentrali.dajŚrodkiCentrali(blankiet.cenaBlankietu().różnica(blankiet.podatekBlankietu()));
        Kupon nowyKupon = new Kupon(instancjaCentrali.dajIdKolejnegoKuponu(), this,
                        blankiet, instancjaCentrali.dajNumerOstatniegoLosowania()+1, gracz);
        kupony.add(nowyKupon);
        List<Integer> listaLosowań = nowyKupon.dajListęLosowań();
        for (Integer idLosowania : listaLosowań) {
            if (idLosowania >= instancjaCentrali.dajNumerKolejnegoLosowania()) {
                break; // Losowanie nawet nie zostało ogłoszone, nie dodajemy zakładów
            }
            Losowanie l = instancjaCentrali.dajLosowanie(idLosowania);
            l.dodajZakłady(nowyKupon);
            l.przekażWpłatyZakładów(blankiet.cenaUdziałuWLosowaniu());
        }
        return nowyKupon;
    }

    // Metoda dla gracza, który chce kupić kupon na "chybił-trafił".
    public Kupon sprzedajKupon(Gracz gracz, int liczbaZakładów, int liczbaLosowań) {
        Blankiet blankiet = gracz.wypiszBlankiet(liczbaZakładów, liczbaLosowań);
        return sprzedajKupon(blankiet, gracz);
    }

    public boolean zrealizujWypłatę(Gracz gracz, Kupon kupon) {
        // Sprawdzana jest referencja do kuponu, zatem również wiarygodność kuponu.
        if (!kupony.contains(kupon)) {
            return false; // Kupon nie został sprzedany w tej kolekturze
        }
        if (zrealizowaneKupony.contains(kupon)) {
            return false; // Kupon już został zrealizowany
        }
        zrealizowaneKupony.add(kupon); // Dodajemy kupon do zrealizowanych
        List<Integer> losowania = kupon.dajListęLosowań();
        for (Integer idLosowania : losowania) {
            if (idLosowania > instancjaCentrali.dajNumerOstatniegoLosowania()) {
                break; // Losowanie jeszcze się nie odbyło i wszystkie następne również nie
            }
            Losowanie l = instancjaCentrali.dajLosowanie(idLosowania);
            List<Zakład> zakłady = kupon.dajZakłady();
            for (Zakład zakład : zakłady){
                int numerPuli = l.dajNumerPuli(zakład);
                if (numerPuli == 0) {
                    continue; // Brak wygranej
                }
                l.dajPulę(numerPuli).wypłaćWygraną(gracz);
            }
        }
        return true;
    }

    // Zwraca listę wszystkich sprzedanych kuponów w tej kolekturze.
    // Widoczność jest pakietowa, żeby nikt nie modyfikował tej listy bezpośrednio.
    List<Kupon> sprzedaneKupony() {
        return new ArrayList<>(kupony);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Kolektura nr ").append(idKolektury).append("\n");
        sb.append("Liczba sprzedanych kuponów: ").append(kupony.size()).append("\n");
        return sb.toString();
    }
}