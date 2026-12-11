/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject96;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
               import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Mavenproject96 {

    public static void main(String[] args) {
        Scanner ac = new Scanner(System.in);
 

        System.out.println("=== BIBLIOTECA DIGITAL Y LICENCIAS DRM ===");
        PlataformaBibliotecaDigital plataforma = new PlataformaBibliotecaDigital("Biblioteca Digital SENA");
        plataforma.registrarRecurso(new RecursoDigital("DIG-101", "Clean Architecture", 2, 7));

        plataforma.registrarLector(new LectorDigital("LEC-01", "Esneider Munive"));
        plataforma.registrarLector(new LectorDigital("LEC-02", "Camila Torres"));
        plataforma.registrarLector(new LectorDigital("LEC-03", "Andrés Jiménez"));

        try {
            LicenciaDRM lic1 = plataforma.solicitarPrestamo("LEC-01", "DIG-101", LocalDateTime.now());
            plataforma.solicitarPrestamo("LEC-02", "DIG-101", LocalDateTime.now());
            lic1.leerContenido(LocalDateTime.now());
            plataforma.devolverLicencia(lic1.getTokenLicencia());
            plataforma.solicitarPrestamo("LEC-03", "DIG-101", LocalDateTime.now()); // Cupo liberado
        } catch (DrmException e) {
            System.err.println("Control DRM: " + e.getMessage());
        }
        plataforma.mostrarCatalogo();
    }
}

class DrmException extends Exception {
    public DrmException(String mensaje) { super(mensaje); }
}

class RecursoDigital {
    private final String codigo, titulo;
    private final int maxLicencias, diasPrestamo;
    private int enUso = 0;

    public RecursoDigital(String codigo, String titulo, int maxLicencias, int diasPrestamo) {
        this.codigo = codigo; this.titulo = titulo; this.maxLicencias = maxLicencias; this.diasPrestamo = diasPrestamo;
    }

    void ocuparLicencia() throws DrmException {
        if (enUso >= maxLicencias) throw new DrmException("Sin licencias disponibles para " + titulo);
        enUso++;
    }

    void liberarLicencia() { if (enUso > 0) enUso--; }
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public int getDiasPrestamo() { return diasPrestamo; }

    @Override
    public String toString() {
        return String.format("[%s] %-24s | Licencias Activas: %d/%d", codigo, titulo, enUso, maxLicencias);
    }
}

class LectorDigital {
    private final String id, nombre;
    public LectorDigital(String id, String nombre) { this.id = id; this.nombre = nombre; }
    public String getId() { return id; }
    public String getNombre() { return nombre; }
}

class LicenciaDRM {
    private static int seq = 1000;
    private final String tokenLicencia = "DRM-" + (++seq);
    private final LectorDigital lector;
    private final RecursoDigital recurso;
    private final LocalDateTime expiracion;
    private boolean revocada = false;

    public LicenciaDRM(LectorDigital lector, RecursoDigital recurso, LocalDateTime emision) {
        this.lector = lector; this.recurso = recurso; this.expiracion = emision.plusDays(recurso.getDiasPrestamo());
    }

    public boolean estaVigente(LocalDateTime ahora) { return !revocada && ahora.isBefore(expiracion); }

    public void leerContenido(LocalDateTime ahora) throws DrmException {
        if (!estaVigente(ahora)) throw new DrmException("Licencia " + tokenLicencia + " expirada o revocada.");
        System.out.println("Lectura autorizada [" + tokenLicencia + "] -> " + lector.getNombre() + " leyendo " + recurso.getTitulo());
    }

    void revocar() throws DrmException {
        if (revocada) throw new DrmException("Licencia ya devuelta.");
        this.revocada = true;
        recurso.liberarLicencia();
    }

    public String getTokenLicencia() { return tokenLicencia; }
    public LectorDigital getLector() { return lector; }
    public RecursoDigital getRecurso() { return recurso; }
}

class PlataformaBibliotecaDigital {
    private final String nombre;
    private final Map<String, RecursoDigital> catalogo = new HashMap<>();
    private final Map<String, LectorDigital> lectores = new HashMap<>();
    private final List<LicenciaDRM> licencias = new ArrayList<>();

    public PlataformaBibliotecaDigital(String nombre) { this.nombre = nombre; }
    public void registrarRecurso(RecursoDigital r) { catalogo.put(r.getCodigo(), r); }
    public void registrarLector(LectorDigital l) { lectores.put(l.getId(), l); }

    public LicenciaDRM solicitarPrestamo(String idLector, String codRecurso, LocalDateTime ahora) throws DrmException {
        LectorDigital lec = lectores.get(idLector);
        RecursoDigital rec = catalogo.get(codRecurso);
        if (lec == null || rec == null) throw new DrmException("Lector o recurso no encontrado.");

        for (LicenciaDRM l : licencias) {
            if (l.estaVigente(ahora) && l.getLector().getId().equals(idLector) && l.getRecurso().getCodigo().equals(codRecurso)) {
                throw new DrmException("El lector ya posee este recurso activo.");
            }
        }
        rec.ocuparLicencia();
        LicenciaDRM nueva = new LicenciaDRM(lec, rec, ahora);
        licencias.add(nueva);
        System.out.println("Licencia emitida: " + nueva.getTokenLicencia() + " -> " + lec.getNombre());
        return nueva;
    }

    public void devolverLicencia(String token) throws DrmException {
        for (LicenciaDRM l : licencias) {
            if (l.getTokenLicencia().equalsIgnoreCase(token)) { l.revocar(); return; }
        }
        throw new DrmException("Token no encontrado.");
    }

    public void mostrarCatalogo() {
        System.out.println("\nCATÁLOGO " + nombre + ":");
        catalogo.values().forEach(r -> System.out.println("  " + r));
    }
}
        
    

