package cl.duoc.zeppeli.model;

import cl.duoc.zeppeli.exception.ValidacionException;

/**
 * Clase base abstracta para los servicios de eventos ofrecidos por Cafetería y Pastelería Zeppeli.
 */
public abstract class ServicioEvento implements Preparable {

    private static final String REGEX_CODIGO = "^ZEP-[0-9]{4}$";
    public static final int CANTIDAD_MINIMA = 1;
    public static final int CANTIDAD_MAXIMA = 50;

    private final String codigo;
    private String nombre;
    private int cantidad;
    private EstadoServicio estado;
    private Cliente cliente;

    public ServicioEvento(String codigo, String nombre, int cantidad, EstadoServicio estado, Cliente cliente)
            throws ValidacionException {
        if (codigo == null || !codigo.trim().matches(REGEX_CODIGO)) {
            throw new ValidacionException("El código del servicio es obligatorio y debe respetar el formato ZEP-0000.");
        }
        this.codigo = codigo.trim();
        setNombre(nombre);
        setCantidad(cantidad);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract int calcularPrecioFinal();

    public abstract String getTipoServicio();

    /**
     * Calcula el precio final aplicando un porcentaje de descuento sobre el total base.
     */
    public int calcularPrecioFinal(double porcentajeDescuento) {
        if (porcentajeDescuento < 0.0 || porcentajeDescuento > 100.0) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        double factor = 1.0 - (porcentajeDescuento / 100.0);
        return (int) Math.round(calcularPrecioFinal() * factor);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del servicio es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) throws ValidacionException {
        if (cantidad < CANTIDAD_MINIMA || cantidad > CANTIDAD_MAXIMA) {
            throw new ValidacionException(
                    "La cantidad debe estar entre " + CANTIDAD_MINIMA + " y " + CANTIDAD_MAXIMA + ".");
        }
        this.cantidad = cantidad;
    }

    public EstadoServicio getEstado() {
        return estado;
    }

    public void setEstado(EstadoServicio estado) {
        this.estado = (estado != null) ? estado : EstadoServicio.SOLICITADO;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("El cliente asociado al servicio es obligatorio.");
        }
        this.cliente = cliente;
    }
}
