/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject87;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
     import java.util.ArrayList;
import java.util.List;
public class Mavenproject87 {

    public static void main(String[] args) {
      Scanner sc = new Scanner(System.in);
   


        System.out.println("=== TABLERO KANBAN ÁGIL ===");
        Desarrollador dev1 = new Desarrollador("DEV-01", "Esneider Munive", "Backend Java");
        Desarrollador dev2 = new Desarrollador("DEV-02", "Camila Ortiz", "Frontend UI");

        TableroKanban tablero = new TableroKanban("Proyecto SportCore", 2);
        tablero.agregarTarea(new TareaKanban("US-101", "API REST de reservas", 5, dev1));
        tablero.agregarTarea(new TareaKanban("US-102", "Calendario interactivo", 3, dev2));
        tablero.agregarTarea(new TareaKanban("US-103", "Autenticación JWT", 8, dev1));

        try {
            tablero.moverTarea("US-101", EstadoKanban.EN_PROGRESO);
            tablero.moverTarea("US-102", EstadoKanban.EN_PROGRESO);
            tablero.moverTarea("US-103", EstadoKanban.EN_PROGRESO); // Excede límite WIP de 2
        } catch (KanbanException e) {
            System.err.println("Control WIP: " + e.getMessage());
        }

        try {
            tablero.moverTarea("US-101", EstadoKanban.EN_REVISION);
            tablero.moverTarea("US-101", EstadoKanban.COMPLETADA);
        } catch (KanbanException e) {
            System.err.println("Error de flujo: " + e.getMessage());
        }
        tablero.mostrarTablero();
    }
}

enum EstadoKanban { PENDIENTE, EN_PROGRESO, EN_REVISION, COMPLETADA }

class KanbanException extends Exception {
    public KanbanException(String mensaje) { super(mensaje); }
}

class Desarrollador {
    private final String id, nombre, especialidad;
    public Desarrollador(String id, String nombre, String especialidad) {
        this.id = id; this.nombre = nombre; this.especialidad = especialidad;
    }
    public String getNombre() { return nombre; }
}

class TareaKanban {
    private final String codigo, titulo;
    private final int puntosHistoria;
    private final Desarrollador responsable;
    private EstadoKanban estado = EstadoKanban.PENDIENTE;

    public TareaKanban(String codigo, String titulo, int puntos, Desarrollador responsable) {
        this.codigo = codigo; this.titulo = titulo;
        this.puntosHistoria = puntos; this.responsable = responsable;
    }

    public void avanzarEstado(EstadoKanban destino) throws KanbanException {
        if (destino != EstadoKanban.PENDIENTE && responsable == null) {
            throw new KanbanException("La tarea requiere desarrollador asignado.");
        }
        boolean valida =
            (estado == EstadoKanban.PENDIENTE && destino == EstadoKanban.EN_PROGRESO) ||
            (estado == EstadoKanban.EN_PROGRESO && destino == EstadoKanban.EN_REVISION) ||
            (estado == EstadoKanban.EN_REVISION && destino == EstadoKanban.EN_PROGRESO) ||
            (estado == EstadoKanban.EN_REVISION && destino == EstadoKanban.COMPLETADA);

        if (!valida) throw new KanbanException("Transición inválida de " + estado + " a " + destino);
        this.estado = destino;
    }

    public String getCodigo() { return codigo; }
    public EstadoKanban getEstado() { return estado; }

    @Override
    public String toString() {
        return String.format("[%s] %-26s (%d pts) - Resp: %s",
                codigo, titulo, puntosHistoria, responsable != null ? responsable.getNombre() : "N/A");
    }
}

class TableroKanban {
    private final String nombreProyecto;
    private final int limiteWip;
    private final List<TareaKanban> tareas = new ArrayList<>();

    public TableroKanban(String nombreProyecto, int limiteWip) {
        this.nombreProyecto = nombreProyecto;
        this.limiteWip = limiteWip;
    }

    public void agregarTarea(TareaKanban t) { tareas.add(t); }

    public void moverTarea(String codigo, EstadoKanban destino) throws KanbanException {
        TareaKanban tarea = tareas.stream()
                .filter(t -> t.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new KanbanException("Tarea no encontrada: " + codigo));

        if (destino == EstadoKanban.EN_PROGRESO && tarea.getEstado() != EstadoKanban.EN_PROGRESO) {
            long enProgreso = tareas.stream().filter(t -> t.getEstado() == EstadoKanban.EN_PROGRESO).count();
            if (enProgreso >= limiteWip) throw new KanbanException("Límite WIP (" + limiteWip + ") alcanzado.");
        }
        tarea.avanzarEstado(destino);
        System.out.println("Tarjeta [" + codigo + "] -> " + destino);
    }

    public void mostrarTablero() {
        System.out.println("\nTABLERO KANBAN: " + nombreProyecto);
        for (EstadoKanban col : EstadoKanban.values()) {
            System.out.println(">> " + col + ":");
            tareas.stream().filter(t -> t.getEstado() == col).forEach(t -> System.out.println("   " + t));
        }
    }
}
    

