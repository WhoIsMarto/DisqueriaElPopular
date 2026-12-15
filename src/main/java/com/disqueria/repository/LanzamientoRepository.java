package com.disqueria.repository;

import com.disqueria.dao.LanzamientoDao;
import com.disqueria.model.Cliente;
import com.disqueria.model.LanzamientoMusical;
import com.disqueria.model.Revisable;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LanzamientoRepository {
    public static final int MAX_ARRENDADOS_POR_CLIENTE = 4;

    private final LanzamientoDao dao;
    private final List<LanzamientoMusical> lanzamientos = new ArrayList<>();

    public LanzamientoRepository(LanzamientoDao dao) {
        this.dao = dao;
    }

    public void cargar(List<Cliente> clientes) throws SQLException {
        List<LanzamientoMusical> leidos = dao.listar();
        for (Cliente cliente : clientes) {
            cliente.limpiarLanzamientos();
        }
        for (LanzamientoMusical lanzamiento : leidos) {
            for (Cliente cliente : clientes) {
                if (cliente.equals(lanzamiento.getCliente())) {
                    lanzamiento.setCliente(cliente);
                    cliente.agregarLanzamiento(lanzamiento);
                }
            }
        }
        lanzamientos.clear();
        lanzamientos.addAll(leidos);
    }

    public List<LanzamientoMusical> obtenerTodos() {
        return new ArrayList<>(lanzamientos);
    }

    public void insertar(LanzamientoMusical nuevo) throws SQLException {
        validarReglas(nuevo, null);
        dao.insertar(nuevo);
        lanzamientos.add(nuevo);
        nuevo.getCliente().agregarLanzamiento(nuevo);
    }

    public void actualizar(LanzamientoMusical original, LanzamientoMusical nuevo) throws SQLException {
        if (original.getClass() != nuevo.getClass()) {
            throw new IllegalArgumentException("Tipo: no se puede cambiar el tipo de un lanzamiento.");
        }
        if (!original.getCodigo().equals(nuevo.getCodigo())) {
            throw new IllegalArgumentException("Código: no se puede modificar una vez registrado.");
        }
        validarReglas(nuevo, original);
        try {
            dao.actualizar(nuevo);
        } catch (SQLException e) {
            restaurarEnBaseDeDatos(original);
            throw e;
        }
        original.getCliente().quitarLanzamiento(original);
        lanzamientos.set(lanzamientos.indexOf(original), nuevo);
        nuevo.getCliente().agregarLanzamiento(nuevo);
    }

    public void eliminar(LanzamientoMusical lanzamiento) throws SQLException {
        dao.eliminar(lanzamiento);
        lanzamientos.remove(lanzamiento);
        lanzamiento.getCliente().quitarLanzamiento(lanzamiento);
    }

    public void registrarDanio(Revisable revisable, String detalle) throws SQLException {
        LanzamientoMusical lanzamiento = (LanzamientoMusical) revisable;
        String estadoAnterior = lanzamiento.getEstado();
        String detalleAnterior = revisable.getDetalleRevision();
        revisable.registrarDanio(detalle);
        try {
            dao.actualizar(lanzamiento);
        } catch (SQLException e) {
            revisable.deshacerDanio(detalleAnterior, estadoAnterior);
            restaurarEnBaseDeDatos(lanzamiento);
            throw e;
        }
    }

    public void validarReglas(LanzamientoMusical nuevo, LanzamientoMusical original) {
        for (LanzamientoMusical otro : lanzamientos) {
            if (otro != original && otro.getCodigo().equals(nuevo.getCodigo())) {
                throw new IllegalArgumentException("Código: ya existe un lanzamiento con el código "
                        + nuevo.getCodigo() + ".");
            }
        }
        if (!nuevo.estaArrendado()) {
            return;
        }
        int delCliente = contarArrendadosPorCliente(nuevo.getCliente(), original);
        if (delCliente >= MAX_ARRENDADOS_POR_CLIENTE) {
            throw new IllegalArgumentException("Cliente: " + nuevo.getCliente().getNombreCompleto() + " ya tiene "
                    + delCliente + " lanzamientos arrendados (máximo " + MAX_ARRENDADOS_POR_CLIENTE + " por cliente).");
        }
        int delTipo = contarArrendadosPorTipo(nuevo.getTipo(), original);
        int capacidad = nuevo.getCapacidadMaxima();
        if (delTipo >= capacidad) {
            throw new IllegalArgumentException("Capacidad: ya hay " + delTipo + " lanzamientos de tipo "
                    + nuevo.getTipo() + " arrendados a la vez (máximo " + capacidad + ").");
        }
    }

    public int contarArrendadosPorCliente(Cliente cliente, LanzamientoMusical excluido) {
        int total = 0;
        for (LanzamientoMusical lanzamiento : lanzamientos) {
            if (lanzamiento != excluido && lanzamiento.estaArrendado() && lanzamiento.getCliente().equals(cliente)) {
                total++;
            }
        }
        return total;
    }

    public int contarArrendadosPorTipo(String tipo, LanzamientoMusical excluido) {
        int total = 0;
        for (LanzamientoMusical lanzamiento : lanzamientos) {
            if (lanzamiento != excluido && lanzamiento.estaArrendado() && lanzamiento.getTipo().equals(tipo)) {
                total++;
            }
        }
        return total;
    }

    private void restaurarEnBaseDeDatos(LanzamientoMusical anterior) {
        try {
            dao.actualizar(anterior);
        } catch (SQLException e) {
        }
    }
}
