public class CustomStack {
    private int ptr;
    private int[] stack;

    public CustomStack(int size) {
        this.ptr = 0;
        this.stack = new int[size];
    }

    public boolean is_full() {
        return ptr == stack.length;
    }

    public boolean is_empty() {
        return ptr == 0;
    }

    public void push(int val) throws FullStackException {
        if (is_full()) {
            throw new FullStackException("Stack is full");
        }
        stack[ptr++] = val;
    }

    public int pop() throws EmptyStackException {
        if (is_empty()) {
            throw new EmptyStackException("Stack is empty");
        }
        return stack[--ptr];
    }

    public int top() throws EmptyStackException {
        if (is_empty()) {
            throw new EmptyStackException("Stack is empty");
        }
        return stack[ptr - 1];
    }
}

class FullStackException extends Exception {
    public FullStackException(String message) {
        super(message);
    }
}

class EmptyStackException extends Exception {
    public EmptyStackException(String message) {
        super(message);
    }
}
