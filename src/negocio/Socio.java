package negocio;

import excepciones.DatoInvalidoException;
import excepciones.ReglaNegocioException;
import java.util.ArrayList;

public class Socio {
    private String cedula;
    private String nombre;
    private double fondos;
    private Tipo tipoSubscripcion;
    private ArrayList<String> autorizados;
    private ArrayList<Factura> facturas;
    private double totalConsumos;

    public Socio(String cedula, String nombre, Tipo tipoSubscripcion) throws DatoInvalidoException {
        validarCedulaFormato(cedula);
        validarTextoSinNumeros(nombre, "nombre del socio");
        if (tipoSubscripcion == null) {
            throw new DatoInvalidoException("El tipo de suscripcion no puede estar vacio.");
        }

        this.cedula = cedula.trim();
        this.nombre = nombre.trim();
        this.tipoSubscripcion = tipoSubscripcion;
        this.autorizados = new ArrayList<>();
        this.facturas = new ArrayList<>();
        this.totalConsumos = 0.0;

        this.fondos = (tipoSubscripcion == Tipo.VIP) ? 100.0 : 50.0;
    }

    private void validarCedulaFormato(String cedula) throws DatoInvalidoException {
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new DatoInvalidoException("La cedula no puede estar vacia.");
        }
        String limpia = cedula.trim();
        if (!limpia.matches("\\d+")) {
            throw new DatoInvalidoException("La cedula debe contener unicamente numeros.");
        }
        if (limpia.length() != 10) {
            throw new DatoInvalidoException("La cedula debe tener exactamente 10 digitos. Longitud provista: " + limpia.length());
        }
    }

    private void validarTextoSinNumeros(String texto, String campo) throws DatoInvalidoException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DatoInvalidoException("El campo " + campo + " no puede estar vacio.");
        }
        if (texto.matches(".*\\d.*")) {
            throw new DatoInvalidoException("Error de escritura: El " + campo + " no puede contener numeros.");
        }
    }

    public void agregarAutorizado(String nombreAutorizado) throws DatoInvalidoException, ReglaNegocioException {
        validarTextoSinNumeros(nombreAutorizado, "nombre del autorizado");
        String autorizadoLimpio = nombreAutorizado.trim();

        if (this.fondos <= 0) {
            throw new ReglaNegocioException("El socio no posee fondos suficientes para registrar autorizados.");
        }
        if (autorizadoLimpio.equalsIgnoreCase(this.nombre)) {
            throw new ReglaNegocioException("El socio no puede agregarse a si mismo como autorizado.");
        }
        if (esAutorizado(autorizadoLimpio)) {
            throw new ReglaNegocioException("La persona ya esta autorizada para este socio.");
        }

        this.autorizados.add(autorizadoLimpio);
    }

    public void eliminarAutorizado(String nombreAutorizado) throws DatoInvalidoException, ReglaNegocioException {
        validarTextoSinNumeros(nombreAutorizado, "nombre del autorizado");
        String autorizadoLimpio = nombreAutorizado.trim();

        if (!esAutorizado(autorizadoLimpio)) {
            throw new ReglaNegocioException("La persona no esta registrada como autorizada para este socio.");
        }
        if (tieneFacturaAsociada(autorizadoLimpio)) {
            throw new ReglaNegocioException("No se puede eliminar el autorizado porque tiene facturas pendientes.");
        }

        for (int i = 0; i < autorizados.size(); i++) {
            if (autorizados.get(i).equalsIgnoreCase(autorizadoLimpio)) {
                autorizados.remove(i);
                return;
            }
        }
    }

    public void registrarConsumo(String concepto, String comprador, double valor) throws DatoInvalidoException, ReglaNegocioException {
        validarTextoSinNumeros(comprador, "nombre del comprador");
        String compradorLimpio = comprador.trim();

        if (!compradorLimpio.equalsIgnoreCase(this.nombre) && !esAutorizado(compradorLimpio)) {
            throw new ReglaNegocioException("El comprador '" + compradorLimpio + "' no se encuentra autorizado en esta cuenta.");
        }
        if (this.fondos < valor) {
            throw new ReglaNegocioException("Fondos insuficientes. Intenta consumir $" + valor + " pero solo dispone de $" + this.fondos);
        }

        Factura nuevaFactura = new Factura(concepto, compradorLimpio, valor);
        this.facturas.add(nuevaFactura);
        this.totalConsumos += valor;
    }

    public void aumentarFondos(double monto) throws ReglaNegocioException {
        if (monto <= 0) {
            throw new ReglaNegocioException("El monto a depositar debe ser mayor que cero.");
        }
        double limiteMaximo = (tipoSubscripcion == Tipo.VIP) ? 5000.0 : 1000.0;
        if (this.fondos + monto > limiteMaximo) {
            throw new ReglaNegocioException("Limite excedido: El monto maximo para cuentas " + tipoSubscripcion + " es de $" + limiteMaximo);
        }
        this.fondos += monto;
    }

    public void pagarFactura(int indice) throws ReglaNegocioException {
        if (indice < 0 || indice >= facturas.size()) {
            throw new ReglaNegocioException("Indice de factura invalido.");
        }
        Factura f = facturas.get(indice);
        if (this.fondos < f.darValor()) {
            throw new ReglaNegocioException("Fondos insuficientes en la cuenta para saldar la factura.");
        }
        this.fondos -= f.darValor();
        this.facturas.remove(indice);
    }

    private boolean esAutorizado(String nombre) {
        if (nombre == null) return false;
        for (String autorizado : autorizados) {
            if (autorizado.equalsIgnoreCase(nombre.trim())) {
                return true;
            }
        }
        return false;
    }

    private boolean tieneFacturaAsociada(String nombre) {
        if (nombre == null) return false;
        for (Factura f : facturas) {
            if (f.darNombre().equalsIgnoreCase(nombre.trim())) {
                return true;
            }
        }
        return false;
    }

    public String darCedula() { return cedula; }
    public String darNombre() { return nombre; }
    public double darFondos() { return fondos; }
    public Tipo darTipo() { return tipoSubscripcion; }
    public ArrayList<Factura> darFacturas() { return facturas; }
    public ArrayList<String> darAutorizados() { return autorizados; }
    public double darTotalConsumos() { return totalConsumos; }
}
