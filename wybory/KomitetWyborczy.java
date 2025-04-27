public class KomitetWyborczy {
    private String nazwa;
    private Kandydat[] kandydaci;
    private int sumaryczneGlosy;

    KomitetWyborczy(String nazwa, Kandydat[] kandydaci) {
        this.nazwa = nazwa;
        this.kandydaci = kandydaci;
        przeliczGlosy();
    }

    private void przeliczGlosy() {
        sumaryczneGlosy = 0;
        for (Kandydat kandydat : kandydaci) {
            sumaryczneGlosy += kandydat.dajGlosy();
        }
    }

    public String dajNazwe() {
        return nazwa;
    }

    public int dajLiczbeKandydatow() {
        return kandydaci.length;
    }

    public Kandydat dajKandydata(int index) {
        if (index < 0 || index >= kandydaci.length) {
            throw new IllegalArgumentException("Niepoprawny indeks kandydata");
        }
        return kandydaci[index];
    }

    public int dajSumaryczneGlosy() {
        return sumaryczneGlosy;
    }
}
