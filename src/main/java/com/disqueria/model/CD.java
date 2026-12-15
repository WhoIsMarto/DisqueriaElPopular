package com.disqueria.model;

public class CD extends LanzamientoMusical implements Revisable {
    public static final String TIPO = "CD";
    public static final String[] ESTUCHES = {"Jewel Case", "Digipack", "Edición especial"};

    private static final int COSTO_BASE = 3000;
    private static final int RECARGO_POR_DISCO_ADICIONAL = 1000;
    private static final int CAPACIDAD_MAXIMA = 8;

    private String estuche;
    private int cantidadDiscos;
    private String detalleRevision;

    public CD(String codigo, String titulo, String artista, int anioEdicion, int unidades,
              String estado, Cliente cliente, String estuche, int cantidadDiscos, String detalleRevision) {
        super(codigo, titulo, artista, anioEdicion, unidades, estado, cliente);
        setEstuche(estuche);
        setCantidadDiscos(cantidadDiscos);
        if (detalleRevision != null) {
            this.detalleRevision = validarTexto(detalleRevision, "Detalle del daño", 3, 200);
        }
    }

    @Override
    public int calcularCostoArriendo() {
        return COSTO_BASE + RECARGO_POR_DISCO_ADICIONAL * (cantidadDiscos - 1);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return estuche + " - " + cantidadDiscos + (cantidadDiscos == 1 ? " disco" : " discos");
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    protected boolean formatoCodigoValido(String codigo) {
        return tieneFormato(codigo, 4, 2) || tieneFormato(codigo, 2, 4);
    }

    @Override
    protected String getDescripcionCodigo() {
        return "cuatro letras y dos dígitos (ej. JAZZ07) o dos letras y cuatro dígitos (ej. CD0415)";
    }

    @Override
    public void registrarDanio(String detalle) {
        this.detalleRevision = validarTexto(detalle, "Detalle del daño", 3, 200);
        setEstado(ESTADO_EN_REVISION);
    }

    @Override
    public String getDetalleRevision() {
        return detalleRevision;
    }

    @Override
    public void deshacerDanio(String detalleAnterior, String estadoAnterior) {
        this.detalleRevision = detalleAnterior;
        setEstado(estadoAnterior);
    }

    public String getEstuche() {
        return estuche;
    }

    public void setEstuche(String estuche) {
        if (!estaEnLista(estuche, ESTUCHES)) {
            throw new IllegalArgumentException("Tipo de estuche: seleccione una opción de la lista.");
        }
        this.estuche = estuche;
    }

    public int getCantidadDiscos() {
        return cantidadDiscos;
    }

    public void setCantidadDiscos(int cantidadDiscos) {
        if (cantidadDiscos < 1 || cantidadDiscos > 4) {
            throw new IllegalArgumentException("Cantidad de discos: debe estar entre 1 y 4.");
        }
        this.cantidadDiscos = cantidadDiscos;
    }
}
