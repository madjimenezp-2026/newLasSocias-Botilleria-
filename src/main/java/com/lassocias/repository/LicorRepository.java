package com.lassocias.repository;

import com.lassocias.dao.LicorDao;
import com.lassocias.model.Licor;
import com.lassocias.model.Proveedor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LicorRepository {
    public static final int LICORES_PARA_DESCUENTO = 3;
    public static final double PORCENTAJE_DESCUENTO = 0.10;

    private final LicorDao dao;
    private final List<Licor> licores = new ArrayList<>();

    public LicorRepository(LicorDao dao) {
        this.dao = dao;
    }

    public void cargar() throws SQLException {
        List<Licor> leidos = dao.listar();
        licores.clear();
        licores.addAll(leidos);
    }

    public List<Licor> obtenerTodos() {
        return new ArrayList<>(licores);
    }

    public void insertar(Licor licor) throws SQLException {
        validarReglas(licor, null);
        dao.insertar(licor);
        licores.add(licor);
    }

    public void actualizar(Licor original, Licor nuevo) throws SQLException {
        if (original.getClass() != nuevo.getClass()) {
            throw new IllegalArgumentException("Tipo: no se puede cambiar el tipo de un licor.");
        }
        if (!original.getCodigo().equals(nuevo.getCodigo())) {
            throw new IllegalArgumentException("Código: no se puede modificar una vez registrado.");
        }
        validarReglas(nuevo, original);
        nuevo.setId(original.getId());
        dao.actualizar(nuevo);
        licores.set(licores.indexOf(original), nuevo);
    }

    public void eliminar(Licor licor) throws SQLException {
        dao.eliminar(licor);
        licores.remove(licor);
    }

    public void validarReglas(Licor nuevo, Licor original) {
        for (Licor otro : licores) {
            if (otro != original && otro.getCodigo().equals(nuevo.getCodigo())) {
                throw new IllegalArgumentException("Código: ya existe un licor con el código " + nuevo.getCodigo() + ".");
            }
        }
    }

    public int contarLicoresPorProveedor(Proveedor proveedor) {
        int total = 0;
        for (Licor licor : licores) {
            if (licor.getProveedor().equals(proveedor)) {
                total++;
            }
        }
        return total;
    }

    public int calcularPrecioFinal(Licor licor) {
        if (contarLicoresPorProveedor(licor.getProveedor()) >= LICORES_PARA_DESCUENTO) {
            return licor.calcularPrecio(PORCENTAJE_DESCUENTO);
        }
        return licor.calcularPrecio();
    }
}
