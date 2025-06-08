package totolotek.wyjątki;

// Ten wyjątek jest rzucany, gdy liczba przekazana jako argument 
// do pewnej metody nie mieści się w oczekiwanym zakresie.
public class LiczbaPozaZakresemException extends RuntimeException {
    public LiczbaPozaZakresemException(String message) {
        super(message);
    }
}