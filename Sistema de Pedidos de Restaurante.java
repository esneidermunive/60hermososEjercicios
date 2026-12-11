/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject84;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
      import java.util.ArrayList;
import java.util.List;
public class Mavenproject84 {

    public static void main(String[] args) {
      Scanner sc = new Scanner (System.in);
     


        System.out.println("=== CONTROL DE FLOTA DE DRONES AUTÓNOMOS ===");
        CentroControlFlota torre = new CentroControlFlota("Base Aérea Cartagena", 120.0);

        DronCarga dCarga = new DronCarga("DRN-CARGO-01", 25.0);
        dCarga.cargarPaquete(18.0);
        DronVigilancia dVig = new DronVigilancia("DRN-SEC-02", "4K Térmica");

        torre.registrarDron(dCarga);
        torre.registrarDron(dVig);

        try {
            torre.despacharMision("DRN-CARGO-01", 80.0, 4.5);
            torre.despacharMision("DRN-SEC-02", 110.0, 6.0);
        } catch (TelemetriaException e) {
            System.err.println("Fallo de vuelo: " + e.getMessage());
        }
        torre.mostrarEstadoFlota();
    }
}

class TelemetriaException extends Exception {
    public TelemetriaException(String mensaje) { super(mensaje); }
}

abstract class DronAutonomo {
    private final String idDron;
    private double bateriaPorcentaje = 100.0;
    private double altitudActual = 0.0;

    public DronAutonomo(String idDron) { this.idDron = idDron; }
    public abstract double calcularConsumoBateria(double distanciaKm);

    public void ejecutarVuelo(double altitud, double distanciaKm, double techoMax) throws TelemetriaException {
        if (altitud <= 0 || altitud > techoMax) throw new TelemetriaException("Altitud fuera de rango.");
        double consumo = calcularConsumoBateria(distanciaKm);
        if ((bateriaPorcentaje - consumo) < 15.0) throw new TelemetriaException("Batería insuficiente (Reserva RTH 15%).");
        this.altitudActual = altitud;
        this.bateriaPorcentaje -= consumo;
        System.out.printf("[%s] Vuelo autorizado -> Altitud: %.1fm | Batería restante: %.1f%%%n",
                idDron, altitudActual, bateriaPorcentaje);
    }

    public String getIdDron() { return idDron; }
    @Override public String toString() {
        return String.format("[%s] Altitud: %.1fm | Batería: %.1f%%", idDron, altitudActual, bateriaPorcentaje);
    }
}

class DronCarga extends DronAutonomo {
    private final double capacidadMaxKg;
    private double cargaActualKg;

    public DronCarga(String idDron, double capacidadMaxKg) {
        super(idDron);
        this.capacidadMaxKg = capacidadMaxKg;
    }

    public void cargarPaquete(double kg) {
        if (kg <= 0 || kg > capacidadMaxKg) throw new IllegalArgumentException("Peso excede capacidad.");
        this.cargaActualKg = kg;
    }

    @Override public double calcularConsumoBateria(double distanciaKm) {
        return distanciaKm * 6.0 * (1.0 + (cargaActualKg / capacidadMaxKg) * 0.8);
    }
}

class DronVigilancia extends DronAutonomo {
    private final String sensor;
    public DronVigilancia(String idDron, String sensor) { super(idDron); this.sensor = sensor; }
    @Override public double calcularConsumoBateria(double distanciaKm) { return distanciaKm * 4.5; }
}

class CentroControlFlota {
    private final String nombreBase;
    private final double techoAereoMax;
    private final List<DronAutonomo> flota = new ArrayList<>();

    public CentroControlFlota(String nombreBase, double techoAereoMax) {
        this.nombreBase = nombreBase;
        this.techoAereoMax = techoAereoMax;
    }

    public void registrarDron(DronAutonomo d) { flota.add(d); }

    public void despacharMision(String id, double altitud, double km) throws TelemetriaException {
        for (DronAutonomo d : flota) {
            if (d.getIdDron().equalsIgnoreCase(id)) {
                d.ejecutarVuelo(altitud, km, techoAereoMax);
                return;
            }
        }
        throw new TelemetriaException("Dron no encontrado: " + id);
    }

    public void mostrarEstadoFlota() {
        System.out.println("\nFLOTA EN " + nombreBase + ":");
        flota.forEach(d -> System.out.println("  " + d));
    }
}
    
