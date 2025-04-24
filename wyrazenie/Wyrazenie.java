abstract class Wyrazenie {
    protected String korzen;

    protected Wyrazenie(String korzen){
        this.korzen = korzen;
    }

    abstract public double wartosc(double x);

    abstract public Wyrazenie pochodna();

    // Całka numeryczna, przybliżamy całkę na [a, b] dzieląc go na n części 
    // i traktując każdą z nich jako prostokąt o wysokości równej wartości funkcji.
    public double calka(double a, double b, int n){
        double dx = (b - a) / n;
        double suma = 0;
        for (int i = 0; i < n; i++){
            suma += wartosc(a + i * dx) * dx;
        }
        return suma;
    }

    // Skoro ta funkcja została wywołana, to znaczy, że obiekt nie jest stałą -> 
    // możemy spróbować wywołać funkcję z zamienionymi argumentami
    // analogicznie niżej wszystko zostało zdefiniowane dla dodawania 
    // (jeśli jednym z argumentów jest stała, to zachowujemy tą informację)
    public Wyrazenie pomnoz(Wyrazenie w){
        return w.pomnozZamienione(this);
    }

    public Wyrazenie dodaj(Wyrazenie w){
        return w.dodajZamienione(this);
    }

    public Wyrazenie pomnozZamienione(Wyrazenie w){
        return new Mnozenie(this, w);
    }

    public Wyrazenie dodajZamienione(Wyrazenie w){
        return new Dodawanie(this, w);
    }

    public Wyrazenie dodajZamienioneDoStalej(Stala s){
        return new Dodawanie(s, this);
    }

    public Wyrazenie pomnozZamienioneDoStalej(Stala s){
        return new Mnozenie(s, this);
    }

    public int priorytet() {
        return 2000;
    }
}

class Zmienna extends Wyrazenie{
    public Zmienna(){
        super("x");
    }

    @Override
    public double wartosc(double x){
        return x;
    }

    @Override 
    public Wyrazenie pochodna(){
        return new Stala(1);
    }

    @Override 
    public String toString(){
        return "x";
    }
}

class Stala extends Wyrazenie{
    private double wartosc;
    
    public Stala(double w){
        super(Double.toString(w));
        wartosc = w;
    }

    @Override
    public double wartosc(double x){
        return wartosc;
    }

    @Override 
    public Wyrazenie pochodna(){
        return new Stala(0);
    }

    @Override
    public Wyrazenie pomnoz(Wyrazenie w){ 
        if (wartosc == 0) {  // 0 * w = 0
            return new Stala(0);
        } else if (wartosc == 1){ // 1 * w = w
            return w;
        } else {
            return w.pomnozZamienioneDoStalej(this);
        }
    }

    @Override
    public Wyrazenie pomnozZamienione(Wyrazenie w){
        if (wartosc == 0) {
            return new Stala(0);
        } else if (wartosc == 1){ 
            return w;
        } else {
            return w.pomnozZamienioneDoStalej(this);
        }
    }

    @Override
    public Wyrazenie pomnozZamienioneDoStalej(Stala s){
        return new Stala(s.wartosc * this.wartosc);
    }

    @Override
    public Wyrazenie dodaj(Wyrazenie w){
        if (wartosc == 0) { // 0 + w = w
            return w;
        } else {
            return w.dodajZamienioneDoStalej(this);
        }
    }

    @Override
    public Wyrazenie dodajZamienione(Wyrazenie w){
        if (wartosc == 0) {
            return w;
        } else {
            return w.dodajZamienioneDoStalej(this);
        }
    }

    @Override
    public Wyrazenie dodajZamienioneDoStalej(Stala s){
        return new Stala(s.wartosc + this.wartosc);
    }

    @Override 
    public String toString(){
        return Double.toString(wartosc);
    }
}

abstract class Wyr2Arg extends Wyrazenie {
    protected Wyrazenie lewe, prawe;

    public Wyr2Arg(Wyrazenie lewe, Wyrazenie prawe, String korzen){
        super(korzen);
        this.lewe = lewe;
        this.prawe = prawe;
    }

    @Override 
    public String toString() {
        String L = lewe.toString();
        String R = prawe.toString();
        if (priorytet() >= lewe.priorytet()) {
            L = "(" + L + ")";
        }
        if (priorytet() >= prawe.priorytet()){
            R = "(" + R + ")";
        }
        return L + " " + korzen + " " + R;
    }
}

abstract class Funkcja extends Wyrazenie {
    protected Wyrazenie podWyrazenie;

    Funkcja(Wyrazenie podWyrazenie, String korzen){
        super(korzen);
        this.podWyrazenie = podWyrazenie;
    }
}

class Sin extends Funkcja{
    public Sin(Wyrazenie podWyrazenie){
        super(podWyrazenie, "sin");
    }

    public double wartosc(double x){
        return Math.sin(podWyrazenie.wartosc(x));
    }

    // sin(w(x))' = w'(x) * cos(w(x))
    public Wyrazenie pochodna() {
        return podWyrazenie.pochodna().pomnoz(new Cos(podWyrazenie));
    }

    @Override
    public String toString() {
        return "sin(" + podWyrazenie + ")";
    }
}

class Cos extends Funkcja{
    public Cos(Wyrazenie podWyrazenie){
        super(podWyrazenie, "cos");
    }

    public double wartosc(double x){
        return Math.cos(podWyrazenie.wartosc(x));
    }

    // cos(w(x))' = w'(x) * -sin(w(x))
    public Wyrazenie pochodna() {
        return podWyrazenie.pochodna().pomnoz((new Sin(podWyrazenie)).pomnoz(new Stala(-1)));
    }

    @Override
    public String toString() {
        return "cos(" + podWyrazenie + ")";
    }
}

class Mnozenie extends Wyr2Arg {
    public Mnozenie(Wyrazenie lewe, Wyrazenie prawe){
        super(lewe, prawe, "*");
    }

    public double wartosc(double x){
        return lewe.wartosc(x) * prawe.wartosc(x);
    }

    // (w1(x) * w2(x))' = w1'(x) * w2(x) + w1(x) * w2'(x)
    public Wyrazenie pochodna(){
        Wyrazenie lewy_skladnik = lewe.pochodna().pomnoz(prawe);
        Wyrazenie prawy_skladnik = lewe.pomnoz(prawe.pochodna());
        return lewy_skladnik.dodaj(prawy_skladnik);
    }

    @Override 
    public int priorytet() {
        return 1000;
    }
}

class Dodawanie extends Wyr2Arg {
    public Dodawanie(Wyrazenie lewe, Wyrazenie prawe){
        super(lewe, prawe, "+");
    }

    public double wartosc(double x){
        return lewe.wartosc(x) + prawe.wartosc(x);
    }

    // (w1(x) + w2(x))' = w1'(x) + w2'(x)
    public Wyrazenie pochodna(){
        return lewe.pochodna().dodaj(prawe.pochodna());
    }

    @Override 
    public int priorytet() {
        return 500;
    }
}