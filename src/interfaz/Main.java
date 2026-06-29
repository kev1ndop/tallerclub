package interfaz;

import negocio.*;
import excepciones.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Club club = new Club();
        Scanner entrada = new Scanner(System.in);
        int opcion = 0;

        do {
            System.out.println("\n=================================================");
            System.out.println("          SISTEMA DE GESTION DEL CLUB            ");
            System.out.println("=================================================");
            System.out.println("1. Afiliar un nuevo socio");
            System.out.println("2. Registrar un nuevo consumo/factura");
            System.out.println("3. Agregar persona autorizada a un socio");
            System.out.println("4. Eliminar persona autorizada de un socio");
            System.out.println("5. Pagar factura pendiente");
            System.out.println("6. Aumentar fondos de un socio");
            System.out.println("7. Calcular total de consumos de un socio");
            System.out.println("8. Eliminar un socio del club");
            System.out.println("9. Salir");
            System.out.print("Seleccione una opcion: ");

            try {
                String linea = entrada.nextLine();
                if (!linea.matches("\\d+")) {
                    throw new DatoInvalidoException("La opcion seleccionada debe ser un numero entero.");
                }
                opcion = Integer.parseInt(linea);

                switch (opcion) {
                    case 1:
                        try {
                            System.out.println("\n--- AFILIACION DE NUEVO SOCIO ---");
                            System.out.print("Ingrese el numero de cedula (10 digitos): ");
                            String cedula = entrada.nextLine();

                            System.out.print("Ingrese el nombre del socio: ");
                            String nombre = entrada.nextLine();

                            System.out.print("Seleccione tipo de suscripcion (1: REGULAR, 2: VIP): ");
                            String tipoOpcion = entrada.nextLine();
                            Tipo tipoSuscripcion;

                            if (tipoOpcion.equals("1")) {
                                tipoSuscripcion = Tipo.REGULAR;
                            } else if (tipoOpcion.equals("2")) {
                                tipoSuscripcion = Tipo.VIP;
                            } else {
                                throw new DatoInvalidoException("Opcion de tipo invalida. Debe ser 1 o 2.");
                            }

                            club.afiliarSocio(cedula, nombre, tipoSuscripcion);
                            System.out.println("EXITO: Socio afiliado correctamente al sistema.");
                        } catch (DatoInvalidoException | ReglaNegocioException e) {
                            System.err.println("ERROR AL AFILIAR: " + e.getMessage());
                        }
                        break;

                    case 2:
                        try {
                            System.out.println("\n--- REGISTRAR CONSUMO (FACTURA) ---");
                            System.out.print("Ingrese la cedula del socio titular: ");
                            String cedula = entrada.nextLine();

                            System.out.print("Ingrese el concepto del consumo: ");
                            String concepto = entrada.nextLine();

                            System.out.print("Ingrese el nombre de la persona que consume (socio o autorizado): ");
                            String comprador = entrada.nextLine();

                            System.out.print("Ingrese el valor del consumo: $");
                            String valorStr = entrada.nextLine();
                            if (!valorStr.matches("[0-9]+(\\.[0-9]+)?")) {
                                throw new DatoInvalidoException("El valor del consumo debe ser un numero decimal valido.");
                            }
                            double valor = Double.parseDouble(valorStr);

                            club.registrarConsumo(cedula, comprador, concepto, valor);
                            System.out.println("EXITO: Factura generada y consumo cargado a la cuenta.");
                        } catch (DatoInvalidoException | ReglaNegocioException | SocioNoExisteException e) {
                            System.err.println("ERROR EN CONSUMO: " + e.getMessage());
                        }
                        break;

                    case 3:
                        try {
                            System.out.println("\n--- AGREGAR PERSONA AUTORIZADA ---");
                            System.out.print("Ingrese la cedula del socio titular: ");
                            String cedula = entrada.nextLine();

                            System.out.print("Ingrese el nombre completo del autorizado: ");
                            String autorizado = entrada.nextLine();

                            club.agregarAutorizadoSocio(cedula, autorizado);
                            System.out.println("EXITO: Persona autorizada agregada a la lista del socio.");
                        } catch (DatoInvalidoException | ReglaNegocioException | SocioNoExisteException e) {
                            System.err.println("ERROR AL AGREGAR AUTORIZADO: " + e.getMessage());
                        }
                        break;

                    case 4:
                        try {
                            System.out.println("\n--- ELIMINAR PERSONA AUTORIZADA ---");
                            System.out.print("Ingrese la cedula del socio titular: ");
                            String cedula = entrada.nextLine();

                            System.out.print("Ingrese el nombre completo del autorizado: ");
                            String autorizado = entrada.nextLine();

                            club.eliminarAutorizadoSocio(cedula, autorizado);
                            System.out.println("EXITO: Persona autorizada eliminada de la lista del socio.");
                        } catch (DatoInvalidoException | ReglaNegocioException | SocioNoExisteException e) {
                            System.err.println("ERROR AL ELIMINAR AUTORIZADO: " + e.getMessage());
                        }
                        break;

                    case 5:
                        try {
                            System.out.println("\n--- PAGAR FACTURA PENDIENTE ---");
                            System.out.print("Ingrese la cedula del socio titular: ");
                            String cedula = entrada.nextLine();

                            Socio socio = club.buscarSocio(cedula);
                            if (socio == null) {
                                throw new SocioNoExisteException("No existe un socio registrado con la cedula: " + cedula);
                            }
                            if (socio.darFacturas().isEmpty()) {
                                throw new ReglaNegocioException("El socio no tiene facturas pendientes.");
                            }

                            System.out.println("Facturas pendientes:");
                            for (int i = 0; i < socio.darFacturas().size(); i++) {
                                Factura f = socio.darFacturas().get(i);
                                System.out.println((i + 1) + ". " + f.darConcepto() + " - " + f.darNombre() + " - $" + f.darValor());
                            }

                            System.out.print("Ingrese el numero de factura a pagar: ");
                            String indiceStr = entrada.nextLine();
                            if (!indiceStr.matches("\\d+")) {
                                throw new DatoInvalidoException("El numero de factura debe ser un entero.");
                            }
                            int indice = Integer.parseInt(indiceStr) - 1;

                            club.pagarFacturaSocio(cedula, indice);
                            System.out.println("EXITO: Factura pagada correctamente.");
                        } catch (DatoInvalidoException | ReglaNegocioException | SocioNoExisteException e) {
                            System.err.println("ERROR AL PAGAR FACTURA: " + e.getMessage());
                        }
                        break;

                    case 6:
                        try {
                            System.out.println("\n--- AUMENTAR FONDOS ---");
                            System.out.print("Ingrese la cedula del socio: ");
                            String cedula = entrada.nextLine();

                            System.out.print("Ingrese el valor a aumentar: $");
                            String montoStr = entrada.nextLine();
                            if (!montoStr.matches("[0-9]+(\\.[0-9]+)?")) {
                                throw new DatoInvalidoException("El valor a aumentar debe ser un numero decimal valido.");
                            }
                            double monto = Double.parseDouble(montoStr);

                            club.aumentarFondosSocio(cedula, monto);
                            System.out.println("EXITO: Fondos aumentados correctamente.");
                        } catch (DatoInvalidoException | ReglaNegocioException | SocioNoExisteException e) {
                            System.err.println("ERROR AL AUMENTAR FONDOS: " + e.getMessage());
                        }
                        break;

                    case 7:
                        try {
                            System.out.println("\n--- CONSULTAR TOTAL DE CONSUMOS ---");
                            System.out.print("Ingrese la cedula del socio a consultar: ");
                            String cedula = entrada.nextLine();

                            double total = club.calcularTotalConsumos(cedula);
                            System.out.println("El total historico de consumos de este socio es: $" + total);
                        } catch (DatoInvalidoException | SocioNoExisteException e) {
                            System.err.println("ERROR EN CONSULTA: " + e.getMessage());
                        }
                        break;

                    case 8:
                        try {
                            System.out.println("\n--- SOLICITUD DE ELIMINACION DE SOCIO ---");
                            System.out.print("Ingrese la cedula del socio que desea eliminar: ");
                            String cedula = entrada.nextLine();

                            boolean eliminado = club.eliminarSocio(cedula);
                            if (eliminado) {
                                System.out.println("EXITO: El socio fue eliminado del club.");
                            }
                        } catch (DatoInvalidoException | SocioNoExisteException | SocioNoSePuedeEliminarException e) {
                            System.err.println("RECHAZADO: " + e.getMessage());
                        }
                        break;

                    case 9:
                        System.out.println("\nSaliendo del sistema...");
                        break;

                    default:
                        System.err.println("Opcion fuera de rango (1-9). Intente nuevamente.");
                        break;
                }
            } catch (DatoInvalidoException e) {
                System.err.println("ERROR DE MENU: " + e.getMessage());
            }
        } while (opcion != 9);

        entrada.close();
    }
}
