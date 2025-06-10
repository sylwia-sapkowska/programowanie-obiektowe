package totolotek.gracze;

import totolotek.system.*;
import totolotek.wyjątki.LiczbaPozaZakresemException;

import java.util.List;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;

public class GraczStałoblankietowy extends GraczRegularny {
    // Gracz stałoblankietowy kupuje kupon co określoną liczbę losowań
    private final int częstotliwość;
    private int nrOstatniegoLosowania = -1;
    private Blankiet ulubionyBlankiet;

    public GraczStałoblankietowy(String imię, String nazwisko, String pesel, 
                                  List<Kolektura> ulubioneKolektury, int częstotliwość,
                                  Blankiet ulubionyBlankiet, Kwota początkowaKwota) {
        super(imię, nazwisko, pesel, ulubioneKolektury, początkowaKwota);
        if (częstotliwość <= 0) {
            throw new LiczbaPozaZakresemException("Częstotliwość musi być większa niż 0.");
        }
        this.częstotliwość = częstotliwość;
        this.ulubionyBlankiet = ulubionyBlankiet;
    }

    @Override
    public Blankiet wypiszBlankiet() {
        if (nrOstatniegoLosowania != -1 && instancjaCentrali.dajNumerKolejnegoLosowania() - nrOstatniegoLosowania != częstotliwość) {
            // Jeśli częstotliwość nie została zachowana, to nie wypisujemy blankietu
            return null;
        }
        nrOstatniegoLosowania = instancjaCentrali.dajNumerKolejnegoLosowania();
        return ulubionyBlankiet; // Zwracamy ulubiony blankiet
    }

    @Override
    public void powiadomGracza(int numerLosowania){
        for (Kupon kupon : kupony) {
            int idOstatniegoLosowania = kupon.dajNumerOstatniegoLosowania();
            // jeśli wszystkie losowania w kuponie się już wydarzyły,
            // to gracz może pójść do kolektury i odebrać wygraną
            if (idOstatniegoLosowania == numerLosowania) {
                kupon.dajKolekturę().zrealizujWypłatę(this, kupon);
            }
        }
        // W przypadku gracza stałoblankietowego, jeśli minęło wystarczająco dużo czasu
        // od ostatniego losowania, w którym brał udział, to kupuje nowy blankiet.
        if (nrOstatniegoLosowania != -1 && 
            instancjaCentrali.dajNumerKolejnegoLosowania() - nrOstatniegoLosowania == częstotliwość) {
            // Jeśli nadeszła pora na zakup nowego blankietu
            kupKupon();
        }
    }
}