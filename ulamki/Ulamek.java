public class Ulamek{
    // Niezmienniki:
    // 1) licznik i mianownik są liczbami całkowitymi, mianownik > 0, licznik dowolny
    // 2) ułamek jest znormalizowany, tzn. licznik i mianownik są względnie pierwszymi
    //    liczbami całkowitymi, tzn. NWD(licznik, mianownik) = 1
    private int licznik;
    private int mianownik;

    public Ulamek(int licznik, int mianownik) {
        this.licznik = licznik;
        assert mianownik != 0 : "Mianownik nie może być zerem";
        this.mianownik = mianownik;
        Normalizuj();
    }

    private int NWD(int a, int b){
        if (a == 0) return b;
        return NWD(b % a, a);
    }

    private void Normalizuj() {
        if (mianownik < 0) {
            licznik = -licznik;
            mianownik = -mianownik;
        }
        int nwd = NWD(Math.abs(licznik), mianownik);
        licznik /= nwd;
        mianownik /= nwd;
    }

    public int getLicznik() {
        return licznik;
    }

    public int getMianownik() {
        return mianownik;
    }

    // a/b + c/d = (a*d + b*c)/(b*d), przy czym część wspólna licznika i mianownika to przynajmniej gcd(b, d) = g
    public Ulamek Dodaj(Ulamek u) {
        int g = NWD(this.mianownik, u.mianownik);
        int nowyLicznik = (u.mianownik / g) * licznik + (this.mianownik / g) * u.licznik;
        int nowyMianownik = (this.mianownik / g) * u.mianownik;
        return new Ulamek(nowyLicznik, nowyMianownik);
    }

    public Ulamek Odwroc() {
        assert licznik != 0 : "Nie można odwrócić zera";
        return new Ulamek(mianownik, licznik);
    }

    // a/b * c/d = (a*c)/(b*d), przy czym część wspólna licznika i mianownika to gcd(ac, bd) = gcd(a, d) * gcd(b, c) = g1 * g2,
    // skoro gcd(a, b) = gcd(c, d) = 1
    public Ulamek Pomnoz(Ulamek u) {
        int g1 = NWD(licznik, u.mianownik);
        int g2 = NWD(mianownik, u.licznik);
        int nowyLicznik = (licznik / g1) * (u.licznik / g2);
        int nowyMianownik = (mianownik / g2) * (u.mianownik / g1);
        return new Ulamek(nowyLicznik, nowyMianownik);
    }

    // Korzystamy tu z tożsamości A - B = (A + (-B)) 
    public Ulamek Odejmij(Ulamek u){
        u.licznik *= -1;
        Ulamek wynik = Dodaj(u);
        u.licznik *= -1;
        return wynik;
    }

    public Ulamek Podziel(Ulamek u) {
        assert u.licznik != 0 : "Nie można dzielić przez zero";
        return Pomnoz(u.Odwroc());
    }

    @Override
    public String toString() {
        if (licznik == 0) return "0";
        if (mianownik == 1) return String.valueOf(licznik);
        return licznik + "/" + mianownik;
    }

    public boolean CzyRowne(Ulamek u){
        // Skoro oba ułamki są już znormalizowane i nieskracalne, to wystarczy porównać liczniki i mianowniki
        if (licznik == u.licznik && mianownik == u.mianownik) {
            return true;
        } else {
            return false;
        }
    }

    // Metoda sprawdzająca, czy ułamek jest mniejszy od ułamka u podanego jako argument
    // Skoro oba ułamki są już znormalizowane, to a/b < c/d iff a*d < b*c
    public boolean CzyMniejsze(Ulamek u){
        if (licznik * u.mianownik < u.licznik * mianownik) {
            return true;
        } else {
            return false;
        }
    }

    // Przykladowe użycie klasy Ulamek
    public static void main(String[] args) {
        Ulamek u1 = new Ulamek(10, 20);
        Ulamek u2 = new Ulamek(4, -6);
        Ulamek u3 = new Ulamek(1, 2);
        Ulamek u4 = new Ulamek(0, -3);
        System.out.println("u1: " + u1);
        System.out.println("u2: " + u2);
        System.out.println("u3: " + u3);
        
        System.out.println("u1 + u2: " + u1.Dodaj(u2));
        System.out.println("u1 - u2: " + u1.Odejmij(u2));
        System.out.println("u1 * u3: " + u1.Pomnoz(u3));
        System.out.println("u1 / u2: " + u1.Podziel(u2));
        
        System.out.println("u1 == u2: " + u1.CzyRowne(u2));
        System.out.println("u1 < u2: " + u1.CzyMniejsze(u2));
        System.out.println("u1 < u3: " + u1.CzyMniejsze(u3));
        System.out.println("u1 == u3: " + u1.CzyRowne(u3));

        Ulamek u5 = new Ulamek(-2, 14);
        Ulamek u6 = new Ulamek(1, -6);

        System.out.println("u4: " + u4);
        System.out.println("u5: " + u5);
        System.out.println("u6: " + u6);

        System.out.println("u4 + u5: " + u4.Dodaj(u5));
        System.out.println("u5 + u6: " + u5.Dodaj(u6));
        System.out.println("u5 - u6: " + u5.Odejmij(u6));
        System.out.println("u5 * u4: " + u5.Pomnoz(u4));
        System.out.println("u5 / u4: " + u5.Podziel(u6));
        System.out.println("u5 < u6: " + u5.CzyMniejsze(u6));
    }
}