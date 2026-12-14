package com.disqueria.dao;

import com.disqueria.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface ClienteDao {
    List<Cliente> listar() throws SQLException;

    void insertar(Cliente cliente) throws SQLException;
}
