package com.lassocias.model;

import java.time.Year;

public class Vino extends Licor implements Refrigerable {
    public static final String TIPO = "Vino";
    public static final String PREFIJO = "VIN";
    public static final String CEPA_SAUVIGNON_BLANC = "Sauvignon Blanc";
    public static final String CEPA_CHARDONNAY = "Chardonnay";
    public static final String CRIANZA_RESERVA = "Reserva";
    public static final String CRIANZA_GRAN_RESERVA = "Gran Reserva";
    public static final String[] CEPAS = {"Cabernet Sauvignon", "Merlot", "Carmenere",
            CEPA_SAUVIGNON_BLANC, CEPA_CHARDONNAY};
    public static final String[] CRIANZAS = {"Joven", CRIANZA_RESERVA, CRIANZA_GRAN_RESERVA};
    public static final int ANIO_MINIMO = 1990;

    private static final double FACTOR_PRECIO = 1.35;
    private static final int RECARGO_RESERVA = 3000;
    private static final int RECARGO_GRAN_RESERVA = 8000;
    private static final int TEMPERATURA_BLANCO = 8;
    private static final int TEMPERATURA_TINTO = 16;

    private String cepa;
    private int anioCosecha;
    private String crianza;

    public Vino(String codigo, String nombre, String marca, int volumenMl, double gradoAlcoholico,
                int costoBase, String estado, Proveedor proveedor, String cepa, int anioCosecha, String crianza) {
        super(codigo, nombre, marca, volumenMl, gradoAlcoholico, costoBase, estado, proveedor);
        setCepa(cepa);
        setAnioCosecha(anioCosecha);
        setCrianza(crianza);
    }

    @Override
    public int calcularPrecio() {
        int precio = conMargen(getCostoBase(), FACTOR_PRECIO);
        if (crianza.equals(CRIANZA_RESERVA)) {
            precio += RECARGO_RESERVA;
        } else if (crianza.equals(CRIANZA_GRAN_RESERVA)) {
            precio += RECARGO_GRAN_RESERVA;
        }
        return precio;
    }

    public boolean esBlanco() {
        return cepa.equals(CEPA_SAUVIGNON_BLANC) || cepa.equals(CEPA_CHARDONNAY);
    }

    @Override
    public int getTemperaturaServicio() {
        return esBlanco() ? TEMPERATURA_BLANCO : TEMPERATURA_TINTO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return cepa + " " + anioCosecha + " - " + crianza;
    }

    @Override
    protected String getPrefijoCodigo() {
        return PREFIJO;
    }

    public String getCepa() {
        return cepa;
    }

    public void setCepa(String cepa) {
        if (!estaEnLista(cepa, CEPAS)) {
            throw new IllegalArgumentException("Cepa: seleccione una opción de la lista.");
        }
        this.cepa = cepa;
    }

    public int getAnioCosecha() {
        return anioCosecha;
    }

    public void setAnioCosecha(int anioCosecha) {
        int anioActual = Year.now().getValue();
        if (anioCosecha < ANIO_MINIMO || anioCosecha > anioActual) {
            throw new IllegalArgumentException("Año de cosecha: debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioCosecha = anioCosecha;
    }

    public String getCrianza() {
        return crianza;
    }

    public void setCrianza(String crianza) {
        if (!estaEnLista(crianza, CRIANZAS)) {
            throw new IllegalArgumentException("Crianza: seleccione una opción de la lista.");
        }
        this.crianza = crianza;
    }
}
