package totolotek.system;

import static totolotek.system.CentralaTotolotka.instancjaCentrali;
import java.util.ArrayList;
import java.util.List;
import totolotek.wyjątki.*;

public class Losowanie {
    private final static int PROCENT_NA_NAGRODY = 51;
    private final static int MNOŻNIK_NA_PULĘ_I = 44;
    private final static int MNOŻNIK_NA_PULĘ_II = 8;
    // Minimalna kwota na III pulę to 36 zł
    private final static Kwota MIN_KWOTA_PULI_III = new Kwota(36_00);
    // Minimalna kwota na I pulę to 2 mln zł
    private final static Kwota MIN_KWOTA_PULI_I = new Kwota(2_000_000_00);
    // Gwarantowana stała kwota na IV pulę to 24 zł
    private final static Kwota KWOTA_PULI_IV = new Kwota(24_00);
    final static int LICZBA_PUL = 4; // liczba pul wygranych w Totolotku
    private final int idLosowania;
    private Zakład wylosowaneLiczby;
    // Lista zawierająca wszystkie poprawne zakłady, które zostały złożone na to losowanie.
    private List<Zakład> zakładyDoSprawdzenia;
    // Kwota wpłat zakładów w tym losowaniu, z odliczonym już podatkiem.
    private Kwota wpłatyZakładów;
    private List<Pula> puleWygranych;

    Losowanie(int idLosowania) {
        this.idLosowania = idLosowania;
        zakładyDoSprawdzenia = new ArrayList<>();
        puleWygranych = new ArrayList<>();
        for (int i = 0; i < LICZBA_PUL; i++) {
            puleWygranych.add(new Pula(i + 1));
        }
        this.wpłatyZakładów = new Kwota(0);
    }

    Pula dajPulę(int numerPuli) {
        if (numerPuli < 1 || numerPuli > LICZBA_PUL) {
            throw new LiczbaPozaZakresemException("Numer puli musi być w zakresie od 1 do " + LICZBA_PUL + ".");
        }
        return puleWygranych.get(numerPuli - 1);
    }

    // losuje 6 zwycięskich liczb, sprawdza wszystkie zakłady, 
    // oblicza liczbę trafień w zakładach we wszystkich pulach
    void zróbLosowanie() {
        this.wylosowaneLiczby = new Zakład(instancjaCentrali.generatorLiczb.losujSześćLiczb(), false);
        for (Zakład zakład : zakładyDoSprawdzenia) {
            int numerPuli = dajNumerPuli(zakład);
            if (numerPuli == 0) continue; // brak wygranej
            dajPulę(numerPuli).zwiększLiczbęTrafień();
        }
        obliczWygrane();
    }

    // Z budżetu na to losowanie z zakładów jest (ileObecnie) pieniędzy,
    // a minimalna kwota na pulę to (minKwota).
    // Jeśli pula ma więcej trafień niż 0 oraz brakuje, to brakująca kwota 
    // jest uzupełniana najpierw z budżetu centrali totolotka, a następnie z subwencji państwowej.
    // Kwota na nagrody jest uzupełniana o brakujące środki.
    void uzupełnijŚrodkiNaPulę(int nrPuli, Kwota ileObecnie, Kwota minKwota, Kwota środkiNaNagrody){
        Pula pula = dajPulę(nrPuli);
        if (pula.dajLiczbęTrafień() == 0) {
            // nikt nie wygrał nagrody w obrębie tej puli, więc możemy od razu przekazać zyski do centrali
            instancjaCentrali.dajŚrodkiCentrali(ileObecnie);
            pula.obliczWygraną(środkiNaNagrody);
            return;
        }
        pula.przekażŚrodki(ileObecnie);
        if (ileObecnie.compareTo(minKwota) == -1) {
            Kwota brakująceŚrodki = minKwota.różnica(ileObecnie);
            instancjaCentrali.zabierzŚrodkiCentrali(brakująceŚrodki);
            środkiNaNagrody.dodaj(brakująceŚrodki);
            pula.przekażŚrodki(brakująceŚrodki);
        } 
        pula.obliczWygraną(środkiNaNagrody);
    }

    void obliczWygrane() {
        // Jeśli padła jakakolwiek szóstka, to środki z kumulacji z centrali są
        // doliczane do puli I w obecnym losowaniu.

        // 51% z wpłat idzie na środki na nagrody
        Kwota środkiNaNagrody = wpłatyZakładów.iloczyn(PROCENT_NA_NAGRODY).podziel(); 
        // Pozostałe 49% jest zyskiem centrali
        Kwota czystyZyskCentrali = wpłatyZakładów.różnica(środkiNaNagrody);
        instancjaCentrali.dajŚrodkiCentrali(czystyZyskCentrali);

        // Przekazujemy środki do odpowiednich pul, wyliczamy wygrane (zaokrąglając w dół)
        // (zatem faktycznie przekazane środki mogą być większe niż faktycznie zostanie wypłacone)
        // Faktyczna kwota zostanie odjęta od wszystkich środków na wygrane.
        // I pula otrzymuje 44% z tych środków, II pula 8%
        Kwota środkiNaIPulę = środkiNaNagrody.iloczyn(MNOŻNIK_NA_PULĘ_I).podziel();
        Kwota środkiNaIIPulę = środkiNaNagrody.iloczyn(MNOŻNIK_NA_PULĘ_II).podziel();

        // Jeśli było jakieś trafienie, to przekazujemy środki z kumulacji do puli I.
        if (dajPulę(1).dajLiczbęTrafień() > 0) {
            // przekazujemy środki do puli I
            Kwota kumulacja = instancjaCentrali.oddajKumulację();
            dajPulę(1).przekażŚrodki(kumulacja);
            środkiNaNagrody.dodaj(kumulacja);    
        }
        
        uzupełnijŚrodkiNaPulę(1, środkiNaIPulę, MIN_KWOTA_PULI_I, środkiNaNagrody);
        uzupełnijŚrodkiNaPulę(2, środkiNaIIPulę, new Kwota(0), środkiNaNagrody);

        // Każdy w IV puli otrzymuje po 24 zł.
        Kwota środkiNaIVPulę = KWOTA_PULI_IV.iloczyn(dajPulę(4).dajLiczbęTrafień());
        uzupełnijŚrodkiNaPulę(4, środkiNaNagrody, środkiNaIVPulę, środkiNaNagrody);

        // III pula otrzymuje pozostałe środki
        Kwota minimalneŚrodkiNaIIIPulę = MIN_KWOTA_PULI_III.iloczyn(dajPulę(3).dajLiczbęTrafień());
        uzupełnijŚrodkiNaPulę(3, środkiNaNagrody, minimalneŚrodkiNaIIIPulę, środkiNaNagrody);
        
        // Pozostałości przekazujemy jako zyski centrali.
        instancjaCentrali.dajŚrodkiCentrali(środkiNaNagrody);
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("Losowanie nr ").append(idLosowania).append("\n");
        if (wylosowaneLiczby == null) {
            sb.append("Losowanie jeszcze się nie odbyło.");
        } else {
            // zamodelowac wylosowane liczby jako zakład(?)
            sb.append("Wyniki: ");
            for (Integer liczba : wylosowaneLiczby.dajTypowaneLiczby()) {
                sb.append(String.format("%2d ", liczba));
            }
            for (int i = 0; i<LICZBA_PUL; i++){
                Pula pula = puleWygranych.get(i);
                sb.append("\nPula ").append(pula.dajNumerPuli()).append(": ");
                sb.append("Liczba trafień: ").append(pula.dajLiczbęTrafień()).append(", ");
                sb.append("Kwota pojedynczej wygranej: ").append(pula.dajKwotęWygranej().toString());
            }
        }
        return sb.toString();
    }

    int dajNumerPuli(Zakład zakład) {
        int trafienia = 0;
        List<Integer> szóstka = wylosowaneLiczby.dajTypowaneLiczby();
        for (Integer liczba : zakład.dajTypowaneLiczby()) {
            if (szóstka.contains(liczba)) {
                trafienia++;
            }
        }
        if (trafienia < 3) return 0; // nie ma wygranej jeśli są mniej niż 3 trafienia
        // 3 trafienia to IV pula, 4 trafienia to III pula
        // 5 trafień to II pula, 6 trafień to I pula
        return 7-trafienia; 
    }

    void dodajZakłady(Kupon kupon){
        zakładyDoSprawdzenia.addAll(kupon.dajZakłady());
    }

    void przekażWpłatyZakładów(Kwota wpłata) {
        if (wpłata == null || wpłata.znak() == -1) {
            throw new NieprawidłowaKwotaException("Kwota wpłaty nie może być null lub ujemna.");
        }
        wpłatyZakładów.dodaj(wpłata); // Dodajemy wpłatę do zakładów
    }

    public List<Integer> dajWynikiLosowania() {
        if (wylosowaneLiczby == null) {
            throw new LosowanieJeszczeSięNieOdbyłoException("Losowanie jeszcze się nie odbyło, ta metoda nie powinna była zostać wywołana.");
        }
        return wylosowaneLiczby.dajTypowaneLiczby(); // Zwracamy kopię listy wylosowanych liczb
    }

    public Kwota dajWielkośćPuli(int numerPuli) {
        if (numerPuli < 1 || numerPuli > LICZBA_PUL) {
            throw new LiczbaPozaZakresemException("Numer puli musi być w zakresie od 1 do " + LICZBA_PUL + ".");
        }
        return dajPulę(numerPuli).dajŁączneŚrodki().kopia();
    }
}