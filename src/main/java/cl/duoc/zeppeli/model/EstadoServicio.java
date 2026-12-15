package cl.duoc.zeppeli.model;

/**
 * Estados secuenciales del ciclo de vida de un servicio de evento.
 */
public enum EstadoServicio {
    SOLICITADO("Solicitado"),
    EN_PREPARACION("En preparación"),
    EN_MONTAJE_O_DESPACHO("En montaje o despacho"),
    FINALIZADO("Finalizado");

    private final String etiqueta;

    EstadoServicio(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Retorna el siguiente estado en el flujo secuencial.
     * Si ya se encuentra en {@link #FINALIZADO}, permanece en {@link #FINALIZADO}.
     */
    public EstadoServicio siguiente() {
        EstadoServicio[] estados = values();
        int siguienteIndice = this.ordinal() + 1;
        if (siguienteIndice < estados.length) {
            return estados[siguienteIndice];
        }
        return this;
    }

    public boolean esFinalizado() {
        return this == FINALIZADO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
