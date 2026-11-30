package segundo.parcial.progra.ii;
 
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
 
public class ver_reservas {
 
    private static final String RUTA_RESERVAS = "src/segundo/parcial/progra/ii/reservas.json";
    private static final String RUTA_USUARIOS = "src/segundo/parcial/progra/ii/usuarios.json";
    private static final String RUTA_BUTACAS = "src/segundo/parcial/progra/ii/butacas.json";
 
    private HashMap<String, Object> perfil;
    private final VBox lista = new VBox(12);
    private final Label subtitulo = new Label();
    private final Label mensaje = new Label();
    private final ScrollPane scroll = new ScrollPane(lista);
 
    // Devuelve la vista lista para meter en fondo(...)
    public VBox crearVista(HashMap<String, Object> perfil, Runnable alSalir) {
        this.perfil = perfil;
 
        Label titulo = new Label("🎟  MIS RESERVAS");
        titulo.getStyleClass().add("titulo");
 
        lista.setAlignment(Pos.TOP_CENTER);
        lista.setPadding(new Insets(4, 8, 4, 8));
 
        subtitulo.getStyleClass().add("subtitulo");
 
        mensaje.getStyleClass().add("mensaje");
        mensaje.setWrapText(true);
        ocultarMensaje();
 
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefHeight(340);
 
        Button volver = new Button("←   Volver");
        volver.getStyleClass().addAll("boton-menu", "boton-salir");
        volver.setMaxWidth(Double.MAX_VALUE);
        volver.setOnAction(e -> alSalir.run());
 
        cargar();
 
        VBox tarjeta = new VBox(14, titulo, subtitulo, mensaje, scroll, volver);
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setMaxWidth(560);
        tarjeta.setMaxHeight(VBox.USE_PREF_SIZE);
        tarjeta.setPadding(new Insets(32, 40, 36, 40));
        tarjeta.getStyleClass().add("tarjeta");
        return tarjeta;
    }
 
    // Vuelve a leer los archivos y redibuja las tarjetas
    private void cargar() {
        lista.getChildren().clear();
 
        try {
            // Se lee del archivo (no del perfil en memoria) para no mostrar datos viejos
            List<Integer> ids = leerIds((String) perfil.get("usuario"));
            HashMap<String, HashMap<String, String>> todas = new leer_archivos_comprobante().leerC(RUTA_RESERVAS);
 
            for (int id : ids) {
                HashMap<String, String> r = todas.get(String.valueOf(id));
                if (r != null) {
                    lista.getChildren().add(tarjetaReserva(id, r));
                }
            }
 
            int n = lista.getChildren().size();
            subtitulo.setText(n == 0 ? "Todavía no tenés reservas."
                    : n + (n == 1 ? " reserva" : " reservas"));
 
        } catch (IOException e) {
            subtitulo.setText("No se pudieron leer las reservas.");
        }
 
        boolean hay = !lista.getChildren().isEmpty();
        scroll.setVisible(hay);
        scroll.setManaged(hay);
    }
 
    // Una tarjeta por reserva, con botón de anular (con confirmación)
    private VBox tarjetaReserva(int id, HashMap<String, String> r) {
        Label peli = new Label(r.get("titulo").toUpperCase());
        peli.getStyleClass().add("reserva-titulo");
        peli.setWrapText(true);
 
        Label detalle = new Label(
                "Comprobante N° " + r.get("num_comprobante")
                + "\nFunción: " + r.get("duración")
                + "   ·   Sala " + r.get("sala")
                + "   ·   Butaca " + r.get("butaca")
                + "\nImporte: $" + r.get("importe"));
        detalle.getStyleClass().add("reserva-detalle");
 
        HBox acciones = new HBox(10);
        acciones.setAlignment(Pos.CENTER_RIGHT);
        mostrarBotonAnular(acciones, id);
 
        VBox card = new VBox(6, peli, detalle, acciones);
        card.getStyleClass().add("reserva-card");
        return card;
    }
 
    private void mostrarBotonAnular(HBox acciones, int id) {
        Button anular = new Button("Anular compra");
        anular.getStyleClass().add("boton-anular");
        anular.setOnAction(e -> mostrarConfirmacion(acciones, id));
        acciones.getChildren().setAll(anular);
    }
 
    private void mostrarConfirmacion(HBox acciones, int id) {
        Label pregunta = new Label("¿Anular esta compra?");
        pregunta.getStyleClass().add("reserva-detalle");
 
        Button si = new Button("Sí, anular");
        si.getStyleClass().addAll("boton-anular", "boton-anular-si");
        Button no = new Button("No");
        no.getStyleClass().add("boton-anular");
 
        si.setOnAction(e -> {
            String error = anular(id);
            if (error == null) {
                mostrarMensaje("Compra #" + id + " anulada. La butaca quedó libre.", false);
            } else {
                mostrarMensaje(error, true);
            }
            cargar();
        });
        no.setOnAction(e -> mostrarBotonAnular(acciones, id));
 
        acciones.getChildren().setAll(pregunta, si, no);
    }
 
    // ---------------------------------------------------------------
    //  Anulación: devuelve null si salió bien, o el mensaje de error
    // ---------------------------------------------------------------
    private String anular(int id) {
        try {
            String clave = String.valueOf(id);
 
            leer_archivos_comprobante ticket = new leer_archivos_comprobante();
            leer_archivos_usuario usu = new leer_archivos_usuario();
 
            HashMap<String, String> datos = ticket.leerC(RUTA_RESERVAS).get(clave);
            if (datos == null) {
                return "No existe el comprobante #" + id + ".";
            }
            String pelicula = datos.getOrDefault("titulo", "");
            String butaca = datos.getOrDefault("butaca", "");
 
            // 1. Eliminar comprobante
            if (!ticket.descartarC(RUTA_RESERVAS, clave)) {
                return "No se pudo eliminar el comprobante.";
            }
 
            // 2. Quitar la reserva de la lista del usuario
            HashMap<String, HashMap<String, Object>> usuarios = usu.leerU(RUTA_USUARIOS);
            for (HashMap<String, Object> u : usuarios.values()) {
                u.put("reservas", sinReserva(u.get("reservas"), id));
            }
            usu.escribirMapa(RUTA_USUARIOS, usuarios);
 
            // Mantener actualizado el perfil en memoria
            perfil.put("reservas", sinReserva(perfil.get("reservas"), id));
 
            // 3. Liberar la butaca. OJO: la letra es la COLUMNA y el número la FILA
            //    (así la genera cartelera.comprar: 'A' + columna, fila + 1)
            if (!pelicula.isEmpty() && butaca.length() >= 2) {
                String cod = butaca.trim().toUpperCase();
                int columna = cod.charAt(0) - 'A';
                int fila = Integer.parseInt(cod.substring(1)) - 1;
                if (fila >= 0 && columna >= 0) {
                    new leer_archivos_butacas().liberarButaca(RUTA_BUTACAS, pelicula, fila, columna);
                }
            }
            return null;
 
        } catch (Exception e) {
            return "Error al anular la compra: " + e.getMessage();
        }
    }
 
    // ---------------------------------------------------------------
    //  Auxiliares
    // ---------------------------------------------------------------
    private List<Integer> leerIds(String usuario) throws IOException {
        HashMap<String, HashMap<String, Object>> usuarios = new leer_archivos_usuario().leerU(RUTA_USUARIOS);
        if (usuarios == null || usuarios.get(usuario) == null) {
            return new ArrayList<>();
        }
        return sinReserva(usuarios.get(usuario).get("reservas"), -1);
    }
 
    // Convierte la lista cruda del JSON a enteros, descartando el id indicado
    private List<Integer> sinReserva(Object bruto, int descartar) {
        List<Integer> ids = new ArrayList<>();
        if (bruto instanceof List<?>) {
            for (Object o : (List<?>) bruto) {
                int num = (o instanceof Number)
                        ? ((Number) o).intValue()      // cubre 2 y 2.0
                        : Integer.parseInt(String.valueOf(o).trim());
                if (num != descartar) {
                    ids.add(num);
                }
            }
        }
        return ids;
    }
 
    private void mostrarMensaje(String texto, boolean error) {
        mensaje.getStyleClass().removeAll("error", "ok");
        mensaje.getStyleClass().add(error ? "error" : "ok");
        mensaje.setText(texto);
        mensaje.setVisible(true);
        mensaje.setManaged(true);
    }
 
    private void ocultarMensaje() {
        mensaje.setVisible(false);
        mensaje.setManaged(false);
    }
}
 