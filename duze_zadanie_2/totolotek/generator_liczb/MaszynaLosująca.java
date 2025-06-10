package totolotek.generator_liczb;
import java.util.List;
import totolotek.system.Zakład;

public class MaszynaLosująca implements InterfejsLosujący {
    public List<Integer> losujSześćLiczb() {
        // Losujemy 6 unikalnych liczb z zakresu 1-49
        return losujPodzbiór(1, Zakład.MAX_TYPOWANA_LICZBA, Zakład.LICZBA_TYPOWANYCH_LICZB, false);
    }

    public Zakład losowyDobryZakład() {
        // Gracz losowy obstawia poprawne(!) zakłady na podstawie losowo wybranych liczb
        return new Zakład(losujPodzbiór(1, Zakład.MAX_TYPOWANA_LICZBA, 
                Zakład.LICZBA_TYPOWANYCH_LICZB, false), losujBoolean());
    }
}