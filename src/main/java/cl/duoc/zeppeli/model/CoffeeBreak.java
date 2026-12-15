package cl.duoc.zeppeli.model;

import cl.duoc.zeppeli.exception.ValidacionException;
import java.util.List;

/**
 * Servicio de evento de tipo Coffee Break con cálculo por asistentes, café y modalidad de montaje.
 */
public class CoffeeBreak extends ServicioEvento {

    public static final List<String> CAFES_VALIDOS = List.of(
            "Grano Tradicional", "Espresso Gourmet", "Descafeinado", "Mixto");
    public static final List<String> MODALIDADES_VALIDAS = List.of(
            "Autoservicio", "Con Barista");
    public static final int VALOR_BASE_FIJO = 25000;
    public static final int ASISTENTES_MINIMOS = 10;
    public static final int ASISTENTES_MAXIMOS = 100;

    private int asistentes;
    private String tipoCafe;
    private String modalidadMontaje;

    public CoffeeBreak(String codigo, String nombre, int cantidad, EstadoServicio estado, Cliente cliente,
            int asistentes, String tipoCafe, String modalidadMontaje) throws ValidacionException {
        super(codigo, nombre, cantidad, estado, cliente);
        setAsistentes(asistentes);
        setTipoCafe(tipoCafe);
        setModalidadMontaje(modalidadMontaje);
    }

    public int getAsistentes() {
        return asistentes;
    }

    public void setAsistentes(int asistentes) throws ValidacionException {
        if (asistentes < ASISTENTES_MINIMOS || asistentes > ASISTENTES_MAXIMOS) {
            throw new ValidacionException(
                    "La cantidad de asistentes debe estar entre " + ASISTENTES_MINIMOS + " y " + ASISTENTES_MAXIMOS + ".");
        }
        this.asistentes = asistentes;
    }

    public String getTipoCafe() {
        return tipoCafe;
    }

    public void setTipoCafe(String tipoCafe) throws ValidacionException {
        if (tipoCafe == null || !CAFES_VALIDOS.contains(tipoCafe.trim())) {
            throw new ValidacionException("El tipo de café debe ser uno de: " + String.join(", ", CAFES_VALIDOS) + ".");
        }
        this.tipoCafe = tipoCafe.trim();
    }

    public String getModalidadMontaje() {
        return modalidadMontaje;
    }

    public void setModalidadMontaje(String modalidadMontaje) throws ValidacionException {
        if (modalidadMontaje == null || !MODALIDADES_VALIDAS.contains(modalidadMontaje.trim())) {
            throw new ValidacionException(
                    "La modalidad de montaje debe ser una de: " + String.join(", ", MODALIDADES_VALIDAS) + ".");
        }
        this.modalidadMontaje = modalidadMontaje.trim();
    }

    @Override
    public int calcularPrecioFinal() {
        int recargoCafe = "Espresso Gourmet".equals(tipoCafe) ? 5000 : 0;
        int recargoModalidad = "Con Barista".equals(modalidadMontaje) ? 15000 : 0;
        return (VALOR_BASE_FIJO + (asistentes * 1800) + recargoCafe + recargoModalidad) * getCantidad();
    }

    @Override
    public String getTipoServicio() {
        return "Coffee Break";
    }

    @Override
    public int obtenerTiempoPreparacionMinutos() {
        return 60 + asistentes + ("Con Barista".equals(modalidadMontaje) ? 30 : 0);
    }

    @Override
    public String generarEtiquetaComanda() {
        return String.format("[%s] %s - Coffee Break | %d asistentes | Café: %s | Modalidad: %s",
                getCodigo(), getNombre(), asistentes, tipoCafe, modalidadMontaje);
    }
}
