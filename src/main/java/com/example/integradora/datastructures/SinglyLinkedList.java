package com.example.integradora.datastructures;

import com.example.integradora.dto.Pedido;
import java.util.ArrayList;
import java.util.List;

public class SinglyLinkedList {
    private List<Pedido> lista = new ArrayList<>();

    public void add(Pedido pedido) {
        lista.add(pedido);
    }

    public Pedido findById(int id) {
        for (Pedido p : lista) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    public boolean removeById(int id) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == id) {
                lista.remove(i);
                return true;
            }
        }
        return false;
    }

    public int size() {
        return lista.size();
    }

    public Pedido[] getAll() {
        return lista.toArray(new Pedido[0]);
    }

    public double calcularMontoTotalRecursivo() {
        return calcularRecursivo(0, 0);
    }

    private double calcularRecursivo(int index, double total) {
        if (index >= lista.size()) return total;
        return calcularRecursivo(index + 1, total + lista.get(index).getMonto());
    }
}