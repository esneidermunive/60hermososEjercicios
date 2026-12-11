/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject83;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
     import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
public class Mavenproject83 {

    public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
    

        System.out.println("=== MONITOR DE SIGNOS VITALES HOSPITALARIO (UCI) ===");
        PacienteUCI paciente = new PacienteUCI("HC-88412", "Roberto Carlos Mendoza", 64, "Cama UCI-04");
        MonitorSignosVitales monitor = new MonitorSignosVitales("MON-04", paciente);

        monitor.registrarObservador((p, lectura, anomalias) ->
                System.out.println("   [ALARMA CENTRAL] " + p.getNombre() + " -> " + anomalias));

        monitor.registrarLecturaSignos(76, 118, 78, 98.0, 36.7);  // Estable
        monitor.registrarLecturaSignos(138, 155, 96, 86.5, 38.6); // Crítico -> dispara alerta
    }
}

interface ObservadorClinico {
    void onAlertaCritica(PacienteUCI paciente, RegistroSignosVitales lectura, List<String> anomalias);
}

class PacienteUCI {
    private final String historiaClinica;
    private final String nombre;
    private final int edad;
    private final String ubicacionCama;

    public PacienteUCI(String historiaClinica, String nombre, int edad, String ubicacionCama) {
        this.historiaClinica = historiaClinica;
        this.nombre = nombre;
        this.edad = edad;
        this.ubicacionCama = ubicacionCama;
    }
    public String getNombre() { return nombre; }
}

final class RegistroSignosVitales {
    private final LocalDateTime timestamp = LocalDateTime.now();
    private final int fc, sistolica, diastolica;
    private final double spo2, temp;

    public RegistroSignosVitales(int fc, int sistolica, int diastolica, double spo2, double temp) {
        if (sistolica <= diastolica || spo2 < 30 || spo2 > 100) {
            throw new IllegalArgumentException("Valores fisiológicos inválidos.");
        }
        this.fc = fc;
        this.sistolica = sistolica;
        this.diastolica = diastolica;
        this.spo2 = spo2;
        this.temp = temp;
    }

    public List<String> evaluarAnomaliasClinicas() {
        List<String> alertas = new ArrayList<>();
        if (fc > 110) alertas.add("Taquicardia (" + fc + " lpm)");
        if (sistolica > 140) alertas.add("Hipertensión (" + sistolica + "/" + diastolica + ")");
        if (spo2 < 92.0) alertas.add("Hipoxemia (SpO2: " + spo2 + "%)");
        if (temp >= 38.0) alertas.add("Fiebre (" + temp + " °C)");
        return alertas;
    }

    @Override
    public String toString() {
        return String.format("[%s] FC:%d | PA:%d/%d | SpO2:%.1f%% | Temp:%.1f°C",
                timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")), fc, sistolica, diastolica, spo2, temp);
    }
}

class MonitorSignosVitales {
    private final String idEquipo;
    private final PacienteUCI paciente;
    private final List<ObservadorClinico> observadores = new ArrayList<>();

    public MonitorSignosVitales(String idEquipo, PacienteUCI paciente) {
        this.idEquipo = idEquipo;
        this.paciente = paciente;
    }

    public void registrarObservador(ObservadorClinico obs) { observadores.add(obs); }

    public void registrarLecturaSignos(int fc, int sis, int dia, double spo2, double temp) {
        RegistroSignosVitales lectura = new RegistroSignosVitales(fc, sis, dia, spo2, temp);
        System.out.println("Lectura [" + idEquipo + "]: " + lectura);
        List<String> anomalias = lectura.evaluarAnomaliasClinicas();
        if (!anomalias.isEmpty()) {
            observadores.forEach(o -> o.onAlertaCritica(paciente, lectura, anomalias));
        }
    }
}
       
    

