package com.lassocias.dao;

import com.lassocias.model.Licor;

import java.sql.SQLException;
import java.util.List;

public interface LicorDao {
    List<Licor> listar() throws SQLException;

    void insertar(Licor licor) throws SQLException;

    void actualizar(Licor licor) throws SQLException;

    void eliminar(Licor licor) throws SQLException;
}
