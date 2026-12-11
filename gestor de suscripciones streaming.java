/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject91;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
       import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
public class Mavenproject91 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
      

        System.out.println("=== TRIAJE DE URGENCIAS HOSPITALARIAS ===");
        SalaUrgencias urgencias = new SalaUrgencias("Urgencias Clínica Caribe");
        urgencias.registrarMedico(new MedicoUrgencias("MED-101", "Dr. Julián Gómez"));
        urgencias.registrarMedico(new MedicoUrgencias("MED-102", "Dra. Sofía Pardo"));

        urgencias.ingresarPaciente("PAC-01", "Luis Soto", 34, "Esguince leve", NivelTriaje.NIVEL_4_MENOR);
        urgencias.ingresarPaciente("PAC-02", "Carmen Ruiz", 68, "Dolor torácico agudo", NivelTriaje.NIVEL_1_RESUCITACION);
        urgencias.ingresarPaciente("PAC-03", "Mateo Vargas", 12, "Fiebre 39.5°C", NivelTriaje.NIVEL_3_URGENTE);

        try {
            AtencionUrgencia a1 = urgencias.atenderSiguiente("MED-101"); // Atiende primero a Carmen (Nivel 1)
            a1.finalizarAtencion("Paciente estabilizada; traslado a unidad coronaria.");
            urgencias.atenderSiguiente("MED-102"); // Atiende a Mateo (Nivel 3)
        } catch (UrgenciasException e) {
            System.err.println("Error operativo: " + e.getMessage());
        }
        urgencias.mostrarSalaEspera();
    }
}

class UrgenciasException extends Exception {
    public UrgenciasException(String mensaje) { super(mensaje); }
}

enum NivelTriaje {
    NIVEL_1_RESUCITACION(1, "Rojo - Inmediata"),
    NIVEL_2_EMERGENCIA(2, "Naranja - 15 min"),
    NIVEL_3_URGENTE(3, "Amarillo - 60 min"),
    NIVEL_4_MENOR(4, "Verde - 120 min");

    private final int prioridad;
    private final String etiqueta;
    NivelTriaje(int prioridad, String etiqueta) { this.prioridad = prioridad; this.etiqueta = etiqueta; }
    public int getPrioridad() { return prioridad; }
    public String getEtiqueta() { return etiqueta; }
}

class PacienteUrgencias implements Comparable<PacienteUrgencias> {
    private static long contador = 0;
    private final long ordenLlegada = ++contador;
    private final String id, nombre, motivo;
    private final int edad;
    private final NivelTriaje triaje;

    public PacienteUrgencias(String id, String nombre, int edad, String motivo, NivelTriaje triaje) {
        if (edad < 0 || edad > 125) throw new IllegalArgumentException("Edad fuera de rango.");
        this.id = id; this.nombre = nombre; this.edad = edad; this.motivo = motivo; this.triaje = triaje;
    }

    @Override
    public int compareTo(PacienteUrgencias o) {
        int cmp = Integer.compare(this.triaje.getPrioridad(), o.triaje.getPrioridad());
        return (cmp != 0) ? cmp : Long.compare(this.ordenLlegada, o.ordenLlegada);
    }

    public String getNombre() { return nombre; }
    public NivelTriaje getTriaje() { return triaje; }

    @Override
    public String toString() {
        return String.format("[%s] %-16s (%d años) | %-18s | %s", id, nombre, edad, triaje.getEtiqueta(), motivo);
    }
}

class MedicoUrgencias {
    private final String registro, nombre;
    private boolean disponible = true;

    public MedicoUrgencias(String registro, String nombre) { this.registro = registro; this.nombre = nombre; }
    public String getRegistro() { return registro; }
    public String getNombre() { return nombre; }
    public boolean isDisponible() { return disponible; }
    void setDisponible(boolean disponible) { this.disponible = disponible; }
}

class AtencionUrgencia {
    private final PacienteUrgencias paciente;
    private final MedicoUrgencias medico;
    private boolean finalizada = false;

    public AtencionUrgencia(PacienteUrgencias paciente, MedicoUrgencias medico) {
        this.paciente = paciente; this.medico = medico;
        this.medico.setDisponible(false);
    }

    public void finalizarAtencion(String diagnostico) throws UrgenciasException {
        if (finalizada || diagnostico == null || diagnostico.trim().isEmpty()) {
            throw new UrgenciasException("Diagnóstico obligatorio para cerrar consulta.");
        }
        this.finalizada = true;
        this.medico.setDisponible(true);
        System.out.println("Alta médica para " + paciente.getNombre() + ": " + diagnostico);
    }
}

class SalaUrgencias {
    private final String nombreHospital;
    private final PriorityQueue<PacienteUrgencias> colaTriaje = new PriorityQueue<>();
    private final List<MedicoUrgencias> medicos = new ArrayList<>();

    public SalaUrgencias(String nombreHospital) { this.nombreHospital = nombreHospital; }
    public void registrarMedico(MedicoUrgencias m) { medicos.add(m); }

    public void ingresarPaciente(String id, String nombre, int edad, String motivo, NivelTriaje triaje) {
        colaTriaje.offer(new PacienteUrgencias(id, nombre, edad, motivo, triaje));
    }

    public AtencionUrgencia atenderSiguiente(String registroMedico) throws UrgenciasException {
        if (colaTriaje.isEmpty()) throw new UrgenciasException("No hay pacientes en espera.");
        MedicoUrgencias med = medicos.stream()
                .filter(m -> m.getRegistro().equalsIgnoreCase(registroMedico))
                .findFirst()
                .orElseThrow(() -> new UrgenciasException("Médico no encontrado."));
        if (!med.isDisponible()) throw new UrgenciasException("Médico ocupado.");

        PacienteUrgencias p = colaTriaje.poll();
        System.out.println("Atendiendo a " + p.getNombre() + " (" + p.getTriaje().getEtiqueta() + ") con " + med.getNombre());
        return new AtencionUrgencia(p, med);
    }

    public void mostrarSalaEspera() {
        System.out.println("\nEN ESPERA (" + nombreHospital + "): " + colaTriaje.size());
        colaTriaje.forEach(p -> System.out.println("  " + p));
    }
}
    

