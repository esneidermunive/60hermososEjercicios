 /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject95;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
 import java.util.ArrayList;
import java.util.List;
public class Mavenproject95 {

    public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
 


        System.out.println("=== FLOTA DE TRANSPORTE PÚBLICO Y RUTAS ===");
        RutaUrbana ruta = new RutaUrbana("T-102", "Portal El Rodeo - Centro", 3200.0);
        ruta.agregarParada(new Parada("PAR-01", "Portal El Rodeo", 0.0));
        ruta.agregarParada(new Parada("PAR-02", "Estación La Castellana", 4.5));
        ruta.agregarParada(new Parada("PAR-03", "Estación Centro", 13.8));

        VehiculoTransporte bus = new BusArticulado("BUS-801", "WXY-123", 160, 2);
        bus.asignarRuta(ruta);

        try {
            bus.abordarPasajeros(95);
            bus.avanzarSiguienteParada();
            bus.descenderPasajeros(20);
            bus.abordarPasajeros(65);
            bus.avanzarSiguienteParada();
        } catch (TransporteException e) {
            System.err.println("Error en ruta: " + e.getMessage());
        }
        System.out.println(bus);
    }
}

class TransporteException extends Exception {
    public TransporteException(String mensaje) { super(mensaje); }
}

class Parada {
    private final String codigo, nombre;
    private final double kmAcumulado;

    public Parada(String codigo, String nombre, double kmAcumulado) {
        this.codigo = codigo; this.nombre = nombre; this.kmAcumulado = kmAcumulado;
    }
    public String getNombre() { return nombre; }
    public double getKmAcumulado() { return kmAcumulado; }
}

class RutaUrbana {
    private final String codigoRuta, nombreCorredor;
    private final double tarifaPasaje;
    private final List<Parada> paradas = new ArrayList<>();

    public RutaUrbana(String codigoRuta, String nombreCorredor, double tarifaPasaje) {
        this.codigoRuta = codigoRuta; this.nombreCorredor = nombreCorredor; this.tarifaPasaje = tarifaPasaje;
    }

    public void agregarParada(Parada p) {
        if (!paradas.isEmpty() && p.getKmAcumulado() <= paradas.get(paradas.size() - 1).getKmAcumulado()) {
            throw new IllegalArgumentException("El kilometraje debe ser creciente.");
        }
        paradas.add(p);
    }

    public double getDistanciaTotal() { return paradas.isEmpty() ? 0 : paradas.get(paradas.size() - 1).getKmAcumulado(); }
    public double getTarifaPasaje() { return tarifaPasaje; }
    public List<Parada> getParadas() { return paradas; }
}

abstract class VehiculoTransporte {
    private final String numeroInterno, placa;
    private final int capacidadMax;
    private int pasajerosAbordo = 0, totalTransportados = 0, indiceParada = 0;
    private RutaUrbana ruta;

    public VehiculoTransporte(String num, String placa, int capMax) {
        this.numeroInterno = num; this.placa = placa; this.capacidadMax = capMax;
    }

    public abstract double calcularCostoPorKm();

    public void asignarRuta(RutaUrbana r) { this.ruta = r; this.indiceParada = 0; }

    public void abordarPasajeros(int cant) throws TransporteException {
        if (pasajerosAbordo + cant > capacidadMax) throw new TransporteException("Sobrecupo en " + numeroInterno);
        this.pasajerosAbordo += cant;
        this.totalTransportados += cant;
    }

    public void descenderPasajeros(int cant) throws TransporteException {
        if (cant > pasajerosAbordo) throw new TransporteException("No hay suficientes pasajeros abordo.");
        this.pasajerosAbordo -= cant;
    }

    public void avanzarSiguienteParada() throws TransporteException {
        if (indiceParada >= ruta.getParadas().size() - 1) throw new TransporteException("Fin de ruta alcanzado.");
        indiceParada++;
        System.out.println("[" + numeroInterno + "] Llegó a: " + ruta.getParadas().get(indiceParada).getNombre());
    }

    @Override
    public String toString() {
        double recaudo = totalTransportados * ruta.getTarifaPasaje();
        double costo = ruta.getDistanciaTotal() * calcularCostoPorKm();
        return String.format("[%s - %s] Pasajeros: %d | Recaudo: $%,.2f | Costo Op: $%,.2f",
                numeroInterno, placa, totalTransportados, recaudo, costo);
    }
}

class BusArticulado extends VehiculoTransporte {
    private final int vagones;
    public BusArticulado(String num, String placa, int cap, int vagones) {
        super(num, placa, cap); this.vagones = vagones;
    }
    @Override public double calcularCostoPorKm() { return 4200.0 * vagones; }
}
    

