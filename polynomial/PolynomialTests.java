import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class PolynomialTests {
    private Polynomial p0, p1, p2, p3;
    static final double EPS = 1e-9;

    @BeforeEach
    void setUp() {
        p0 = new Polynomial(new double[]{0, 0});            // 0
        p1 = new Polynomial(new double[]{0, 2, 0, -4});     // -4x^3 + 2x
        p2 = new Polynomial(new double[]{-1, 2, 3, 0, 0});  // 3x^2 + 2x - 1
        p3 = new Polynomial(new double[]{4});               // 4
    }

    @Test
    void testConstructor() {
        // przyjmujemy, że liczby bliskie zeru są zerami
        assertDoesNotThrow(() -> new Polynomial(new double[]{0, 0.00000000001, 0}));    
        assertDoesNotThrow(() -> new Polynomial(new double[]{1, 2, 3})); 
        // pusta tablica jako argument
        assertThrows(IllegalArgumentException.class, () -> new Polynomial(new double[]{}));   
        // null jako argument  
        assertThrows(IllegalArgumentException.class, () -> new Polynomial(null));  
    }

    @Test
    void testToString() {
        assertEquals("", p0.toString());                                        // wypisanie wielomianu zerowego        
        assertEquals("-4.0x^3 + 2.0x", p1.toString());                          // pomijanie współczynników równych 0
        assertEquals("3.0x^2 + 2.0x - 1.0", p2.toString());                     // wypisany współczynnik 1 przy stałej
        assertEquals("4.0", p3.toString());                                     // wypisanie stałej
        assertEquals("x", new Polynomial(new double[]{0, 1}).toString());       // pomijanie współczynnika 1 przy x
        assertEquals("-x", new Polynomial(new double[]{0, -1}).toString());     // pomijanie współczynnika -1 przy x
        assertEquals("x^2 - x", new Polynomial(new double[]{0, -1, 1}).toString()); // pomijanie współczynników +-1
    }

    @Test
    void testAdd() {
        Polynomial p4 = new Polynomial(new double[]{0, 0, 0, -4});              // -4x^3
        Polynomial p5 = new Polynomial(new double[]{0, 0, 0, 4});               // 4x^3
        assertEquals("-4.0x^3 + 3.0x^2 + 4.0x - 1.0", p1.add(p2).toString());   // wielomiany różnych stopni
        assertEquals("-8.0x^3 + 2.0x", p1.add(p4).toString());                  // wielomiany tego samego stopnia
        assertEquals("3.0x^2 + 2.0x + 3.0", p2.add(p3).toString());             // wielomian niestały + stała
        assertEquals("", p0.add(p0).toString());                                // 0 + 0
        assertEquals(p1.toString(), p0.add(p1).toString());                     // 0 + (wielomian niestały)
        assertEquals(p1.toString(), p1.add(p0).toString());                     // (wielomian niestały) + 0
        assertEquals(p3.toString(), p0.add(p3).toString());                     // 0 + (stała)
        assertEquals("2.0x", p1.add(p5).toString());                            // sprawdzamy, czy wynik add nie ma zer wiodących
    }

    @Test
    void testEvaluate() {
        assertTrue(Math.abs(p0.evaluate(0)) < EPS);                           // 0(0) = 0, test wielomianu zerowego
        assertTrue(Math.abs(p0.evaluate(1)) < EPS);                           // 0(1) = 0
        assertTrue(Math.abs(p1.evaluate(1.5) + 10.5) < EPS);                  // test wielomianu niestałego
        assertTrue(Math.abs(p2.evaluate(4.0/3.0) - 7) < EPS);                   // test precyzji doubli 
        assertTrue(Math.abs(p3.evaluate(0) - 4) < EPS);                       // 4(0) = 4
        assertTrue(Math.abs(p3.evaluate(1) - 4) < EPS);                       // 4(1) = 4, test stałego wielomianu
    }
}
