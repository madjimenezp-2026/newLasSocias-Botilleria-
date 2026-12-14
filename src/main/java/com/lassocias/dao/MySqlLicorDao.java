package com.lassocias.dao;

import com.lassocias.model.Cerveza;
import com.lassocias.model.Destilado;
import com.lassocias.model.Licor;
import com.lassocias.model.Proveedor;
import com.lassocias.model.Vino;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MySqlLicorDao implements LicorDao {
    private static final String SQL_LISTAR =
            "SELECT l.id, l.tipo, l.codigo, l.nombre, l.marca, l.volumen_ml, l.grado_alcoholico, l.costo_base, "
                    + "l.estado, l.estilo, l.formato, l.cepa, l.anio_cosecha, l.crianza, l.categoria, "
                    + "l.anios_anejamiento, "
                    + "p.id AS proveedor_id, p.rut, p.nombre AS proveedor_nombre, p.telefono "
                    + "FROM licor l "
                    + "JOIN proveedor p ON p.id = l.proveedor_id "
                    + "ORDER BY l.codigo";
    private static final String SQL_INSERTAR =
            "INSERT INTO licor (tipo, codigo, nombre, marca, volumen_ml, grado_alcoholico, costo_base, estado, "
                    + "proveedor_id, estilo, formato, cepa, anio_cosecha, crianza, categoria, anios_anejamiento) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE licor SET nombre = ?, marca = ?, volumen_ml = ?, grado_alcoholico = ?, costo_base = ?, "
                    + "estado = ?, proveedor_id = ?, estilo = ?, formato = ?, cepa = ?, anio_cosecha = ?, "
                    + "crianza = ?, categoria = ?, anios_anejamiento = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM licor WHERE id = ?";

    @Override
    public List<Licor> listar() throws SQLException {
        List<Licor> licores = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor proveedor = new Proveedor(rs.getString("rut"), rs.getString("proveedor_nombre"),
                        rs.getString("telefono"));
                proveedor.setId(rs.getInt("proveedor_id"));
                licores.add(construirLicor(rs, proveedor));
            }
        }
        return licores;
    }

    private Licor construirLicor(ResultSet rs, Proveedor proveedor) throws SQLException {
        String tipo = rs.getString("tipo");
        Licor licor;
        if (tipo.equals(Cerveza.TIPO)) {
            licor = new Cerveza(rs.getString("codigo"), rs.getString("nombre"), rs.getString("marca"),
                    rs.getInt("volumen_ml"), rs.getDouble("grado_alcoholico"), rs.getInt("costo_base"),
                    rs.getString("estado"), proveedor, rs.getString("estilo"), rs.getString("formato"));
        } else if (tipo.equals(Vino.TIPO)) {
            licor = new Vino(rs.getString("codigo"), rs.getString("nombre"), rs.getString("marca"),
                    rs.getInt("volumen_ml"), rs.getDouble("grado_alcoholico"), rs.getInt("costo_base"),
                    rs.getString("estado"), proveedor, rs.getString("cepa"), rs.getInt("anio_cosecha"),
                    rs.getString("crianza"));
        } else if (tipo.equals(Destilado.TIPO)) {
            licor = new Destilado(rs.getString("codigo"), rs.getString("nombre"), rs.getString("marca"),
                    rs.getInt("volumen_ml"), rs.getDouble("grado_alcoholico"), rs.getInt("costo_base"),
                    rs.getString("estado"), proveedor, rs.getString("categoria"), rs.getInt("anios_anejamiento"));
        } else {
            throw new SQLException("Tipo de licor desconocido en la base de datos: " + tipo + ".");
        }
        licor.setId(rs.getInt("id"));
        return licor;
    }

    @Override
    public void insertar(Licor licor) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, licor.getTipo());
            ps.setString(2, licor.getCodigo());
            ps.setString(3, licor.getNombre());
            ps.setString(4, licor.getMarca());
            ps.setInt(5, licor.getVolumenMl());
            ps.setDouble(6, licor.getGradoAlcoholico());
            ps.setInt(7, licor.getCostoBase());
            ps.setString(8, licor.getEstado());
            ps.setInt(9, licor.getProveedor().getId());
            asignarDatosPropios(ps, 10, licor);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó el licor " + licor.getCodigo() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    licor.setId(claves.getInt(1));
                }
            }
        }
    }

    @Override
    public void actualizar(Licor licor) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, licor.getNombre());
            ps.setString(2, licor.getMarca());
            ps.setInt(3, licor.getVolumenMl());
            ps.setDouble(4, licor.getGradoAlcoholico());
            ps.setInt(5, licor.getCostoBase());
            ps.setString(6, licor.getEstado());
            ps.setInt(7, licor.getProveedor().getId());
            asignarDatosPropios(ps, 8, licor);
            ps.setInt(15, licor.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un licor con ID: " + licor.getId() + ".");
            }
        }
    }

    @Override
    public void eliminar(Licor licor) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, licor.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un licor con ID: " + licor.getId() + ".");
            }
        }
    }

    private void asignarDatosPropios(PreparedStatement ps, int inicio, Licor licor) throws SQLException {
        ps.setNull(inicio, Types.VARCHAR);
        ps.setNull(inicio + 1, Types.VARCHAR);
        ps.setNull(inicio + 2, Types.VARCHAR);
        ps.setNull(inicio + 3, Types.INTEGER);
        ps.setNull(inicio + 4, Types.VARCHAR);
        ps.setNull(inicio + 5, Types.VARCHAR);
        ps.setNull(inicio + 6, Types.INTEGER);
        if (licor instanceof Cerveza cerveza) {
            ps.setString(inicio, cerveza.getEstilo());
            ps.setString(inicio + 1, cerveza.getFormato());
        } else if (licor instanceof Vino vino) {
            ps.setString(inicio + 2, vino.getCepa());
            ps.setInt(inicio + 3, vino.getAnioCosecha());
            ps.setString(inicio + 4, vino.getCrianza());
        } else if (licor instanceof Destilado destilado) {
            ps.setString(inicio + 5, destilado.getCategoria());
            ps.setInt(inicio + 6, destilado.getAniosAnejamiento());
        }
    }
}
