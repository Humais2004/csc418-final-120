package pk.edu.comsats.csc418;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CalculatorTest {

    private final Calculator calc = new Calculator();

    @Test
    void addsTwoNumbers() {
        assertEquals(5, calc.add(2, 3));
    }

    @Test
    void subtractsTwoNumbers() {
        assertEquals(4, calc.subtract(9, 5));
    }

    @Test
    void multipliesTwoNumbers() {
        assertEquals(12, calc.multiply(3, 4));
    }

    @Test
    void dividesTwoNumbers() {
        assertEquals(3, calc.divide(10, 3));
    }

    @Test
    void scoreOfZero() {
        assertEquals(3L, calc.score(0));
    }

    @Test
    void scoreOfFive() {
        assertEquals(29L, calc.score(5)); // E1: deliberate temporary failing assertion
    }

    @Test
    void scoreOfTen() {
        assertEquals(53L, calc.score(10));
    }

    @Test
    void divideByZeroThrows() {
        assertThrows(IllegalArgumentException.class, () -> calc.divide(1, 0));
    }
}
