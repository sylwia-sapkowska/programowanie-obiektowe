public class Iloraz implements Comparable<Iloraz> {
    private double wartosc;
    private int priorytet;

    Iloraz(double wartosc, int priorytet) {
        this.wartosc = wartosc;
        this.priorytet = priorytet;
    }

    @Override
    public int compareTo(Iloraz other){
        if (wartosc > other.wartosc) return -1;
        if (wartosc < other.wartosc) return 1;
        if (priorytet < other.priorytet) return -1;
        if (priorytet > other.priorytet) return 1;
        return 0;
    }

    public int dajPriorytet() {
        return priorytet;
    }
}