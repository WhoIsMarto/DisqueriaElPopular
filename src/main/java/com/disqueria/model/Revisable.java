package com.disqueria.model;

public interface Revisable {
    void registrarDanio(String detalle);

    String getDetalleRevision();

    void deshacerDanio(String detalleAnterior, String estadoAnterior);
}
