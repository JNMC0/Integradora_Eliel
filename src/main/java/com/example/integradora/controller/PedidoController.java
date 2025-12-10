package com.example.integradora.controller;

import com.example.integradora.dto.PedidoRequest;
import com.example.integradora.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    // Spring de manera automatica mete el PedidoService
    @Autowired
    PedidoService service;

    @PostMapping
    public String crearPedido(@RequestBody PedidoRequest request) {
        return service.crearPedido(request);
    }

    @GetMapping
    public String listarPedidos() {
        return service.listarPedidos();
    }

    @GetMapping("/{id}")
    public String obtenerPedido(@PathVariable int id) {
        return service.obtenerPedido(id);
    }

    @DeleteMapping("/{id}")
    public String cancelarPedido(@PathVariable int id) {
        return service.cancelarPedido(id);
    }

    @PostMapping("/despachar")
    public String despacharPedido() {
        return service.despacharPedido();
    }

    @GetMapping("/estadisticas")
    public String obtenerEstadisticas() {
        return service.obtenerEstadisticas();
    }

    @GetMapping("/total-recursivo")
    public String totalRecursivo() {
        return service.totalRecursivo();
    }

    @PostMapping("/rollback")
    public String rollback() {
        return service.rollback();
    }
}