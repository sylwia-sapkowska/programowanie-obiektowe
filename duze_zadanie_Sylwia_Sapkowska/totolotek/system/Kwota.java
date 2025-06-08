package totolotek.system;

import java.math.BigInteger;

import totolotek.wyjątki.LiczbaPozaZakresemException;

// Kwota to klasa reprezentująca kwotę jako liczbę całkowitą w groszach.
public class Kwota implements Comparable<Kwota> {
    private static final BigInteger STO = BigInteger.valueOf(100);
    private BigInteger wartość;

    public Kwota(long wartość) {
        this.wartość = BigInteger.valueOf(wartość);
    }

    public Kwota(String wartość) {
        this.wartość = new BigInteger(wartość);
    }

    public Kwota(BigInteger wartość) {
        this.wartość = wartość;
    }

    // Wszystkie publiczne operacje modyfikujące kwotę przyjmują jako argument również kwotę.
    public void dodaj(Kwota other) {
        this.wartość = this.wartość.add(other.wartość);
    }

    public void odejmij(Kwota other) {
        this.wartość = this.wartość.subtract(other.wartość);
    }

    void ustawWartość(BigInteger nowaWartość) {
        this.wartość = nowaWartość;
    }

    public java.math.BigInteger dajWartość() {
        return this.wartość;
    }

    public Kwota podziel(int dzielnik) {
        if (dzielnik <= 0) {
            throw new LiczbaPozaZakresemException("Dzielnik musi być większy niż 0.");
        }
        return new Kwota(this.wartość.divide(BigInteger.valueOf(dzielnik)));
    }

    public Kwota suma(Kwota other) {
        return new Kwota(this.wartość.add(other.wartość));
    }

    public Kwota podziel() {
        return new Kwota(this.wartość.divide(STO));
    }

    public Kwota iloczyn(int mnożnik) {
        return new Kwota(this.wartość.multiply(BigInteger.valueOf(mnożnik)));
    }

    @Override
    public String toString() {
        return wartość.divide(STO).toString() + " zł " + 
            String.format("%02d", wartość.remainder(STO).intValue()) + " gr";
    }

    @Override
    public int compareTo(Kwota other) {
        return this.wartość.compareTo(other.wartość);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Kwota)) return false;
        Kwota other = (Kwota) obj;
        return this.wartość.equals(other.wartość);
    }

    @Override
    public int hashCode() {
        return wartość.hashCode();
    }

    public Kwota różnica(Kwota other) {
        return new Kwota(this.wartość.subtract(other.wartość));
    }

    // Zwraca znak kwoty: 1 dla dodatniej, -1 dla ujemnej, 0 dla zera
    public int znak() {
        if (this.wartość.signum() > 0) {
            return 1; 
        } else if (this.wartość.signum() < 0) {
            return -1;
        } else {
            return 0; 
        }
    }

    public Kwota kopia(){
        return new Kwota(this.wartość);
    }
}