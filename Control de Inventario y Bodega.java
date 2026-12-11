/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject81;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
      import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public class Mavenproject81 {

    public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
  


        System.out.println("=== SISTEMA DE VOTACIÓN ELECTRÓNICA ===");
        UrnaElectoral urna = new UrnaElectoral("Elección Representante Estudiantil 2026");

        urna.registrarCandidato(new Candidato(101, "María Fernanda Gómez", "Innovación Digital"));
        urna.registrarCandidato(new Candidato(102, "Sebastián Torres", "Bienestar y Deporte"));
        urna.registrarCandidato(new Candidato(103, "Voto en Blanco", "Independiente"));

        Votante v1 = new Votante("1045001111", "Andrés Felipe Ruiz");
        Votante v2 = new Votante("1045002222", "Camila Andrea Díaz");
        Votante v3 = new Votante("1045003333", "Jorge Luis Mendoza");

        urna.registrarVotanteEnPadron(v1);
        urna.registrarVotanteEnPadron(v2);
        urna.registrarVotanteEnPadron(v3);

        urna.abrirUrna();
        try {
            urna.emitirVoto(v1, 101);
            urna.emitirVoto(v2, 102);
            urna.emitirVoto(v3, 101);
            urna.emitirVoto(v1, 102); // Intento de doble voto (lanza excepción)
        } catch (VotacionException e) {
            System.err.println("Seguridad electoral: " + e.getMessage());
        }

        urna.cerrarUrna();
        urna.publicarResultadosEscrutinio();
    }
}

class VotacionException extends Exception {
    public VotacionException(String mensaje) { super(mensaje); }
}

class Candidato {
    private final int numeroTarjeton;
    private final String nombre;
    private final String movimiento;
    private int votosRecibidos;

    public Candidato(int numeroTarjeton, String nombre, String movimiento) {
        if (numeroTarjeton <= 0 || nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Datos de candidato inválidos.");
        }
        this.numeroTarjeton = numeroTarjeton;
        this.nombre = nombre.trim();
        this.movimiento = (movimiento != null && !movimiento.trim().isEmpty()) ? movimiento.trim() : "Independiente";
    }

    void incrementarVoto() { this.votosRecibidos++; }
    public int getNumeroTarjeton() { return numeroTarjeton; }
    public String getNombre() { return nombre; }
    public int getVotosRecibidos() { return votosRecibidos; }

    @Override
    public String toString() {
        return String.format("[Tarjetón #%d] %-24s (%s)", numeroTarjeton, nombre, movimiento);
    }
}

class Votante {
    private final String documentoIdentidad;
    private final String nombreCompleto;
    private boolean haVotado;

    public Votante(String documentoIdentidad, String nombreCompleto) {
        if (documentoIdentidad == null || documentoIdentidad.trim().isEmpty()
                || nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("Documento y nombre son obligatorios.");
        }
        this.documentoIdentidad = documentoIdentidad.trim();
        this.nombreCompleto = nombreCompleto.trim();
    }

    void marcarComoVotado() { this.haVotado = true; }
    public String getDocumentoIdentidad() { return documentoIdentidad; }
    public String getNombreCompleto() { return nombreCompleto; }
    public boolean isHaVotado() { return haVotado; }
}

class UrnaElectoral {
    public enum EstadoUrna { CONFIGURACION, ABIERTA, CERRADA }

    private final String nombreEleccion;
    private EstadoUrna estado = EstadoUrna.CONFIGURACION;
    private final List<Candidato> candidatos = new ArrayList<>();
    private final Set<String> padronDocumentos = new HashSet<>();
    private final Set<String> documentosQueYaVotaron = new HashSet<>();
    private int totalVotosEmitidos = 0;

    public UrnaElectoral(String nombreEleccion) { this.nombreEleccion = nombreEleccion; }

    public void registrarCandidato(Candidato c) {
        if (estado != EstadoUrna.CONFIGURACION) throw new IllegalStateException("Urna ya iniciada.");
        candidatos.add(c);
    }

    public void registrarVotanteEnPadron(Votante v) {
        if (estado != EstadoUrna.CONFIGURACION) throw new IllegalStateException("Padrón cerrado.");
        padronDocumentos.add(v.getDocumentoIdentidad());
    }

    public void abrirUrna() { this.estado = EstadoUrna.ABIERTA; }
    public void cerrarUrna() { this.estado = EstadoUrna.CERRADA; }

    public void emitirVoto(Votante votante, int numeroTarjeton) throws VotacionException {
        if (estado != EstadoUrna.ABIERTA) throw new VotacionException("La urna no está abierta.");
        String doc = votante.getDocumentoIdentidad();
        if (!padronDocumentos.contains(doc)) throw new VotacionException("Documento no empadronado: " + doc);
        if (votante.isHaVotado() || documentosQueYaVotaron.contains(doc)) {
            throw new VotacionException("El ciudadano " + votante.getNombreCompleto() + " ya votó.");
        }
        Candidato elegido = candidatos.stream()
                .filter(c -> c.getNumeroTarjeton() == numeroTarjeton)
                .findFirst()
                .orElseThrow(() -> new VotacionException("Tarjetón inválido: #" + numeroTarjeton));

        elegido.incrementarVoto();
        votante.marcarComoVotado();
        documentosQueYaVotaron.add(doc);
        totalVotosEmitidos++;
        System.out.println("Voto registrado para documento: " + doc);
    }

    public void publicarResultadosEscrutinio() {
        if (estado != EstadoUrna.CERRADA) throw new IllegalStateException("Debe cerrar la urna primero.");
        System.out.println("\nACTA OFICIAL: " + nombreEleccion);
        for (Candidato c : candidatos) {
            System.out.printf("  %-42s | Votos: %d%n", c, c.getVotosRecibidos());
        }
    }
}
    

