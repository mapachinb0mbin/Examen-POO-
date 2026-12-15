package cl.duoc.zeppeli.model;

/**
 * Contrato para entidades que requieren preparación operativa y emisión de comanda.
 */
public interface Preparable {

    int obtenerTiempoPreparacionMinutos();

    String generarEtiquetaComanda();
}
