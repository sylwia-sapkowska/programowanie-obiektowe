package totolotek.system;
import static totolotek.system.CentralaTotolotka.instancjaCentrali;
import totolotek.gracze.Gracz;
import totolotek.wyjątki.*;

// Klasa Pula reprezentuje jedną pulę wygranych w losowaniu Totolotka
// w danym konkretnym losowaniu. 
// Łączne środki w puli mają już odliczony podatek wynikający z zakupu kuponu.
// Jeśli gracz odbiera wysoką nagrodę, to tutaj odliczany jest podatek.  
// Pula jest tworzona jedynie na potrzeby losowania, więc ma widoczność pakietową.
class Pula {
    private static final Kwota PROG_PODATKOWY = new Kwota(2280_00); // 2280 zł
    private static final int MNOZNIK_PODATKU = 10; // 10% podatku 
    private Kwota łączneŚrodki; 
    private int numerPuli; 
    private int liczbaTrafień;
    private Kwota kwotaWygranej;

    Pula(int numerPuli) {
        if (numerPuli < 1 || numerPuli > Losowanie.LICZBA_PUL) {
            throw new LiczbaPozaZakresemException("Numer puli musi być w zakresie od 1 do 6.");
        }
        this.numerPuli = numerPuli;
        this.liczbaTrafień = 0;
        // Początkowo pula jest pusta
        this.łączneŚrodki = new Kwota(0); 
        // Jeśli kwota wygranej nie została jeszcze obliczona, to jest ustawiona na null
        this.kwotaWygranej = null; 
    }

    int dajNumerPuli() {
        return numerPuli;
    }

    int dajLiczbęTrafień() {
        return liczbaTrafień;
    }

    Kwota dajŁączneŚrodki() {
        return łączneŚrodki.kopia();
    }

    Kwota dajKwotęWygranej() {
        if (kwotaWygranej == null) {
            throw new LosowanieJeszczeSięNieOdbyłoException("Kwota wygranej nie została jeszcze obliczona.");
        }
        return kwotaWygranej.kopia();
    }

    void zwiększLiczbęTrafień() {
        liczbaTrafień++;
    }

    void przekażŚrodki(Kwota ilePrzekazano) {
        if (ilePrzekazano == null || ilePrzekazano.znak() == -1) {
            throw new NieprawidłowaKwotaException("Kwota do przekazania nie może być null lub ujemna.");
        }
        łączneŚrodki.dodaj(ilePrzekazano); // Dodajemy środki do puli
    }

    // Metoda do przekazywania środków na nagrodę
    // Przyjmuje kwotę środków na nagrodę oraz jej część, która zostaje tu przekazana
    // Oblicza kwotę wygranej oraz aktualizuje
    void przekażŚrodkiObliczWygraną(Kwota środkiNaNagrodę, Kwota ilePrzekazano) {
        if (środkiNaNagrodę == null || środkiNaNagrodę.znak() == -1) {
            throw new NieprawidłowaKwotaException("Środki na nagrodę nie mogą być null lub ujemne.");
        }
        if (ilePrzekazano == null || ilePrzekazano.znak() == -1) {
            throw new NieprawidłowaKwotaException("Kwota do przekazania nie może być null lub ujemna.");
        }
        łączneŚrodki.dodaj(ilePrzekazano); // Dodajemy środki do puli
        obliczKwotęWygranej(); // Obliczamy kwotę wygranej przed dodaniem środków
        // Ze względu na zaokrąglanie w dół, naprawdę potrzebna kwota może być mniejsza niż ta, 
        // która została łącznie przekazana do puli.
        Kwota ileNaprawdęPotrzebne = kwotaWygranej.iloczyn(liczbaTrafień);
        if (ileNaprawdęPotrzebne.compareTo(ilePrzekazano) > 0) {
            throw new NieprawidłowaKwotaException("Niemożliwe, ze względu na zaokrąglanie w dół, naprawdę potrzebna kwota może być mniejsza niż ta, " + 
                                "która została łącznie przekazana do puli.");
        }
        łączneŚrodki = ileNaprawdęPotrzebne;
        // Aktualizujemy pozostałe środki tego losowania, które zostaną wykorzystane na inne pule nagród
        środkiNaNagrodę.odejmij(ileNaprawdęPotrzebne); // Odejmujemy środki z puli nagród
    }

    void obliczKwotęWygranej() {
        if (liczbaTrafień == 0) {
            kwotaWygranej = new Kwota(0);
        } else {
            // Wyliczamy kwotę wygranej na podstawie liczby trafień i środków w puli
            kwotaWygranej = łączneŚrodki.podziel(liczbaTrafień);
        }
    }

    void wypłaćWygraną(Gracz gracz) {
        if (kwotaWygranej == null || kwotaWygranej.znak() == -1) {
            throw new LosowanieJeszczeSięNieOdbyłoException("Kwota wygranej jest pusta lub nie została obliczona.");
        }
        if (kwotaWygranej == null) {
            throw new LosowanieJeszczeSięNieOdbyłoException("Kwota wygranej nie została jeszcze obliczona, " + 
                        "więc ta metoda nie powinna była zostać wywołana.");
        }
        if (kwotaWygranej.compareTo(PROG_PODATKOWY) >= 0) {
            // Jeśli kwota wygranej przekracza próg podatkowy, to naliczamy podatek
            Kwota podatek = kwotaWygranej.iloczyn(MNOZNIK_PODATKU).podziel();
            gracz.zabierzŚrodki(podatek); // Zabieramy podatek od gracza
            łączneŚrodki.odejmij(podatek); // Odejmujemy podatek z puli
            // Przekazujemy podatek do budżetu państwa
            instancjaCentrali.przekażWpłatęDoBudżetu(podatek);
        }
        gracz.dodajŚrodki(kwotaWygranej);
        łączneŚrodki.odejmij(kwotaWygranej); // Odejmujemy środki z puli
    }
}