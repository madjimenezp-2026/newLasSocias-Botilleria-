package com.lassocias.model;

public class Cerveza extends Licor implements Refrigerable {
    public static final String TIPO = "Cerveza";
    public static final String PREFIJO = "CER";
    public static final String ESTILO_IPA = "IPA";
    public static final String FORMATO_BARRIL = "Barril";
    public static final String[] ESTILOS = {"Lager", "Ale", "Stout", ESTILO_IPA};
    public static final String[] FORMATOS = {"Lata", "Botella", FORMATO_BARRIL};

    private static final double FACTOR_PRECIO = 1.25;
    private static final int RECARGO_IPA = 500;
    private static final int RECARGO_BARRIL = 2000;
    private static final int TEMPERATURA_SERVICIO = 4;

    private String estilo;
    private String formato;

    public Cerveza(String codigo, String nombre, String marca, int volumenMl, double gradoAlcoholico,
                   int costoBase, String estado, Proveedor proveedor, String estilo, String formato) {
        super(codigo, nombre, marca, volumenMl, gradoAlcoholico, costoBase, estado, proveedor);
        setEstilo(estilo);
        setFormato(formato);
    }

    @Override
    public int calcularPrecio() {
        int precio = conMargen(getCostoBase(), FACTOR_PRECIO);
        if (estilo.equals(ESTILO_IPA)) {
            precio += RECARGO_IPA;
        }
        if (formato.equals(FORMATO_BARRIL)) {
            precio += RECARGO_BARRIL;
        }
        return precio;
    }

    @Override
    public int getTemperaturaServicio() {
        return TEMPERATURA_SERVICIO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return estilo + " - " + formato;
    }

    @Override
    protected String getPrefijoCodigo() {
        return PREFIJO;
    }

    public String getEstilo() {
        return estilo;
    }

    public void setEstilo(String estilo) {
        if (!estaEnLista(estilo, ESTILOS)) {
            throw new IllegalArgumentException("Estilo: seleccione una opción de la lista.");
        }
        this.estilo = estilo;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        if (!estaEnLista(formato, FORMATOS)) {
            throw new IllegalArgumentException("Formato: seleccione una opción de la lista.");
        }
        this.formato = formato;
    }
}
