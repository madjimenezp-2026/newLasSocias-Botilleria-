package com.lassocias.model;

public class Destilado extends Licor {
    public static final String TIPO = "Destilado";
    public static final String PREFIJO = "DES";
    public static final String[] CATEGORIAS = {"Pisco", "Whisky", "Ron", "Vodka", "Gin", "Tequila"};
    public static final int ANIOS_MAXIMO = 30;

    private static final double FACTOR_PRECIO = 1.45;
    private static final int RECARGO_POR_ANIO = 1500;

    private String categoria;
    private int aniosAnejamiento;

    public Destilado(String codigo, String nombre, String marca, int volumenMl, double gradoAlcoholico,
                     int costoBase, String estado, Proveedor proveedor, String categoria, int aniosAnejamiento) {
        super(codigo, nombre, marca, volumenMl, gradoAlcoholico, costoBase, estado, proveedor);
        setCategoria(categoria);
        setAniosAnejamiento(aniosAnejamiento);
    }

    @Override
    public int calcularPrecio() {
        return conMargen(getCostoBase(), FACTOR_PRECIO) + RECARGO_POR_ANIO * aniosAnejamiento;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return categoria + " - " + aniosAnejamiento + (aniosAnejamiento == 1 ? " año" : " años");
    }

    @Override
    protected String getPrefijoCodigo() {
        return PREFIJO;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (!estaEnLista(categoria, CATEGORIAS)) {
            throw new IllegalArgumentException("Categoría: seleccione una opción de la lista.");
        }
        this.categoria = categoria;
    }

    public int getAniosAnejamiento() {
        return aniosAnejamiento;
    }

    public void setAniosAnejamiento(int aniosAnejamiento) {
        if (aniosAnejamiento < 0 || aniosAnejamiento > ANIOS_MAXIMO) {
            throw new IllegalArgumentException("Años de añejamiento: debe estar entre 0 y " + ANIOS_MAXIMO + ".");
        }
        this.aniosAnejamiento = aniosAnejamiento;
    }
}
