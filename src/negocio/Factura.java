package negocio;

import excepciones.DatoInvalidoException;

public class Factura {
    private String concepto;
    private double valor;
    private String nombre;

    public Factura(String concepto, String nombre, double valor) throws DatoInvalidoException {
        if (concepto == null || concepto.trim().isEmpty()) {
            throw new DatoInvalidoException("El concepto de la factura no puede estar vacio.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del consumidor no puede estar vacio.");
        }
        if (valor <= 0) {
            throw new DatoInvalidoException("El valor de la factura debe ser mayor a 0.");
        }
        this.concepto = concepto.trim();
        this.nombre = nombre.trim();
        this.valor = valor;
    }

    public String darConcepto() { return concepto; }
    public double darValor() { return valor; }
    public String darNombre() { return nombre; }
}
