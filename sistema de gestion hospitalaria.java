/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject93;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
  import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class Mavenproject93 {

    public static void main(String[] args) {
      Scanner ac = new Scanner(System.in);



        System.out.println("=== CONTROL DE ACCESO BIOMÉTRICO ===");
        PuertaSeguridad dataCenter = new PuertaSeguridad("GATE-DC-01", "Sala de Servidores", 3, 0.85);
        dataCenter.registrarCredencial(new CredencialBiometrica("EMP-01", "Esneider Munive", "HUELLA-9981", 4));
        dataCenter.registrarCredencial(new CredencialBiometrica("EMP-02", "Camila Restrepo", "HUELLA-4412", 2));

        try {
            dataCenter.solicitarAcceso("EMP-01", "HUELLA-9981", 0.94); // Concedido
            dataCenter.solicitarAcceso("EMP-02", "HUELLA-4412", 0.96); // Denegado por nivel
        } catch (AccesoDenegadoException e) {
            System.err.println("Seguridad: " + e.getMessage());
        }
        dataCenter.imprimirBitacora();
    }
}

class AccesoDenegadoException extends Exception {
    public AccesoDenegadoException(String mensaje) { super(mensaje); }
}

class CredencialBiometrica {
    private final String idEmpleado, nombre, hashBiometrico;
    private final int nivelAutorizacion;
    private int fallos = 0;
    private boolean bloqueada = false;

    public CredencialBiometrica(String id, String nombre, String hash, int nivel) {
        if (nivel < 1 || nivel > 5) throw new IllegalArgumentException("Nivel debe estar entre 1 y 5.");
        this.idEmpleado = id; this.nombre = nombre; this.hashBiometrico = hash; this.nivelAutorizacion = nivel;
    }

    public boolean validarFirma(String hashCapturado) {
        if (bloqueada) return false;
        if (this.hashBiometrico.equals(hashCapturado)) {
            this.fallos = 0;
            return true;
        }
        if (++this.fallos >= 3) this.bloqueada = true;
        return false;
    }

    public String getIdEmpleado() { return idEmpleado; }
    public String getNombre() { return nombre; }
    public int getNivelAutorizacion() { return nivelAutorizacion; }
    public boolean isBloqueada() { return bloqueada; }
}

final class RegistroAcceso {
    private final LocalDateTime fecha = LocalDateTime.now();
    private final String idEmpleado, resultado, detalle;

    public RegistroAcceso(String id, String res, String det) { this.idEmpleado = id; this.resultado = res; this.detalle = det; }

    @Override
    public String toString() {
        return String.format("[%s] %-8s | %-10s | %s",
                fecha.format(DateTimeFormatter.ofPattern("HH:mm:ss")), idEmpleado, resultado, detalle);
    }
}

class PuertaSeguridad {
    private final String codigoPuerta, ubicacion;
    private final int nivelRequerido;
    private final double umbralConfianza;
    private final Map<String, CredencialBiometrica> credenciales = new HashMap<>();
    private final List<RegistroAcceso> bitacora = new ArrayList<>();

    public PuertaSeguridad(String cod, String ubic, int nivel, double umbral) {
        this.codigoPuerta = cod; this.ubicacion = ubic; this.nivelRequerido = nivel; this.umbralConfianza = umbral;
    }

    public void registrarCredencial(CredencialBiometrica c) { credenciales.put(c.getIdEmpleado(), c); }

    public void solicitarAcceso(String id, String hash, double confianza) throws AccesoDenegadoException {
        CredencialBiometrica cred = credenciales.get(id);
        if (cred == null || cred.isBloqueada()) {
            bitacora.add(new RegistroAcceso(id, "DENEGADO", "Credencial inválida o bloqueada."));
            throw new AccesoDenegadoException("Acceso denegado para " + id);
        }
        if (!cred.validarFirma(hash) || confianza < umbralConfianza) {
            bitacora.add(new RegistroAcceso(id, "DENEGADO", "Fallo de verificación biométrica."));
            throw new AccesoDenegadoException("Biometría rechazada.");
        }
        if (cred.getNivelAutorizacion() < nivelRequerido) {
            bitacora.add(new RegistroAcceso(id, "DENEGADO", "Nivel de autorización insuficiente."));
            throw new AccesoDenegadoException("Nivel insuficiente (Requiere nivel " + nivelRequerido + ").");
        }
        bitacora.add(new RegistroAcceso(id, "CONCEDIDO", "Ingreso autorizado a " + cred.getNombre()));
        System.out.println("Puerta [" + codigoPuerta + "] ABIERTA para " + cred.getNombre());
    }

    public void imprimirBitacora() {
        System.out.println("\nBITÁCORA DE AUDITORÍA [" + codigoPuerta + " - " + ubicacion + "]:");
        bitacora.forEach(r -> System.out.println("  " + r));
    }
}
    

