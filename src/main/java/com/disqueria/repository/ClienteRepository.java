package com.disqueria.repository;

import com.disqueria.dao.ClienteDao;
import com.disqueria.model.Cliente;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {
    private final ClienteDao dao;
    private final List<Cliente> clientes = new ArrayList<>();

    public ClienteRepository(ClienteDao dao) {
        this.dao = dao;
    }

    public void cargar() throws SQLException {
        List<Cliente> leidos = dao.listar();
        clientes.clear();
        clientes.addAll(leidos);
    }

    public List<Cliente> obtenerTodos() {
        return new ArrayList<>(clientes);
    }

    public void insertar(Cliente cliente) throws SQLException {
        for (Cliente existente : clientes) {
            if (existente.equals(cliente)) {
                throw new IllegalArgumentException("RUT: ya existe un cliente con el RUT " + cliente.getRut()
                        + ". Selecciónelo en la lista de clientes.");
            }
        }
        dao.insertar(cliente);
        clientes.add(cliente);
    }
}
