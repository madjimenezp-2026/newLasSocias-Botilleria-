package com.lassocias.model;

public abstract class Licor {
    public static final String ESTADO_POR_RECIBIR = "Por recibir";
    public static final String ESTADO_EN_EXHIBICION = "En exhibición";
    public static final String[] ESTADOS = {ESTADO_POR_RECIBIR, "En bodega", ESTADO_EN_EXHIBICION, "Vendido"};
    public static final int VOLUMEN_MINIMO = 50;
    public static final int VOLUMEN_MAXIMO = 5000;
    public static final double GRADO_MINIMO = 0.5;
    public static final double GRADO_MAXIMO = 70;
    public static final int COSTO_MINIMO = 500;
    public static final int COSTO_MAXIMO = 500000;

    private int id;
    private final String codigo;
    private String nombre;
    private String marca;
    private int volumenMl;
    private double gradoAlcoholico;
    private int costoBase;
    private String estado;
    private Proveedor proveedor;

    protected Licor(String codigo, String nombre, String marca, int volumenMl, double gradoAlcoholico,
                    int costoBase, String estado, Proveedor proveedor) {
        String codigoLimpio = codigo == null ? "" : codigo.trim().toUpperCase();
        if (codigoLimpio.isEmpty()) {
            throw new IllegalArgumentException("Código: es obligatorio, no puede quedar vacío.");
        }
        if (!formatoCodigoValido(codigoLimpio)) {
            throw new IllegalArgumentException("Código: formato inválido para " + getTipo().toLowerCase()
                    + ". Debe ser " + getPrefijoCodigo() + ", un guion y cuatro dígitos (ej. "
                    + getPrefijoCodigo() + "-0123).");
        }
        this.codigo = codigoLimpio;
        setNombre(nombre);
        setMarca(marca);
        setVolumenMl(volumenMl);
        setGradoAlcoholico(gradoAlcoholico);
        setCostoBase(costoBase);
        setEstado(estado);
        setProveedor(proveedor);
    }

    public abstract int calcularPrecio();

    public int calcularPrecio(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 1) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 1.");
        }
        return (int) Math.round(calcularPrecio() * (1 - porcentajeDescuento));
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    protected abstract String getPrefijoCodigo();

    protected static int conMargen(int costoBase, double factor) {
        return (int) Math.round(costoBase * factor);
    }

    private boolean formatoCodigoValido(String codigo) {
        String prefijo = getPrefijoCodigo();
        if (codigo.length() != prefijo.length() + 5 || !codigo.startsWith(prefijo + "-")) {
            return false;
        }
        for (int i = prefijo.length() + 1; i < codigo.length(); i++) {
            if (codigo.charAt(i) < '0' || codigo.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(buscado)
                || proveedor.getRut().toLowerCase().contains(buscado)
                || proveedor.getNombre().toLowerCase().contains(buscado)
                || proveedor.getTelefono().contains(buscado);
    }

    protected static String validarTexto(String valor, String campo, int minimo, int maximo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException(campo + ": es obligatorio, no puede quedar vacío.");
        }
        if (limpio.length() < minimo || limpio.length() > maximo) {
            throw new IllegalArgumentException(campo + ": debe tener entre " + minimo + " y " + maximo + " caracteres.");
        }
        return limpio;
    }

    protected static boolean estaEnLista(String valor, String[] opciones) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTexto(nombre, "Nombre", 2, 60);
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = validarTexto(marca, "Marca", 2, 40);
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {
        if (volumenMl < VOLUMEN_MINIMO || volumenMl > VOLUMEN_MAXIMO) {
            throw new IllegalArgumentException("Volumen (ml): debe estar entre " + VOLUMEN_MINIMO + " y " + VOLUMEN_MAXIMO + ".");
        }
        this.volumenMl = volumenMl;
    }

    public double getGradoAlcoholico() {
        return gradoAlcoholico;
    }

    public void setGradoAlcoholico(double gradoAlcoholico) {
        if (!(gradoAlcoholico >= GRADO_MINIMO && gradoAlcoholico <= GRADO_MAXIMO)) {
            throw new IllegalArgumentException("Grado alcohólico: debe estar entre 0,5 y 70.");
        }
        if (Math.abs(gradoAlcoholico * 10 - Math.round(gradoAlcoholico * 10)) > 0.000001) {
            throw new IllegalArgumentException("Grado alcohólico: use como máximo un decimal (ej. 4,5).");
        }
        this.gradoAlcoholico = gradoAlcoholico;
    }

    public int getCostoBase() {
        return costoBase;
    }

    public void setCostoBase(int costoBase) {
        if (costoBase < COSTO_MINIMO || costoBase > COSTO_MAXIMO) {
            throw new IllegalArgumentException("Costo base ($): debe estar entre " + COSTO_MINIMO + " y " + COSTO_MAXIMO + ".");
        }
        this.costoBase = costoBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!estaEnLista(estado, ESTADOS)) {
            throw new IllegalArgumentException("Estado: seleccione una opción de la lista.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Proveedor: el licor debe estar asociado a un proveedor.");
        }
        this.proveedor = proveedor;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
