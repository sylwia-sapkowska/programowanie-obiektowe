package totolotek.system;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.Objects;
import java.util.Collections;
import totolotek.wyjątki.LiczbaPozaZakresemException;

public class Zakład {
    public static final int LICZBA_TYPOWANYCH_LICZB = 6; // liczba typowanych liczb w zakładzie
    public static final int MIN_TYPOWANA_LICZBA = 1; // minimalna typowana liczba
    public static final int MAX_TYPOWANA_LICZBA = 49; // maksymalna typowana liczba
    public final static Kwota CENA_ZAKŁADU = new Kwota(3_00);
    public final static Kwota PODATEK_ZAKŁADU = new Kwota(60);
    private Set<Integer> typowaneLiczby;
    private final boolean czyAnulowany;

    public Zakład(List<Integer> typowaneLiczby, boolean czyAnulowany) {
        // Typowane liczby są niemodyfikowalne, żeby uniknąć fałszowania wyników.
        this.typowaneLiczby = Collections.unmodifiableSortedSet(new TreeSet<>(typowaneLiczby));
        // Jeśli zakład jest niepoprawny, to "sztucznie" oznaczamy go jako anulowany już z momentu tworzenia.
        if (this.typowaneLiczby.size() != LICZBA_TYPOWANYCH_LICZB) { 
            czyAnulowany = true;
        }
        for (Integer liczba : this.typowaneLiczby) {
            if (liczba < MIN_TYPOWANA_LICZBA || liczba > MAX_TYPOWANA_LICZBA) {
                throw new LiczbaPozaZakresemException("Liczby muszą być w zakresie od " + 
                        MIN_TYPOWANA_LICZBA + " do " + MAX_TYPOWANA_LICZBA + ".");
            }
        }
        this.czyAnulowany = czyAnulowany;
    }

    boolean jestPoprawny() {
        return !czyAnulowany;
    }

    // Zwracamy kopię na wszelki wypadek, aby nie modyfikować oryginału
    public List<Integer> dajTypowaneLiczby() {
        return List.copyOf(typowaneLiczby); 
    }
    
    @Override
    public String toString() {
        assert jestPoprawny() == true;
        StringBuilder sb = new StringBuilder();
        for (Integer liczba : typowaneLiczby) {
            sb.append(String.format("%2d ", liczba));
        }
        return sb.toString();
    }

    public Zakład kopia() {
        return new Zakład(List.copyOf(typowaneLiczby), czyAnulowany);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Zakład)) return false;
        Zakład other = (Zakład) obj;
        return this.typowaneLiczby.equals(other.typowaneLiczby) && this.czyAnulowany == other.czyAnulowany;
    }

    @Override
    public int hashCode() {
        return Objects.hash(typowaneLiczby, czyAnulowany);
    }
}