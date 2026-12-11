/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject82;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
    import java.util.ArrayList;
import java.util.List;
public class Mavenproject82 {

    public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
    

        System.out.println("=== SISTEMA DE PEDIDOS DE RESTAURANTE ===");
        ItemMenu plato1 = new PlatoFuerte("PL-01", "Salmón a la Parrilla", 42.0, 18);
        ItemMenu bebida1 = new Bebida("BE-01", "Limonada de Coco", 12.0, false);
        ItemMenu bebida2 = new Bebida("BE-02", "Copa de Vino Tinto", 24.0, true);

        PedidoMesa pedido = new PedidoMesa(5, 0.10);
        pedido.agregarDetalle(plato1, 2);
        pedido.agregarDetalle(bebida1, 2);
        pedido.agregarDetalle(bebida2, 1);

        pedido.enviarACocina();
        pedido.marcarComoServido();
        pedido.procesarPago();
        pedido.imprimirCuentaDetallada();
    }
}

abstract class ItemMenu {
    private final String codigo;
    private final String nombre;
    private final double precioBase;

    public ItemMenu(String codigo, String nombre, double precioBase) {
        if (precioBase <= 0) throw new IllegalArgumentException("Precio base debe ser > 0.");
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioBase = precioBase;
    }

    public abstract double calcularPrecioFinalUnitario();
    public String getNombre() { return nombre; }
    public double getPrecioBase() { return precioBase; }
}

class PlatoFuerte extends ItemMenu {
    private final int minutosPreparacion;
    public PlatoFuerte(String codigo, String nombre, double precioBase, int minutosPreparacion) {
        super(codigo, nombre, precioBase);
        this.minutosPreparacion = minutosPreparacion;
    }
    @Override public double calcularPrecioFinalUnitario() { return getPrecioBase() * 1.08; }
}

class Bebida extends ItemMenu {
    private final boolean esAlcoholica;
    public Bebida(String codigo, String nombre, double precioBase, boolean esAlcoholica) {
        super(codigo, nombre, precioBase);
        this.esAlcoholica = esAlcoholica;
    }
    @Override public double calcularPrecioFinalUnitario() {
        return getPrecioBase() * (esAlcoholica ? 1.15 : 1.08);
    }
}

class DetallePedido {
    private final ItemMenu item;
    private final int cantidad;

    public DetallePedido(ItemMenu item, int cantidad) {
        if (item == null || cantidad <= 0) throw new IllegalArgumentException("Detalle inválido.");
        this.item = item;
        this.cantidad = cantidad;
    }

    public double calcularSubtotalLinea() { return item.calcularPrecioFinalUnitario() * cantidad; }
    public ItemMenu getItem() { return item; }
    public int getCantidad() { return cantidad; }
}

class PedidoMesa {
    public enum EstadoPedido { ABIERTO, EN_PREPARACION, SERVIDO, PAGADO }

    private final int numeroMesa;
    private final double porcentajePropina;
    private EstadoPedido estado = EstadoPedido.ABIERTO;
    private final List<DetallePedido> detalles = new ArrayList<>();

    public PedidoMesa(int numeroMesa, double porcentajePropina) {
        this.numeroMesa = numeroMesa;
        this.porcentajePropina = porcentajePropina;
    }

    public void agregarDetalle(ItemMenu item, int cantidad) {
        if (estado != EstadoPedido.ABIERTO) throw new IllegalStateException("Pedido ya enviado a cocina.");
        detalles.add(new DetallePedido(item, cantidad));
    }

    public void enviarACocina() {
        if (detalles.isEmpty()) throw new IllegalStateException("Pedido vacío.");
        this.estado = EstadoPedido.EN_PREPARACION;
    }

    public void marcarComoServido() {
        if (estado != EstadoPedido.EN_PREPARACION) throw new IllegalStateException("Debe estar en preparación.");
        this.estado = EstadoPedido.SERVIDO;
    }

    public void procesarPago() {
        if (estado != EstadoPedido.SERVIDO) throw new IllegalStateException("Debe servirse antes de cobrar.");
        this.estado = EstadoPedido.PAGADO;
    }

    public void imprimirCuentaDetallada() {
        double subtotal = detalles.stream().mapToDouble(DetallePedido::calcularSubtotalLinea).sum();
        double propina = subtotal * porcentajePropina;
        System.out.printf("Mesa #%d | Estado: %s | Subtotal: $%.2f | Propina: $%.2f | Total: $%.2f%n",
                numeroMesa, estado, subtotal, propina, subtotal + propina);
    }
}
    

