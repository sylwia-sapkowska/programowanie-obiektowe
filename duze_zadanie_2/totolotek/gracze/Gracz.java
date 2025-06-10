package totolotek.gracze;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import totolotek.system.*;
import totolotek.wyjątki.NieprawidłowaKwotaException;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;

public abstract class Gracz {
    protected final String imię, nazwisko, PESEL;
    protected Kwota środki;
    protected List<Kupon> kupony;

    public Gracz(String imię, String nazwisko, String PESEL, Kwota początkowaKwota) {
        this.imię = imię;
        this.nazwisko = nazwisko;
        this.PESEL = PESEL;
        this.środki = początkowaKwota.kopia();
        this.środki = new Kwota(0);
        this.kupony = new ArrayList<>();
    }

    public void dodajŚrodki(Kwota kwota) {
        if (kwota == null || kwota.znak() == -1) {
            throw new NieprawidłowaKwotaException("Kwota musi być nieujemna.");
        }
        // kwota musi byc dodatnia, zeby nikt nie zabierał komuś innemu przypadkiem
        this.środki.dodaj(kwota);
    }

    public void zabierzŚrodki(Kwota kwota) {
        if (kwota == null || kwota.znak() == -1) {
            throw new NieprawidłowaKwotaException("Kwota musi być nieujemna.");
        }
        środki.odejmij(kwota);
    }

    public Blankiet wypiszBlankiet() {
        int liczbaZakładów = instancjaCentrali.generatorLiczb.losujLiczbę(1, Blankiet.MAX_ZAKŁADY); // Losujemy liczbę zakładów od 1 do 8
        int liczbaLosowań = instancjaCentrali.generatorLiczb.losujLiczbę(1, Blankiet.MAX_LICZBA_LOSOWAŃ); // Losujemy liczbę losowań od 1 do 10
        return wypiszBlankiet(liczbaZakładów, liczbaLosowań);
    }

    // Zakładam, że jeśli gracz chce kupić kupon na chybił-trafił, to nie jest 
    // żadnego ze specjalnych typów (ponieważ to by było sprzeczne z logiką jego zachowania)
    public Blankiet wypiszBlankiet(int liczbaZakładów, int liczbaLosowań){
        List<Zakład> zakłady = new ArrayList<>();
        for (int i = 0; i < liczbaZakładów; i++) {
            zakłady.add(instancjaCentrali.generatorLiczb.losowyDobryZakład());
        }
        return new Blankiet(zakłady, liczbaLosowań);
    }

    public abstract Kupon kupKupon();

    // zwracamy kopię, żeby nie modyfikować oryginału
    public Kwota dajŚrodki() {
        return środki.kopia(); 
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("Gracz: ").append(imię).append(" ").append(nazwisko)
          .append(", PESEL: ").append(PESEL)
          .append(", Środki: ").append(środki.toString())
          .append(", Liczba kuponów: ").append(kupony.size());
        sb.append("\nIdentyfikatory kupionych kuponów: ");
        for (Kupon kupon : kupony) {
            sb.append(kupon.dajIdentyfikator()).append(" ");
        }
        return sb.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(imię, nazwisko, PESEL);
    }

    // Metoda, która powiadamia gracza, że losowanie o danym numerze się odbyło.
    // Teraz gracz może sprawdzić, czy jego kupony wygrały i odebrać ewentualną wygraną.
    // W przypadku gracza stałoblankietowego, może on również kupić nowe kupony.
    public void powiadomGracza(int numerLosowania){
        for (Kupon kupon : kupony) {
            int idOstatniegoLosowania = kupon.dajNumerOstatniegoLosowania();
            // jeśli wszystkie losowania w kuponie się już wydarzyły,
            // to gracz może pójść do kolektury i odebrać wygraną
            if (idOstatniegoLosowania == numerLosowania) {
                kupon.dajKolekturę().zrealizujWypłatę(this, kupon);
            }
        }
    }
}