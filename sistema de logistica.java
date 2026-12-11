/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject92;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
      import java.util.ArrayList;
import java.util.List;
public class Mavenproject92 {

    public static void main(String[] args) {
      Scanner sc = new Scanner(System.in);
     


        System.out.println("=== COMERCIO ELECTRÓNICO Y CARRITO DE COMPRAS ===");
        ProductoTienda laptop = new ProductoTienda("SKU-101", "Laptop Desarrollador 16GB", 1200.0, 3);
        ProductoTienda mouse = new ProductoTienda("SKU-102", "Mouse Ergonómico", 45.0, 10);

        CarritoCompras carrito = new CarritoCompras("CLI-2026", "Esneider Munive");
        try {
            carrito.agregarProducto(laptop, 1);
            carrito.agregarProducto(mouse, 2);
            carrito.aplicarDescuento(new DescuentoPorcentaje("TECH15", 0.15));
            carrito.mostrarResumen();

            OrdenCompra orden = carrito.confirmarCompra();
            System.out.println("Compra confirmada -> " + orden);
            System.out.println("Stock restante laptop: " + laptop.getStockDisponible());
        } catch (ComercioException e) {
            System.err.println("Error de compra: " + e.getMessage());
        }
    }
}

class ComercioException extends Exception {
    public ComercioException(String mensaje) { super(mensaje); }
}

interface EstrategiaDescuento {
    double calcularDescuento(double subtotal);
    String getDescripcion();
}

class DescuentoPorcentaje implements EstrategiaDescuento {
    private final String cupon;
    private final double porcentaje;

    public DescuentoPorcentaje(String cupon, double porcentaje) {
        if (porcentaje <= 0 || porcentaje > 0.70) throw new IllegalArgumentException("Descuento inválido.");
        this.cupon = cupon; this.porcentaje = porcentaje;
    }
    @Override public double calcularDescuento(double subtotal) { return subtotal * porcentaje; }
    @Override public String getDescripcion() { return cupon + " (" + (int)(porcentaje * 100) + "%)"; }
}

class ProductoTienda {
    private final String sku, nombre;
    private final double precioUnitario;
    private int stockDisponible;

    public ProductoTienda(String sku, String nombre, double precioUnitario, int stockInicial) {
        if (precioUnitario <= 0 || stockInicial < 0) throw new IllegalArgumentException("Datos de producto inválidos.");
        this.sku = sku; this.nombre = nombre; this.precioUnitario = precioUnitario; this.stockDisponible = stockInicial;
    }

    public void descontarStock(int cantidad) throws ComercioException {
        if (cantidad > stockDisponible) throw new ComercioException("Stock insuficiente para " + nombre);
        this.stockDisponible -= cantidad;
    }

    public String getSku() { return sku; }
    public String getNombre() { return nombre; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getStockDisponible() { return stockDisponible; }
}

class ItemCarrito {
    private final ProductoTienda producto;
    private int cantidad;

    public ItemCarrito(ProductoTienda producto, int cantidad) { this.producto = producto; this.cantidad = cantidad; }
    public void sumarCantidad(int extra) { this.cantidad += extra; }
    public double calcularSubtotal() { return producto.getPrecioUnitario() * cantidad; }
    public ProductoTienda getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
}

final class OrdenCompra {
    private static int seq = 9000;
    private final String numeroOrden = "ORD-" + (++seq);
    private final String cliente;
    private final double totalPagado;

    public OrdenCompra(String cliente, double totalPagado) { this.cliente = cliente; this.totalPagado = totalPagado; }

    @Override
    public String toString() { return String.format("[%s] Cliente: %s | Total (IVA incl.): $%.2f", numeroOrden, cliente, totalPagado); }
}

class CarritoCompras {
    private final String idCliente, nombreCliente;
    private final List<ItemCarrito> items = new ArrayList<>();
    private EstrategiaDescuento descuento = null;

    public CarritoCompras(String idCliente, String nombreCliente) { this.idCliente = idCliente; this.nombreCliente = nombreCliente; }

    public void agregarProducto(ProductoTienda p, int cantidad) throws ComercioException {
        if (cantidad <= 0) throw new ComercioException("Cantidad inválida.");
        ItemCarrito existente = items.stream()
                .filter(i -> i.getProducto().getSku().equalsIgnoreCase(p.getSku())).findFirst().orElse(null);
        int totalDeseado = cantidad + (existente != null ? existente.getCantidad() : 0);
        if (totalDeseado > p.getStockDisponible()) throw new ComercioException("Stock insuficiente.");

        if (existente != null) existente.sumarCantidad(cantidad);
        else items.add(new ItemCarrito(p, cantidad));
    }

    public void aplicarDescuento(EstrategiaDescuento d) { this.descuento = d; }

    public double calcularTotal() {
        double bruto = items.stream().mapToDouble(ItemCarrito::calcularSubtotal).sum();
        double rebaja = (descuento != null) ? descuento.calcularDescuento(bruto) : 0.0;
        return (bruto - rebaja) * 1.19; // Incluye IVA 19%
    }

    public OrdenCompra confirmarCompra() throws ComercioException {
        if (items.isEmpty()) throw new ComercioException("El carrito está vacío.");
        for (ItemCarrito it : items) it.getProducto().descontarStock(it.getCantidad());
        double total = calcularTotal();
        items.clear();
        return new OrdenCompra(nombreCliente, total);
    }

    public void mostrarResumen() {
        System.out.printf("Carrito [%s - %s] | Total a pagar: $%.2f%n", idCliente, nombreCliente, calcularTotal());
    }
}
    

