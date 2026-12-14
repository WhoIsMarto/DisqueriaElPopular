package com.disqueria.model;

import java.time.Year;

public abstract class LanzamientoMusical {
    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_ARRENDADO = "Arrendado";
    public static final String ESTADO_EN_REVISION = "En revisión";
    public static final String[] ESTADOS = {ESTADO_DISPONIBLE, ESTADO_ARRENDADO, ESTADO_EN_REVISION, "Dado de baja"};
    public static final int ANIO_MINIMO = 1950;
    public static final int LANZAMIENTOS_PARA_DESCUENTO = 3;
    public static final double PORCENTAJE_DESCUENTO = 0.10;

    private final String codigo;
    private String titulo;
    private String artista;
    private int anioEdicion;
    private int unidades;
    private String estado;
    private Cliente cliente;

    protected LanzamientoMusical(String codigo, String titulo, String artista, int anioEdicion,
                                 int unidades, String estado, Cliente cliente) {
        String codigoLimpio = codigo == null ? "" : codigo.trim().toUpperCase();
        if (codigoLimpio.isEmpty()) {
            throw new IllegalArgumentException("Código: es obligatorio, no puede quedar vacío.");
        }
        if (!formatoCodigoValido(codigoLimpio)) {
            throw new IllegalArgumentException("Código: formato inválido para " + getTipo().toLowerCase()
                    + ". Debe tener " + getDescripcionCodigo() + ".");
        }
        this.codigo = codigoLimpio;
        setTitulo(titulo);
        setArtista(artista);
        setAnioEdicion(anioEdicion);
        setUnidades(unidades);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract int calcularCostoArriendo();

    public int calcularCostoArriendo(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 1) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 1.");
        }
        return (int) Math.round(calcularCostoArriendo() * (1 - porcentajeDescuento));
    }

    public boolean tieneDescuento() {
        return cliente.getCantidadLanzamientos() >= LANZAMIENTOS_PARA_DESCUENTO;
    }

    public int calcularCostoFinal() {
        if (tieneDescuento()) {
            return calcularCostoArriendo(PORCENTAJE_DESCUENTO);
        }
        return calcularCostoArriendo();
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public abstract int getCapacidadMaxima();

    protected abstract boolean formatoCodigoValido(String codigo);

    protected abstract String getDescripcionCodigo();

    public boolean estaArrendado() {
        return estado.equals(ESTADO_ARRENDADO);
    }

    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(buscado)
                || cliente.getRut().toLowerCase().contains(buscado)
                || cliente.getNombreCompleto().toLowerCase().contains(buscado)
                || cliente.getTelefono().contains(buscado);
    }

    protected static String validarTexto(String valor, String campo, int minimo, int maximo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException(campo + ": es obligatorio, no puede quedar vacío.");
        }
        if (limpio.length() < minimo || limpio.length() > maximo) {
            throw new IllegalArgumentException(campo + ": debe tener entre " + minimo + " y " + maximo + " caracteres.");
        }
        return limpio;
    }

    protected static boolean estaEnLista(String valor, String[] opciones) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    protected static boolean tieneFormato(String codigo, int letras, int digitos) {
        if (codigo.length() != letras + digitos) {
            return false;
        }
        for (int i = 0; i < codigo.length(); i++) {
            char c = codigo.charAt(i);
            if (i < letras) {
                if (c < 'A' || c > 'Z') {
                    return false;
                }
            } else if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = validarTexto(titulo, "Título", 1, 100);
    }

    public String getArtista() {
        return artista;
    }

    public void setArtista(String artista) {
        this.artista = validarTexto(artista, "Artista o banda", 1, 100);
    }

    public int getAnioEdicion() {
        return anioEdicion;
    }

    public void setAnioEdicion(int anioEdicion) {
        int anioActual = Year.now().getValue();
        if (anioEdicion < ANIO_MINIMO || anioEdicion > anioActual) {
            throw new IllegalArgumentException("Año de edición: debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioEdicion = anioEdicion;
    }

    public int getUnidades() {
        return unidades;
    }

    public void setUnidades(int unidades) {
        if (unidades < 0 || unidades > 9999) {
            throw new IllegalArgumentException("Unidades o licencias disponibles: debe estar entre 0 y 9999.");
        }
        this.unidades = unidades;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!estaEnLista(estado, ESTADOS)) {
            throw new IllegalArgumentException("Estado: seleccione una opción de la lista.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente: el lanzamiento debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}
