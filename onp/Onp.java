import java.util.Scanner;

public class Onp {
    private static final int MAX = 503;

    public static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '^';
    }

    public static int CharToDigit(char c) {
        return c - '0';
    }

    public static int calculateRes(int a, int b, char operator) 
            throws DivisionByZeroException, IllegalArgumentException {
        switch (operator) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0) {
                    throw new DivisionByZeroException("Division by zero");
                }
                return a / b;
            default:
                throw new IllegalArgumentException("Invalid operator: " + operator);
        }
    }

    public static int scan(String s) throws IllegalArgumentException {
        try {
            CustomStack stack = new CustomStack(MAX);
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                // if c is a operator, then we perform the operation
                if (isOperator(c)) {
                    int b = stack.pop();
                    int a = stack.pop();
                    stack.push(calculateRes(a, b, c)); 
                } else if ('0' <= c && c <= '9') { // otherwise it must be a digit
                    int num = CharToDigit(c);
                    stack.push(num);
                } else throw new IllegalArgumentException("Invalid character: " + c);
            }
            int finalAns = stack.pop();
            if (!stack.is_empty()) {
                throw new IllegalArgumentException("Invalid expression");
            }
            return finalAns;
        } catch (EmptyStackException | FullStackException | DivisionByZeroException e) {
            throw new IllegalArgumentException("Illegal expression, error: " 
                                                + e.getMessage());
        }
    }

    // Sample input is in file test.in 
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) { 
            String expression = scanner.nextLine();
            if (expression.isEmpty()) {
                break;
            }
            try {
                int result = scan(expression);
                System.out.println("Result: " + result);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        } 
        scanner.close();
    }
}

class DivisionByZeroException extends Exception {
    public DivisionByZeroException(String message) {
        super(message);
    }
}

class IllegalArgumentException extends Exception {
    public IllegalArgumentException(String message) {
        super(message);
    }
}
