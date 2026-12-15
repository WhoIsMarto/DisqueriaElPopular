package com.disqueria.dao;

import com.disqueria.model.LanzamientoMusical;

import java.sql.SQLException;
import java.util.List;

public interface LanzamientoDao {
    List<LanzamientoMusical> listar() throws SQLException;

    void insertar(LanzamientoMusical lanzamiento) throws SQLException;

    void actualizar(LanzamientoMusical lanzamiento) throws SQLException;

    void eliminar(LanzamientoMusical lanzamiento) throws SQLException;
}
