package com.lassocias.dao;

import com.lassocias.model.Proveedor;

import java.sql.SQLException;
import java.util.List;

public interface ProveedorDao {
    List<Proveedor> listar() throws SQLException;

    void insertar(Proveedor proveedor) throws SQLException;
}
