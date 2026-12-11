/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject97;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
    import java.util.ArrayList;
import java.util.List;
public class Mavenproject97 {

    public static void main(String[] args) {
       Scanner ac = new Scanner(System.in);
    
        System.out.println("=== GESTIÓN DE CONTRATOS Y NÓMINA ===");
        DepartamentoNomina nomina = new DepartamentoNomina("Talento Humano Cartagena");

        ContratoTerminoIndefinido empPlanta = new ContratoTerminoIndefinido("CTR-101", "Esneider Munive", 6_500_000.0);
        ContratoPorHoras empHoras = new ContratoPorHoras("CTR-102", "Camila Restrepo", 85_000.0, 110);
        ContratoPrestacionServicios empProy = new ContratoPrestacionServicios("CTR-103", "Andrés Salgado", 18_000_000.0, 3);

        try {
            empPlanta.registrarHorasExtras(12);
            empProy.aprobarHito();
            empProy.aprobarHito();
        } catch (NominaException e) {
            System.err.println("Error de novedad: " + e.getMessage());
        }

        nomina.registrarContrato(empPlanta);
        nomina.registrarContrato(empHoras);
        nomina.registrarContrato(empProy);
        nomina.liquidarNomina();
    }
}

class NominaException extends Exception {
    public NominaException(String mensaje) { super(mensaje); }
}

abstract class ContratoLaboral {
    private final String numeroContrato, colaborador;
    private boolean activo = true;

    public ContratoLaboral(String num, String col) { this.numeroContrato = num; this.colaborador = col; }

    public abstract double calcularBruto();
    public abstract double calcularDeducciones();

    public double calcularNeto() {
        if (!activo) throw new IllegalStateException("Contrato terminado.");
        return calcularBruto() - calcularDeducciones();
    }

    public boolean isActivo() { return activo; }

    @Override
    public String toString() {
        return String.format("[%s] %-18s | Bruto: $%,11.2f | Deducc: $%,10.2f | Neto: $%,11.2f",
                numeroContrato, colaborador, calcularBruto(), calcularDeducciones(), calcularNeto());
    }
}

class ContratoTerminoIndefinido extends ContratoLaboral {
    private final double salarioBasico;
    private int horasExtras = 0;

    public ContratoTerminoIndefinido(String num, String col, double salario) { super(num, col); this.salarioBasico = salario; }

    public void registrarHorasExtras(int h) throws NominaException {
        if (h <= 0 || horasExtras + h > 48) throw new NominaException("Tope legal de 48 horas extras excedido.");
        this.horasExtras += h;
    }

    @Override public double calcularBruto() { return salarioBasico + (horasExtras * (salarioBasico / 240.0) * 1.25); }
    @Override public double calcularDeducciones() { return calcularBruto() * 0.08; }
}

class ContratoPorHoras extends ContratoLaboral {
    private final double tarifaHora;
    private final int horas;

    public ContratoPorHoras(String num, String col, double tarifa, int horas) {
        super(num, col); this.tarifaHora = tarifa; this.horas = horas;
    }
    @Override public double calcularBruto() { return tarifaHora * horas; }
    @Override public double calcularDeducciones() { return calcularBruto() * 0.06; }
}

class ContratoPrestacionServicios extends ContratoLaboral {
    private final double valorProyecto;
    private final int totalHitos;
    private int hitosAprobados = 0;

    public ContratoPrestacionServicios(String num, String col, double valor, int hitos) {
        super(num, col); this.valorProyecto = valor; this.totalHitos = hitos;
    }

    public void aprobarHito() throws NominaException {
        if (hitosAprobados >= totalHitos) throw new NominaException("Todos los hitos ya fueron aprobados.");
        hitosAprobados++;
    }

    @Override public double calcularBruto() { return (valorProyecto / totalHitos) * hitosAprobados; }
    @Override public double calcularDeducciones() { return calcularBruto() * 0.10; }
}

class DepartamentoNomina {
    private final String nombre;
    private final List<ContratoLaboral> contratos = new ArrayList<>();

    public DepartamentoNomina(String nombre) { this.nombre = nombre; }
    public void registrarContrato(ContratoLaboral c) { contratos.add(c); }

    public void liquidarNomina() {
        System.out.println("\nLIQUIDACIÓN DE NÓMINA - " + nombre + ":");
        contratos.stream().filter(ContratoLaboral::isActivo).forEach(c -> System.out.println("  " + c));
    }
}
    

