package segundo.parcial.progra.ii;
 
import java.io.IOException;
import java.util.*;
 
public class loguear_registrar {
 
    Scanner in = new Scanner(System.in);
 
    leer_archivos_usuario archivo = new leer_archivos_usuario();
 
    String ruta = "src/segundo/parcial/progra/ii/usuarios.json";
 
    // mensaje del último error, para que la ventana lo pueda mostrar
    public String ultimoError = "";
 
    public loguear_registrar(String logear, String registrar) {
    }
 
    // ---------------------------------------------------------------
    //  INICIAR SESION
    // ---------------------------------------------------------------
 
    // Versión sin Scanner (la usa la ventana). Devuelve el perfil o null.
    public HashMap<String, Object> logear(String usuario, String contraseña) {
 
        try {
 
            HashMap<String, HashMap<String, Object>> usuarios = archivo.leerU(ruta);
 
            if (usuarios == null || usuarios.isEmpty()) {
                ultimoError = "No hay usuarios registrados.";
                return null;
            }
 
            HashMap<String, Object> perfil = usuarios.get(usuario);
 
            if (perfil == null) {
                ultimoError = "El usuario no existe.";
                return null;
            }
 
            if (contraseña.equals(perfil.get("contraseña"))) {
                return perfil;
            }
 
            ultimoError = "Contraseña incorrecta.";
            return null;
 
        } catch (IOException e) {
            ultimoError = "Error al iniciar sesión: " + e;
            return null;
        }
    }
 
    // Versión de consola (la de antes), ahora reutiliza logear()
    public HashMap<String, Object> setLogear() {
 
        System.out.println("\n--- INICIO DE SESION ---");
 
        System.out.println("Ingrese su usuario:");
        String usuario = in.nextLine();
 
        System.out.println("Ingrese su contraseña:");
        String contraseña = in.nextLine();
 
        HashMap<String, Object> perfil = logear(usuario, contraseña);
 
        if (perfil == null) {
            System.out.println(ultimoError);
        } else {
            System.out.println("Se inició sesión con éxito.");
        }
 
        return perfil;
    }
 
    // ---------------------------------------------------------------
    //  REGISTRAR USUARIO
    // ---------------------------------------------------------------
 
    // Versión sin Scanner (la usa la ventana). Devuelve true si se registró.
    public boolean registrar(String usuario, String contraseña) {
 
        String error = errorNombre(usuario);
 
        if (error == null) {
            error = errorPass(contraseña);
        }
 
        if (error != null) {
            ultimoError = error;
            return false;
        }
 
        HashMap<String, Object> guardar = new HashMap<>();
 
        guardar.put("reservas", new ArrayList<Integer>());
        guardar.put("usuario", usuario);
        guardar.put("contraseña", contraseña);
 
        try {
            archivo.escribirU(ruta, guardar);
            return true;
        } catch (Exception e) {
            ultimoError = "Error al guardar el usuario: " + e;
            return false;
        }
    }
 
    // Versión de consola (la de antes), ahora reutiliza registrar()
    public void setRegistrar(String registrar) throws IOException {
 
        System.out.println("\n--- REGISTRO DE USUARIO ---");
 
        String usuario = usur_name();
 
        String contraseña = usur_pass();
 
        if (registrar(usuario, contraseña)) {
            System.out.println("Usuario registrado con éxito.");
        } else {
            System.out.println(ultimoError);
        }
    }
 
    // ---------------------------------------------------------------
    //  VALIDACIONES (devuelven el mensaje de error, o null si está bien)
    // ---------------------------------------------------------------
 
    public String errorNombre(String nombre) {
 
        if (nombre.isEmpty() || nombre.contains("\"")) {
            return "Nombre inválido.";
        }
 
        try {
 
            HashMap<String, HashMap<String, Object>> contenido = archivo.leerU(ruta);
 
            if (contenido != null && contenido.containsKey(nombre)) {
                return "El usuario ya existe.";
            }
 
        } catch (IOException e) {
            return "Error al leer el archivo.";
        }
 
        return null;
    }
 
    public String errorPass(String pass) {
 
        boolean longitud = pass.length() >= 8;
        boolean especial = pass.matches(".*[^a-zA-Z0-9].*");
        boolean numero = pass.matches(".*[0-9].*");
 
        if (longitud && especial && numero) {
            return null;
        }
 
        return "La contraseña no cumple los requisitos.";
    }
 
    // ---------------------------------------------------------------
    //  VERSIONES DE CONSOLA DE LAS VALIDACIONES
    // ---------------------------------------------------------------
 
    public String usur_name() {
 
        while (true) {
 
            System.out.println("Ingrese un nombre de usuario:");
            String temp = in.nextLine();
 
            String error = errorNombre(temp);
 
            if (error == null) {
                return temp;
            }
 
            System.out.println(error);
        }
    }
 
    public String usur_pass() {
 
        while (true) {
 
            System.out.println(
                    "Ingrese una contraseña con los siguientes parámetros:\n"
                    + "- Mínimo 8 caracteres\n"
                    + "- Un carácter especial\n"
                    + "- Un número"
            );
 
            String temp = in.nextLine();
 
            String error = errorPass(temp);
 
            if (error == null) {
                return temp;
            }
 
            System.out.println(error);
        }
    }
}
 