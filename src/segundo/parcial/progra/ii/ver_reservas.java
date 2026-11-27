package segundo.parcial.progra.ii;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ver_reservas {

    private static final String RUTA_COMPROBANTES = "src/segundo/parcial/progra/ii/reservas.json";
    private static final String RUTA_USUARIOS = "src/segundo/parcial/progra/ii/usuarios.json";
    private static final String RUTA_BUTACAS = "src/segundo/parcial/progra/ii/butacas.json";

    public ver_reservas(String string, String string1) {
    }

    public String reservas(HashMap<String, Object> usuario) throws IOException {
        leer_archivos_comprobante archivoComprobante = new leer_archivos_comprobante();

        HashMap<String, HashMap<String, String>> todasLasReservas =
                archivoComprobante.leerC(RUTA_COMPROBANTES);

        Object rawReservas = usuario != null ? usuario.get("reservas") : null;
        List<Integer> reservasUsuario = new ArrayList<>();
        if (rawReservas instanceof List<?> lista) {
            for (Object item : lista) {
                reservasUsuario.add(Integer.parseInt(String.valueOf(item).trim()));
            }
        }

        HashMap<String, HashMap<String, String>> tickets = new HashMap<>();
        for (Integer numero : reservasUsuario) {
            String clave = String.valueOf(numero);
            HashMap<String, String> ticket = todasLasReservas.get(clave);
            if (ticket != null) {
                tickets.put(clave, ticket);
            }
        }

        if (tickets.isEmpty()) {
            return "No se encontraron reservas asociadas a este usuario.";
        }

        for (HashMap.Entry<String, HashMap<String, String>> entrada : tickets.entrySet()) {
            HashMap<String, String> ticket = entrada.getValue();
            System.out.println("\n========== MI RESERVA =========="
                    + "\nnumero de Comprobante: " + ticket.get("num_comprobante")
                    + "\nPelícula: " + ticket.get("titulo")
                    + "\nHorario: " + ticket.get("duración")
                    + "\nSala: " + ticket.get("sala")
                    + "\nButaca: " + ticket.get("butaca")
                    + "\nImporte: $" + ticket.get("importe")
                    + "\n================================");
        }

        Scanner in = new Scanner(System.in);
        System.out.println("\n\ndesea cancelar alguna compra?: (s/n)");
        String respuesta = in.nextLine().trim().toLowerCase();

        if (respuesta.equals("s")) {
            anular_compra(in, usuario);
            return "Listo...\n";
        } else if (respuesta.equals("n")) {
            return "Listo...\n";
        } else {
            return "Respuesta no valida.\n";
        }
    }

    public void anular_compra() {
        anular_compra(new Scanner(System.in), null);
    }

    private void anular_compra(Scanner in, HashMap<String, Object> usuarioActual) {
        try {
            leer_archivos_comprobante ticket = new leer_archivos_comprobante();
            leer_archivos_usuario usu = new leer_archivos_usuario();
            leer_archivos_butacas butacas = new leer_archivos_butacas();

            HashMap<String, HashMap<String, String>> comprobantes = ticket.leerC(RUTA_COMPROBANTES);
            HashMap<String, HashMap<String, Object>> usuarios = usu.leerU(RUTA_USUARIOS);

            boolean mostroAlgo = false;

            
            System.out.println("comprobantes disponibles.");
            
            for (Map.Entry<String, HashMap<String, Object>> entry : usuarios.entrySet()) {
                String nombreUsu = entry.getKey();
                Object rawReservas = entry.getValue().get("reservas");

                if (rawReservas instanceof List<?> listaReservas) {
                    for (Object item : listaReservas) {
                        String idComprobante = String.valueOf(item).trim();
                        HashMap<String, String> datosTicket = comprobantes.get(idComprobante);

                        if (datosTicket != null) {
                            System.out.println("#" + idComprobante);
                            mostroAlgo = true;
                        }
                    }
                }
            }

            if (!mostroAlgo) {
                System.out.println("No hay comprobantes registrados en las reservas.");
                return;
            }

            System.out.println("deme el numero de comprobante para cancelar o presione enter solo para cancelar");
            String entrada = in.nextLine().trim();

            if (entrada.isEmpty()) {
                System.out.println("Operacion cancelada.");
                return;
            }

            int idReserva = Integer.parseInt(entrada);
            String claveComprobante = String.valueOf(idReserva);

            if (!comprobantes.containsKey(claveComprobante)) {
                System.out.println("No existe ningun comprobante con el numero: " + claveComprobante);
                return;
            }

            HashMap<String, String> datosComprobante = comprobantes.get(claveComprobante);
            String sala = datosComprobante.getOrDefault("sala", "");
            String butaca = datosComprobante.getOrDefault("butaca", "");
            String pelicula = datosComprobante.getOrDefault("titulo", "");

            // 1. Eliminar comprobante
            boolean borrado = ticket.descartarC(RUTA_COMPROBANTES, claveComprobante);
            if (!borrado) {
                System.out.println("No se pudo eliminar el comprobante.");
                return;
            }

            // 2. Quitar reserva de todos los usuarios que la tengan
            for (Map.Entry<String, HashMap<String, Object>> entry : usuarios.entrySet()) {
                Object rawReservas = entry.getValue().get("reservas");
                if (rawReservas instanceof List<?> listaReservas) {
                    List<Integer> nuevasReservas = new ArrayList<>();
                    for (Object item : listaReservas) {
                        int num = Integer.parseInt(String.valueOf(item).trim());
                        if (num != idReserva) {
                            nuevasReservas.add(num);
                        }
                    }
                    entry.getValue().put("reservas", nuevasReservas);
                }
            }
            usu.escribirMapa(RUTA_USUARIOS, usuarios);

            // Actualizar también el mapa en memoria del usuario actual si se pasó
            if (usuarioActual != null && usuarioActual.get("reservas") instanceof List<?> listaActual) {
                List<Integer> actualizadas = new ArrayList<>();
                for (Object item : listaActual) {
                    int num = Integer.parseInt(String.valueOf(item).trim());
                    if (num != idReserva) {
                        actualizadas.add(num);
                    }
                }
                usuarioActual.put("reservas", actualizadas);
            }

            // 3. Liberar butaca si coincide fila/columna
            if (!pelicula.isEmpty() && butaca.length() >= 2) {
                String cod = butaca.trim().toUpperCase();
                int fila = cod.charAt(0) - 'A';
                int columna = Integer.parseInt(cod.substring(1)) - 1;
                if (fila >= 0 && columna >= 0) {
                    butacas.liberarButaca(RUTA_BUTACAS, pelicula, fila, columna);
                }
            }

            System.out.println("Compra anulada correctamente. Comprobante #" + claveComprobante
                    + " (Sala: " + sala + ", Butaca: " + butaca + ") eliminado.");

        } catch (NumberFormatException e) {
            System.out.println("Debe ingresar un numero de comprobante valido.");
        } catch (Exception e) {
            System.out.println("Error al anular la compra: " + e.getMessage());
            e.printStackTrace();
        }
    }
}