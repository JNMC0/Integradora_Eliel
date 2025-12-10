package com.example.integradora.service;

import com.example.integradora.datastructures.Queue;
import com.example.integradora.datastructures.SinglyLinkedList;
import com.example.integradora.datastructures.Stack;
import com.example.integradora.dto.*;
import org.springframework.stereotype.Service;

@Service
public class PedidoService {
    private SinglyLinkedList pedidosList = new SinglyLinkedList();
    private Queue pedidosQueue = new Queue();
    private Stack historialStack = new Stack();
    private int siguienteId = 1;

    // 4.1. Registrar un nuevo pedido
    public String crearPedido(PedidoRequest request) {
        // VALIDACIONES if al fallo
        if (request.getNombreCliente() == null || request.getNombreCliente().trim().isEmpty()) {
            return "ERROR: El nombre del cliente es requerido";
        }
        if (request.getDescripcion() == null || request.getDescripcion().trim().isEmpty()) {
            return "ERROR: La descripcion es requerida";
        }
        if (request.getMonto() <= 0) {
            return "ERROR: El monto mayor a 0";
        }

        // Creo el pedido
        Pedido p = new Pedido();
        p.setId(siguienteId++);
        p.setNombreCliente(request.getNombreCliente().trim());
        p.setDescripcion(request.getDescripcion().trim());
        p.setMonto(request.getMonto());
        p.setEstado("REGISTRADO");

        // Agregamos a las estructuras
        pedidosList.add(p);           // Lista enlazada
        pedidosQueue.enqueue(p);      // Cola coca

        // Registrar en historial para el rollback
        HistorialOperacion historial = new HistorialOperacion();
        historial.setTipoOperacion("CREAR");
        historial.setPedidoAntes(null);  // No hay pedido antes
        historial.setPedidoDespues(p);   // Pedido creado
        historialStack.push("CREAR:" + p.getId()); //guardo la operacion

        return "Nice: Pedido creado exitosamente\n" +
                "ID: " + p.getId() + "\n" +
                "Cliente: " + p.getNombreCliente() + "\n" +
                "Descripcion: " + p.getDescripcion() + "\n" +
                "Money: $" + p.getMonto() + "\n" +
                "Estado: " + p.getEstado();
    }

    // 4.2. Listar todos los pedidos
    public String listarPedidos() {
        Pedido[] pedidos = pedidosList.getAll();
        if (pedidos.length == 0) return "No hay pedidos registrados";

        StringBuilder resultado = new StringBuilder();
        resultado.append("----- LISTA DE PEDIDOS -------\n");
        for (Pedido p : pedidos) {
            resultado.append("ID: ").append(p.getId())
                    .append(" | Cliente: ").append(p.getNombreCliente())
                    .append(" | Producto: ").append(p.getDescripcion())
                    .append(" | Money: $").append(String.format("%.2f", p.getMonto()))
                    .append(" | Estado: ").append(p.getEstado())
                    .append("\n");
        }
        resultado.append("Total: ").append(pedidos.length).append(" pedidos");
        return resultado.toString();
    }

    // 4.3. consultar con el id
    public String obtenerPedido(int id) {
        // Validacion del id
        if (id <= 0) {
            return "ERROR: ID invalido";
        }
        Pedido p = pedidosList.findById(id);
        if (p == null) {
            return "ERROR: Pedido no encontrado con ID: " + id;
        }

        return "--- PEDIDO ENCONTRADO ----\n" +
                "ID: " + p.getId() + "\n" +
                "Cliente: " + p.getNombreCliente() + "\n" +
                "Descripción: " + p.getDescripcion() + "\n" +
                "Money: $" + String.format("%.2f", p.getMonto()) + "\n" +
                "Estado: " + p.getEstado();
    }

    // 4.4. Cancelar un pedido por id
    public String cancelarPedido(int id) {
        // Validacion de ID
        if (id <= 0) {
            return "ERROR: ID invalido";
        }

        Pedido p = pedidosList.findById(id);
        if (p == null) {
            return "ERROR: Pedido no encontrado con ID: " + id;
        }

        // Validar que no este ya cancelado
        if ("CANCELADO".equals(p.getEstado())) {
            return "ERROR: El pedido ya está cancelado";
        }

        // Guardar estado antes para un posibler rollback
        String estadoAnterior = p.getEstado();

        // Cambiar estado a CANCELADO
        p.setEstado("CANCELADO");

        // Eliminar de la cola si se encuentra
        pedidosQueue.removeById(id);

        // Registrar en historial
        historialStack.push("CANCELAR:" + id + ":" + estadoAnterior + ":" + p.getNombreCliente());

        return "Nice: Pedido cancelado exitosamente\n" +
                "ID: " + p.getId() + "\n" +
                "Cliente: " + p.getNombreCliente() + "\n" +
                "Estado anterior: " + estadoAnterior + "\n" +
                "Estado actual: " + p.getEstado();
    }

    // 4.5 Despachar el siguiente pedido uso el queue
    public String despacharPedido() {
        // Validar que la cola no este vacia
        if (pedidosQueue.isEmpty()) {
            return "ERROR: No hay pedidos para despachar :c";
        }

        Pedido p = pedidosQueue.dequeue();
        if (p == null) {
            return "ERROR: No se pudo obtener pedido de la cola";
        }

        // Guardamos estado anterior
        String estadoAnterior = p.getEstado();

        // Cambiar estado a despachado
        p.setEstado("DESPACHADO");

        // Registrar en historial
        historialStack.push("DESPACHAR:" + p.getId() + ":" + estadoAnterior + ":" + p.getNombreCliente());

        return "Nice: Pedido despachado exitosamente\n" +
                "ID: " + p.getId() + "\n" +
                "Cliente: " + p.getNombreCliente() + "\n" +
                "Descripcion: " + p.getDescripcion() + "\n" +
                "Money: $" + String.format("%.2f", p.getMonto()) + "\n" +
                "Estado anterior: " + estadoAnterior + "\n" +
                "Estado actual: " + p.getEstado();
    }

    // 4.6. Obtener estadísticas de pedidos
    public String obtenerEstadisticas() {
        int total = pedidosList.size();
        Pedido[] pedidos = pedidosList.getAll();

        // inicio los contadores waos
        int registrados = 0, despachados = 0, cancelados = 0;
        double totalMonto = 0;

        // cuento por estado
        for (Pedido p : pedidos) {
            totalMonto += p.getMonto();
            switch(p.getEstado()) {
                case "REGISTRADO": registrados++; break;
                case "DESPACHADO": despachados++; break;
                case "CANCELADO": cancelados++; break;
            }
        }

        return "--- ESTADISTICAS DEL SISTEMA -----\n" +
                "Total de pedidos: " + total + "\n" +
                "Money total acumulado: $" + String.format("%.2f", totalMonto) + "\n" +
                "Pedidos REGISTRADOS: " + registrados + "\n" +
                "Pedidos DESPACHADOS: " + despachados + "\n" +
                "Pedidos CANCELADOS: " + cancelados;
    }

    // 4.7. Calculo recursivo para el monto total
    public String totalRecursivo() {
        // Usar el metodo recursivo de la lista enlazada
        double total = pedidosList.calcularMontoTotalRecursivo();

        return "----CALCULO RECURSIVO ----\n" +
                " calculado recursivamente: $" + String.format("%.2f", total) + "\n" ;
    }

    // 4.8. Rollback de la ultima operacion con uso de stack
    public String rollback() {
        // Validar que haya operaciones en el historial
        if (historialStack.isEmpty()) {
            return "ERROR: No hay operaciones para revertir";
        }

        String ultimaOperacion = historialStack.pop();
        String[] partes = ultimaOperacion.split(":");
        String tipo = partes[0];
        String mensaje = "";
        // Realizar rollback segun tipo de operacion
        switch(tipo) {
            case "CREAR":
                int idCrear = Integer.parseInt(partes[1]);
                pedidosList.removeById(idCrear);
                pedidosQueue.removeById(idCrear);
                mensaje = "Rollback: Se elimino el pedido creado (ID: " + idCrear + ")";
                break;

            case "CANCELAR":
                int idCancelar = Integer.parseInt(partes[1]);
                String estadoAnterior = partes[2];
                Pedido pCancelar = pedidosList.findById(idCancelar);
                if (pCancelar != null) {
                    pCancelar.setEstado(estadoAnterior);
                    // Si vuelve a REGISTRADO, agregar a cola
                    if ("REGISTRADO".equals(estadoAnterior)) {
                        pedidosQueue.enqueue(pCancelar);
                    }
                    mensaje = "Rollback: Pedido " + idCancelar + " restaurado a estado: " + estadoAnterior;
                }
                break;

            case "DESPACHAR":
                int idDespachar = Integer.parseInt(partes[1]);
                String estadoAnt = partes[2];
                Pedido pDespachar = pedidosList.findById(idDespachar);
                if (pDespachar != null) {
                    pDespachar.setEstado(estadoAnt);
                    // Volver a encolar si estaba en cola
                    if ("REGISTRADO".equals(estadoAnt)) {
                        pedidosQueue.enqueue(pDespachar);
                    }
                    mensaje = "Rollback: Pedido " + idDespachar + " restaurado a estado: " + estadoAnt;
                }
                break;

            default:
                mensaje = "ERROR: Tipo de operación desconocido: " + tipo;
        }

        return "----- ROLLBACK REALIZADO -----\n" +
                "Operacion revertida: " + tipo + "\n" +
                "Resultado: " + mensaje;
    }

    // Use un metodo auxiliar para copiar el pedido usando para el historial
    private Pedido copiarPedido(Pedido original) {
        if (original == null) return null;
        Pedido copia = new Pedido();
        copia.setId(original.getId());
        copia.setNombreCliente(original.getNombreCliente());
        copia.setDescripcion(original.getDescripcion());
        copia.setMonto(original.getMonto());
        copia.setEstado(original.getEstado());
        return copia;
    }
}