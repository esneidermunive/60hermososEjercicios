/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject88;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
       import java.util.ArrayList;
import java.util.List;
public class Mavenproject88 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
  

        System.out.println("=== SIMULADOR DE RED ELÉCTRICA INTELIGENTE (SMART GRID) ===");
        RedElectricaInteligente red = new RedElectricaInteligente("Red Caribe SmartGrid");

        ParqueSolar solar = new ParqueSolar("SOL-01", "Parque Solar El Rodeo", 150.0, 0.85);
        ParqueEolico eolico = new ParqueEolico("EOL-02", "Parque Eólico Jepírachi", 200.0, 14.5);
        CentralTermica termica = new CentralTermica("TER-03", "Térmica Mamonal", 250.0, 0.60);

        red.registrarGenerador(solar);
        red.registrarGenerador(eolico);
        red.registrarGenerador(termica);

        red.evaluarBalanceEnergetico(360.0);

        // Escenario nocturno sin radiación solar
        solar.actualizarIrradiancia(0.0);
        red.evaluarBalanceEnergetico(300.0);
    }
}

interface EnergiaRenovable {
    double calcularFactorClimatico();
}

abstract class GeneradorElectrico {
    private final String codigo, nombre;
    private final double capacidadNominalMW;

    public GeneradorElectrico(String codigo, String nombre, double capacidadNominalMW) {
        this.codigo = codigo; this.nombre = nombre; this.capacidadNominalMW = capacidadNominalMW;
    }

    public abstract double calcularGeneracionActualMW();
    public double getCapacidadNominalMW() { return capacidadNominalMW; }

    @Override
    public String toString() {
        return String.format("[%s] %-24s | Generando: %6.1f / %.1f MW",
                codigo, nombre, calcularGeneracionActualMW(), capacidadNominalMW);
    }
}

class ParqueSolar extends GeneradorElectrico implements EnergiaRenovable {
    private double irradiancia;

    public ParqueSolar(String codigo, String nombre, double cap, double irradiancia) {
        super(codigo, nombre, cap);
        actualizarIrradiancia(irradiancia);
    }

    public void actualizarIrradiancia(double factor) {
        if (factor < 0.0 || factor > 1.0) throw new IllegalArgumentException("Irradiancia debe estar entre 0 y 1.");
        this.irradiancia = factor;
    }

    @Override public double calcularFactorClimatico() { return irradiancia; }
    @Override public double calcularGeneracionActualMW() { return getCapacidadNominalMW() * irradiancia; }
}

class ParqueEolico extends GeneradorElectrico implements EnergiaRenovable {
    private final double vientoMs;

    public ParqueEolico(String codigo, String nombre, double cap, double vientoMs) {
        super(codigo, nombre, cap);
        this.vientoMs = vientoMs;
    }

    @Override public double calcularFactorClimatico() {
        if (vientoMs < 3.0 || vientoMs > 25.0) return 0.0;
        return Math.min(1.0, (vientoMs - 3.0) / 11.0);
    }
    @Override public double calcularGeneracionActualMW() { return getCapacidadNominalMW() * calcularFactorClimatico(); }
}

class CentralTermica extends GeneradorElectrico {
    private final double nivelDespacho;

    public CentralTermica(String codigo, String nombre, double cap, double nivelDespacho) {
        super(codigo, nombre, cap);
        this.nivelDespacho = nivelDespacho;
    }
    @Override public double calcularGeneracionActualMW() { return getCapacidadNominalMW() * nivelDespacho; }
}

class RedElectricaInteligente {
    private final String nombreRed;
    private final List<GeneradorElectrico> generadores = new ArrayList<>();

    public RedElectricaInteligente(String nombreRed) { this.nombreRed = nombreRed; }
    public void registrarGenerador(GeneradorElectrico g) { generadores.add(g); }

    public void evaluarBalanceEnergetico(double demandaMW) {
        double renovable = 0.0, convencional = 0.0;
        System.out.println("\nBalance en " + nombreRed + " (Demanda: " + demandaMW + " MW):");
        for (GeneradorElectrico g : generadores) {
            double mw = g.calcularGeneracionActualMW();
            if (g instanceof EnergiaRenovable) renovable += mw; else convencional += mw;
            System.out.println("  " + g);
        }
        double total = renovable + convencional;
        if (total < demandaMW) throw new IllegalStateException("DÉFICIT DE ENERGÍA: Riesgo de apagón.");
        System.out.printf("ESTABLE -> Oferta: %.1f MW (Renovable: %.1f MW | Térmica: %.1f MW)%n",
                total, renovable, convencional);
    }
}
    

