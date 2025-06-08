package totolotek.generator_liczb;

import java.util.List;
import totolotek.system.Zakład;
import totolotek.wyjątki.LiczbaPozaZakresemException;

// Losujemy liczby z przedziału [1, MAX_DO_TYPOWANIA], żeby zwiększyć szansę na pojawienie się wyników z jakiejś puli
// podczas testowania.
public final class TestowaMaszynaLosująca implements InterfejsLosujący {
    private final int MAX_DO_TYPOWANIA; // Maksymalna liczba do typowania

    public TestowaMaszynaLosująca(int maxDoTypowania) {
        if (maxDoTypowania < 1 || maxDoTypowania > Zakład.MAX_TYPOWANA_LICZBA) {
            throw new LiczbaPozaZakresemException("Maksymalna liczba do typowania musi być większa lub równa 1.");
        }
        MAX_DO_TYPOWANIA = maxDoTypowania;
    }

    public List<Integer> losujSześćLiczb() {
        // Losujemy 6 unikalnych liczb z zakresu 1-49
        return losujPodzbiór(1, MAX_DO_TYPOWANIA, Zakład.LICZBA_TYPOWANYCH_LICZB, false);
    }

    public Zakład losowyDobryZakład() {
        // Gracz losowy obstawia poprawne(!) zakłady na podstawie losowo wybranych liczb
        return new Zakład(losujPodzbiór(1, MAX_DO_TYPOWANIA, Zakład.LICZBA_TYPOWANYCH_LICZB, false), losujBoolean());
    }

}