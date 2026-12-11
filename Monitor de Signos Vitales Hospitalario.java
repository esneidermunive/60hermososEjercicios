/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject85;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
       import java.util.ArrayList;
import java.util.List;
public class Mavenproject85 {

    public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
  

        System.out.println("=== SISTEMA DE RESERVAS DE AEROLÍNEA ===");
        VueloComercial vuelo = new VueloComercial("AV-8540", "Cartagena", "Bogotá", 350.0, 4, 4);

        Pasajero p1 = new Pasajero("CC-104501", "Esneider Munive", true);
        Pasajero p2 = new Pasajero("CC-104502", "Mariana Torres", false);

        try {
            TiqueteAereo t1 = vuelo.reservarAsiento(p1, 1, 'A', 23.0);
            TiqueteAereo t2 = vuelo.reservarAsiento(p2, 3, 'C', 28.0);
            System.out.println(t1);
            System.out.println(t2);
            vuelo.cancelarReserva(t1.getCodigoReserva());
        } catch (ReservaVueloException e) {
            System.err.println("Error de reserva: " + e.getMessage());
        }
        vuelo.mostrarMapaCabina();
    }
}

class ReservaVueloException extends Exception {
    public ReservaVueloException(String mensaje) { super(mensaje); }
}

class Pasajero {
    private final String documento, nombre;
    private final boolean viajeroFrecuente;

    public Pasajero(String documento, String nombre, boolean viajeroFrecuente) {
        this.documento = documento;
        this.nombre = nombre;
        this.viajeroFrecuente = viajeroFrecuente;
    }
    public String getNombre() { return nombre; }
    public boolean isViajeroFrecuente() { return viajeroFrecuente; }
}

class Asiento {
    private final int fila;
    private final char letra;
    private final boolean ejecutiva;
    private boolean ocupado;

    public Asiento(int fila, char letra, boolean ejecutiva) {
        this.fila = fila;
        this.letra = letra;
        this.ejecutiva = ejecutiva;
    }
    public String getCodigo() { return fila + String.valueOf(letra); }
    public boolean isEjecutiva() { return ejecutiva; }
    public boolean isOcupado() { return ocupado; }
    void setOcupado(boolean ocupado) { this.ocupado = ocupado; }
}

class TiqueteAereo {
    private static int seq = 7000;
    private final String codigoReserva = "PNR-" + (++seq);
    private final Pasajero pasajero;
    private final Asiento asiento;
    private final double totalPagado;
    private boolean activo = true;

    public TiqueteAereo(Pasajero pasajero, Asiento asiento, double equipajeKg, double tarifaBase) {
        this.pasajero = pasajero;
        this.asiento = asiento;
        double precio = asiento.isEjecutiva() ? tarifaBase * 1.8 : tarifaBase;
        if (pasajero.isViajeroFrecuente()) precio *= 0.90;
        if (equipajeKg > 23.0) precio += (equipajeKg - 23.0) * 15.0;
        this.totalPagado = precio;
    }

    void anular() { this.activo = false; this.asiento.setOcupado(false); }
    public String getCodigoReserva() { return codigoReserva; }
    public boolean isActivo() { return activo; }

    @Override
    public String toString() {
        return String.format("[%s] %-16s | Asiento: %s | Total: $%.2f",
                codigoReserva, pasajero.getNombre(), asiento.getCodigo(), totalPagado);
    }
}

class VueloComercial {
    private final String numeroVuelo, origen, destino;
    private final double tarifaBase;
    private final Asiento[][] cabina;
    private final List<TiqueteAereo> tiquetes = new ArrayList<>();

    public VueloComercial(String num, String orig, String dest, double tarifa, int filas, int cols) {
        this.numeroVuelo = num; this.origen = orig; this.destino = dest; this.tarifaBase = tarifa;
        this.cabina = new Asiento[filas][cols];
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                cabina[f][c] = new Asiento(f + 1, (char) ('A' + c), f < 2);
            }
        }
    }

    public TiqueteAereo reservarAsiento(Pasajero p, int fila, char letra, double equipajeKg) throws ReservaVueloException {
        int f = fila - 1, c = Character.toUpperCase(letra) - 'A';
        if (f < 0 || f >= cabina.length || c < 0 || c >= cabina[0].length) {
            throw new ReservaVueloException("Asiento inexistente.");
        }
        Asiento asiento = cabina[f][c];
        if (asiento.isOcupado()) throw new ReservaVueloException("Asiento ya ocupado.");
        asiento.setOcupado(true);
        TiqueteAereo t = new TiqueteAereo(p, asiento, equipajeKg, tarifaBase);
        tiquetes.add(t);
        return t;
    }

    public void cancelarReserva(String pnr) throws ReservaVueloException {
        for (TiqueteAereo t : tiquetes) {
            if (t.getCodigoReserva().equalsIgnoreCase(pnr) && t.isActivo()) {
                t.anular();
                return;
            }
        }
        throw new ReservaVueloException("Reserva no encontrada.");
    }

    public void mostrarMapaCabina() {
        System.out.printf("\nMAPA DE CABINA %s (%s -> %s):%n", numeroVuelo, origen, destino);
        for (Asiento[] fila : cabina) {
            for (Asiento a : fila) System.out.printf("[%s:%s] ", a.getCodigo(), a.isOcupado() ? "X" : "L");
            System.out.println();
        }
    }
}
    

