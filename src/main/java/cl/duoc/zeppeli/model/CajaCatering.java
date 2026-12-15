package cl.duoc.zeppeli.model;

import cl.duoc.zeppeli.exception.ValidacionException;
import java.util.List;

/**
 * Servicio de evento de tipo Caja Catering con cálculo por variedad de surtido y tipo de empaque.
 */
public class CajaCatering extends ServicioEvento {

    public static final List<String> VARIEDADES_VALIDAS = List.of(
            "Dulce", "Salado", "Mixto");
    public static final List<String> EMPAQUES_VALIDOS = List.of(
            "Estándar", "Corporativo Premium");
    public static final int VALOR_BASE_FIJO = 14000;

    private String variedadSurtido;
    private String tipoEmpaque;

    public CajaCatering(String codigo, String nombre, int cantidad, EstadoServicio estado, Cliente cliente,
            String variedadSurtido, String tipoEmpaque) throws ValidacionException {
        super(codigo, nombre, cantidad, estado, cliente);
        setVariedadSurtido(variedadSurtido);
        setTipoEmpaque(tipoEmpaque);
    }

    public String getVariedadSurtido() {
        return variedadSurtido;
    }

    public void setVariedadSurtido(String variedadSurtido) throws ValidacionException {
        if (variedadSurtido == null || !VARIEDADES_VALIDAS.contains(variedadSurtido.trim())) {
            throw new ValidacionException(
                    "La variedad de surtido debe ser una de: " + String.join(", ", VARIEDADES_VALIDAS) + ".");
        }
        this.variedadSurtido = variedadSurtido.trim();
    }

    public String getTipoEmpaque() {
        return tipoEmpaque;
    }

    public void setTipoEmpaque(String tipoEmpaque) throws ValidacionException {
        if (tipoEmpaque == null || !EMPAQUES_VALIDOS.contains(tipoEmpaque.trim())) {
            throw new ValidacionException(
                    "El tipo de empaque debe ser uno de: " + String.join(", ", EMPAQUES_VALIDOS) + ".");
        }
        this.tipoEmpaque = tipoEmpaque.trim();
    }

    @Override
    public int calcularPrecioFinal() {
        int recargoVariedad = "Mixto".equals(variedadSurtido) ? 3000 : 0;
        int recargoEmpaque = "Corporativo Premium".equals(tipoEmpaque) ? 4000 : 0;
        return (VALOR_BASE_FIJO + recargoVariedad + recargoEmpaque) * getCantidad();
    }

    @Override
    public String getTipoServicio() {
        return "Caja Catering";
    }

    @Override
    public int obtenerTiempoPreparacionMinutos() {
        return 35 * getCantidad();
    }

    @Override
    public String generarEtiquetaComanda() {
        return String.format("[%s] %s - Caja Catering | Variedad: %s | Empaque: %s",
                getCodigo(), getNombre(), variedadSurtido, tipoEmpaque);
    }
}
