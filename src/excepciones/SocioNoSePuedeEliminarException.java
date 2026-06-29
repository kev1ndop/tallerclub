package excepciones;

public class SocioNoSePuedeEliminarException extends Exception {
    public SocioNoSePuedeEliminarException(String mensaje) {
        super(mensaje);
    }
}