package com.example.integradora.datastructures;

public class Stack {
    private static final int CAPACITY = 100;
    private String[] elementos;
    private int top;

    public Stack() {
        this.elementos = new String[CAPACITY];
        this.top = -1;
    }

    public void push(String operacion) {
        if (top == CAPACITY - 1) {
            // Si esta llena, ignoramos le aplicamos ley de hielo
            return;
        }
        elementos[++top] = operacion;
    }

    public String pop() {
        if (isEmpty()) {
            return null;
        }
        return elementos[top--];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public String peek() {
        if (isEmpty()) {
            return null;
        }
        return elementos[top];
    }
}