package com.example.integradora.datastructures;

import com.example.integradora.dto.Pedido;
import java.util.ArrayList;
import java.util.List;

public class Queue {
    private List<Pedido> cola = new ArrayList<>();

    public void enqueue(Pedido pedido) {
        cola.add(pedido);
    }

    public Pedido dequeue() {
        if (cola.isEmpty()) return null;
        return cola.remove(0);
    }

    public boolean isEmpty() {
        return cola.isEmpty();
    }

    public boolean removeById(int id) {
        for (int i = 0; i < cola.size(); i++) {
            if (cola.get(i).getId() == id) {
                cola.remove(i);
                return true;
            }
        }
        return false;
    }
}