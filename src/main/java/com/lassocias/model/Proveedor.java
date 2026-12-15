package com.lassocias.model;

public class Proveedor {
    private int id;
    private final String rut;
    private String nombre;
    private String telefono;

    public Proveedor(String rut, String nombre, String telefono) {
        this.rut = validarRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("Nombre de la empresa: es obligatorio, no puede quedar vacío.");
        }
        if (limpio.length() < 3 || limpio.length() > 60) {
            throw new IllegalArgumentException("Nombre de la empresa: debe tener entre 3 y 60 caracteres.");
        }
        this.nombre = limpio;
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
        if (!(otro instanceof Proveedor)) {
            return false;
        }
        return rut.equals(((Proveedor) otro).rut);
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
