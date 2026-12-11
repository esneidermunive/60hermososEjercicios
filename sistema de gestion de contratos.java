/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject99;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;

public class Mavenproject99 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
       
        System.out.println("=== CONTROL DE INVENTARIO Y BODEGA ===");
        ArticuloBodega prod = new ArticuloBodega("ART-01", "Teclado Mecánico RGB", 180_000.0, 15, 5);

        try {
            prod.registrarEntrada(10);
            prod.registrarSalida(18);
            System.out.println(prod);
            if (prod.requiereReposicion()) {
                System.out.println("ALERTA: Stock por debajo del mínimo operativo.");
            }
            prod.registrarSalida(20); // Bloqueado por inventario insuficiente
        } catch (IllegalArgumentException e) {
            System.err.println("Control de inventario: " + e.getMessage());
        }
    }
}

class ArticuloBodega {
    private final String codigo, nombre;
    private double precioUnitario;
    private int stockActual;
    private final int stockMinimo;

    public ArticuloBodega(String codigo, String nombre, double precioUnitario, int stockInicial, int stockMinimo) {
        if (precioUnitario <= 0 || stockInicial < 0 || stockMinimo < 0) {
            throw new IllegalArgumentException("Valores iniciales de inventario inválidos.");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
        this.stockActual = stockInicial;
        this.stockMinimo = stockMinimo;
    }

    public void registrarEntrada(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La entrada debe ser mayor a cero.");
        this.stockActual += cantidad;
    }

    public void registrarSalida(int cantidad) {
        if (cantidad <= 0 || cantidad > stockActual) {
            throw new IllegalArgumentException("Salida inválida o stock insuficiente (Disponible: " + stockActual + ").");
        }
        this.stockActual -= cantidad;
    }

    public boolean requiereReposicion() { return stockActual <= stockMinimo; }
    public double calcularValorTotalInventario() { return stockActual * precioUnitario; }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | Stock: %d unid. | Valor Total: $%,.2f",
                codigo, nombre, stockActual, calcularValorTotalInventario());
    }
}
    
