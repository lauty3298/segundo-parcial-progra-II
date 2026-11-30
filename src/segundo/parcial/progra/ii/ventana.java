package segundo.parcial.progra.ii;
 
import java.util.HashMap;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
 
public class ventana extends Application {
 
    private static ventana instancia;
    private Stage stage;
 
    private final loguear_registrar usu = new loguear_registrar("", "");
    private HashMap<String, Object> perfil_activo = null;
 
    @Override
    public void start(Stage stage) {
        instancia = this;
        this.stage = stage;
        stage.setTitle("Cine");
        stage.setMinWidth(760);
        stage.setMinHeight(560);
        mostrarMenuInicio();
        stage.show();
    }
 
    public static ventana getInstancia() {
        return instancia;
    }
 
    // ---------------------------------------------------------------
    //  MENÚ 1: BIENVENIDO AL CINE
    // ---------------------------------------------------------------
    public void mostrarMenuInicio() {
        perfil_activo = null;
 
        Label icono = new Label("🎬");
        icono.getStyleClass().add("icono-grande");
        Label titulo = new Label("BIENVENIDO AL CINE");
        titulo.getStyleClass().add("titulo");
        Label sub = new Label("Seleccioná una opción");
        sub.getStyleClass().add("subtitulo");
 
        Button registrar = botonMenu("📝   Registrar cuenta");
        Button iniciar = botonMenu("🔑   Iniciar sesión");
        Button salir = botonMenu("🚪   Salir");
        salir.getStyleClass().add("boton-salir");
 
        registrar.setOnAction(e -> mostrarFormulario(true));
        iniciar.setOnAction(e -> mostrarFormulario(false));
        salir.setOnAction(e -> salir());
 
        VBox tarjeta = new VBox(14, icono, titulo, sub, registrar, iniciar, salir);
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setMaxWidth(400);
        tarjeta.setMaxHeight(VBox.USE_PREF_SIZE);
        tarjeta.setPadding(new Insets(36, 40, 40, 40));
        tarjeta.getStyleClass().add("tarjeta");
 
        cambiarPantalla(fondo(tarjeta));
    }
 
    // ---------------------------------------------------------------
    //  FORMULARIO: inicio de sesión (registro = false) o registro (true)
    // ---------------------------------------------------------------
    public void mostrarFormulario(boolean registro) {
        mostrarFormulario(registro, null);
    }
 
    private void mostrarFormulario(boolean registro, String aviso) {
        Label icono = new Label(registro ? "📝" : "🔑");
        icono.getStyleClass().add("icono-grande");
        Label titulo = new Label(registro ? "REGISTRO DE USUARIO" : "INICIO DE SESIÓN");
        titulo.getStyleClass().add("titulo");
 
        TextField usuario = new TextField();
        usuario.setPromptText("Usuario");
        PasswordField clave = new PasswordField();
        clave.setPromptText("Contraseña");
 
        Label requisitos = new Label("La contraseña debe tener:\n"
                + "•  Mínimo 8 caracteres\n"
                + "•  Un carácter especial\n"
                + "•  Un número");
        requisitos.getStyleClass().add("requisitos");
        requisitos.setVisible(registro);
        requisitos.setManaged(registro);
 
        Label mensaje = new Label();
        mensaje.getStyleClass().add("mensaje");
        mensaje.setWrapText(true);
        if (aviso != null) {
            mostrarMensaje(mensaje, aviso, false);
        }
 
        Button aceptar = botonMenu(registro ? "Crear cuenta" : "Ingresar");
        aceptar.setDefaultButton(true);
        Button volver = botonMenu("←   Volver");
        volver.getStyleClass().add("boton-salir");
 
        aceptar.setOnAction((ActionEvent e) -> {
            String u = usuario.getText();
            String c = clave.getText();
 
            if (u.isEmpty() || c.isEmpty()) {
                mostrarMensaje(mensaje, "Completá usuario y contraseña.", true);
                return;
            }
 
            if (registro) {
                if (usu.registrar(u, c)) {
                    mostrarFormulario(false, "Usuario registrado con éxito. Ya podés iniciar sesión.");
                } else {
                    mostrarMensaje(mensaje, usu.ultimoError, true);
                }
            } else {
                HashMap<String, Object> perfil = usu.logear(u, c);
                if (perfil != null) {
                    perfil_activo = perfil;
                    mostrarMenuPrincipal((String) perfil_activo.get("usuario"));
                } else {
                    mostrarMensaje(mensaje, usu.ultimoError, true);
                }
            }
        });
        volver.setOnAction(e -> mostrarMenuInicio());
 
        VBox tarjeta = new VBox(14, icono, titulo, usuario, clave, requisitos, mensaje, aceptar, volver);
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setMaxWidth(400);
        tarjeta.setMaxHeight(VBox.USE_PREF_SIZE);
        tarjeta.setPadding(new Insets(36, 40, 40, 40));
        tarjeta.getStyleClass().add("tarjeta");
 
        cambiarPantalla(fondo(tarjeta));
    }
 
    // ---------------------------------------------------------------
    //  MENÚ 2: MENÚ PRINCIPAL (después de iniciar sesión)
    // ---------------------------------------------------------------
    public void mostrarMenuPrincipal(String nombreUsuario) {
    Label titulo = new Label("MENÚ PRINCIPAL");
    titulo.getStyleClass().add("titulo");
    Label bienvenida = new Label("Bienvenido/a, " + nombreUsuario);
    bienvenida.getStyleClass().add("subtitulo");

    Button cartelera = botonTile("🎞", "Ver cartelera");
    Button reservas = botonTile("🎟", "Ver reservas");
    Button salir = botonTile("🚪", "Salir");
    salir.getStyleClass().add("boton-salir");

    cartelera.setOnAction(e -> verCartelera());
    reservas.setOnAction(e -> verReservas());
    salir.setOnAction(e -> salir());

    HBox opciones = new HBox(20, cartelera, reservas, salir);
    opciones.setAlignment(Pos.CENTER);

    Button cerrarSesion = botonMenu("🔒   Cerrar sesión");
    cerrarSesion.getStyleClass().add("boton-salir");
    cerrarSesion.setOnAction(e -> mostrarMenuInicio());

    VBox tarjeta = new VBox(18, titulo, bienvenida, opciones, cerrarSesion);
    tarjeta.setAlignment(Pos.CENTER);
    tarjeta.setMaxWidth(640);
    tarjeta.setMaxHeight(VBox.USE_PREF_SIZE);
    tarjeta.setPadding(new Insets(40));
    tarjeta.getStyleClass().add("tarjeta");

    cambiarPantalla(fondo(tarjeta));
}
 
    // ---------------------------------------------------------------
    //  ACCIONES PENDIENTES
    // ---------------------------------------------------------------
    private void verCartelera() {
    cambiarPantalla(fondo(new cartelera().crearVista(perfil_activo, this::volverAlMenu)));
}

    private void verReservas() {
        cambiarPantalla(fondo(new ver_reservas().crearVista(perfil_activo, this::volverAlMenu)));
    }

    private void volverAlMenu() {
        mostrarMenuPrincipal((String) perfil_activo.get("usuario"));
    }
 
    private void salir() {
        Platform.exit();
    }
 
    // ---------------------------------------------------------------
    //  Utilidades de diseño
    // ---------------------------------------------------------------
    private void mostrarMensaje(Label l, String texto, boolean error) {
        l.getStyleClass().removeAll("error", "ok");
        l.getStyleClass().add(error ? "error" : "ok");
        l.setText(texto);
    }
 
    private Button botonMenu(String texto) {
        Button b = new Button(texto);
        b.getStyleClass().add("boton-menu");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }
 
    private Button botonTile(String emoji, String texto) {
        Label icono = new Label(emoji);
        icono.getStyleClass().add("icono-tile");
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("texto-tile");
        VBox contenido = new VBox(8, icono, etiqueta);
        contenido.setAlignment(Pos.CENTER);
 
        Button b = new Button();
        b.setGraphic(contenido);
        b.getStyleClass().add("boton-tile");
        b.setPrefSize(170, 150);
        return b;
    }
 
    private StackPane fondo(VBox tarjeta) {
        StackPane raiz = new StackPane(tarjeta);
        raiz.getStyleClass().add("fondo");
        return raiz;
    }
 
    private void cambiarPantalla(Parent root) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 900, 620);
            scene.getStylesheets().add(getClass().getResource("estilos.css").toExternalForm());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }
        FadeTransition ft = new FadeTransition(Duration.millis(350), root);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }
}
 