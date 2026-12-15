package com.disqueria.dao;

import com.disqueria.model.CD;
import com.disqueria.model.Cliente;
import com.disqueria.model.FormatoDigital;
import com.disqueria.model.LanzamientoMusical;
import com.disqueria.model.Vinilo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlLanzamientoDao implements LanzamientoDao {
    private static final String SQL_LISTAR =
            "SELECT l.codigo, l.tipo, l.titulo, l.artista, l.anio_edicion, l.unidades, l.estado, "
                    + "c.rut, c.nombre_completo, c.telefono, "
                    + "v.gramaje, v.velocidad_rpm, v.detalle_revision AS detalle_vinilo, "
                    + "d.tipo_estuche, d.cantidad_discos, d.detalle_revision AS detalle_cd, "
                    + "f.calidad_audio, f.dias_licencia "
                    + "FROM lanzamiento l "
                    + "JOIN cliente c ON c.rut = l.rut_cliente "
                    + "LEFT JOIN vinilo v ON v.codigo = l.codigo "
                    + "LEFT JOIN cd d ON d.codigo = l.codigo "
                    + "LEFT JOIN formato_digital f ON f.codigo = l.codigo "
                    + "ORDER BY l.codigo";

    private static final String SQL_INSERTAR_PADRE =
            "INSERT INTO lanzamiento (codigo, tipo, titulo, artista, anio_edicion, unidades, estado, rut_cliente) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR_PADRE =
            "UPDATE lanzamiento SET titulo = ?, artista = ?, anio_edicion = ?, unidades = ?, estado = ?, "
                    + "rut_cliente = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM lanzamiento WHERE codigo = ?";

    private static final String SQL_INSERTAR_VINILO =
            "INSERT INTO vinilo (codigo, gramaje, velocidad_rpm, detalle_revision) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR_VINILO =
            "UPDATE vinilo SET gramaje = ?, velocidad_rpm = ?, detalle_revision = ? WHERE codigo = ?";
    private static final String SQL_INSERTAR_CD =
            "INSERT INTO cd (codigo, tipo_estuche, cantidad_discos, detalle_revision) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR_CD =
            "UPDATE cd SET tipo_estuche = ?, cantidad_discos = ?, detalle_revision = ? WHERE codigo = ?";
    private static final String SQL_INSERTAR_DIGITAL =
            "INSERT INTO formato_digital (codigo, calidad_audio, dias_licencia) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR_DIGITAL =
            "UPDATE formato_digital SET calidad_audio = ?, dias_licencia = ? WHERE codigo = ?";

    @Override
    public List<LanzamientoMusical> listar() throws SQLException {
        List<LanzamientoMusical> lanzamientos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lanzamientos.add(construirLanzamiento(rs));
            }
        }
        return lanzamientos;
    }

    private LanzamientoMusical construirLanzamiento(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
        String tipo = rs.getString("tipo");
        if (tipo.equals(Vinilo.TIPO)) {
            return new Vinilo(rs.getString("codigo"), rs.getString("titulo"), rs.getString("artista"),
                    rs.getInt("anio_edicion"), rs.getInt("unidades"), rs.getString("estado"), cliente,
                    rs.getInt("gramaje"), rs.getInt("velocidad_rpm"), rs.getString("detalle_vinilo"));
        }
        if (tipo.equals(CD.TIPO)) {
            return new CD(rs.getString("codigo"), rs.getString("titulo"), rs.getString("artista"),
                    rs.getInt("anio_edicion"), rs.getInt("unidades"), rs.getString("estado"), cliente,
                    rs.getString("tipo_estuche"), rs.getInt("cantidad_discos"), rs.getString("detalle_cd"));
        }
        if (tipo.equals(FormatoDigital.TIPO)) {
            return new FormatoDigital(rs.getString("codigo"), rs.getString("titulo"), rs.getString("artista"),
                    rs.getInt("anio_edicion"), rs.getInt("unidades"), rs.getString("estado"), cliente,
                    rs.getString("calidad_audio"), rs.getInt("dias_licencia"));
        }
        throw new SQLException("Tipo de lanzamiento desconocido en la base de datos: " + tipo + ".");
    }

    @Override
    public void insertar(LanzamientoMusical lanzamiento) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            insertarPadre(con, lanzamiento);
            try {
                insertarHija(con, lanzamiento);
            } catch (SQLException e) {
                borrarPadre(con, lanzamiento.getCodigo());
                throw e;
            }
        }
    }

    @Override
    public void actualizar(LanzamientoMusical lanzamiento) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            actualizarPadre(con, lanzamiento);
            actualizarHija(con, lanzamiento);
        }
    }

    @Override
    public void eliminar(LanzamientoMusical lanzamiento) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, lanzamiento.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un lanzamiento con código " + lanzamiento.getCodigo() + ".");
            }
        }
    }

    private void insertarPadre(Connection con, LanzamientoMusical lanzamiento) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_PADRE)) {
            ps.setString(1, lanzamiento.getCodigo());
            ps.setString(2, lanzamiento.getTipo());
            ps.setString(3, lanzamiento.getTitulo());
            ps.setString(4, lanzamiento.getArtista());
            ps.setInt(5, lanzamiento.getAnioEdicion());
            ps.setInt(6, lanzamiento.getUnidades());
            ps.setString(7, lanzamiento.getEstado());
            ps.setString(8, lanzamiento.getCliente().getRut());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó el lanzamiento " + lanzamiento.getCodigo() + ".");
            }
        }
    }

    private void actualizarPadre(Connection con, LanzamientoMusical lanzamiento) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_PADRE)) {
            ps.setString(1, lanzamiento.getTitulo());
            ps.setString(2, lanzamiento.getArtista());
            ps.setInt(3, lanzamiento.getAnioEdicion());
            ps.setInt(4, lanzamiento.getUnidades());
            ps.setString(5, lanzamiento.getEstado());
            ps.setString(6, lanzamiento.getCliente().getRut());
            ps.setString(7, lanzamiento.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un lanzamiento con código " + lanzamiento.getCodigo() + ".");
            }
        }
    }

    private void borrarPadre(Connection con, String codigo) {
        try (PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
        }
    }

    private void insertarHija(Connection con, LanzamientoMusical lanzamiento) throws SQLException {
        if (lanzamiento instanceof Vinilo vinilo) {
            insertarVinilo(con, vinilo);
        } else if (lanzamiento instanceof CD cd) {
            insertarCd(con, cd);
        } else if (lanzamiento instanceof FormatoDigital digital) {
            insertarDigital(con, digital);
        } else {
            throw new SQLException("Tipo de lanzamiento desconocido: " + lanzamiento.getTipo() + ".");
        }
    }

    private void actualizarHija(Connection con, LanzamientoMusical lanzamiento) throws SQLException {
        if (lanzamiento instanceof Vinilo vinilo) {
            actualizarVinilo(con, vinilo);
        } else if (lanzamiento instanceof CD cd) {
            actualizarCd(con, cd);
        } else if (lanzamiento instanceof FormatoDigital digital) {
            actualizarDigital(con, digital);
        } else {
            throw new SQLException("Tipo de lanzamiento desconocido: " + lanzamiento.getTipo() + ".");
        }
    }

    private void insertarVinilo(Connection con, Vinilo vinilo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_VINILO)) {
            ps.setString(1, vinilo.getCodigo());
            ps.setInt(2, vinilo.getGramaje());
            ps.setInt(3, vinilo.getVelocidadRpm());
            ps.setString(4, vinilo.getDetalleRevision());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó el vinilo " + vinilo.getCodigo() + ".");
            }
        }
    }

    private void actualizarVinilo(Connection con, Vinilo vinilo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_VINILO)) {
            ps.setInt(1, vinilo.getGramaje());
            ps.setInt(2, vinilo.getVelocidadRpm());
            ps.setString(3, vinilo.getDetalleRevision());
            ps.setString(4, vinilo.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un vinilo con código " + vinilo.getCodigo() + ".");
            }
        }
    }

    private void insertarCd(Connection con, CD cd) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_CD)) {
            ps.setString(1, cd.getCodigo());
            ps.setString(2, cd.getEstuche());
            ps.setInt(3, cd.getCantidadDiscos());
            ps.setString(4, cd.getDetalleRevision());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó el CD " + cd.getCodigo() + ".");
            }
        }
    }

    private void actualizarCd(Connection con, CD cd) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_CD)) {
            ps.setString(1, cd.getEstuche());
            ps.setInt(2, cd.getCantidadDiscos());
            ps.setString(3, cd.getDetalleRevision());
            ps.setString(4, cd.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un CD con código " + cd.getCodigo() + ".");
            }
        }
    }

    private void insertarDigital(Connection con, FormatoDigital digital) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_DIGITAL)) {
            ps.setString(1, digital.getCodigo());
            ps.setString(2, digital.getCalidad());
            ps.setInt(3, digital.getDiasLicencia());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó el formato digital " + digital.getCodigo() + ".");
            }
        }
    }

    private void actualizarDigital(Connection con, FormatoDigital digital) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_DIGITAL)) {
            ps.setString(1, digital.getCalidad());
            ps.setInt(2, digital.getDiasLicencia());
            ps.setString(3, digital.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un formato digital con código " + digital.getCodigo() + ".");
            }
        }
    }
}
