package negocio;

import excepciones.*;
import java.util.ArrayList;

public class Club {
    private static final int MAXIMO_VIP = 3;
    private ArrayList<Socio> socios;

    public Club() {
        this.socios = new ArrayList<>();
    }

    public void afiliarSocio(String cedula, String nombre, Tipo tipo) throws DatoInvalidoException, ReglaNegocioException {
        Socio nuevoSocio = new Socio(cedula, nombre, tipo);

        if (buscarSocio(nuevoSocio.darCedula()) != null) {
            throw new ReglaNegocioException("No se puede afiliar: Ya existe un socio con la cedula " + nuevoSocio.darCedula());
        }

        if (tipo == Tipo.VIP) {
            int vipCount = 0;
            for (Socio s : socios) {
                if (s.darTipo() == Tipo.VIP) vipCount++;
            }
            if (vipCount >= MAXIMO_VIP) {
                throw new ReglaNegocioException("Limite de Club: No se permiten mas de " + MAXIMO_VIP + " socios VIP simultaneamente.");
            }
        }
        this.socios.add(nuevoSocio);
    }

    public Socio buscarSocio(String cedula) {
        if (cedula == null) return null;
        for (Socio s : socios) {
            if (s.darCedula().equals(cedula.trim())) {
                return s;
            }
        }
        return null;
    }

    public double calcularTotalConsumos(String cedula) throws SocioNoExisteException, DatoInvalidoException {
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar una cedula para consultar.");
        }

        Socio socio = buscarSocio(cedula);
        if (socio == null) {
            throw new SocioNoExisteException("No existe un socio registrado con la cedula: " + cedula);
        }

        return socio.darTotalConsumos();
    }

    public ArrayList<Socio> darSocios() {
        return this.socios;
    }

    public void agregarAutorizadoSocio(String cedula, String nombreAutorizado) throws SocioNoExisteException, DatoInvalidoException, ReglaNegocioException {
        Socio socio = buscarSocio(cedula);
        if (socio == null) {
            throw new SocioNoExisteException("No existe un socio registrado con la cedula: " + cedula);
        }
        socio.agregarAutorizado(nombreAutorizado);
    }

    public void eliminarAutorizadoSocio(String cedula, String nombreAutorizado) throws SocioNoExisteException, DatoInvalidoException, ReglaNegocioException {
        Socio socio = buscarSocio(cedula);
        if (socio == null) {
            throw new SocioNoExisteException("No existe un socio registrado con la cedula: " + cedula);
        }
        socio.eliminarAutorizado(nombreAutorizado);
    }

    public void registrarConsumo(String cedula, String comprador, String concepto, double valor) throws SocioNoExisteException, DatoInvalidoException, ReglaNegocioException {
        Socio socio = buscarSocio(cedula);
        if (socio == null) {
            throw new SocioNoExisteException("No existe un socio registrado con la cedula: " + cedula);
        }
        socio.registrarConsumo(concepto, comprador, valor);
    }

    public void pagarFacturaSocio(String cedula, int indiceFactura) throws SocioNoExisteException, ReglaNegocioException {
        Socio socio = buscarSocio(cedula);
        if (socio == null) {
            throw new SocioNoExisteException("No existe un socio registrado con la cedula: " + cedula);
        }
        socio.pagarFactura(indiceFactura);
    }

    public void aumentarFondosSocio(String cedula, double monto) throws SocioNoExisteException, ReglaNegocioException {
        Socio socio = buscarSocio(cedula);
        if (socio == null) {
            throw new SocioNoExisteException("No existe un socio registrado con la cedula: " + cedula);
        }
        socio.aumentarFondos(monto);
    }

    public boolean sePuedeEliminarSocio(String cedula) throws SocioNoExisteException, SocioNoSePuedeEliminarException, DatoInvalidoException {
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar una cedula valida para la eliminacion.");
        }

        Socio socio = buscarSocio(cedula);

        if (socio == null) {
            throw new SocioNoExisteException("No se puede eliminar: El socio con cedula " + cedula + " no existe.");
        }

        if (socio.darTipo() == Tipo.VIP) {
            throw new SocioNoSePuedeEliminarException("No se pueden eliminar socios de tipo VIP.");
        }

        if (!socio.darFacturas().isEmpty()) {
            throw new SocioNoSePuedeEliminarException("No se pueden eliminar socios con facturas pendientes de pago.");
        }

        if (socio.darAutorizados().size() > 1) {
            throw new SocioNoSePuedeEliminarException("No se puede eliminar un socio con mas de un autorizado.");
        }

        return true;
    }

    public boolean eliminarSocio(String cedula) throws SocioNoExisteException, SocioNoSePuedeEliminarException, DatoInvalidoException {
        if (sePuedeEliminarSocio(cedula)) {
            Socio socio = buscarSocio(cedula);
            socios.remove(socio);
            return true;
        }
        return false;
    }
}
