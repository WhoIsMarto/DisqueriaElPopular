package com.disqueria.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private final String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<LanzamientoMusical> lanzamientos = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String telefono) {
        this.rut = validarRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        String limpio = nombreCompleto == null ? "" : nombreCompleto.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("Nombre completo: es obligatorio, no puede quedar vacío.");
        }
        if (limpio.length() < 3 || limpio.length() > 100) {
            throw new IllegalArgumentException("Nombre completo: debe tener entre 3 y 100 caracteres.");
        }
        boolean valido = limpio.indexOf(' ') > 0;
        for (int i = 0; i < limpio.length(); i++) {
            char c = limpio.charAt(i);
            if (c == ' ') {
                if (limpio.charAt(i - 1) == ' ') {
                    valido = false;
                }
            } else if (!Character.isLetter(c)) {
                valido = false;
            }
        }
        if (!valido) {
            throw new IllegalArgumentException("Nombre completo: escriba nombre y apellido, solo con letras y espacios.");
        }
        this.nombreCompleto = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        String limpio = telefono == null ? "" : telefono.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("Teléfono: es obligatorio, no puede quedar vacío.");
        }
        boolean valido = limpio.length() == 9;
        for (int i = 0; i < limpio.length(); i++) {
            char c = limpio.charAt(i);
            if (c < '0' || c > '9') {
                valido = false;
            }
        }
        if (!valido) {
            throw new IllegalArgumentException("Teléfono: deben ser exactamente 9 dígitos, sin espacios ni letras.");
        }
        this.telefono = limpio;
    }

    public List<LanzamientoMusical> getLanzamientos() {
        return new ArrayList<>(lanzamientos);
    }

    public int getCantidadLanzamientos() {
        return lanzamientos.size();
    }

    public void agregarLanzamiento(LanzamientoMusical lanzamiento) {
        quitarLanzamiento(lanzamiento);
        lanzamientos.add(lanzamiento);
    }

    public void quitarLanzamiento(LanzamientoMusical lanzamiento) {
        for (int i = lanzamientos.size() - 1; i >= 0; i--) {
            if (lanzamientos.get(i).getCodigo().equals(lanzamiento.getCodigo())) {
                lanzamientos.remove(i);
            }
        }
    }

    public void limpiarLanzamientos() {
        lanzamientos.clear();
    }

    private static String validarRut(String valor) {
        String rut = valor == null ? "" : valor.trim().replace(".", "").toUpperCase();
        if (rut.isEmpty()) {
            throw new IllegalArgumentException("RUT: es obligatorio, no puede quedar vacío.");
        }
        if (!tieneFormatoRut(rut)) {
            throw new IllegalArgumentException("RUT: formato inválido. Escríbalo como 12345678-5 (con guion y dígito verificador).");
        }
        String cuerpo = rut.substring(0, rut.length() - 2);
        char digito = rut.charAt(rut.length() - 1);
        if (digito != calcularDigitoVerificador(cuerpo)) {
            throw new IllegalArgumentException("RUT: el dígito verificador no corresponde.");
        }
        return rut;
    }

    private static boolean tieneFormatoRut(String rut) {
        int largo = rut.length();
        if (largo != 9 && largo != 10) {
            return false;
        }
        if (rut.charAt(largo - 2) != '-') {
            return false;
        }
        for (int i = 0; i < largo - 2; i++) {
            if (rut.charAt(i) < '0' || rut.charAt(i) > '9') {
                return false;
            }
        }
        char verificador = rut.charAt(largo - 1);
        return (verificador >= '0' && verificador <= '9') || verificador == 'K';
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cliente)) {
            return false;
        }
        return rut.equals(((Cliente) otro).rut);
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
