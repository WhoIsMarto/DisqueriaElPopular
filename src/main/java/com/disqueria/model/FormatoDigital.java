package com.disqueria.model;

public class FormatoDigital extends LanzamientoMusical {
    public static final String TIPO = "Formato digital";
    public static final String CALIDAD_FLAC = "FLAC";
    public static final String CALIDAD_WAV = "WAV";
    public static final String[] CALIDADES = {"MP3 320 kbps", CALIDAD_FLAC, CALIDAD_WAV};

    private static final int COSTO_BASE = 2000;
    private static final int RECARGO_SIN_PERDIDA = 1500;
    private static final int DESCUENTO_LICENCIA_CORTA = 500;
    private static final int DIAS_LICENCIA_CORTA = 3;
    private static final int CAPACIDAD_MAXIMA = 10;

    private String calidad;
    private int diasLicencia;

    public FormatoDigital(String codigo, String titulo, String artista, int anioEdicion, int unidades,
                          String estado, Cliente cliente, String calidad, int diasLicencia) {
        super(codigo, titulo, artista, anioEdicion, unidades, estado, cliente);
        setCalidad(calidad);
        setDiasLicencia(diasLicencia);
    }

    @Override
    public int calcularCostoArriendo() {
        int costo = COSTO_BASE;
        if (calidad.equals(CALIDAD_FLAC) || calidad.equals(CALIDAD_WAV)) {
            costo += RECARGO_SIN_PERDIDA;
        }
        if (diasLicencia <= DIAS_LICENCIA_CORTA) {
            costo -= DESCUENTO_LICENCIA_CORTA;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return calidad + " - " + diasLicencia + (diasLicencia == 1 ? " día" : " días");
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    protected boolean formatoCodigoValido(String codigo) {
        return tieneFormato(codigo, 3, 3);
    }

    @Override
    protected String getDescripcionCodigo() {
        return "tres letras y tres dígitos (ej. DIG104 o MUS227)";
    }

    public String getCalidad() {
        return calidad;
    }

    public void setCalidad(String calidad) {
        if (!estaEnLista(calidad, CALIDADES)) {
            throw new IllegalArgumentException("Calidad de audio: seleccione una opción de la lista.");
        }
        this.calidad = calidad;
    }

    public int getDiasLicencia() {
        return diasLicencia;
    }

    public void setDiasLicencia(int diasLicencia) {
        if (diasLicencia < 1 || diasLicencia > 30) {
            throw new IllegalArgumentException("Días de licencia: debe estar entre 1 y 30 días.");
        }
        this.diasLicencia = diasLicencia;
    }
}
