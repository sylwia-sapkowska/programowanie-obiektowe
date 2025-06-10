package totolotek.gracze;

import java.util.List;

import totolotek.system.Blankiet;
import totolotek.system.Kolektura;
import totolotek.system.Zakład;
import totolotek.system.Kwota;
import totolotek.wyjątki.LiczbaPozaZakresemException;

public class GraczStałoliczbowy extends GraczRegularny {
    private List<Integer> ulubioneLiczby;

    public GraczStałoliczbowy(String imię, String nazwisko, String pesel, 
                List<Kolektura> ulubioneKolektury, List<Integer> ulubioneLiczby,
                Kwota początkowaKwota) {
        super(imię, nazwisko, pesel, ulubioneKolektury, początkowaKwota);
        this.ulubioneLiczby = ulubioneLiczby;
        if (ulubioneLiczby.size() != Zakład.LICZBA_TYPOWANYCH_LICZB) {
            throw new LiczbaPozaZakresemException("Gracz stałoliczbowy musi mieć dokładnie 6 ulubionych liczb.");
        }
    }

    @Override
    public Blankiet wypiszBlankiet() {
        // Gracz stałoliczbowy wypełnia jeden zakład z ulubionymi liczbami
        Zakład zakład = new Zakład(ulubioneLiczby, false);
        // Ten zakład bierze udział w 10 kolejnych losowaniach 
        return new Blankiet(List.of(zakład), Blankiet.MAX_LICZBA_LOSOWAŃ); 
    }
}