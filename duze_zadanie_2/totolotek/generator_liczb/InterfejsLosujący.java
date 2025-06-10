package totolotek.generator_liczb;

import java.util.List;
import totolotek.system.Zakład;
import totolotek.wyjątki.LiczbaPozaZakresemException;
import java.util.ArrayList;
import java.util.Random;

public interface InterfejsLosujący {
    // Interfejs definiujący metody losowania liczb, podzbiorów i zakładów do gry w Totolotka.
    
    public default int losujLiczbę(int min, int max) {
        if (min > max) {
            throw new LiczbaPozaZakresemException("Minimum nie może być większe niż maksimum.");
        }
        Random random = new Random();
        return random.nextInt(max - min + 1) + min;
    }

    public default List<Integer> losujPodzbiór(int min, int max, int rozmiar, boolean czyDuplikaty) {
        if (rozmiar < 0 || (czyDuplikaty == false && rozmiar > max-min+1)) {
            throw new LiczbaPozaZakresemException("Nieprawidłowy rozmiar podzbioru.");
        }
        Random random = new Random();
        List<Integer> podzbiór = new ArrayList<>();
        while (podzbiór.size() < rozmiar) {
            int number = random.nextInt(max - min + 1) + min;
            if (czyDuplikaty || !podzbiór.contains(number)) {
                podzbiór.add(number);
            }
        }
        podzbiór.sort(Integer::compareTo);
        return podzbiór;
    }
    
    List<Integer> losujSześćLiczb();

    public default boolean losujBoolean() {
        Random random = new Random();
        return random.nextBoolean();
    }
    
    Zakład losowyDobryZakład();
    
    public default Zakład losowyZakład() {
        // Gracz losowy obstawia zakłady, które mogą być poprawne lub niepoprawne
        // zaznacza losowy podzbiór liczb z zakresu 1-49
        return new Zakład(losujPodzbiór(1, Zakład.MAX_TYPOWANA_LICZBA, 
            losujLiczbę(0, Zakład.MAX_TYPOWANA_LICZBA), false), losujBoolean());
    }
}