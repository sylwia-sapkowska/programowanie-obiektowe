package totolotek.system;
import totolotek.wyjątki.NieprawidłowaKwotaException;

public class BudżetPaństwa{
    private Kwota zebranyPodatek;
    private Kwota przekazaneSubwencje;
    
    public BudżetPaństwa() {
        this.zebranyPodatek = new Kwota(0);
        this.przekazaneSubwencje = new Kwota(0);
    }

    public Kwota dajZebranyPodatek() {
        return zebranyPodatek.kopia();
    }

    public Kwota dajPrzekazaneSubwencje() {
        return przekazaneSubwencje.kopia();
    }

    void zarejestrujPodatek(Kwota podatek) {
        if (podatek == null || podatek.znak() == -1) {
            throw new NieprawidłowaKwotaException("Podatek nie może być null lub ujemny.");
        }
        zebranyPodatek.dodaj(podatek);
    }

    void przekażSubwencję(Kwota subwencja) {
        if (subwencja == null || subwencja.znak() == -1) {
            throw new NieprawidłowaKwotaException("Subwencja nie może być null lub ujemna.");
        }
        przekazaneSubwencje.dodaj(subwencja);
    }

    @Override
    public String toString() {
        return "Budżet Państwa: " +
               "Zebrany podatek: " + zebranyPodatek.toString() +
               ", Przekazane subwencje: " + przekazaneSubwencje.toString();
    }
}