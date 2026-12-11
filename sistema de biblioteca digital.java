/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject98;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
   import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
public class Mavenproject98 {

    public static void main(String[] args) {
        Scanner ac = new Scanner(System.in);
   

        System.out.println("=== GESTIÓN UNIVERSITARIA Y MATRÍCULA ACADÉMICA ===");
        SistemaRegistroAcademico registro = new SistemaRegistroAcademico("2026-II", 450_000.0);
        registro.ofertarAsignatura(new Asignatura("IS-101", "POO I", 4, 30, null));
        registro.ofertarAsignatura(new Asignatura("IS-201", "Arquitectura de Software", 4, 2, "IS-101"));
        registro.ofertarAsignatura(new Asignatura("NI-105", "Comercio Exterior", 3, 20, null));

        EstudianteUniversitario est1 = new EstudianteUniversitario("2026-001", "Esneider Munive", 12);
        est1.registrarMateriaAprobada("IS-101");

        try {
            registro.inscribirAsignatura(est1, "IS-201");
            registro.inscribirAsignatura(est1, "NI-105");
        } catch (MatriculaException e) {
            System.err.println("Error de matrícula: " + e.getMessage());
        }
        est1.imprimirComprobante(450_000.0);
    }
}

class MatriculaException extends Exception {
    public MatriculaException(String mensaje) { super(mensaje); }
}

class Asignatura {
    private final String codigo, nombre, prerrequisito;
    private final int creditos, cupoMax;
    private int inscritos = 0;

    public Asignatura(String cod, String nom, int cred, int cupo, String prereq) {
        this.codigo = cod; this.nombre = nom; this.creditos = cred; this.cupoMax = cupo; this.prerrequisito = prereq;
    }

    void ocuparCupo() throws MatriculaException {
        if (inscritos >= cupoMax) throw new MatriculaException("Cupos agotados en " + codigo);
        inscritos++;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getCreditos() { return creditos; }
    public String getPrerrequisito() { return prerrequisito; }
}

class EstudianteUniversitario {
    private final String codigo, nombre;
    private final int maxCreditos;
    private final Set<String> aprobadas = new HashSet<>();
    private final List<Asignatura> inscritas = new ArrayList<>();

    public EstudianteUniversitario(String cod, String nom, int maxCred) {
        this.codigo = cod; this.nombre = nom; this.maxCreditos = maxCred;
    }

    public void registrarMateriaAprobada(String cod) { aprobadas.add(cod.toUpperCase()); }
    public boolean haAprobado(String cod) { return aprobadas.contains(cod.toUpperCase()); }
    public boolean estaInscrito(String cod) { return inscritas.stream().anyMatch(a -> a.getCodigo().equalsIgnoreCase(cod)); }
    public int getCreditosActuales() { return inscritas.stream().mapToInt(Asignatura::getCreditos).sum(); }
    void agregarInscrita(Asignatura a) { inscritas.add(a); }
    public int getMaxCreditos() { return maxCreditos; }

    public void imprimirComprobante(double valorCredito) {
        int cred = getCreditosActuales();
        System.out.printf("\nCOMPROBANTE [%s - %s] | Créditos: %d/%d | Total: $%,.2f COP%n",
                codigo, nombre, cred, maxCreditos, cred * valorCredito);
    }
}

class SistemaRegistroAcademico {
    private final String periodo;
    private final double valorCredito;
    private final Map<String, Asignatura> oferta = new HashMap<>();

    public SistemaRegistroAcademico(String periodo, double valorCredito) {
        this.periodo = periodo; this.valorCredito = valorCredito;
    }

    public void ofertarAsignatura(Asignatura a) { oferta.put(a.getCodigo(), a); }

    public void inscribirAsignatura(EstudianteUniversitario est, String cod) throws MatriculaException {
        Asignatura curso = oferta.get(cod.toUpperCase());
        if (curso == null) throw new MatriculaException("Asignatura no ofertada en " + periodo);
        if (est.estaInscrito(cod) || est.haAprobado(cod)) throw new MatriculaException("Asignatura ya cursada o inscrita.");
        if (curso.getPrerrequisito() != null && !est.haAprobado(curso.getPrerrequisito())) {
            throw new MatriculaException("Falta prerrequisito: " + curso.getPrerrequisito());
        }
        if (est.getCreditosActuales() + curso.getCreditos() > est.getMaxCreditos()) {
            throw new MatriculaException("Excede límite de créditos semestrales.");
        }
        curso.ocuparCupo();
        est.agregarInscrita(curso);
        System.out.println("Inscrito en [" + curso.getCodigo() + "] " + curso.getNombre());
    }
}
    

