/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject100;

/**
 *
 * @author Usuario
 */
import java.util.Scanner;
       import java.util.ArrayList;
import java.util.List;
public class Mavenproject100 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
 


        System.out.println("=== CUENTA BANCARIA CON TOPE DIARIO ===");
        CuentaBancariaSegura cuenta = new CuentaBancariaSegura("CTA-9901", "Esneider Munive", 2_000_000.0, 1_500_000.0);

        try {
            cuenta.consignar(500_000.0);
            cuenta.retirar(800_000.0);
            cuenta.retirar(900_000.0); // Excede el tope diario acumulado de $1.500.000
        } catch (OperacionBancariaException e) {
            System.err.println("Seguridad bancaria: " + e.getMessage());
        }
        cuenta.imprimirExtracto();
    }
}

class OperacionBancariaException extends Exception {
    public OperacionBancariaException(String mensaje) { super(mensaje); }
}

class CuentaBancariaSegura {
    private final String numeroCuenta, titular;
    private double saldo;
    private final double topeRetiroDiario;
    private double retiradoHoy = 0.0;
    private final List<String> movimientos = new ArrayList<>();

    public CuentaBancariaSegura(String numeroCuenta, String titular, double saldoInicial, double topeRetiroDiario) {
        if (saldoInicial < 0 || topeRetiroDiario <= 0) throw new IllegalArgumentException("Parámetros de cuenta inválidos.");
        this.numeroCuenta = numeroCuenta;
        this.titular = titular;
        this.saldo = saldoInicial;
        this.topeRetiroDiario = topeRetiroDiario;
        movimientos.add(String.format("Apertura de cuenta: +$%,.2f", saldoInicial));
    }

    public void consignar(double monto) throws OperacionBancariaException {
        if (monto <= 0) throw new OperacionBancariaException("El monto a consignar debe ser positivo.");
        this.saldo += monto;
        movimientos.add(String.format("Consignación: +$%,.2f | Saldo: $%,.2f", monto, saldo));
    }

    public void retirar(double monto) throws OperacionBancariaException {
        if (monto <= 0) throw new OperacionBancariaException("Monto de retiro inválido.");
        if (monto > saldo) throw new OperacionBancariaException("Fondos insuficientes.");
        if (retiradoHoy + monto > topeRetiroDiario) {
            throw new OperacionBancariaException("Supera el tope máximo de retiro diario ($" + topeRetiroDiario + ").");
        }
        this.saldo -= monto;
        this.retiradoHoy += monto;
        movimientos.add(String.format("Retiro: -$%,.2f | Saldo: $%,.2f", monto, saldo));
    }

    public void imprimirExtracto() {
        System.out.println("\nEXTRACTO CUENTA [" + numeroCuenta + " - " + titular + "]:");
        movimientos.forEach(m -> System.out.println("  " + m));
    }
}
                
    

