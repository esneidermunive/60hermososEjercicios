/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject94;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
      import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
public class Mavenproject94 {

    public static void main(String[] args) {
        Scanner ac = new Scanner(System.in);


        System.out.println("=== AGENDA DE CITAS MÉDICAS ===");
        AgendaClinica clinica = new AgendaClinica("Centro Médico Cartagena");
        clinica.registrarEspecialista(new Especialista("REG-501", "Dr. Carlos Martínez", "Cardiología"));

        PacienteCita p1 = new PacienteCita("CC-104511", "Esneider Munive");
        PacienteCita p2 = new PacienteCita("CC-104522", "Laura Gómez");

        LocalDateTime t1 = LocalDateTime.of(2026, 12, 15, 9, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 12, 15, 9, 15);

        try {
            CitaMedica c1 = clinica.agendarCita("REG-501", p1, t1, 30, "Control cardiovascular");
            clinica.agendarCita("REG-501", p2, t2, 30, "Consulta general"); // Solapamiento bloqueado
            clinica.cancelarCita(c1.getCodigoCita());
        } catch (AgendaException e) {
            System.err.println("Conflicto de agenda: " + e.getMessage());
        }
        clinica.mostrarAgenda();
    }
}

class AgendaException extends Exception {
    public AgendaException(String mensaje) { super(mensaje); }
}

class Especialista {
    private final String registro, nombre, especialidad;
    public Especialista(String reg, String nom, String esp) { this.registro = reg; this.nombre = nom; this.especialidad = esp; }
    public String getRegistro() { return registro; }
    public String getNombre() { return nombre; }
}

class PacienteCita {
    private final String documento, nombre;
    public PacienteCita(String doc, String nom) { this.documento = doc; this.nombre = nom; }
    public String getDocumento() { return documento; }
    public String getNombre() { return nombre; }
}

class CitaMedica {
    public enum EstadoCita { AGENDADA, COMPLETADA, CANCELADA }

    private static int seq = 300;
    private final String codigoCita = "CIT-" + (++seq);
    private final Especialista especialista;
    private final PacienteCita paciente;
    private final LocalDateTime inicio, fin;
    private final String motivo;
    private EstadoCita estado = EstadoCita.AGENDADA;

    public CitaMedica(Especialista esp, PacienteCita pac, LocalDateTime inicio, int duracionMin, String motivo) {
        this.especialista = esp; this.paciente = pac;
        this.inicio = inicio; this.fin = inicio.plusMinutes(duracionMin); this.motivo = motivo;
    }

    public boolean seSolapaCon(LocalDateTime otroInicio, LocalDateTime otroFin) {
        return estado != EstadoCita.CANCELADA && inicio.isBefore(otroFin) && otroInicio.isBefore(fin);
    }

    public void cancelar() { this.estado = EstadoCita.CANCELADA; }
    public String getCodigoCita() { return codigoCita; }
    public Especialista getEspecialista() { return especialista; }
    public PacienteCita getPaciente() { return paciente; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("[%s] %s | %s | Paciente: %s | %s",
                codigoCita, inicio.format(fmt), especialista.getNombre(), paciente.getNombre(), estado);
    }
}

class AgendaClinica {
    private final String nombreClinica;
    private final List<Especialista> especialistas = new ArrayList<>();
    private final List<CitaMedica> citas = new ArrayList<>();

    public AgendaClinica(String nombreClinica) { this.nombreClinica = nombreClinica; }
    public void registrarEspecialista(Especialista e) { especialistas.add(e); }

    public CitaMedica agendarCita(String regMedico, PacienteCita pac, LocalDateTime inicio, int min, String motivo)
            throws AgendaException {
        Especialista med = especialistas.stream()
                .filter(e -> e.getRegistro().equalsIgnoreCase(regMedico))
                .findFirst()
                .orElseThrow(() -> new AgendaException("Especialista no encontrado."));

        LocalDateTime fin = inicio.plusMinutes(min);
        for (CitaMedica c : citas) {
            if (c.seSolapaCon(inicio, fin) && c.getEspecialista().getRegistro().equals(med.getRegistro())) {
                throw new AgendaException("Horario ocupado para " + med.getNombre());
            }
        }
        CitaMedica nueva = new CitaMedica(med, pac, inicio, min, motivo);
        citas.add(nueva);
        System.out.println("Agendada: " + nueva);
        return nueva;
    }

    public void cancelarCita(String codigo) throws AgendaException {
        for (CitaMedica c : citas) {
            if (c.getCodigoCita().equalsIgnoreCase(codigo)) { c.cancelar(); return; }
        }
        throw new AgendaException("Cita no encontrada.");
    }

    public void mostrarAgenda() {
        System.out.println("\nAGENDA DE " + nombreClinica + ":");
        citas.forEach(c -> System.out.println("  " + c));
    }
}
    

