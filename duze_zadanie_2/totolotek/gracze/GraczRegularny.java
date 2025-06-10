package totolotek.gracze;

import java.util.List;
import totolotek.system.*;

// Gracz regularny to gracz, który ma swoje ulubione kolektury.
public abstract class GraczRegularny extends Gracz {
    private List<Kolektura> ulubioneKolektury;
    private int nrOstKolektury = 0;

    public GraczRegularny(String imię, String nazwisko, String pesel, List<Kolektura> ulubioneKolektury, Kwota początkowaKwota) {
        super(imię, nazwisko, pesel, początkowaKwota);
        this.ulubioneKolektury = ulubioneKolektury;
    }

    public Kupon kupKupon() {
        Kolektura kolektura = ulubioneKolektury.get(nrOstKolektury);
        // Przesuwamy cyklicznie indeks ulubionej kolektury
        nrOstKolektury = (nrOstKolektury + 1) % ulubioneKolektury.size();
        Blankiet blankiet = wypiszBlankiet();
        if (blankiet == null) return null; // Gdy blankiet nie został wypisany, nie kupujemy kuponu
        // (dotyczy gracza stałoblankietowego, który kupuje kupon co określoną liczbę losowań)
        Kupon nowyKupon = kolektura.sprzedajKupon(blankiet, this);
        if (nowyKupon != null) {
            kupony.add(nowyKupon);
            return nowyKupon;
        } else {
            // nie udało się kupić kuponu;
            return null;
        }
    }
}