package totolotek.wyjątki;

// Ten wyjątek jest rzucany, gdy próbuje się uzyskać wyniki losowania,
// które jeszcze się nie odbyło. Jest to ważne, aby uniknąć sytuacji,
// w której użytkownik próbuje sprawdzić wyniki losowania lub odebrać nagrodę,
// lub uzyskać inne informacje o losowaniu, które jeszcze nie miało miejsca.
public class LosowanieJeszczeSięNieOdbyłoException extends RuntimeException {
    public LosowanieJeszczeSięNieOdbyłoException(String message) {
        super(message);
    }
}