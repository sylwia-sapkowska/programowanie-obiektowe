import java.util.Arrays;

public class KomisjaWyborcza {
    private int liczbaMandatow;
    private int progWyborczy;
    private KomitetWyborczy[] komitety;

    public KomisjaWyborcza(int liczbaMandatow, int progWyborczy, KomitetWyborczy[] komitety) {
        this.liczbaMandatow = liczbaMandatow;
        this.progWyborczy = progWyborczy;
        this.komitety = komitety;
    }

    private int wszystkieGlosy() {
        int suma = 0;
        for (KomitetWyborczy komitet : komitety) {
            suma += komitet.dajSumaryczneGlosy();
        }
        return suma;
    }

    private KomitetWyborczy[] znajdzKomitetyZProgiem(int glosy){
        int ileKomitetow = 0;
        for (int i = 0; i<komitety.length; i++){
            if (100 * komitety[i].dajSumaryczneGlosy() >= progWyborczy * glosy){
                ileKomitetow++;
            } else {
                powiadomKomitet(komitety[i], 0);
            }
        }
        KomitetWyborczy[] komitetyZProgiem = new KomitetWyborczy[ileKomitetow];
        int j = 0;
        for (int i = 0; i<komitety.length; i++){
            if (100 * komitety[i].dajSumaryczneGlosy() >= progWyborczy * glosy){
                komitetyZProgiem[j] = komitety[i];
                j++;
            }
        }
        return komitetyZProgiem;
    }

    public void rozdajMandaty(){
        int glosy = wszystkieGlosy();
        KomitetWyborczy[] komitetyZGlosami = znajdzKomitetyZProgiem(glosy);
        Iloraz[] ilorazy = new Iloraz[komitetyZGlosami.length * liczbaMandatow];
        for (int i = 0; i < komitetyZGlosami.length; i++) {
            for (int j = 0; j < liczbaMandatow; j++) {
                ilorazy[i * liczbaMandatow + j] = new Iloraz((double)komitetyZGlosami[i].dajSumaryczneGlosy() / (double)(j+1), i);
            }
        }
        Arrays.sort(ilorazy);
        int[] zliczMandaty = new int[komitetyZGlosami.length];
        for (int i = 0; i < liczbaMandatow; i++) {
            zliczMandaty[ilorazy[i].dajPriorytet()]++;
        }
        for (int i = 0; i < komitetyZGlosami.length; i++) {
            powiadomKomitet(komitetyZGlosami[i], zliczMandaty[i]);
        }
    }

    private void powiadomKomitet(KomitetWyborczy komitet, int mandaty) {
        System.out.println("Komitet " + komitet.dajNazwe() + " otrzymuje " + mandaty + " mandatów.");
        Iloraz[] ilorazy = new Iloraz[komitet.dajLiczbeKandydatow()];
        for (int i = 0; i < komitet.dajLiczbeKandydatow(); i++) {
            Kandydat kandydat = komitet.dajKandydata(i);
            ilorazy[i] = new Iloraz((double)kandydat.dajGlosy(), i);
        }
        Arrays.sort(ilorazy);
        for (int i = 0; i< mandaty; i++){
            dostalMandat(komitet.dajKandydata(ilorazy[i].dajPriorytet()));
        } 
        for (int i = mandaty; i<komitet.dajLiczbeKandydatow(); i++){
            nieDostalMandatu(komitet.dajKandydata(ilorazy[i].dajPriorytet()));
        }
    }

    private void dostalMandat(Kandydat kandydat) {
        System.out.println("Kandydat " + kandydat.dajNazwisko() + " otrzymuje mandat.");
    }

    private void nieDostalMandatu(Kandydat kandydat) {
        System.out.println("Kandydat " + kandydat.dajNazwisko() + " nie otrzymuje mandatu.");
    }
}

