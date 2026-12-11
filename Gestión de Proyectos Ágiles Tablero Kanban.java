/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject89;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
      import java.util.ArrayList;
import java.util.List;
public class Mavenproject89 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
  


        System.out.println("=== GESTOR DE SUSCRIPCIONES STREAMING (STRATEGY) ===");
        CuentaStreaming cuenta = new CuentaStreaming("USR-901", "Esneider Munive", new PlanBasico());
        cuenta.agregarMetodoPago(new TarjetaCredito("4532-****-8812", 100.0));

        try {
            cuenta.conectarDispositivo("Smart TV Sala");
            cuenta.cambiarPlan(new PlanUltra4K()); // Cambio dinámico de estrategia
            cuenta.conectarDispositivo("Laptop Windows");
            cuenta.procesarRenovacionMensual();
        } catch (SuscripcionException e) {
            System.err.println("Error de suscripción: " + e.getMessage());
        }
        cuenta.imprimirResumen();
    }
}

class SuscripcionException extends Exception {
    public SuscripcionException(String mensaje) { super(mensaje); }
}

interface PlanSuscripcion {
    String getNombrePlan();
    double getTarifaMensual();
    int getMaxPantallas();
    String getResolucion();
}

class PlanBasico implements PlanSuscripcion {
    @Override public String getNombrePlan() { return "Básico HD"; }
    @Override public double getTarifaMensual() { return 6.99; }
    @Override public int getMaxPantallas() { return 1; }
    @Override public String getResolucion() { return "720p"; }
}

class PlanUltra4K implements PlanSuscripcion {
    @Override public String getNombrePlan() { return "Premium Ultra 4K"; }
    @Override public double getTarifaMensual() { return 19.99; }
    @Override public int getMaxPantallas() { return 4; }
    @Override public String getResolucion() { return "4K UHD"; }
}

class TarjetaCredito {
    private final String numero;
    private double cupo;

    public TarjetaCredito(String numero, double cupo) { this.numero = numero; this.cupo = cupo; }

    public boolean cobrar(double monto) {
        if (monto > cupo) return false;
        this.cupo -= monto;
        return true;
    }
}

class CuentaStreaming {
    public enum EstadoSuscripcion { ACTIVA, SUSPENDIDA }

    private final String id, titular;
    private PlanSuscripcion planActual;
    private EstadoSuscripcion estado = EstadoSuscripcion.ACTIVA;
    private TarjetaCredito tarjeta;
    private final List<String> dispositivos = new ArrayList<>();

    public CuentaStreaming(String id, String titular, PlanSuscripcion planInicial) {
        this.id = id; this.titular = titular; this.planActual = planInicial;
    }

    public void agregarMetodoPago(TarjetaCredito t) { this.tarjeta = t; }

    public void cambiarPlan(PlanSuscripcion nuevoPlan) {
        while (dispositivos.size() > nuevoPlan.getMaxPantallas()) {
            dispositivos.remove(dispositivos.size() - 1);
        }
        this.planActual = nuevoPlan;
        System.out.println("Plan cambiado a: " + nuevoPlan.getNombrePlan());
    }

    public void conectarDispositivo(String disp) throws SuscripcionException {
        if (estado != EstadoSuscripcion.ACTIVA) throw new SuscripcionException("Cuenta suspendida por mora.");
        if (dispositivos.size() >= planActual.getMaxPantallas()) {
            throw new SuscripcionException("Límite de pantallas alcanzado para " + planActual.getNombrePlan());
        }
        dispositivos.add(disp);
        System.out.println("Dispositivo conectado: " + disp);
    }

    public void procesarRenovacionMensual() {
        if (tarjeta != null && tarjeta.cobrar(planActual.getTarifaMensual())) {
            this.estado = EstadoSuscripcion.ACTIVA;
            System.out.printf("Renovación cobrada: $%.2f%n", planActual.getTarifaMensual());
        } else {
            this.estado = EstadoSuscripcion.SUSPENDIDA;
            dispositivos.clear();
            System.err.println("Pago rechazado -> Cuenta SUSPENDIDA.");
        }
    }

    public void imprimirResumen() {
        System.out.printf("Cuenta [%s] %s | Estado: %s | Plan: %s (%s) | Pantallas: %s%n",
                id, titular, estado, planActual.getNombrePlan(), planActual.getResolucion(), dispositivos);
    }
}
    

