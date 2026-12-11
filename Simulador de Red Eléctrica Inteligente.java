/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject90;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
       import java.util.ArrayList;
import java.util.List;
public class Mavenproject90 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);


        System.out.println("=== SISTEMA DE LOGÍSTICA Y ENVÍOS INTERNACIONALES ===");
        CentroLogistico hub = new CentroLogistico("Puerto de Cartagena");

        EnvioInternacional aereo = new EnvioAereo("TRK-AIR-901", "Colombia", "Estados Unidos", 12.5, 1200.0, true);
        EnvioInternacional maritimo = new EnvioMaritimo("TRK-SEA-402", "Colombia", "España", 450.0, 8500.0, 3.2);

        hub.registrarEnvio(aereo);
        hub.registrarEnvio(maritimo);

        try {
            hub.procesarDespacho("TRK-AIR-901");
            hub.procesarDespacho("TRK-SEA-402");
            aereo.confirmarEntrega();
        } catch (LogisticaException e) {
            System.err.println("Error logístico: " + e.getMessage());
        }
        hub.generarManifiestoCarga();
    }
}

class LogisticaException extends Exception {
    public LogisticaException(String mensaje) { super(mensaje); }
}

interface LiquidableAduana {
    double calcularArancelAduanero();
}

abstract class EnvioInternacional implements LiquidableAduana {
    public enum EstadoEnvio { EN_BODEGA, EN_TRANSITO, ENTREGADO }

    private final String numeroGuia, origen, destino;
    private final double pesoKg, valorDeclaradoUSD;
    private EstadoEnvio estado = EstadoEnvio.EN_BODEGA;

    public EnvioInternacional(String guia, String origen, String destino, double pesoKg, double valorUSD) {
        if (origen.equalsIgnoreCase(destino) || pesoKg <= 0 || valorUSD <= 0) {
            throw new IllegalArgumentException("Datos de envío internacional inválidos.");
        }
        this.numeroGuia = guia; this.origen = origen; this.destino = destino;
        this.pesoKg = pesoKg; this.valorDeclaradoUSD = valorUSD;
    }

    public abstract double calcularCostoFlete();

    @Override
    public double calcularArancelAduanero() {
        return (valorDeclaradoUSD > 200.0) ? (valorDeclaradoUSD * 0.12) : 0.0;
    }

    public double calcularTotal() { return calcularCostoFlete() + calcularArancelAduanero(); }

    public void despachar() throws LogisticaException {
        if (estado != EstadoEnvio.EN_BODEGA) throw new LogisticaException("Envío ya despachado.");
        this.estado = EstadoEnvio.EN_TRANSITO;
    }

    public void confirmarEntrega() throws LogisticaException {
        if (estado != EstadoEnvio.EN_TRANSITO) throw new LogisticaException("El envío no está en tránsito.");
        this.estado = EstadoEnvio.ENTREGADO;
    }

    public String getNumeroGuia() { return numeroGuia; }
    public double getPesoKg() { return pesoKg; }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s | Flete: $%.2f | Arancel: $%.2f | Total: $%.2f | %s",
                numeroGuia, origen, destino, calcularCostoFlete(), calcularArancelAduanero(), calcularTotal(), estado);
    }
}

class EnvioAereo extends EnvioInternacional {
    private final boolean prioritario;
    public EnvioAereo(String guia, String orig, String dest, double peso, double val, boolean prio) {
        super(guia, orig, dest, peso, val);
        if (peso > 70.0) throw new IllegalArgumentException("Excede límite aéreo de 70 kg.");
        this.prioritario = prio;
    }
    @Override public double calcularCostoFlete() {
        double base = 45.0 + (getPesoKg() * 14.0);
        return prioritario ? base * 1.25 : base;
    }
}

class EnvioMaritimo extends EnvioInternacional {
    private final double volumenM3;
    public EnvioMaritimo(String guia, String orig, String dest, double peso, double val, double vol) {
        super(guia, orig, dest, peso, val);
        this.volumenM3 = vol;
    }
    @Override public double calcularCostoFlete() { return (volumenM3 * 120.0) + (getPesoKg() * 0.85); }
}

class CentroLogistico {
    private final String nombreHub;
    private final List<EnvioInternacional> manifiesto = new ArrayList<>();

    public CentroLogistico(String nombreHub) { this.nombreHub = nombreHub; }
    public void registrarEnvio(EnvioInternacional e) { manifiesto.add(e); }

    public void procesarDespacho(String guia) throws LogisticaException {
        for (EnvioInternacional e : manifiesto) {
            if (e.getNumeroGuia().equalsIgnoreCase(guia)) { e.despachar(); return; }
        }
        throw new LogisticaException("Guía no encontrada: " + guia);
    }

    public void generarManifiestoCarga() {
        System.out.println("\nMANIFIESTO DE CARGA: " + nombreHub);
        manifiesto.forEach(e -> System.out.println("  " + e));
    }
}
    

