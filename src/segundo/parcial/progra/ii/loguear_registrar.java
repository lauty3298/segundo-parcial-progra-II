
package segundo.parcial.progra.ii;

import java.io.IOException;
import java.util.*;

public class loguear_registrar {

    String logear;
    String registrar;

    Scanner in = new Scanner(System.in);

    leer_archivos archivo = new leer_archivos();

    String ruta = "src/segundo/parcial/progra/ii/usuarios.txt";

    public loguear_registrar(String logear, String registrar) {
        this.logear = logear;
        this.registrar = registrar;
    }

    // INICIAR SESION
    public void setLogear(String logear) {

        System.out.println("\n--- INICIO DE SESION ---");

        System.out.println("Ingrese su usuario:");
        String usuario = in.nextLine();

        System.out.println("Ingrese su contraseña:");
        String contraseña = in.nextLine();

        try {

            String contenido = archivo.leer(ruta);

            if (contenido == null) {
                System.out.println("No hay usuarios registrados.");
                return;
            }

            String[] usuarios = contenido.split("\n");

            for (String linea : usuarios) {

                String[] datos = linea.split(";", 2);

                if (datos.length == 2) {

                    if (datos[0].equals(usuario)
                            && datos[1].equals(contraseña)) {

                        System.out.println("Inicio de sesion exitoso.\n Bienvenido " + datos[0]);
                        return;
                    }
                }
            }

            System.out.println("Usuario o contraseña incorrectos.");

        } catch (Exception e) {
            System.out.println("Error al iniciar sesion: " + e);
        }
    }

    // REGISTRAR USUARIO
    public void setRegistrar(String registrar) {

        System.out.println("\n--- REGISTRO ---");

        String usuario = usur_name();

        // Comprobar si el usuario ya existe
        try {

            String contenido = archivo.leer("usuarios.");

            if (contenido != null) {

                String[] usuarios = contenido.split("\n");

                for (String linea : usuarios) {

                    String[] datos = linea.split(";", 2);

                    if (datos.length == 2 &&
                            datos[0].equals(usuario)) {

                        System.out.println("El usuario ya existe.");
                        return;
                    }
                }
            }

        } catch (IOException e) {
            // Si el archivo todavía no existe,
            // se podrá crear al registrar el primer usuario.
        }

        String contraseña = usur_pass();

        // Guardar en el archivo
        System.out.println(ruta + " " + usuario + " " + contraseña );
        
        archivo.escribir(ruta, usuario + ";" + contraseña);

        System.out.println("Usuario registrado con exito.");
    }

    // VALIDAR NOMBRE
    public String usur_name() {

        String temp;

        while (true) {

            System.out.println("Ingrese un nombre de usuario:");
            temp = in.nextLine();

            if (!temp.isEmpty() && !temp.contains(";")) {
                return temp;
            } else {
                System.out.println("Nombre invalido.");
            }
        }
    }

    // VALIDAR CONTRASEÑA
    public String usur_pass() {

        String temp;

        while (true) {

            System.out.println(
                "Ingrese una contraseña con los siguientes parametros:\n" +
                "- Minimo 8 caracteres\n" +
                "- Un caracter especial\n" +
                "- Un numero"
            );

            temp = in.nextLine();

            boolean longitud = temp.length() >= 8;
            boolean especial = temp.matches(".*[^a-zA-Z0-9].*");
            boolean numero = temp.matches(".*[0-9].*");

            if (longitud && especial && numero) {
                return temp;
            } else {
                System.out.println("La contraseña no cumple los requisitos.");
            }
        }
    }
}
