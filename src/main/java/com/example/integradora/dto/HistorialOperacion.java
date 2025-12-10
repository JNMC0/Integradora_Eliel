package com.example.integradora.dto;

public class HistorialOperacion {
    private String tipoOperacion;  // "CREAR", "CANCELAR", "DESPACHAR"
    private Pedido pedidoAntes;
    private Pedido pedidoDespues;

    // Constructor vacío
    public HistorialOperacion() {}

    // Constructor con parámetros
    public HistorialOperacion(String tipoOperacion, Pedido pedidoAntes, Pedido pedidoDespues) {
        this.tipoOperacion = tipoOperacion;
        this.pedidoAntes = pedidoAntes;
        this.pedidoDespues = pedidoDespues;
    }

    // Gays y Setters
    public String getTipoOperacion() {
        return tipoOperacion;
    }
    public void setTipoOperacion(String tipoOperacion) {
        this.tipoOperacion = tipoOperacion;
    }

    public Pedido getPedidoAntes() {
        return pedidoAntes;
    }
    public void setPedidoAntes(Pedido pedidoAntes) {
        this.pedidoAntes = pedidoAntes;
    }

    public Pedido getPedidoDespues() {
        return pedidoDespues;
    }
    public void setPedidoDespues(Pedido pedidoDespues) {
        this.pedidoDespues = pedidoDespues;
    }
}