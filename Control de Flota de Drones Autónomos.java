/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject86;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
     import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
public class Mavenproject86 {

    public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
   

        System.out.println("=== SISTEMA DE SUBASTAS EN LÍNEA ===");
        UsuarioSubasta vendedor = new UsuarioSubasta("USR-01", "Galería Arte Caribe", 5000.0);
        UsuarioSubasta postor1 = new UsuarioSubasta("USR-02", "Valentina Reyes", 2500.0);
        UsuarioSubasta postor2 = new UsuarioSubasta("USR-03", "Sebastián Cano", 3000.0);

        LoteSubasta lote = new LoteSubasta("LOTE-77", "Reloj Mecánico Suizo 1965", vendedor, 500.0, 50.0);
        lote.abrirSubasta();

        try {
            lote.recibirPuja(postor1, 550.0);
            lote.recibirPuja(postor2, 620.0);
            lote.recibirPuja(postor1, 700.0);
            lote.recibirPuja(vendedor, 800.0); // Auto-puja bloqueada
        } catch (SubastaException e) {
            System.err.println("Regla de subasta: " + e.getMessage());
        }

        lote.cerrarSubasta();
        lote.imprimirHistorialPujas();
    }
}

class SubastaException extends Exception {
    public SubastaException(String mensaje) { super(mensaje); }
}

class UsuarioSubasta {
    private final String idUsuario;
    private final String nombre;
    private double saldoDisponible;

    public UsuarioSubasta(String idUsuario, String nombre, double saldoDisponible) {
        if (saldoDisponible < 0) throw new IllegalArgumentException("Saldo negativo inválido.");
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.saldoDisponible = saldoDisponible;
    }

    public void descontarSaldo(double monto) {
        if (monto > saldoDisponible) throw new IllegalStateException("Saldo insuficiente.");
        this.saldoDisponible -= monto;
    }

    public String getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public double getSaldoDisponible() { return saldoDisponible; }
}

final class Puja {
    private final UsuarioSubasta postor;
    private final double montoOfertado;
    private final LocalDateTime fechaHora = LocalDateTime.now();

    public Puja(UsuarioSubasta postor, double montoOfertado) {
        this.postor = postor;
        this.montoOfertado = montoOfertado;
    }

    public UsuarioSubasta getPostor() { return postor; }
    public double getMontoOfertado() { return montoOfertado; }

    @Override
    public String toString() {
        return String.format("[%s] %-18s | Oferta: $%.2f",
                fechaHora.format(DateTimeFormatter.ofPattern("HH:mm:ss")), postor.getNombre(), montoOfertado);
    }
}

class LoteSubasta {
    public enum EstadoSubasta { PROGRAMADA, ACTIVA, FINALIZADA }

    private final String codigoLote, titulo;
    private final UsuarioSubasta vendedor;
    private final double precioBase, incrementoMinimo;
    private double precioActual;
    private Puja pujaGanadora;
    private EstadoSubasta estado = EstadoSubasta.PROGRAMADA;
    private final List<Puja> historial = new ArrayList<>();

    public LoteSubasta(String codigoLote, String titulo, UsuarioSubasta vendedor, double base, double incMin) {
        this.codigoLote = codigoLote;
        this.titulo = titulo;
        this.vendedor = vendedor;
        this.precioBase = base;
        this.incrementoMinimo = incMin;
        this.precioActual = base;
    }

    public void abrirSubasta() { this.estado = EstadoSubasta.ACTIVA; }

    public void recibirPuja(UsuarioSubasta postor, double monto) throws SubastaException {
        if (estado != EstadoSubasta.ACTIVA) throw new SubastaException("La subasta no está activa.");
        if (postor.getIdUsuario().equals(vendedor.getIdUsuario())) {
            throw new SubastaException("El vendedor no puede pujar por su propio lote.");
        }
        if (postor.getSaldoDisponible() < monto) throw new SubastaException("Saldo insuficiente.");

        double minimo = (pujaGanadora == null) ? precioBase : (precioActual + incrementoMinimo);
        if (monto < minimo) throw new SubastaException("La oferta mínima requerida es $" + minimo);

        Puja nueva = new Puja(postor, monto);
        historial.add(nueva);
        this.pujaGanadora = nueva;
        this.precioActual = monto;
        System.out.printf("Oferta líder -> %s: $%.2f%n", postor.getNombre(), monto);
    }

    public void cerrarSubasta() {
        this.estado = EstadoSubasta.FINALIZADA;
        if (pujaGanadora != null) {
            pujaGanadora.getPostor().descontarSaldo(precioActual);
            System.out.printf("Adjudicado a %s por $%.2f%n", pujaGanadora.getPostor().getNombre(), precioActual);
        }
    }

    public void imprimirHistorialPujas() {
        System.out.println("\nHISTORIAL DE PUJAS [" + codigoLote + " - " + titulo + "]:");
        historial.forEach(p -> System.out.println("  " + p));
    }
}
    

