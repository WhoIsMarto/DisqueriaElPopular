package com.disqueria.dao;

import com.disqueria.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlClienteDao implements ClienteDao {
    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("telefono")));
            }
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó al cliente con RUT " + cliente.getRut() + ".");
            }
        }
    }
}
