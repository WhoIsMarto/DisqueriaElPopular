package com.disqueria.model;

public class Vinilo extends LanzamientoMusical implements Revisable {
    public static final String TIPO = "Vinilo";
    public static final Integer[] VELOCIDADES = {33, 45, 78};

    private static final int COSTO_BASE = 6000;
    private static final int RECARGO_GRAMAJE_ALTO = 1500;
    private static final int GRAMAJE_PARA_RECARGO = 180;
    private static final int GRAMAJE_MINIMO = 120;
    private static final int GRAMAJE_MAXIMO = 200;
    private static final int CAPACIDAD_MAXIMA = 4;

    private int gramaje;
    private int velocidadRpm;
    private String detalleRevision;

    public Vinilo(String codigo, String titulo, String artista, int anioEdicion, int unidades,
                  String estado, Cliente cliente, int gramaje, int velocidadRpm, String detalleRevision) {
        super(codigo, titulo, artista, anioEdicion, unidades, estado, cliente);
        setGramaje(gramaje);
        setVelocidadRpm(velocidadRpm);
        if (detalleRevision != null) {
            this.detalleRevision = validarTexto(detalleRevision, "Detalle del daño", 3, 200);
        }
    }

    @Override
    public int calcularCostoArriendo() {
        int costo = COSTO_BASE;
        if (gramaje >= GRAMAJE_PARA_RECARGO) {
            costo += RECARGO_GRAMAJE_ALTO;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return gramaje + " g - " + velocidadRpm + " RPM";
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
        return "cuatro letras y dos dígitos (ej. VINL12) o dos letras y cuatro dígitos (ej. LP2045)";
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

    public int getGramaje() {
        return gramaje;
    }

    public void setGramaje(int gramaje) {
        if (gramaje < GRAMAJE_MINIMO || gramaje > GRAMAJE_MAXIMO) {
            throw new IllegalArgumentException("Gramaje: debe estar entre " + GRAMAJE_MINIMO + " y "
                    + GRAMAJE_MAXIMO + " g.");
        }
        this.gramaje = gramaje;
    }

    public int getVelocidadRpm() {
        return velocidadRpm;
    }

    public void setVelocidadRpm(int velocidadRpm) {
        boolean valida = false;
        for (Integer velocidad : VELOCIDADES) {
            if (velocidad == velocidadRpm) {
                valida = true;
            }
        }
        if (!valida) {
            throw new IllegalArgumentException("Velocidad de reproducción: seleccione 33, 45 o 78 RPM.");
        }
        this.velocidadRpm = velocidadRpm;
    }
}
