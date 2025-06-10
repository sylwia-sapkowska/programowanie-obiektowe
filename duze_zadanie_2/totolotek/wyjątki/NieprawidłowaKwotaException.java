package totolotek.wyjątki;

// Ten wyjątek jest rzucany, w momencie gdy w nieodpowiedni sposób przekazywane 
// są pieniądze między centralą, kwotami w pulach, a graczami, np. gdy
// kwota jest ujemna lub przekracza dostępne środki.
public class NieprawidłowaKwotaException extends RuntimeException {
    public NieprawidłowaKwotaException(String message) {
        super(message);
    }
}
