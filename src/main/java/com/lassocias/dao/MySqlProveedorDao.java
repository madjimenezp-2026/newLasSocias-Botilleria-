package com.lassocias.dao;

import com.lassocias.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySqlProveedorDao implements ProveedorDao {
    private static final String SQL_LISTAR =
            "SELECT id, rut, nombre, telefono FROM proveedor ORDER BY nombre";
    private static final String SQL_INSERTAR =
            "INSERT INTO proveedor (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Proveedor> listar() throws SQLException {
        List<Proveedor> proveedores = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor proveedor = new Proveedor(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                proveedor.setId(rs.getInt("id"));
                proveedores.add(proveedor);
            }
        }
        return proveedores;
    }

    @Override
    public void insertar(Proveedor proveedor) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getNombre());
            ps.setString(3, proveedor.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó al proveedor con RUT " + proveedor.getRut() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    proveedor.setId(claves.getInt(1));
                }
            }
        }
    }
}
