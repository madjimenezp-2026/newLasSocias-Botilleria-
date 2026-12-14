package com.lassocias.repository;

import com.lassocias.dao.ProveedorDao;
import com.lassocias.model.Proveedor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorRepository {
    private final ProveedorDao dao;
    private final List<Proveedor> proveedores = new ArrayList<>();

    public ProveedorRepository(ProveedorDao dao) {
        this.dao = dao;
    }

    public void cargar() throws SQLException {
        List<Proveedor> leidos = dao.listar();
        proveedores.clear();
        proveedores.addAll(leidos);
    }

    public List<Proveedor> obtenerTodos() {
        return new ArrayList<>(proveedores);
    }

    public void insertar(Proveedor proveedor) throws SQLException {
        for (Proveedor existente : proveedores) {
            if (existente.equals(proveedor)) {
                throw new IllegalArgumentException("RUT: ya existe un proveedor con el RUT " + proveedor.getRut()
                        + ". Selecciónelo en la lista de proveedores.");
            }
        }
        dao.insertar(proveedor);
        proveedores.add(proveedor);
    }
}
