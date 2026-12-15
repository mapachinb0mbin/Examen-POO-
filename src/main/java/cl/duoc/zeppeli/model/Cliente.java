package cl.duoc.zeppeli.model;

import cl.duoc.zeppeli.exception.ValidacionException;

/**
 * Representa a un cliente que solicita servicios de catering o coffee break.
 */
public class Cliente {

    private static final String REGEX_RUT = "^[0-9]{7,8}-[0-9kK]$";
    private static final String REGEX_TELEFONO = "^[0-9]{9}$";
    private static final String REGEX_CORREO = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) throws ValidacionException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || !rut.trim().matches(REGEX_RUT)) {
            throw new ValidacionException("El RUT debe tener formato 1234567-8 o 12345678-K.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new ValidacionException("El nombre completo es obligatorio y debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.trim().matches(REGEX_TELEFONO)) {
            throw new ValidacionException("El teléfono es obligatorio y debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.trim().matches(REGEX_CORREO)) {
            throw new ValidacionException("El correo electrónico es obligatorio y debe tener un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
