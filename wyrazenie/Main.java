public class Main{
    public static void main(String[] args) {
        Wyrazenie w1 = new Zmienna();
        Wyrazenie w2 = new Stala(3);
        Wyrazenie w3 = (w1.dodaj(w2)).pomnoz(new Stala(4)); // (x + 3) * 4
        System.out.println("Wyrazenie w3: " + w3);
        System.out.println("Wartosc w3 dla x=2: " + w3.wartosc(2));
        System.out.println("Pochodna w3: " + w3.pochodna() + "\n");

        Wyrazenie w4 = w3.pomnoz(new Sin(new Zmienna())); // sin(x) * ((x + 3) * 4)
        System.out.println("Wyrazenie w4: " + w4);
        System.out.println("Wartosc w4 dla x=2: " + w4.wartosc(2));
        System.out.println("Pochodna w4: " + w4.pochodna() + "\n");

        Wyrazenie w5 = new Stala(2).dodaj(new Stala(3)); // 2+3, testujemy dodawanie dwoch stałych
        System.out.println("Wyrazenie w5: " + w5);
        System.out.println("Wartosc w5 dla x=2: " + w5.wartosc(2) + "\n");

        Wyrazenie w6 = new Stala(2).dodaj(new Stala(3)).pomnoz(new Stala(4)); // (2+3)*4, tu razem z mnozeniem
        System.out.println("Wyrazenie w6: " + w6 + "\n");

        Wyrazenie w7 = new Zmienna().pomnoz(new Zmienna()).dodaj(new Stala(3).pomnoz(new Zmienna()));
        System.out.println("Wyrazenie w7: " + w7);
        System.out.println("Wartosc w7 dla x=2: " + w7.wartosc(2));
        System.out.println("Pochodna w7: " + w7.pochodna());
        System.out.println("Calka w7 na [0, 1]: " + w7.calka(0, 1, 100) + "\n");
    }
}