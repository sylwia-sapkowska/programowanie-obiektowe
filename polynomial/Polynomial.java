// Ulepszone: 
// -- toString (bierze pod uwagę również spacje i ładne wypisywanie liczb ujemnych),
//    pomija współczynniki równe -1, 0, 1.
// -- konstruktor (obcina wiodące zera)      

public class Polynomial {
    double[] coefficients;
    static final double EPS = 1e-9;

    public Polynomial(double[] coefficients) throws IllegalArgumentException {
        if (coefficients == null || coefficients.length == 0){
            throw new IllegalArgumentException("Coefficients cannot be null or empty");
        }
        int last_zero = (int)coefficients.length;
        // [last_zero, coefficients.length) to najdłuższy (być może zdegenerowany) przedział, na
        // którym wszystkie współczynniki są równe 0 (z dokładnością do precyzji)
        for (int i = coefficients.length-1; i>=0; i--){
            if (Math.abs(coefficients[i]) < EPS) {
                // liczby z przedziału (-EPS, EPS) traktujemy jako zero
                last_zero = i;
            } else break;
        }
        if (last_zero == 0) {
            // wielomian zerowy będziemy reprezentować jako {0}
            this.coefficients = new double[]{0};
            return;
        }
        this.coefficients = new double[last_zero];
        // przepisujemy wartości, jednocześnie dzieląc przez współczynnik wiodący,
        // tak, by na koniec otrzymać znormalizowany wielomian
        for (int i = last_zero-1; i >= 0; i--){
            this.coefficients[i] = coefficients[i];
        }
    }

    public Polynomial add(Polynomial other) {
        double[] result = new double[Math.max(coefficients.length, other.coefficients.length)];

        for (int i = 0; i < coefficients.length; i++) {
            result[i] += coefficients[i];
        }

        for (int i = 0; i < other.coefficients.length; i++) {
            result[i] += other.coefficients[i];
        }

        return new Polynomial(result);
    }

    public double evaluate(double x) {
        double result = 0;

        for (int i = coefficients.length - 1; i >= 0; i--) {
            result = result * x + coefficients[i];
        }

        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = coefficients.length - 1; i >= 0; i--) {
            if (Math.abs(coefficients[i]) < EPS) continue;
            if (sb.length() > 0 && coefficients[i] > 0) {
                sb.append(" + ");
            }
            if (coefficients[i] < 0) {
                if (sb.length() > 0) {
                    sb.append(" - ");
                } else {
                    sb.append("-");
                }
            }
            if (i == 0 || Math.abs(Math.abs(coefficients[i]) - 1) > EPS) {
                sb.append(Math.abs(coefficients[i]));
            }
            if (i > 0) {
                sb.append("x");
            }
            if (i > 1) {
                sb.append("^").append(i);
            }
        }

        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Polynomial) {
            Polynomial other = (Polynomial)obj;
            if (other.coefficients.length != coefficients.length) {
                return false;
            }
            for (int i = 0; i<coefficients.length; i++){
                if (Math.abs(coefficients[i] - other.coefficients[i]) > EPS) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
}

