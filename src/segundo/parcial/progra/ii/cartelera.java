package segundo.parcial.progra.ii;
 
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
 
public class cartelera extends importe {
 
    private static final String RUTA_BUTACAS = "src/segundo/parcial/progra/ii/butacas.json";
    private static final String RUTA_RESERVAS = "src/segundo/parcial/progra/ii/reservas.json";
 
    private final String[] TITULOS = {
        "jarry popote", "super mariano y su brother", "la pasion del crisol",
        "the true show", "lo que el aire se volo"
    };
    private final String[] DURACIONES = {
        "2 horas y 32 minutos", "1 hora y 32 minutos", "2 horas y 6 minutos",
        "2 horas y 6 minutos", "3 horas y 58 minutos"
    };
    private final String[][] HORARIOS = {
        {"17:30", "20:30", "23:30"},
        {"14:00", "16:00", "19:00"},
        {"12:00", "15:00", "20:00"},
        {"13:00", "16:00", "21:00"},
        {"10:00", "15:00", "20:00"}
    };
    private final String[] DIAS = {
        "lunes", "martes", "miercoles", "jueves", "viernes", "sabado", "domingo"
    };
 
    private final VBox raiz = new VBox(12);
    private HashMap<String, Object> perfil;
    private Runnable alSalir;
 
    public cartelera() {
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(32, 40, 36, 40));
        raiz.setMaxWidth(560);
        raiz.setMaxHeight(VBox.USE_PREF_SIZE);
        raiz.getStyleClass().add("tarjeta");
    }
 
    // Punto de entrada: devuelve la vista lista para meter en fondo(...)
    public VBox crearVista(HashMap<String, Object> perfil, Runnable alSalir) {
        this.perfil = perfil;
        this.alSalir = alSalir;
        mostrarPeliculas();
        return raiz;
    }
 
    // ---------------------------------------------------------------
    //  Utilidades de diseño (mismas clases CSS que ventana.java)
    // ---------------------------------------------------------------
    private void mostrar(Node... nodos) {
        raiz.getChildren().setAll(nodos);
    }
 
    private Label titulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("titulo");
        l.setWrapText(true);
        l.setAlignment(Pos.CENTER);
        return l;
    }
 
    private Label subtitulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("subtitulo");
        return l;
    }
 
    private Label mensajeError() {
        Label l = new Label();
        l.getStyleClass().addAll("mensaje", "error");
        l.setWrapText(true);
        return l;
    }
 
    private Button boton(String texto) {
        Button b = new Button(texto);
        b.getStyleClass().add("boton-menu");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }
 
    private Button botonVolver(String texto) {
        Button b = boton(texto);
        b.getStyleClass().add("boton-salir");
        return b;
    }
 
    // ---------- 1. elegir película ----------
    private void mostrarPeliculas() {
        raiz.getChildren().clear();
        raiz.getChildren().addAll(titulo("🎞  CARTELERA"), subtitulo("Elegí una película disponible"));
 
        for (int i = 0; i < TITULOS.length; i++) {
            final int peli = i;
            Button b = boton(TITULOS[i] + "   ·   " + DURACIONES[i]);
            b.setOnAction(e -> mostrarFuncion(peli));
            raiz.getChildren().add(b);
        }
 
        Button volver = botonVolver("←   Volver");
        volver.setOnAction(e -> alSalir.run());
        raiz.getChildren().add(volver);
    }
 
    // ---------- 2. elegir día y horario ----------
    private void mostrarFuncion(int peli) {
        Label titulo = titulo(TITULOS[peli].toUpperCase());
 
        ComboBox<String> comboDia = new ComboBox<>();
        for (int i = 0; i < DIAS.length; i++) {
            comboDia.getItems().add(DIAS[i] + "  ($" + pago(i + 1) + ")");
        }
        comboDia.setPromptText("Día");
        comboDia.setMaxWidth(Double.MAX_VALUE);
 
        ComboBox<String> comboHorario = new ComboBox<>();
        comboHorario.getItems().addAll(HORARIOS[peli]);
        comboHorario.setPromptText("Horario");
        comboHorario.setMaxWidth(Double.MAX_VALUE);
 
        Label mensaje = mensajeError();
 
        Button continuar = boton("Elegir butaca");
        continuar.setOnAction(e -> {
            int dia = comboDia.getSelectionModel().getSelectedIndex() + 1; // 1 a 7
            String horario = comboHorario.getValue();
 
            if (dia < 1 || horario == null) {
                mensaje.setText("Elegí un día y un horario.");
                return;
            }
            mostrarButacas(peli, dia, horario);
        });
 
        Button volver = botonVolver("←   Volver");
        volver.setOnAction(e -> mostrarPeliculas());
 
        mostrar(titulo, subtitulo(DURACIONES[peli]), comboDia, comboHorario, mensaje, continuar, volver);
    }
 
    // ---------- 3. elegir butaca ----------
    private void mostrarButacas(int peli, int dia, String horario) {
        String funcion = TITULOS[peli];
 
        ArrayList<ArrayList<String>> matriz = null;
        try {
            matriz = new leer_archivos_butacas().leerB(RUTA_BUTACAS).get(funcion);
        } catch (IOException ex) {
            // se maneja abajo con matriz == null
        }
 
        if (matriz == null) {
            mostrarAviso("No se pudo cargar la sala.", () -> mostrarFuncion(peli));
            return;
        }
 
        Label pantalla = new Label("PANTALLA");
        pantalla.getStyleClass().add("pantalla");
        pantalla.setMaxWidth(Double.MAX_VALUE);
        pantalla.setAlignment(Pos.CENTER);
 
        GridPane grilla = new GridPane();
        grilla.setHgap(6);
        grilla.setVgap(6);
        grilla.setAlignment(Pos.CENTER);
        ToggleGroup grupo = new ToggleGroup();
 
        // letras = columnas, números = filas (A4 = columna A, fila 4)
        for (int j = 0; j < matriz.get(0).size(); j++) {
            grilla.add(etiquetaButaca(String.valueOf((char) ('A' + j))), j + 1, 0);
        }
 
        for (int i = 0; i < matriz.size(); i++) {
            grilla.add(etiquetaButaca(String.valueOf(i + 1)), 0, i + 1);
 
            for (int j = 0; j < matriz.get(i).size(); j++) {
                boolean ocupada = matriz.get(i).get(j).equalsIgnoreCase("[x]");
 
                ToggleButton b = new ToggleButton(ocupada ? "✕" : "");
                b.getStyleClass().add("butaca");
                b.setDisable(ocupada);
                b.setToggleGroup(grupo);
                b.setUserData(new int[]{i, j});
                grilla.add(b, j + 1, i + 1);
            }
        }
 
        Label mensaje = mensajeError();
 
        Button confirmar = boton("Confirmar compra  ($" + pago(dia) + ")");
        confirmar.setOnAction(e -> {
            if (grupo.getSelectedToggle() == null) {
                mensaje.setText("Seleccioná una butaca.");
                return;
            }
            int[] pos = (int[]) grupo.getSelectedToggle().getUserData();
            comprar(peli, dia, horario, pos[0], pos[1]);
        });
 
        Button volver = botonVolver("←   Volver");
        volver.setOnAction(e -> mostrarFuncion(peli));
 
        mostrar(titulo(funcion.toUpperCase()), subtitulo(DIAS[dia - 1] + " · " + horario + "   (✕ = ocupada)"),
                pantalla, grilla, mensaje, confirmar, volver);
    }
 
    private Label etiquetaButaca(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("etiqueta-butaca");
        l.setMaxWidth(Double.MAX_VALUE);
        l.setAlignment(Pos.CENTER);
        return l;
    }
 
    // ---------- 4. compra ----------
    private void comprar(int peli, int dia, String horario, int fila, int columna) {
        String funcion = TITULOS[peli];
        String butaca = (char) ('A' + columna) + String.valueOf(fila + 1); // ej: A4
        int sala = peli + 1;
        int pagado = pago(dia); // ya no es 0: precio según el día elegido
 
        try {
            if (!reservarButaca(funcion, fila, columna)) {
                mostrarAviso("La butaca ya está ocupada.", () -> mostrarButacas(peli, dia, horario));
                return;
            }
 
            int comprobante = guardarCompra(funcion, horario, sala, pagado, butaca, perfil);
 
            if (comprobante == -1) {
                mostrarAviso("Error al guardar el comprobante.", () -> alSalir.run());
            } else {
                mostrarComprobante(comprobante, funcion, horario, sala, butaca, pagado);
            }
        } catch (IOException ex) {
            mostrarAviso("Error al leer o guardar las butacas.", () -> mostrarButacas(peli, dia, horario));
        }
    }
 
    private void mostrarComprobante(int numero, String pelicula, String horario,
                                    int sala, String butaca, int importe) {
        Label icono = new Label("✅");
        icono.getStyleClass().add("icono-grande");
 
        Label detalle = new Label(
                "Comprobante N° " + numero
                + "\nPelícula: " + pelicula
                + "\nFunción: " + horario
                + "\nSala: " + sala
                + "\nButaca: " + butaca
                + "\nImporte: $" + importe);
        detalle.getStyleClass().add("texto-detalle");
 
        Button volver = boton("Volver al menú");
        volver.setOnAction(e -> alSalir.run());
 
        mostrar(icono, titulo("COMPRA EXITOSA"), detalle, volver);
    }
 
    private void mostrarAviso(String texto, Runnable alVolver) {
        Label l = new Label(texto);
        l.getStyleClass().addAll("mensaje", "error");
        l.setWrapText(true);
 
        Button volver = botonVolver("←   Volver");
        volver.setOnAction(e -> alVolver.run());
        mostrar(l, volver);
    }
 
    // ---------- archivos (sin cambios) ----------
    // Marca una butaca como ocupada. Devuelve false si no existe o ya estaba ocupada
    private boolean reservarButaca(String funcion, int fila, int columna) throws IOException {
        leer_archivos_butacas cargar = new leer_archivos_butacas();
        HashMap<String, ArrayList<ArrayList<String>>> salas = cargar.leerB(RUTA_BUTACAS);
 
        ArrayList<ArrayList<String>> matriz = salas.get(funcion);
        if (matriz == null || matriz.get(fila).get(columna).equalsIgnoreCase("[x]")) {
            return false;
        }
 
        matriz.get(fila).set(columna, "[x]");
        cargar.escribirB(salas, RUTA_BUTACAS);
        return true;
    }
 
    // Guarda el comprobante. Devuelve el número de comprobante, o -1 si falló
    public int guardarCompra(String titulo, String horario, int sala, int importe,
                             String butaca, HashMap<String, Object> usuario) {
 
        leer_archivos_comprobante archivo = new leer_archivos_comprobante();
 
        try {
            HashMap<String, HashMap<String, String>> comprobantes = archivo.leerC(RUTA_RESERVAS);
 
            int ultimo_numero = 0;
            for (String clave : comprobantes.keySet()) {
                int numero = Integer.parseInt(clave);
                if (numero > ultimo_numero) {
                    ultimo_numero = numero;
                }
            }
 
            int nuevo_numero = ultimo_numero + 1;
 
            HashMap<String, HashMap<String, String>> ticket = new HashMap<>();
            HashMap<String, String> datos = new HashMap<>();
 
            datos.put("titulo", titulo);
            datos.put("duración", horario);
            datos.put("sala", String.valueOf(sala));
            datos.put("importe", String.valueOf(importe));
            datos.put("butaca", butaca);
            datos.put("num_comprobante", String.valueOf(nuevo_numero));
 
            ticket.put(String.valueOf(nuevo_numero), datos);
            archivo.escribirC(RUTA_RESERVAS, ticket);
 
            String usu = (String) usuario.get("usuario");
            guardar_importe(nuevo_numero, usu);
 
            return nuevo_numero;
 
        } catch (IOException e) {
            return -1;
        }
    }
}
 